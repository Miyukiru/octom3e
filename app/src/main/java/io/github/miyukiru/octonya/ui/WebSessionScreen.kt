package io.github.miyukiru.octonya.ui

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.webkit.CookieManager
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.net.toUri
import io.github.miyukiru.octonya.data.MainViewModel
import io.github.miyukiru.octonya.data.UiState
import io.github.miyukiru.octonya.ui.components.M3EIconGlyph
import io.github.miyukiru.octonya.ui.shell.ShellIconButton
import io.github.miyukiru.octonya.ui.shell.ShellTopBar

/** 网页登录入口：登录后会话保存在 App 私有的 WebView Cookie 中，之后站内页面免重复登录。 */
const val GITHUB_WEB_LOGIN =
    "https://github.com/login?return_to=https%3A%2F%2Fgithub.com%2Fsettings%2Fprofile"

/**
 * 应用内网页会话：用 WebView 打开 GitHub 网页（含 github.com/login 网页登录）。
 * 网页登录态与 App 的 API 令牌相互独立；这里解决的是「跳外部浏览器还要单独登录一次」。
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun WebSessionScreen(vm: MainViewModel, state: UiState, back: () -> Unit) {
    val ctx = LocalContext.current
    val url = state.webUrl ?: return
    var progress by remember { mutableStateOf(true) }
    var title by remember { mutableStateOf(state.webTitle) }
    val webView = remember { mutableStateOf<WebView?>(null) }

    BackHandler(enabled = true) {
        val w = webView.value
        if (w?.canGoBack() == true) w.goBack()
        else { vm.closeWeb(); back() }
    }

    // 网页会话是全局覆盖层；底层页面的顶栏文字会透上来重叠（看他人主页时最明显），
    // 必须整块不透明 + 避开状态栏。
    Column(Modifier.fillMaxSize()
        .background(androidx.compose.material3.MaterialTheme.colorScheme.background)
        .statusBarsPadding()) {
        ShellTopBar(title = title, subtitle = url,
            leadingGlyph = M3EIconGlyph.ARROW_BACK,
            onLeading = { vm.closeWeb(); back() },
            actions = {
                ShellIconButton(M3EIconGlyph.REFRESH, onClick = { webView.value?.reload() })
                // 创建令牌页：读取页面上一次性显示的 PAT，直接完成 App 登录并进入主界面。
                if (url.contains("settings/tokens")) {
                    ShellIconButton(M3EIconGlyph.LOGIN, onClick = {
                        webView.value?.evaluateJavascript(
                            "(function(){var t=(document.body&&document.body.innerText)||'';" +
                                "var m=t.match(/ghp_[A-Za-z0-9]{20,}|github_pat_[A-Za-z0-9_]{20,}/);" +
                                "return m?m[0]:'';})()"
                        ) { r ->
                            val tok = r?.trim()?.trim('"').orEmpty()
                            if (tok.startsWith("ghp_") || tok.startsWith("github_pat_")) {
                                vm.login(tok)
                                vm.closeWeb()
                                back()
                            }
                        }
                    })
                }
                ShellIconButton(M3EIconGlyph.OPEN_IN_NEW, onClick = {
                    runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, url.toUri())) }
                })
            })
        if (progress) LinearProgressIndicator(Modifier.fillMaxWidth())
        Box(Modifier.weight(1f).fillMaxWidth()) {
            AndroidView(
                factory = { c ->
                    WebView(c).apply {
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.loadWithOverviewMode = false
                        settings.useWideViewPort = true
                        // 部分站点会拒绝默认 WebView UA，伪装成常见 Chrome
                        settings.userAgentString =
                            "Mozilla/5.0 (Linux; Android 13; Pixel 7) AppleWebKit/537.36 " +
                                "(KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36"
                        val wv = this@apply
                        CookieManager.getInstance().apply {
                            setAcceptCookie(true)
                            setAcceptThirdPartyCookies(wv, true)
                        }
                        webViewClient = object : WebViewClient() {
                            override fun onPageStarted(view: WebView?, u: String?, favicon: Bitmap?) {
                                progress = true
                            }
                            override fun onPageFinished(view: WebView?, u: String?) {
                                progress = false
                                view?.title?.takeIf { it.isNotBlank() }?.let { title = it }
                                val cookie = CookieManager.getInstance()
                                    .getCookie("https://github.com").orEmpty()
                                if (cookie.contains("logged_in=yes") || cookie.contains("user_session=")) {
                                    val name = Regex("""dotcom_user=([^;]+)""").find(cookie)
                                        ?.groupValues?.get(1)?.let { raw ->
                                            runCatching { java.net.URLDecoder.decode(raw, "UTF-8") }
                                                .getOrDefault(raw)
                                        }
                                    vm.onWebSignedIn(name)
                                }
                            }
                            override fun shouldOverrideUrlLoading(view: WebView?, u: String?): Boolean {
                                // github.com 站内一律留在应用内，外链才交给系统
                                val host = runCatching { u?.toUri()?.host }.getOrNull()
                                return if (host == null || host == "github.com" ||
                                    host.endsWith(".github.com") || host == "githubusercontent.com") {
                                    false
                                } else {
                                    u?.let { runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, it.toUri())) } }
                                    true
                                }
                            }
                        }
                        loadUrl(url)
                    }.also { webView.value = it }
                },
                modifier = Modifier.fillMaxSize())
        }
        Text("网页登录仅用于 GitHub 站内页面（如修改头像、查看网页版通知），"
            + "不会生成 Personal Access Token；App 的接口访问仍使用令牌或设备码登录。",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
            modifier = Modifier.fillMaxWidth().navigationBarsPadding())
    }
}
