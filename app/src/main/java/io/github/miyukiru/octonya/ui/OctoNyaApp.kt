package io.github.miyukiru.octonya.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.miyukiru.octonya.data.MainViewModel
import io.github.miyukiru.octonya.debug.DebugLog
import io.github.miyukiru.octonya.theme.M3ETheme
import io.github.miyukiru.octonya.theme.SyntaxPreset
import io.github.miyukiru.octonya.theme.ThemePreset
import io.github.miyukiru.octonya.theme.customTokens
import io.github.miyukiru.octonya.ui.components.M3EIconGlyph
import io.github.miyukiru.octonya.ui.components.M3ESnackbar
import io.github.miyukiru.octonya.ui.shell.AppSheet
import io.github.miyukiru.octonya.ui.shell.ShellButton
import io.github.miyukiru.octonya.ui.shell.ShellDock
import io.github.miyukiru.octonya.ui.shell.ShellDockItem

private data class Tab(val route: String, val label: String, val glyph: M3EIconGlyph)
private val TABS = listOf(
    Tab("home", "我的", M3EIconGlyph.HOME), Tab("search", "搜索", M3EIconGlyph.SEARCH),
    Tab("notifications", "通知", M3EIconGlyph.NOTIFICATIONS), Tab("settings", "设置", M3EIconGlyph.SETTINGS))

@Composable
fun OctoNyaApp(vm: MainViewModel) {
    val state by vm.ui.collectAsStateWithLifecycle()
    val s = state.settings
    val ctx = LocalContext.current
    val snackbar = remember { SnackbarHostState() }
    var route by remember { mutableStateOf("home") }
    val stack = remember { mutableListOf<String>() }

    fun nav(to: String) { if (route != to) { stack.add(route); route = to } }
    fun back() {
        route = stack.removeLastOrNull() ?: "home"
    }

    LaunchedEffect(state.error) {
        if (s.token != null) state.error?.let {
            DebugLog.d("ui error: $it")
            snackbar.showSnackbar(it); vm.clearError()
        }
    }

    var crash by remember { mutableStateOf(DebugLog.crashReport()) }
    var showExit by remember { mutableStateOf(false) }

    BackHandler(enabled = true) {
        when {
            showExit -> showExit = false
            crash != null -> { DebugLog.clearCrash(); crash = null }
            state.showAbout -> vm.dismissAbout()
            stack.isNotEmpty() -> back()
            route != "home" -> { stack.clear(); route = "home" }
            else -> showExit = true
        }
    }

    M3ETheme(
        preset = ThemePreset.of(s.themeId),
        custom = customTokens(s.customPrimary, s.customBackground, s.customSurface, s.customAccent),
        syntax = SyntaxPreset.of(s.syntaxId),
        expressive = s.expressive, scale = s.scale, backgroundImage = s.backgroundImage,
        light = s.lightMode) {
        // ── 内容层（必须先绘制）──
        if (s.token == null) {
            LoginScreen(vm = vm, state = state)
        } else {
            val mainTab = TABS.any { it.route == route }
            val fullScreen = route == "file" || route == "diff"

            Box(Modifier.fillMaxSize()) {
                Box(Modifier.fillMaxSize().padding(bottom = if (mainTab && !fullScreen) 76.dp else 0.dp)) {
                    Crossfade(targetState = route, label = "page",
                        animationSpec = spring(stiffness = 320f)) { r ->
                        when (r) {
                            "home" -> HomeScreen(vm, state, ::nav)
                            "search" -> SearchScreen(vm, state, ::nav)
                            "notifications" -> NotificationsScreen(vm, state, ::nav)
                            "settings" -> SettingsScreen(vm, state, ::nav)
                            "starred" -> StarredScreen(vm, state, ::nav, ::back)
                            "publish" -> PublishScreen(vm, state, ::back)
                            "repo" -> RepoDetailScreen(vm, state, ::nav, ::back)
                            "file" -> FilePreviewScreen(vm, state, ::back)
                            "diff" -> DiffScreen(vm, state, ::back)
                            "notification" -> NotificationDetailScreen(vm, state, ::nav, ::back)
                            "profile" -> ProfileEditScreen(vm, state, ::nav, ::back)
                        }
                    }
                }
                if (mainTab) {
                    ShellDock(count = TABS.size,
                        selected = TABS.indexOfFirst { it.route == route }.coerceAtLeast(0),
                        modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 16.dp)) { i ->
                        val tab = TABS[i]
                        ShellDockItem(selected = route == tab.route, glyph = tab.glyph,
                            label = tab.label) { stack.clear(); route = tab.route }
                    }
                }
                SnackbarHost(snackbar,
                    modifier = Modifier.align(Alignment.BottomCenter)
                        .padding(bottom = if (mainTab) 88.dp else 16.dp)) {
                    M3ESnackbar(it.visuals.message) }
            }
        }

        // ── 覆盖层（最后绘制，z 顺序最高）──
        // Compose 中后调用的兄弟节点绘制在上层；弹层曾放在内容层之前，
        // 导致登录页/设置页内容盖在声明弹层之上，看起来像「背景透明、文字重叠」。
        crash?.let { report ->
            CrashReportDialog(report) { DebugLog.clearCrash(); crash = null }
        }
        if (state.showAbout) AboutDialog(onDismiss = vm::dismissAbout)
        // 网页会话是全局覆盖层：登录页（无 token）也能用，不依赖主路由栈
        if (state.webUrl != null) WebSessionScreen(vm, state, back = { vm.closeWeb() })
        if (showExit) AppSheet(title = "退出 OctoNya？", onDismiss = { showExit = false },
            bottomBar = {
                ShellButton("继续使用", { showExit = false }, filled = false, glyph = M3EIconGlyph.CHECK)
                Spacer(Modifier.size(8.dp))
                ShellButton("确认退出", { ctx.findActivity()?.finish() }, glyph = M3EIconGlyph.EXIT_TO_APP)
            }) {
            Text("检测到返回手势，已为你拦截，避免误滑退出。",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface)
            Text("选择「确认退出」关闭应用；点击空白处、按返回键或选「继续使用」即可留在应用内。",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f))
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
