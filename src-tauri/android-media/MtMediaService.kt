package __APP_PACKAGE__

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadata
import android.media.session.MediaSession
import android.media.session.PlaybackState
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import android.os.SystemClock
import android.view.KeyEvent
import android.webkit.WebView
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import java.util.concurrent.Executors

/**
 * MT Music 原生媒体服务：
 *  - 播放时进入 mediaPlayback 前台服务（startForeground）+ PARTIAL_WAKE_LOCK + 原生 MediaSession
 *  - 用户显式暂停（播放键/通知暂停/媒体键暂停/自然播完）：保留 MediaSession，3 秒防抖后 stopForeground(DETACH) 降级
 *  - 外部音频焦点暂停（来电/其它 App 抢焦点，explicitPause=false）：不立即降级！保持 mediaPlayback 前台服务身份并释放
 *    WakeLock（前台服务身份不依赖重新 startForeground，规避 Android 12+ 后台焦点归还自动续播被拒），最长保持 15 分钟
 *  - 若服务已降级后在后台无豁免场景收到恢复播放且 startForeground 被拒：启动约 15s 有上限重试；重试期内仍补不上前台，
 *    主动收住无前台保护的裸播 <audio> 并回落暂停态（绝不伪造 isInForeground，绝不留下无保护裸播进程被系统随时回收）
 *  - 任何指令到达时若无可用 WebView（如进程被杀后点残留通知按钮），立即停服清理，杜绝无 WebView 僵尸前台空壳
 *  - 音频本身仍由前端 <audio> 播放，系统音频焦点由 WebView 内建 AudioFocusDelegate 独占管理
 *    （原生不再重复 requestAudioFocus / abandonAudioFocus，杜绝同进程双 clientId 互踢焦点与 DELAYED 误杀正在播放的音频）；
 *    原生侧通过回调（window.__mtNativeMedia）驱动播放/暂停/切歌/拖动/降音量
 */
@Suppress("DEPRECATION")
class MtMediaService : Service() {

  data class MediaState(
    val title: String,
    val artist: String,
    val album: String,
    val cover: String,
    val durationMs: Long,
    val positionMs: Long,
    val playing: Boolean,
    val rate: Float,
    val transitioning: Boolean = false,
    val explicitPause: Boolean = false
  ) {
    companion object {
      fun fromJson(json: String): MediaState {
        val o = JSONObject(json)
        val dur = o.optLong("durationMs", 0L).coerceIn(0L, 86_400_000L)
        val pos = o.optLong("positionMs", 0L).let { if (dur > 0L) it.coerceIn(0L, dur) else it.coerceAtLeast(0L) }
        val rateRaw = o.optDouble("rate", 1.0)
        val rate = if (rateRaw.isFinite() && rateRaw > 0.0) rateRaw.toFloat().coerceIn(0.25f, 4.0f) else 1.0f
        return MediaState(
          title = o.optString("title", "").take(200).trim(),
          artist = o.optString("artist", "").take(200).trim(),
          album = o.optString("album", "").take(200).trim(),
          cover = o.optString("cover", "").take(2048).trim(),
          durationMs = dur,
          positionMs = pos,
          playing = o.optBoolean("playing", false),
          rate = rate,
          transitioning = o.optBoolean("transitioning", false),
          explicitPause = o.optBoolean("explicitPause", false)
        )
      }
    }
  }

