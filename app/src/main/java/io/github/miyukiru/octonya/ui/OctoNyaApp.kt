package io.github.miyukiru.octonya.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.miyukiru.octonya.data.MainViewModel
import io.github.miyukiru.octonya.theme.M3ETheme
import io.github.miyukiru.octonya.theme.SyntaxPreset
import io.github.miyukiru.octonya.theme.ThemePreset
import io.github.miyukiru.octonya.theme.customTokens
import io.github.miyukiru.octonya.ui.components.M3EDialog
import io.github.miyukiru.octonya.ui.components.M3EFab
import io.github.miyukiru.octonya.ui.components.M3EFloatingBar
import io.github.miyukiru.octonya.ui.components.M3EIcon
import io.github.miyukiru.octonya.ui.components.M3EIconGlyph
import io.github.miyukiru.octonya.ui.components.M3EIconSize
import io.github.miyukiru.octonya.ui.components.M3EPillButton
import io.github.miyukiru.octonya.ui.components.M3ESnackbar
import io.github.miyukiru.octonya.debug.DebugLog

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
    fun back() { route = stack.removeLastOrNull() ?: "home" }

    // 图标别名切换只在设置页由用户主动触发时执行；启动期不再改组件启用状态
    LaunchedEffect(state.error) {
        if (s.token != null) state.error?.let {
            DebugLog.d("ui error: $it")
            snackbar.showSnackbar(it); vm.clearError()
        }
    }

    var crash by remember { mutableStateOf(DebugLog.crashReport()) }
    var showExit by remember { mutableStateOf(false) }

    // 全面屏手势 / 物理返回键统一收口：先关弹窗 → 再退路由栈 → 最后才询问退出。
    // 始终 enabled，覆盖系统默认的直接 finish 行为，避免边缘侧滑一下就退出应用。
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
        crash?.let { report ->
            CrashReportDialog(report) { DebugLog.clearCrash(); crash = null }
        }
        if (state.showAbout) AboutDialog(onDismiss = vm::dismissAbout)
        if (showExit) M3EDialog(
            onDismiss = { showExit = false },
            title = { Text("退出 OctoNya？") },
            text = {
                Text("检测到返回手势，已为你拦截，避免误滑退出。\n\n" +
                    "点击「确认退出」关闭应用；选择「继续使用」或再按一次返回即可留在应用内。")
            },
            confirm = {
                Row {
                    M3EPillButton(onClick = { ctx.findActivity()?.finish() }, label = "确认退出")
                    M3EPillButton(onClick = { showExit = false }, label = "继续使用", filled = false)
                }
            })

        if (s.token == null) {
            LoginScreen(vm = vm, state = state)
            return@M3ETheme
        }

        val mainTab = TABS.any { it.route == route }
        Box(Modifier.fillMaxSize()) {
            // 内容层：底部留出悬浮栏空间
            Box(Modifier.fillMaxSize().padding(bottom = if (mainTab) 92.dp else 0.dp)) {
                Crossfade(targetState = route, label = "page",
                    animationSpec = spring(stiffness = 320f)) { r ->
                    when (r) {
                        "home" -> HomeScreen(vm, state, ::nav)
                        "search" -> SearchScreen(vm, state, ::nav)
                        "notifications" -> NotificationsScreen(vm, state)
                        "settings" -> SettingsScreen(vm, state)
                        "repo" -> RepoDetailScreen(vm, state, ::nav, ::back)
                        "file" -> FilePreviewScreen(vm, state, ::back)
                        "diff" -> DiffScreen(vm, state, ::back)
                        "profile" -> ProfileEditScreen(vm, state, ::back)
                    }
                }
            }
            if (route == "home") M3EFab(
                onClick = vm::refresh, glyph = M3EIconGlyph.REFRESH,
                modifier = Modifier.align(Alignment.BottomEnd).padding(end = 16.dp, bottom = 96.dp))
            if (mainTab) {
                M3EFloatingBar(
                    modifier = Modifier.align(Alignment.BottomCenter).padding(horizontal = 16.dp, vertical = 16.dp)
                        .fillMaxWidth()) {
                    TABS.forEach { tab ->
                        val selected = route == tab.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = { stack.clear(); route = tab.route },
                            icon = {
                                val iconScale by animateFloatAsState(if (selected) 1.12f else 1f,
                                    spring(stiffness = 380f), label = "nav-icon")
                                M3EIcon(tab.glyph, size = M3EIconSize.NAV, active = selected,
                                    modifier = Modifier.scale(iconScale),
                                    tint = if (selected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f))
                            },
                            label = { Text(tab.label, style = MaterialTheme.typography.labelMedium) },
                            colors = NavigationBarItemDefaults.colors(indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)))
                    }
                }
            }
            SnackbarHost(snackbar, modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = if (mainTab) 96.dp else 16.dp)) {
                M3ESnackbar(it.visuals.message) }
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
