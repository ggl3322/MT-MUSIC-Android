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
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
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
 *  - 播放时进入 mediaPlayback 前台服务（startForeground）+ PARTIAL_WAKE_LOCK + 原生 MediaSession + 音频焦点
 *  - 暂停时保留 MediaSession 与可交互通知，2 秒防抖后 stopForeground(DETACH) 降级并释放唤醒锁/音频焦点
 *  - 停止/划掉暂停通知时释放 MediaSession 并停服务
 *  - 音频本身仍由前端 <audio> 播放，原生侧通过回调（window.__mtNativeMedia）驱动播放/暂停/切歌/拖动/降音量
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
    val transitioning: Boolean = false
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
          transitioning = o.optBoolean("transitioning", false)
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
  private var audioManager: AudioManager? = null

  private var state = MediaState("", "", "", "", 0L, 0L, false, 1.0f)
  private var isInForeground = false
  private var isStopped = false
  private var inTrackTransition = false
  private var focusTransientPaused = false

  private var wakeLock: PowerManager.WakeLock? = null
  private var audioFocusRequest: AudioFocusRequest? = null
  private var audioFocusHeld = false
  private var resumeOnFocusGain = false

  private var requestedCoverUrl = ""
  private var artBitmap: Bitmap? = null
  private var artVersion = 0
  private var lastMetadataStamp = ""
  private val artCache = LinkedHashMap<String, Bitmap>(8, 0.75f, true)
  private val coverExecutor = Executors.newSingleThreadExecutor()

  private val downgradeRunnable = Runnable {
    if (!state.playing && !inTrackTransition && !focusTransientPaused && !isStopped && isInForeground) {
      isInForeground = false
      try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
          stopForeground(Service.STOP_FOREGROUND_DETACH)
        } else {
          stopForeground(false)
        }
      } catch (_: Throwable) {}
      releaseWakeLock()
      abandonAudioFocus()
      refreshNotification()
    }
  }

  private val transitionTimeoutRunnable = Runnable {
    // 切歌间隙安全兜底：超过 25 秒仍未拿到新地址起播，按普通暂停降级，绝不无限前台常驻；来电暂停期间不计时降级
    if (inTrackTransition && !isStopped && !focusTransientPaused) {
      inTrackTransition = false
      state = state.copy(playing = false)
      refreshMediaSession()
      refreshNotification()
      scheduleDowngrade()
    }
  }

  private val focusListener = AudioManager.OnAudioFocusChangeListener { change ->
    handler.post { handleAudioFocusChange(change) }
  }

  private val sessionCallback = object : MediaSession.Callback() {
    override fun onPlay() { this@MtMediaService.userPlay() }
    override fun onPause() { this@MtMediaService.userPause() }
    override fun onSkipToNext() { this@MtMediaService.userNext() }
    override fun onSkipToPrevious() { this@MtMediaService.userPrev() }
    override fun onSeekTo(pos: Long) {
      val p = pos.coerceAtLeast(0L)
      state = state.copy(positionMs = if (state.durationMs > 0L) p.coerceAtMost(state.durationMs) else p)
      refreshMediaSession()
      sendToJs("seekTo", p / 1000.0)
    }
    override fun onFastForward() { sendToJs("seekBy", 10.0) }
    override fun onRewind() { sendToJs("seekBy", -10.0) }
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
    audioManager = getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    ensureNotificationChannel()

    mediaSession = MediaSession(this, "MTMusicSession")
    mediaSession.setCallback(sessionCallback, handler)
    mediaSession.setSessionActivity(contentPendingIntent())
    mediaSession.setActive(true)

    // 立即进入前台：满足 startForegroundService 5 秒内必须 startForeground 的系统硬约束；
    // 若启动时是暂停态，applyState 会在防抖后降级。
    enterForeground()
    refreshMediaSession()
    refreshNotification()
  }

  override fun onBind(intent: Intent?): IBinder? = null

  override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
    val act = intent?.action
    if (isStopped) isStopped = false
    // 若服务是被 startForegroundService / getForegroundService 拉起的，确保前台状态已建立（onCreate 已建立，这里幂等）
    if (!isInForeground && act != action(this, "STOP") && act != action(this, "DISMISS")) {
      try { enterForeground() } catch (_: Throwable) {}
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
    // 滑掉最近任务：若 WebView 已脱离（或随任务销毁），立即停服释放资源，绝不留下 playing=true 但按键空操作的服务；
    // 若 WebView 仍在且确实在播，保留原播放前台会话
    if (webViewRef == null) {
      stopEverything()
    } else if (state.playing) {
      handler.removeCallbacks(downgradeRunnable)
      enterForeground()
      refreshNotification()
    }
    super.onTaskRemoved(rootIntent)
  }

  override fun onDestroy() {
    handler.removeCallbacksAndMessages(null)
    releaseWakeLock()
    abandonAudioFocus()
    try { mediaSession.setActive(false) } catch (_: Throwable) {}
    try { mediaSession.release() } catch (_: Throwable) {}
    isInForeground = false
    inTrackTransition = false
    focusTransientPaused = false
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
    val prevPlaying = state.playing
    val nextState = if (!s.playing && s.transitioning) s.copy(playing = true) else s
    state = nextState
    isStopped = false
    maybeLoadCover(nextState.cover)
    if (nextState.playing && !s.transitioning) {
      // 真正起播
      inTrackTransition = false
      focusTransientPaused = false
      handler.removeCallbacks(transitionTimeoutRunnable)
      handler.removeCallbacks(downgradeRunnable)
      if (!prevPlaying) sendToJs("unduck", 0.0)
      if (!prevPlaying || !isInForeground) enterForeground() else {
        acquireWakeLock()
        requestAudioFocus()
      }
    } else if (s.transitioning && !focusTransientPaused) {
      // 切歌间隙（含 onended 自动下一首、手动切歌慢网取 URL）：保持前台服务、唤醒锁与音频焦点，不降级
      inTrackTransition = true
      handler.removeCallbacks(downgradeRunnable)
      handler.removeCallbacks(transitionTimeoutRunnable)
      handler.postDelayed(transitionTimeoutRunnable, TRACK_TRANSITION_MAX_MS)
      if (!isInForeground) enterForeground() else acquireWakeLock()
      if (!resumeOnFocusGain && !audioFocusHeld) requestAudioFocus()
    } else if (focusTransientPaused) {
      // 短暂焦点丢失期间的暂停回流（由原生 sendToJs("pause") 触发 audio.onpause 回流）：
      // 不 scheduleDowngrade、不放弃焦点、不释放唤醒锁，保持来电结束后能收到 AUDIOFOCUS_GAIN 续播
      refreshMediaSession()
      refreshNotification()
      return
    } else {
      inTrackTransition = false
      handler.removeCallbacks(transitionTimeoutRunnable)
      refreshMediaSession()
      refreshNotification()
      scheduleDowngrade()
      return
    }
    refreshMediaSession()
    refreshNotification()
  }

  private fun userPlay() {
    handler.removeCallbacks(downgradeRunnable)
    handler.removeCallbacks(transitionTimeoutRunnable)
    focusTransientPaused = false
    inTrackTransition = false
    isStopped = false
    resumeOnFocusGain = false
    sendToJs("unduck", 0.0)
    acquireWakeLock()
    requestAudioFocus()
    state = state.copy(playing = true)
    enterForeground()
    refreshMediaSession()
    refreshNotification()
    sendToJs("play", 0.0)
  }

  private fun userPause() {
    resumeOnFocusGain = false
    focusTransientPaused = false
    inTrackTransition = false
    handler.removeCallbacks(transitionTimeoutRunnable)
    state = state.copy(playing = false)
    refreshMediaSession()
    refreshNotification()
    scheduleDowngrade()
    sendToJs("pause", 0.0)
  }

  private fun userNext() {
    if (state.playing) handler.removeCallbacks(downgradeRunnable)
    sendToJs("next", 0.0)
  }

  private fun userPrev() {
    if (state.playing) handler.removeCallbacks(downgradeRunnable)
    sendToJs("prev", 0.0)
  }

  private fun stopEverything() {
    isStopped = true
    inTrackTransition = false
    focusTransientPaused = false
    handler.removeCallbacks(downgradeRunnable)
    handler.removeCallbacks(transitionTimeoutRunnable)
    state = state.copy(playing = false)
    resumeOnFocusGain = false
    releaseWakeLock()
    abandonAudioFocus()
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

  // ===== 前台服务 / 唤醒锁 / 音频焦点 =====

  private fun enterForeground() {
    ensureNotificationChannel()
    try {
      val notif = buildNotification()
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        startForeground(NOTIF_ID, notif, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)
      } else {
        startForeground(NOTIF_ID, notif)
      }
      isInForeground = true
    } catch (t: Throwable) {
      // 兜底再试一次两参重载，绝不让前台异常把主进程带崩
      try {
        startForeground(NOTIF_ID, buildNotification())
        isInForeground = true
      } catch (_: Throwable) {}
    }
    acquireWakeLock()
    if (state.playing) requestAudioFocus()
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

  private fun buildAudioAttributes(): AudioAttributes {
    return AudioAttributes.Builder()
      .setUsage(AudioAttributes.USAGE_MEDIA)
      .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
      .build()
  }

  private fun requestAudioFocus() {
    val am = audioManager ?: return
    try {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val req = audioFocusRequest ?: AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
          .setAudioAttributes(buildAudioAttributes())
          .setAcceptsDelayedFocusGain(true)
          .setOnAudioFocusChangeListener(focusListener, handler)
          .build()
          .also { audioFocusRequest = it }
        val res = am.requestAudioFocus(req)
        when (res) {
          AudioManager.AUDIOFOCUS_REQUEST_GRANTED -> { audioFocusHeld = true; resumeOnFocusGain = false }
          AudioManager.AUDIOFOCUS_REQUEST_DELAYED -> {
            audioFocusHeld = false
            resumeOnFocusGain = true
            sendToJs("pause", 0.0)
          }
          else -> { /* 请求失败不主动打断 Web 播放，保持降级容错 */ }
        }
      } else {
        val res = am.requestAudioFocus(focusListener, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN)
        audioFocusHeld = res == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
      }
    } catch (_: Throwable) {}
  }

  private fun abandonAudioFocus() {
    val am = audioManager ?: return
    try {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        audioFocusRequest?.let { am.abandonAudioFocusRequest(it) }
      } else {
        am.abandonAudioFocus(focusListener)
      }
    } catch (_: Throwable) {}
    audioFocusHeld = false
  }

  private fun handleAudioFocusChange(change: Int) {
    when (change) {
      AudioManager.AUDIOFOCUS_GAIN -> {
        audioFocusHeld = true
        val wasTransientPaused = focusTransientPaused
        focusTransientPaused = false
        sendToJs("unduck", 0.0)
        if (resumeOnFocusGain) {
          resumeOnFocusGain = false
          userPlay()
        } else if (wasTransientPaused && !state.playing) {
          // 短暂丢失前本来就是暂停态：焦点已归还但无需续播，正常走防抖降级释放唤醒锁
          scheduleDowngrade()
        }
      }
      AudioManager.AUDIOFOCUS_LOSS -> {
        audioFocusHeld = false
        resumeOnFocusGain = false
        focusTransientPaused = false
        inTrackTransition = false
        handler.removeCallbacks(transitionTimeoutRunnable)
        // 永久失去焦点（别的音乐 App 开唱）：交给前端暂停，走正常降级并释放焦点
        state = state.copy(playing = false)
        refreshMediaSession()
        refreshNotification()
        scheduleDowngrade()
        sendToJs("pause", 0.0)
      }
      AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> {
        // 来电/语音助手等短暂抢占：只暂停播放，绝不 scheduleDowngrade、绝不 abandonAudioFocus。
        // 不 abandon 焦点系统才会在来电结束后回发 AUDIOFOCUS_GAIN；前台与唤醒锁保留，重播链路不被 3 秒降级打断
        resumeOnFocusGain = state.playing || inTrackTransition
        focusTransientPaused = true
        state = state.copy(playing = false)
        refreshMediaSession()
        refreshNotification()
        sendToJs("pause", 0.0)
      }
      AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
        sendToJs("duck", 0.0)
      }
      else -> {}
    }
  }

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
      mediaSession.setPlaybackState(buildPlaybackState())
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
      .setOngoing(state.playing)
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