  companion object {
    private const val CHANNEL_ID = "mt_music_playback"
    private const val NOTIF_ID = 19801
    private const val EXTRA_STATE = "mt_state_json"
    private const val PAUSE_DOWNGRADE_MS = 3000L
    private const val TRACK_TRANSITION_MAX_MS = 25000L
    private const val FOCUS_PAUSE_HOLD_MAX_MS = 15 * 60 * 1000L
    private const val FG_RETRY_INTERVAL_MS = 3000L
    private const val FG_RETRY_MAX = 5
    private const val ART_MAX_DIM = 600

    @Volatile private var instance: MtMediaService? = null
    @Volatile private var webViewRef: WebView? = null
    private val bridgeHandler: Handler by lazy { Handler(Looper.getMainLooper()) }

    private fun action(ctx: Context, name: String): String = ctx.packageName + ".mtmedia." + name

    fun attachWebView(appContext: Context, webView: WebView) {
      webViewRef = webView
      sendToJs("sync", 0.0)
    }

    fun detachWebView(webView: WebView, changingConfigurations: Boolean = false) {
      if (webViewRef === webView) webViewRef = null
      // 配置变化重建 Activity 时 WebView 马上会重新 attach，不动播放会话；
      // 非配置变化的 WebView 脱离（Activity 销毁/任务被结束）：立即回调服务停服，释放前台/通知/唤醒锁/音频焦点，杜绝僵尸服务
      if (changingConfigurations) return
      bridgeHandler.post {
        try {
          if (webViewRef != null) return@post // 脱离后已接入新 WebView，不误杀新会话
          val svc = instance ?: return@post
          svc.stopEverything()
        } catch (_: Throwable) {}
      }
    }

    /** 供 MainActivity 的 @JavascriptInterface 调用（JavaBridge 线程进来，这里自行解析并切主线程，绝不抛异常） */
    fun syncFromJs(appContext: Context, json: String) {
      try {
        if (json.isBlank()) return
        val app = appContext.applicationContext ?: appContext
        val parsed = MediaState.fromJson(json)
        bridgeHandler.post {
          try {
            val cur = instance
            if (cur != null) {
              cur.applyState(parsed)
            } else if (parsed.playing) {
              // 只有开始播放且服务未存活时才拉起服务；暂停状态绝不冷启动后台服务
              val intent = Intent(app, MtMediaService::class.java)
                .setAction(action(app, "STATE"))
                .putExtra(EXTRA_STATE, json)
              try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) app.startForegroundService(intent)
                else app.startService(intent)
              } catch (t: Throwable) {
                try { app.startService(intent) } catch (_: Throwable) {}
              }
            }
          } catch (_: Throwable) {}
        }
      } catch (_: Throwable) {}
    }

    private fun sendToJs(cmd: String, arg: Double) {
      val safeCmd = when (cmd) {
        "play", "pause", "toggle", "next", "prev", "seekTo", "seekBy", "duck", "unduck", "sync" -> cmd
        else -> return
      }
      val safeArg = if (arg.isFinite()) String.format(Locale.US, "%.3f", arg) else "0.000"
      val js = "(function(){try{window.__mtNativeMedia&&window.__mtNativeMedia('" + safeCmd + "'," + safeArg + ");}catch(e){}})()"
      bridgeHandler.post {
        val wv = webViewRef ?: return@post
        try {
          wv.post {
            try { wv.evaluateJavascript(js, null) } catch (_: Throwable) {}
          }
        } catch (_: Throwable) {}
      }
    }
  }

  private val handler = Handler(Looper.getMainLooper())
  private lateinit var mediaSession: MediaSession
  private var notificationManager: NotificationManager? = null

  private var state = MediaState("", "", "", "", 0L, 0L, false, 1.0f)
  private var isInForeground = false
  private var isStopped = false
  private var inTrackTransition = false
  private var fgRetryCount = 0

  private var wakeLock: PowerManager.WakeLock? = null

  private var requestedCoverUrl = ""
  private var artBitmap: Bitmap? = null
  private var artVersion = 0
  private var lastMetadataStamp = ""
  private var lastNotifStamp = ""
  // PlaybackState 去重锚点：系统按 (pos, speed, elapsedRealtime) 外推位置，稳态无需每 4s 重设
  private var lastPbPlaying = false
  private var lastPbSpeed = 0f
  private var lastPbPosMs = -1L
  private var lastPbElapsed = 0L
  private var lastPbTrackKey = ""
  private val artCache = LinkedHashMap<String, Bitmap>(8, 0.75f, true)
  private val coverExecutor = Executors.newSingleThreadExecutor()

  private val downgradeRunnable: Runnable = Runnable {
    if (!state.playing && !inTrackTransition && !isStopped) {
      performDowngrade()
    }
  }

  // 外部焦点暂停（非显式暂停）保持前台的最长兜底：超过 15 分钟仍未恢复播放才执行 stopForeground(DETACH) 降级
  private val focusHoldTimeoutRunnable: Runnable = Runnable {
    if (!state.playing && !inTrackTransition && !isStopped && isInForeground) {
      state = state.copy(explicitPause = true)
      performDowngrade()
    }
  }

  // 后台恢复播放但 startForeground 被 Android 12+ 拒绝时的补建重试与收停兜底：
  // t=3/6/9/12/15s 共 5 次重试（含首次共 6 次尝试、约 15s 窗口）：重试窗口期内由 WakeLock 兜底持有唤醒：
  //  - 任一次补上前台 -> 持 WakeLock，非切歌间隙时幂等通知 <audio> 恢复播放；
  //  - 全部失败且音频仍想播 -> 主动 sendToJs("pause") 收停 <audio>，回落显式暂停并调度 3s 降级，
  //    避免 15 秒窗口耗尽后音频在无前台服务保护下持续播放。
  private val fgRetryRunnable: Runnable = Runnable {
    if (isStopped) return@Runnable
    if (!state.playing) {
      fgRetryCount = 0
      refreshMediaSession()
      refreshNotification()
      return@Runnable
    }
    if (enterForeground()) {
      fgRetryCount = 0
      acquireWakeLock()
      // 幂等恢复 <audio>：nativePlayAudio 在 paused 时才调 play()、已在播时只回传状态；
      // 但若正处于切歌间隙（inTrackTransition=true），起播由前端 playSong 完成回调自行发起，
      // 此处只补前台服务与 WakeLock，不发 play——避免打断在飞 URL 请求、清 nativeTrackTransition 或重播旧歌。
      if (!inTrackTransition) sendToJs("play", 0.0)
      refreshMediaSession()
      refreshNotification()
    } else if (fgRetryCount < FG_RETRY_MAX) {
      fgRetryCount++
      handler.postDelayed(fgRetryRunnable, FG_RETRY_INTERVAL_MS)
    } else {
      fgRetryCount = 0
      handler.removeCallbacks(transitionTimeoutRunnable)
      inTrackTransition = false
      state = state.copy(playing = false, explicitPause = true)
      releaseWakeLock()
      sendToJs("pause", 0.0)
      refreshMediaSession()
      refreshNotification()
      scheduleDowngrade()
    }
  }

  private val transitionTimeoutRunnable: Runnable = Runnable {
    // 切歌间隙安全兜底：超过 25 秒仍未拿到新地址起播，按普通暂停降级，绝不无限前台常驻
    if (inTrackTransition && !isStopped) {
      inTrackTransition = false
      state = state.copy(playing = false, explicitPause = true)
      refreshMediaSession()
      refreshNotification()
      scheduleDowngrade()
    }
  }

  // 无 WebView 但收到 syncFromJs 携带 playing=true 的 STATE 时的延迟复查：防 attach 极短窗口误杀，又绝不无限残留
  private val pendingWebViewRecheck: Runnable = Runnable {
    if (isStopped) return@Runnable
    if (webViewRef == null) stopEverything()
    else sendToJs("sync", 0.0)
  }

  private val sessionCallback = object : MediaSession.Callback() {
    override fun onPlay() { this@MtMediaService.userPlay() }
    override fun onPause() { this@MtMediaService.userPause() }
    override fun onSkipToNext() { this@MtMediaService.userNext() }
    override fun onSkipToPrevious() { this@MtMediaService.userPrev() }
    override fun onSeekTo(pos: Long) {
      if (webViewRef == null) { stopEverything(); return }
      val p = pos.coerceAtLeast(0L)
      state = state.copy(positionMs = if (state.durationMs > 0L) p.coerceAtMost(state.durationMs) else p)
      refreshMediaSession()
      sendToJs("seekTo", p / 1000.0)
    }
    override fun onFastForward() { if (webViewRef == null) { stopEverything(); return }; sendToJs("seekBy", 10.0) }
    override fun onRewind() { if (webViewRef == null) { stopEverything(); return }; sendToJs("seekBy", -10.0) }
    override fun onStop() { stopEverything() }

    override fun onMediaButtonEvent(mediaButtonIntent: Intent): Boolean {
      val key = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        mediaButtonIntent.getParcelableExtra(Intent.EXTRA_KEY_EVENT, KeyEvent::class.java)
      } else {
        mediaButtonIntent.getParcelableExtra(Intent.EXTRA_KEY_EVENT)
      } ?: return super.onMediaButtonEvent(mediaButtonIntent)
      val handledCode = when (key.keyCode) {
        KeyEvent.KEYCODE_MEDIA_PLAY,
        KeyEvent.KEYCODE_MEDIA_PAUSE,
        KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE,
        KeyEvent.KEYCODE_HEADSETHOOK,
        KeyEvent.KEYCODE_MEDIA_NEXT,
        KeyEvent.KEYCODE_MEDIA_PREVIOUS,
        KeyEvent.KEYCODE_MEDIA_FAST_FORWARD,
        KeyEvent.KEYCODE_MEDIA_REWIND,
        KeyEvent.KEYCODE_MEDIA_STOP -> true
        else -> false
      }
      if (!handledCode) return super.onMediaButtonEvent(mediaButtonIntent)
      if (key.action == KeyEvent.ACTION_DOWN && key.repeatCount == 0) {
        when (key.keyCode) {
          KeyEvent.KEYCODE_MEDIA_PLAY -> userPlay()
          KeyEvent.KEYCODE_MEDIA_PAUSE -> userPause()
          KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE, KeyEvent.KEYCODE_HEADSETHOOK -> {
            if (state.playing) userPause() else userPlay()
          }
          KeyEvent.KEYCODE_MEDIA_NEXT -> userNext()
          KeyEvent.KEYCODE_MEDIA_PREVIOUS -> userPrev()
          KeyEvent.KEYCODE_MEDIA_FAST_FORWARD -> onFastForward()
          KeyEvent.KEYCODE_MEDIA_REWIND -> onRewind()
          KeyEvent.KEYCODE_MEDIA_STOP -> stopEverything()
        }
      }
      return true
    }
  }

  override fun onCreate() {
    super.onCreate()
    instance = this
    isStopped = false
    notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
    ensureNotificationChannel()

    mediaSession = MediaSession(this, "MTMusicSession")
    mediaSession.setCallback(sessionCallback, handler)
    mediaSession.setSessionActivity(contentPendingIntent())
    mediaSession.setActive(true)

    // 立即进入前台：满足 startForegroundService / getForegroundService 拉起后 5 秒内必须 startForeground 的系统硬约束
    // （纯占位，不持 WakeLock）；紧接着 onStartCommand / applyState 立即决定保留播放、暂停降级或无 WebView 停服。
    enterForeground()
    refreshMediaSession()
    refreshNotification()
  }

  override fun onBind(intent: Intent?): IBinder? = null

  override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
    val act = intent?.action
    if (isStopped) isStopped = false

    // 僵尸空壳总防线：当前没有可用播放 WebView 时（典型场景：进程被杀后通知栏残留卡片被点击，
    // 系统经 PendingIntent.getForegroundService 重新拉起本服务，但 Activity/WebView 并不存在），
    // 控制类指令（PLAY_PAUSE / NEXT / PREV / DISMISS / null 等）一律立即停服清理，绝不充当空壳播放器。
    // 唯一例外：JS 桥经 syncFromJs 上报的真实 playing=true 的 STATE（可能是新 WebView attach 极短窗口），
    // 给 1.5s 复查窗口确认 WebView 是否接入；超时仍无 WebView 立即停服。
    // onCreate 已先完成 startForeground 满足 5 秒硬约束，此处立即或延迟 stopEverything() 均完全合法。
    if (webViewRef == null) {
      val stJson = intent?.getStringExtra(EXTRA_STATE)
      val livePlayingState = act == action(this, "STATE") && !stJson.isNullOrEmpty() && run {
        try { MediaState.fromJson(stJson).playing } catch (_: Throwable) { false }
      }
      if (livePlayingState) {
        isStopped = false
        handler.removeCallbacks(pendingWebViewRecheck)
        handler.postDelayed(pendingWebViewRecheck, 1500L)
      } else {
        stopEverything()
      }
      return START_NOT_STICKY
    }
    handler.removeCallbacks(pendingWebViewRecheck)

    // 若服务是被 startForegroundService / getForegroundService 拉起的，确保前台状态已建立（onCreate 已建立，这里幂等）
    if (!isInForeground && act != action(this, "STOP") && act != action(this, "DISMISS")) {
      enterForeground()
    }

    when (act) {
      action(this, "STATE"), action(this, "START") -> {
        val json = intent.getStringExtra(EXTRA_STATE)
        if (!json.isNullOrEmpty()) {
          try { applyState(MediaState.fromJson(json)) } catch (_: Throwable) {}
        } else {
          applyState(state)
        }
      }
      action(this, "PLAY_PAUSE") -> {
        if (state.playing) userPause() else userPlay()
      }
      action(this, "NEXT") -> userNext()
      action(this, "PREV") -> userPrev()
      action(this, "STOP") -> {
        stopEverything()
        return START_NOT_STICKY
      }
      action(this, "DISMISS") -> {
        // 用户划掉暂停态通知（播放中 ongoing=true 不可滑走）：停止服务并撤掉通知
        if (!state.playing) {
          stopEverything()
          return START_NOT_STICKY
        } else refreshNotification()
      }
      null -> {
        // 已改 START_NOT_STICKY，系统不会空 intent 粘滞重启；若仍收到 null intent：
        // WebView 已不在时不恢复僵尸前台，直接停服清理；WebView 仍在则请前端同步真实状态
        if (webViewRef == null) {
          stopEverything()
          return START_NOT_STICKY
        }
        sendToJs("sync", 0.0)
      }
      else -> {}
    }
    return START_NOT_STICKY
  }

  override fun onTaskRemoved(rootIntent: Intent?) {
    // 滑掉最近任务的两阶段一致性语义（与 MainActivity.onDestroy -> detachWebView(changingConfigurations=false) 一致）：
    //  - WebView 已脱离或随任务销毁：立即 stopEverything() 停服清理（标准时序下 Activity.onDestroy 先于或紧随此处执行，
    //    detachWebView(..., false) 同样会触发 stopEverything()，因此滑掉任务导致 WebView 销毁时绝不会继续空壳播放）；
    //  - 若系统仅移除任务记录而 Activity/WebView 尚未销毁且正在播放：此处先保留前台会话，
    //    但若紧接着 Activity.onDestroy 执行 detachWebView(false)（WebView 被 destroy，<audio> 物理销毁），仍会立即停服。
    if (webViewRef == null) {
      stopEverything()
    } else if (state.playing) {
      handler.removeCallbacks(downgradeRunnable)
      handler.removeCallbacks(focusHoldTimeoutRunnable)
      enterForeground()
      acquireWakeLock()
      refreshNotification()
    }
    super.onTaskRemoved(rootIntent)
  }

  override fun onDestroy() {
    handler.removeCallbacksAndMessages(null)
    handler.removeCallbacks(pendingWebViewRecheck)
    releaseWakeLock()
    try { mediaSession.setActive(false) } catch (_: Throwable) {}
    try { mediaSession.release() } catch (_: Throwable) {}
    isInForeground = false
    inTrackTransition = false
    try {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) stopForeground(Service.STOP_FOREGROUND_REMOVE)
      else stopForeground(true)
    } catch (_: Throwable) {}
    try { notificationManager?.cancel(NOTIF_ID) } catch (_: Throwable) {}
    try { coverExecutor.shutdownNow() } catch (_: Throwable) {}
    if (instance === this) {
      webViewRef = null
      instance = null
    }
    super.onDestroy()
  }

  // ===== 状态入口 =====

  private fun applyState(s: MediaState) {
    // 主动 stopEverything 之后迟到的“非播放/非切歌”回流直接忽略，防止刚撤掉的通知被重新贴回
    if (isStopped && !s.playing) return
    handler.removeCallbacks(pendingWebViewRecheck)
    val prevPlaying = state.playing
    val nextState = if (!s.playing && s.transitioning) s.copy(playing = true, explicitPause = false) else s
    state = nextState
    isStopped = false
    maybeLoadCover(nextState.cover)
    if (s.transitioning) {
      // 切歌间隙（含 onended 自动下一首、手动切歌慢网取 URL、SWITCH 动画切歌）：保持前台服务与唤醒锁，不降级
      try { if (!mediaSession.isActive) mediaSession.setActive(true) } catch (_: Throwable) {}
      inTrackTransition = true
      handler.removeCallbacks(downgradeRunnable)
      handler.removeCallbacks(focusHoldTimeoutRunnable)
      handler.removeCallbacks(fgRetryRunnable)
      fgRetryCount = 0
      handler.removeCallbacks(transitionTimeoutRunnable)
      handler.postDelayed(transitionTimeoutRunnable, TRACK_TRANSITION_MAX_MS)
      if (!isInForeground) {
        if (enterForeground()) acquireWakeLock() else startFgRetryChain()
      } else acquireWakeLock()
    } else if (nextState.playing) {
      // 若此前 stopEverything() 已将 mediaSession 置为 inactive，但同一服务实例在 AMS 销毁前被重新唤醒复用，
      // 不会重跑 onCreate，这里在恢复播放时重新激活 MediaSession，确保锁屏与耳机媒体按键可用。
      try { if (!mediaSession.isActive) mediaSession.setActive(true) } catch (_: Throwable) {}
      // 真正起播：外部焦点宽限保持前台的场景下，此处本就在前台（enterForeground 幂等更新通知不触发后台限制）；
      // 若此前已降级且在后台非豁免恢复被拒，进入有上限重试链，由 fgRetryRunnable 兜底无保护裸播。
      inTrackTransition = false
      handler.removeCallbacks(transitionTimeoutRunnable)
      handler.removeCallbacks(downgradeRunnable)
      handler.removeCallbacks(focusHoldTimeoutRunnable)
      if (!prevPlaying) sendToJs("unduck", 0.0)
      val fgOk = if (isInForeground) true else enterForeground() // 已在前台则不重复 startForeground（稳态 4s sync 省通知重建）；通知更新由下方 refreshNotification 去重处理
      acquireWakeLock()
      if (!fgOk) startFgRetryChain() else { handler.removeCallbacks(fgRetryRunnable); fgRetryCount = 0 }
    } else {
      // 非切歌暂停态：任何暂停都不持 PARTIAL_WAKE_LOCK（省电；恢复播放时会重新 acquire）
      inTrackTransition = false
      handler.removeCallbacks(transitionTimeoutRunnable)
      handler.removeCallbacks(fgRetryRunnable)
      fgRetryCount = 0
      releaseWakeLock()
      if (s.explicitPause) {
        // 用户显式暂停（播放键/通知暂停/媒体键暂停）或自然播完：照旧 3 秒防抖后 stopForeground(DETACH) 降级
        handler.removeCallbacks(focusHoldTimeoutRunnable)
        scheduleDowngrade()
      } else if (isInForeground) {
        // 外部音频焦点暂停（如来电 LOSS_TRANSIENT 由 WebView AudioFocusDelegate 暂停 <audio>，explicitPause=false）：
        // 不做 3 秒降级！保持 mediaPlayback 前台服务身份（15 分钟宽限内焦点归还自动续播无需后台 startForeground），
        // 仅释放 WakeLock 省电；最长 15 分钟未恢复才由 focusHoldTimeoutRunnable 执行降级。
        handler.removeCallbacks(downgradeRunnable)
        handler.removeCallbacks(focusHoldTimeoutRunnable)
        handler.postDelayed(focusHoldTimeoutRunnable, FOCUS_PAUSE_HOLD_MAX_MS)
      } else {
        // 服务此前已经降级处于非前台：不再尝试后台 startForeground，仅确保 WakeLock 释放与通知状态刷新
        performDowngrade()
        return
      }
    }
    refreshMediaSession()
    refreshNotification()
  }

  private fun userPlay() {
    if (webViewRef == null) {
      // 无 WebView 可驱动播放（如配置变化极短窗口外服务仍残留）：绝不伪造 playing=true 空放，直接停服清理
      stopEverything()
      return
    }
    handler.removeCallbacks(downgradeRunnable)
    handler.removeCallbacks(focusHoldTimeoutRunnable)
    handler.removeCallbacks(transitionTimeoutRunnable)
    handler.removeCallbacks(fgRetryRunnable)
    inTrackTransition = false
    isStopped = false
    try { if (!mediaSession.isActive) mediaSession.setActive(true) } catch (_: Throwable) {}
    fgRetryCount = 0
    sendToJs("unduck", 0.0)
    // 先建立 mediaPlayback 前台服务与唤醒锁，再通知 <audio> 起播：
    // <audio> 起播后由 WebView AudioFocusDelegate 向系统申请音频焦点，此时本应用已有前台服务（满足 Android 15+ 限制）
    state = state.copy(playing = true, explicitPause = false)
    val fgOk = enterForeground()
    acquireWakeLock()
    if (!fgOk) startFgRetryChain()
    refreshMediaSession()
    refreshNotification()
    sendToJs("play", 0.0)
  }

  private fun userPause() {
    if (webViewRef == null) { stopEverything(); return }
    inTrackTransition = false
    handler.removeCallbacks(transitionTimeoutRunnable)
    handler.removeCallbacks(focusHoldTimeoutRunnable)
    handler.removeCallbacks(fgRetryRunnable)
    fgRetryCount = 0
    state = state.copy(playing = false, explicitPause = true)
    releaseWakeLock()
    refreshMediaSession()
    refreshNotification()
    scheduleDowngrade()
    sendToJs("pause", 0.0)
  }

  private fun userNext() {
    if (webViewRef == null) { stopEverything(); return }
    if (state.playing) handler.removeCallbacks(downgradeRunnable)
    sendToJs("next", 0.0)
  }

  private fun userPrev() {
    if (webViewRef == null) { stopEverything(); return }
    if (state.playing) handler.removeCallbacks(downgradeRunnable)
    sendToJs("prev", 0.0)
  }

  private fun stopEverything() {
    isStopped = true
    inTrackTransition = false
    fgRetryCount = 0
    handler.removeCallbacks(downgradeRunnable)
    handler.removeCallbacks(focusHoldTimeoutRunnable)
    handler.removeCallbacks(fgRetryRunnable)
    handler.removeCallbacks(transitionTimeoutRunnable)
    handler.removeCallbacks(pendingWebViewRecheck)
    state = state.copy(playing = false, explicitPause = true)
    releaseWakeLock()
    sendToJs("pause", 0.0)
    try { mediaSession.setPlaybackState(buildPlaybackState()) } catch (_: Throwable) {}
    try { mediaSession.setActive(false) } catch (_: Throwable) {}
    isInForeground = false
    try {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) stopForeground(Service.STOP_FOREGROUND_REMOVE)
      else stopForeground(true)
    } catch (_: Throwable) {}
    try { notificationManager?.cancel(NOTIF_ID) } catch (_: Throwable) {}
    try { stopSelf() } catch (_: Throwable) {}
  }

  private fun scheduleDowngrade() {
    handler.removeCallbacks(downgradeRunnable)
    handler.postDelayed(downgradeRunnable, PAUSE_DOWNGRADE_MS)
  }

  private fun startFgRetryChain() {
    handler.removeCallbacks(fgRetryRunnable)
    fgRetryCount = 1 // 记作：t=0 首次已尝试，接下来 t=3/6/9/12/15s 为第 1..5 次重试（共 5 次重试上限）
    handler.postDelayed(fgRetryRunnable, FG_RETRY_INTERVAL_MS)
  }

  private fun performDowngrade() {
    handler.removeCallbacks(downgradeRunnable)
    handler.removeCallbacks(focusHoldTimeoutRunnable)
    handler.removeCallbacks(fgRetryRunnable)
    fgRetryCount = 0
    if (isInForeground) {
      isInForeground = false
      try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
          stopForeground(Service.STOP_FOREGROUND_DETACH)
        } else {
          stopForeground(false)
        }
      } catch (_: Throwable) {}
    }
    releaseWakeLock()
    refreshMediaSession()
    refreshNotification()
  }

  // ===== 前台服务 / 唤醒锁 / 音频焦点 =====

  // 返回 true 表示本次 startForeground 确实成功（isInForeground 才为 true）；
  // 返回 false 表示被系统拒绝（如 Android 12+ 后台非豁免启动抛 ForegroundServiceStartNotAllowedException），绝不伪造前台状态。
  // 注意：本函数只建立/更新前台服务身份，不直接获取 WakeLock；WakeLock 由调用方按播放/切歌/暂停状态决定。
  private fun enterForeground(): Boolean {
    ensureNotificationChannel()
    try {
      val notif = buildNotification()
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        startForeground(NOTIF_ID, notif, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)
      } else {
        startForeground(NOTIF_ID, notif)
      }
      isInForeground = true
      return true
    } catch (t: Throwable) {
      // 兜底再试一次两参重载，绝不让前台异常把主进程带崩
      return try {
        startForeground(NOTIF_ID, buildNotification())
        isInForeground = true
        true
      } catch (_: Throwable) {
        isInForeground = false
        false
      }
    }
  }

  @SuppressLint("WakelockTimeout")
  private fun acquireWakeLock() {
    try {
      val pm = (getSystemService(Context.POWER_SERVICE) as? PowerManager) ?: return
      val wl = wakeLock ?: pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "$packageName:mtmusic").apply {
        setReferenceCounted(false)
      }.also { wakeLock = it }
      if (!wl.isHeld) wl.acquire()
    } catch (_: Throwable) {}
  }

  private fun releaseWakeLock() {
    try {
      val wl = wakeLock
      if (wl != null && wl.isHeld) wl.release()
    } catch (_: Throwable) {}
  }

  // ===== 音频焦点说明 =====
  // 音频由 WebView 内 <audio> 播放，WebView 自带的 AudioFocusDelegate 已为 <audio> 申请系统焦点并处理
  // 来电/其他 App 抢占导致的暂停、闪避与恢复。原生侧不再申请/放弃系统焦点，避免与 WebView 形成两个不同
  // clientId 的焦点请求者在同一进程互抢焦点（互踢触发 LOSS / DELAYED 后误发 pause 停掉正在播放的音频）。
  // 外部抢焦点暂停 <audio> 时，前端 audio.onpause 回流 playing=false 且 explicitPause=false（非用户显式暂停），
  // 本服务更新 MediaSession/通知为暂停外观、释放 WakeLock，但不执行 3 秒降级（保持前台身份最长 15 分钟，通知 ongoing 合规）；
  // 焦点归还后 WebView AudioFocusDelegate 自动恢复 <audio>，onplay 回流 playing=true 时服务仍在前台，直接 acquireWakeLock 续播。
  // 仅用户显式暂停（explicitPause=true）或自然播完才在 3 秒防抖后 stopForeground(DETACH) 降级。

  // ===== MediaSession 与通知 =====

  private fun buildPlaybackState(): PlaybackState {
    var actions = 0L
    actions = actions or PlaybackState.ACTION_PLAY
    actions = actions or PlaybackState.ACTION_PAUSE
    actions = actions or PlaybackState.ACTION_PLAY_PAUSE
    actions = actions or PlaybackState.ACTION_SKIP_TO_NEXT
    actions = actions or PlaybackState.ACTION_SKIP_TO_PREVIOUS
    actions = actions or PlaybackState.ACTION_SEEK_TO
    actions = actions or PlaybackState.ACTION_FAST_FORWARD
    actions = actions or PlaybackState.ACTION_REWIND

    val st = if (state.playing) PlaybackState.STATE_PLAYING else PlaybackState.STATE_PAUSED
    val pos = state.positionMs.coerceAtLeast(0L)
    val speed = if (state.playing) state.rate else 0f
    return PlaybackState.Builder()
      .setActions(actions)
      .setState(st, pos, speed, SystemClock.elapsedRealtime())
      .build()
  }

  private fun refreshMediaSession() {
    try {
      // PlaybackState 去重：系统按 (pos, speed, elapsedRealtime) 自行外推进度，稳态每 4s 的 sync 不必重设。
      // 仅在 播放/暂停切换、倍速变化、切歌、或位置跳变（seek/纠错 >1.5s）时才更新，减少 Binder 与锁屏刷新开销。
      val now = SystemClock.elapsedRealtime()
      val effSpeed = if (state.playing) state.rate else 0f
      val trackKey = "${state.title}|${state.cover}|${state.durationMs}"
      val expectedPos = if (lastPbPlaying && lastPbPosMs >= 0L) lastPbPosMs + ((now - lastPbElapsed) * lastPbSpeed).toLong() else lastPbPosMs
      val posJump = kotlin.math.abs(state.positionMs.coerceAtLeast(0L) - expectedPos)
      val needPb = lastPbPosMs < 0L || state.playing != lastPbPlaying || effSpeed != lastPbSpeed || trackKey != lastPbTrackKey || posJump > 1500L
      if (needPb) {
        mediaSession.setPlaybackState(buildPlaybackState())
        lastPbPlaying = state.playing
        lastPbSpeed = effSpeed
        lastPbPosMs = state.positionMs.coerceAtLeast(0L)
        lastPbElapsed = now
        lastPbTrackKey = trackKey
      }
      val curArt = if (artBitmap != null && artBitmapUrl == state.cover) artBitmap else null
      val stamp = "${state.title}|${state.artist}|${state.album}|${state.cover}|${state.durationMs}|${artVersion}"
      if (stamp != lastMetadataStamp) {
        lastMetadataStamp = stamp
        val mb = MediaMetadata.Builder()
          .putString(MediaMetadata.METADATA_KEY_TITLE, state.title.ifEmpty { "MT Music" })
          .putString(MediaMetadata.METADATA_KEY_ARTIST, state.artist)
          .putString(MediaMetadata.METADATA_KEY_ALBUM, state.album)
        if (state.durationMs > 0L) {
          mb.putLong(MediaMetadata.METADATA_KEY_DURATION, state.durationMs)
        }
        if (state.cover.isNotEmpty()) {
          val uri = Uri.parse(state.cover).toString()
          mb.putString(MediaMetadata.METADATA_KEY_ART_URI, uri)
          mb.putString(MediaMetadata.METADATA_KEY_ALBUM_ART_URI, uri)
        }
        if (curArt != null) {
          mb.putBitmap(MediaMetadata.METADATA_KEY_ART, curArt)
          mb.putBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART, curArt)
          mb.putBitmap(MediaMetadata.METADATA_KEY_DISPLAY_ICON, curArt)
        }
        mediaSession.setMetadata(mb.build())
      }
    } catch (_: Throwable) {}
  }

  private var artBitmapUrl: String = ""

  private fun ensureNotificationChannel() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
    try {
      val nm = notificationManager ?: (getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager) ?: return
      val ch = NotificationChannel(CHANNEL_ID, "音乐播放", NotificationManager.IMPORTANCE_LOW)
      ch.description = "当前播放歌曲、封面与切歌控制"
      ch.lockscreenVisibility = Notification.VISIBILITY_PUBLIC
      ch.setShowBadge(false)
      nm.createNotificationChannel(ch)
    } catch (_: Throwable) {}
  }

  private fun contentPendingIntent(): PendingIntent {
    val intent = Intent(this, MainActivity::class.java).apply {
      flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }
    val flags = PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)
    return PendingIntent.getActivity(this, 100, intent, flags)
  }

  private fun servicePendingIntent(kind: String, reqCode: Int): PendingIntent {
    val intent = Intent(this, MtMediaService::class.java).setAction(action(this, kind))
    val flags = PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      PendingIntent.getForegroundService(this, reqCode, intent, flags)
    } else {
      PendingIntent.getService(this, reqCode, intent, flags)
    }
  }

  private fun buildNotification(): Notification {
    val title = state.title.ifEmpty { "MT Music" }
    val body = when {
      state.artist.isNotEmpty() && state.album.isNotEmpty() -> state.artist + " · " + state.album
      state.artist.isNotEmpty() -> state.artist
      else -> "MT Music"
    }
    val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      Notification.Builder(this, CHANNEL_ID)
    } else {
      Notification.Builder(this)
    }
    builder
      .setContentTitle(title)
      .setContentText(body)
      .setSmallIcon(R.drawable.mt_ic_note)
      .setContentIntent(contentPendingIntent())
      .setDeleteIntent(servicePendingIntent("DISMISS", 104))
      .setVisibility(Notification.VISIBILITY_PUBLIC)
      .setOnlyAlertOnce(true)
      .setShowWhen(false)
      .setOngoing(state.playing || isInForeground)
      .setCategory(Notification.CATEGORY_TRANSPORT)

    if (artBitmap != null && artBitmapUrl == state.cover) {
      builder.setLargeIcon(artBitmap!!)
    }

    val playIcon = if (state.playing) R.drawable.mt_ic_pause else R.drawable.mt_ic_play
    val playLabel = if (state.playing) "暂停" else "播放"
    builder.addAction(Notification.Action.Builder(R.drawable.mt_ic_prev, "上一首", servicePendingIntent("PREV", 101)).build())
    builder.addAction(Notification.Action.Builder(playIcon, playLabel, servicePendingIntent("PLAY_PAUSE", 102)).build())
    builder.addAction(Notification.Action.Builder(R.drawable.mt_ic_next, "下一首", servicePendingIntent("NEXT", 103)).build())

    val style = Notification.MediaStyle().setMediaSession(mediaSession.sessionToken)
    style.setShowActionsInCompactView(0, 1, 2)
    builder.setStyle(style)
    return builder.build()
  }

  private fun refreshNotification() {
    try {
      // 通知内容戳去重：标题/歌手/专辑/封面/播放态/ongoing/封面版本 均未变时不重复 notify，
      // 消除稳态每 4s sync 的通知重建（PendingIntent/MediaStyle/Action 重建 + notify 的 CPU 与电量开销）。
      val artShown = artBitmap != null && artBitmapUrl == state.cover
      val ongoing = state.playing || isInForeground
      val stamp = "${state.title}|${state.artist}|${state.album}|${state.cover}|${state.playing}|${ongoing}|${if (artShown) artVersion else -1}"
      if (stamp == lastNotifStamp) return
      lastNotifStamp = stamp
      notificationManager?.notify(NOTIF_ID, buildNotification())
    } catch (_: Throwable) {}
  }

  // ===== 封面加载（后台单线程串行下载、尺寸压缩防 OOM、URL 版本校验防切歌乱序） =====

  private fun maybeLoadCover(url: String) {
    if (url == requestedCoverUrl) return
    requestedCoverUrl = url
    // 切到新封面地址先清掉旧封面，避免新标题配旧封面；真实封面到达后立刻上屏
    artBitmap = null
    artBitmapUrl = ""
    if (url.isEmpty()) {
      artVersion++
      refreshMediaSession()
      refreshNotification()
      return
    }
    // 先查内存缓存（最近 6 张封面），命中立刻上屏
    synchronized(artCache) {
      val cached = artCache[url]
      if (cached != null) {
        artBitmap = cached
        artBitmapUrl = url
        artVersion++
        refreshMediaSession()
        refreshNotification()
        return
      }
    }
    coverExecutor.execute {
      val bmp = try { fetchBitmap(url) } catch (_: Throwable) { null }
      handler.post {
        try {
          if (bmp != null) {
            synchronized(artCache) {
              artCache[url] = bmp
              while (artCache.size > 6) {
                val it = artCache.entries.iterator()
                if (it.hasNext()) { it.next(); it.remove() }
              }
            }
          }
          // 只有仍然是当前歌曲封面才上屏，防止快速切歌旧图盖新图；失败则保持无封面（不贴错图）
          if (url == requestedCoverUrl && url == state.cover) {
            if (bmp != null) {
              artBitmap = bmp
              artBitmapUrl = url
            }
            artVersion++
            refreshMediaSession()
            refreshNotification()
          }
        } catch (_: Throwable) {}
      }
    }
  }

  private fun fetchBitmap(urlStr: String): Bitmap? {
    val normalized = if (urlStr.startsWith("http://")) "https://" + urlStr.substring(7) else urlStr
    val conn = (URL(normalized).openConnection() as HttpURLConnection).apply {
      connectTimeout = 6000
      readTimeout = 6000
      instanceFollowRedirects = true
      setRequestProperty("User-Agent", "Mozilla/5.0")
    }
    try {
      conn.connect()
      if (conn.responseCode !in 200..299) return null
      val bytes = conn.inputStream.use { input ->
        val out = ByteArrayOutputStream()
        val buf = ByteArray(16 * 1024)
        var total = 0
        while (true) {
          val n = input.read(buf)
          if (n <= 0) break
          total += n
          if (total > 8 * 1024 * 1024) return null // 8MB 上限兜底
          out.write(buf, 0, n)
        }
        out.toByteArray()
      }
      if (bytes.isEmpty()) return null
      val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
      BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
      if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
      var sample = 1
      while (bounds.outWidth / (sample * 2) >= ART_MAX_DIM && bounds.outHeight / (sample * 2) >= ART_MAX_DIM) {
        sample *= 2
      }
      val opts = BitmapFactory.Options().apply { inSampleSize = sample }
      val raw = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts) ?: return null
      val maxSide = maxOf(raw.width, raw.height)
      return if (maxSide > ART_MAX_DIM) {
        val scale = ART_MAX_DIM.toFloat() / maxSide.toFloat()
        val nw = (raw.width * scale).toInt().coerceAtLeast(1)
        val nh = (raw.height * scale).toInt().coerceAtLeast(1)
        val scaled = Bitmap.createScaledBitmap(raw, nw, nh, true)
        if (scaled != raw) raw.recycle()
        scaled
      } else raw
    } finally {
      conn.disconnect()
    }
  }
}
