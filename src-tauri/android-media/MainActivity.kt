package __APP_PACKAGE__

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.WebView
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : TauriActivity() {
  @Volatile private var insetsJs = ""
  private var webViewRef: WebView? = null

  override fun onCreate(savedInstanceState: Bundle?) {
    enableEdgeToEdge()
    super.onCreate(savedInstanceState)
    window.decorView.setBackgroundColor(Color.parseColor("#141014"))
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
      window.isStatusBarContrastEnforced = false
      window.isNavigationBarContrastEnforced = false
    }
    WindowCompat.getInsetsController(window, window.decorView).apply {
      isAppearanceLightStatusBars = false
      isAppearanceLightNavigationBars = false
    }
    // 通知权限不在冷启动弹窗：首次播放时由前端经 MTMedia.requestNotificationPermission() 按需请求
  }

  private fun requestNotificationPermissionOnce() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      try {
        if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
          requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 9201)
        }
      } catch (_: Throwable) {}
    }
  }

  override fun onWebViewCreate(webView: WebView) {
    webViewRef = webView
    webView.setBackgroundColor(Color.parseColor("#141014"))
    ViewCompat.setOnApplyWindowInsetsListener(webView) { _, windowInsets ->
      val bars = windowInsets.getInsets(
        WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
      )
      val density = resources.displayMetrics.density
      val top = bars.top / density
      val bottom = bars.bottom / density
      insetsJs = "document.documentElement.style.setProperty('--sat','" + top + "px');" +
        "document.documentElement.style.setProperty('--sab','" + bottom + "px');"
      webView.evaluateJavascript("(function(){try{" + insetsJs + "}catch(e){}})()", null)
      windowInsets
    }
    webView.addJavascriptInterface(InsetsBridge(), "MTInsets")
    webView.addJavascriptInterface(MediaBridge(applicationContext), "MTMedia")
    MtMediaService.attachWebView(applicationContext, webView)
    ViewCompat.requestApplyInsets(webView)
  }

  override fun onDestroy() {
    val wv = webViewRef
    // 非配置变化销毁（含滑掉最近任务连带销毁 Activity、WebView 随之一并销毁）才通知媒体服务停止并释放资源；
    // 配置变化（如旋转重建）只脱离旧引用，保留播放会话
    if (wv != null) MtMediaService.detachWebView(wv, isChangingConfigurations)
    webViewRef = null
    super.onDestroy()
  }

  inner class InsetsBridge {
    @JavascriptInterface
    fun apply() {
      val wv = webViewRef ?: return
      wv.post {
        wv.evaluateJavascript("(function(){try{" + insetsJs + "}catch(e){}})()", null)
      }
    }
  }

  // 原生媒体桥：JS -> 原生同步播放状态（内部切主线程），原生 -> JS 由 MtMediaService 回调 window.__mtNativeMedia
  inner class MediaBridge(private val appContext: android.content.Context) {
    @JavascriptInterface
    fun syncState(json: String?) {
      if (!json.isNullOrEmpty()) {
        MtMediaService.syncFromJs(appContext, json)
      }
    }

    // 首次播放时前端按需调用：Android 13+ 通知权限请求必须在主线程且 Activity 可见时执行
    @JavascriptInterface
    fun requestNotificationPermission() {
      try {
        this@MainActivity.runOnUiThread { requestNotificationPermissionOnce() }
      } catch (_: Throwable) {}
    }
  }
}
