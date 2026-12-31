package io.github.miyukiru.octonya.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.spring
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.miyukiru.octonya.data.MainViewModel
import io.github.miyukiru.octonya.debug.DebugLog
import io.github.miyukiru.octonya.theme.DiffStyle
import io.github.miyukiru.octonya.theme.DiffHunkStyle
import io.github.miyukiru.octonya.theme.DiffInlineStyle
import io.github.miyukiru.octonya.theme.DiffHunkColor
import io.github.miyukiru.octonya.theme.M3ETheme
import io.github.miyukiru.octonya.theme.SyntaxPreset
import io.github.miyukiru.octonya.theme.ThemePreset
import io.github.miyukiru.octonya.theme.customTokens
import io.github.miyukiru.octonya.ui.components.M3EIconGlyph
import io.github.miyukiru.octonya.ui.components.M3ESnackbar
import io.github.miyukiru.octonya.ui.shell.AppSheet
import io.github.miyukiru.octonya.ui.shell.ShellButton
import io.github.miyukiru.octonya.ui.render.ImageMirror
import io.github.miyukiru.octonya.ui.render.LocalImageMirror
import io.github.miyukiru.octonya.ui.render.LocalMarkdownEngine
import io.github.miyukiru.octonya.ui.render.MarkdownEngine
import io.github.miyukiru.octonya.ui.shell.SheetActionRow
import io.github.miyukiru.octonya.ui.shell.ShellDock
import io.github.miyukiru.octonya.ui.shell.PageMotion
import io.github.miyukiru.octonya.ui.shell.ShellDockItem

private data class PageKey(val route: String, val direction: Int)
private data class Tab(val route: String, val label: String, val glyph: M3EIconGlyph)
private val TABS = listOf(
    Tab("home", "我的", M3EIconGlyph.HOME), Tab("search", "搜索", M3EIconGlyph.SEARCH),
    Tab("notifications", "通知", M3EIconGlyph.NOTIFICATIONS), Tab("settings", "设置", M3EIconGlyph.SETTINGS),
    Tab("code", "写代码", M3EIconGlyph.EDIT))

@Composable
fun OctoNyaApp(vm: MainViewModel) {
    val state by vm.ui.collectAsStateWithLifecycle()
    val s = state.settings
    val ctx = LocalContext.current
    val snackbar = remember { SnackbarHostState() }
    var route by remember { mutableStateOf("home") }
    // 宽屏双栏时左栏常驻的主 tab；窄屏不用
    var mainTabRoute by remember { mutableStateOf("home") }
    // 导航方向：1=前进（新页从右滑入）、-1=返回（旧页向右退出）、0=同级切换（纯淡入）
    var direction by remember { mutableStateOf(0) }
    val stack = remember { mutableListOf<String>() }

    fun nav(to: String) { if (route != to) { stack.add(route); direction = 1; route = to } }
    fun back() {
        direction = -1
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
            route != "home" -> { stack.clear(); direction = -1; route = "home" }
            else -> showExit = true
        }
    }

    M3ETheme(
        preset = ThemePreset.of(s.themeId),
        custom = customTokens(s.customPrimary, s.customBackground, s.customSurface, s.customAccent),
        syntax = SyntaxPreset.of(s.syntaxId),
        expressive = s.expressive, scale = s.scale, backgroundImage = s.backgroundImage,
        light = when (s.themeMode) {
            "light" -> true
            "dark" -> false
            else -> !isSystemInDarkTheme()
        },
        diffStyle = DiffStyle(
            themeId = s.diffThemeId,
            hunkStyle = DiffHunkStyle.of(s.diffHunkStyle),
            inlineStyle = DiffInlineStyle.of(s.diffInlineStyle),
            hunkColor = DiffHunkColor.of(s.diffHunkColor),
            hunkShade = s.diffHunkShade)) {
        // 渲染引擎与图片镜像由主题层下发，调用 MarkdownView 的页面无需改签名
        CompositionLocalProvider(
            LocalMarkdownEngine provides MarkdownEngine.of(s.markdownEngine),
            LocalImageMirror provides ImageMirror(s.mirrorId, s.mirrorCustom)) {
        // ── 内容层（必须先绘制）──
        // 登录 -> 主界面也是一次转场：淡入 + 轻微上移 + 缩放，不再硬切
        AnimatedContent(targetState = s.token == null, label = "auth-root",
            transitionSpec = {
                (fadeIn(animationSpec = PageMotion.fade) +
                    slideInVertically(animationSpec = PageMotion.offset,
                        initialOffsetY = { h -> h / 10 }) +
                    scaleIn(initialScale = 0.985f, animationSpec = PageMotion.soft))
                    .togetherWith(fadeOut(animationSpec = PageMotion.fade) +
                        scaleOut(targetScale = 1.01f, animationSpec = PageMotion.soft))
            }) { loggedOut ->
        if (loggedOut) {
            LoginScreen(vm = vm, state = state)
        } else {
            val mainTab = TABS.any { it.route == route }
            // 代码预览 / diff / 编辑器 / Actions 是全屏工作页，不进双栏
            val fullScreen = route in setOf("file", "diff", "editor", "actions")
            // 用 Configuration 的物理宽度判定，不受「界面缩放」改 LocalDensity 影响：
            // 之前用 BoxWithConstraints 的 maxWidth>=600dp，小缩放会把手机误判成平板。
            val wide = LocalConfiguration.current.screenWidthDp >= 600 && s.dualPane
            // 只有「详情页」才进双栏；搜索/通知/设置/写代码等主 tab 一律全屏。
            val dual = wide && !mainTab && !fullScreen

            BoxWithConstraints(Modifier.fillMaxSize()) {
                if (dual) {
                    // 平板 / 横屏：左栏主 tab + 右栏详情，Dock 保持居中悬浮
                    Row(Modifier.fillMaxSize().padding(bottom = 76.dp)) {
                        Box(Modifier.weight(0.40f).fillMaxHeight()) {
                            PageContent(mainTabRoute, vm, state, ::nav, ::back)
                        }
                        Box(Modifier.weight(0.60f).fillMaxHeight()) {
                            if (route != mainTabRoute) {
                                AnimatedContent(targetState = route, label = "detail",
                                    transitionSpec = { fadeIn(PageMotion.fade) togetherWith fadeOut(PageMotion.fade) }
                                ) { r -> PageContent(r, vm, state, ::nav, ::back) }
                            } else WidePaneHint()
                        }
                    }
                } else {
                Box(Modifier.fillMaxSize().padding(bottom = if (mainTab && !fullScreen) 76.dp else 0.dp)) {
                    AnimatedContent(
                        targetState = PageKey(route, direction),
                        label = "page",
                        transitionSpec = {
                            val forward = targetState.direction >= 0
                            val level = targetState.direction == 0
                            val enterOffset: (Int) -> Int = { w -> if (level) 0 else if (forward) w / 5 else -w / 5 }
                            val exitOffset: (Int) -> Int = { w -> if (level) 0 else if (forward) -w / 5 else w / 5 }
                            (fadeIn(animationSpec = PageMotion.fade) +
                                slideInHorizontally(animationSpec = PageMotion.offset,
                                    initialOffsetX = enterOffset) +
                                scaleIn(initialScale = if (level) 1f else 0.985f,
                                    animationSpec = PageMotion.soft))
                                .togetherWith(
                                    fadeOut(animationSpec = PageMotion.fade) +
                                        slideOutHorizontally(animationSpec = PageMotion.offset,
                                            targetOffsetX = exitOffset) +
                                        scaleOut(targetScale = if (level) 1f else 0.995f,
                                            animationSpec = PageMotion.soft))

                        }) { key -> PageContent(key.route, vm, state, ::nav, ::back) }
                }
                }
                if (mainTab || dual) {
                    val dockRoute = if (dual) mainTabRoute else route
                    ShellDock(count = TABS.size,
                        selected = TABS.indexOfFirst { it.route == dockRoute }.coerceAtLeast(0),
                        onSelect = { i ->
                            val tab = TABS[i]
                            stack.clear(); direction = 0; route = tab.route; mainTabRoute = tab.route
                        },
                        modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 16.dp)) { i ->
                        val tab = TABS[i]
                        ShellDockItem(selected = dockRoute == tab.route, glyph = tab.glyph,
                            label = tab.label) {
                            stack.clear(); direction = 0; route = tab.route; mainTabRoute = tab.route
                        }
                    }
                }
                SnackbarHost(snackbar,
                    modifier = Modifier.align(Alignment.BottomCenter)
                        .padding(bottom = if (mainTab || dual) 88.dp else 16.dp)) {
                    M3ESnackbar(it.visuals.message) }
            }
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
                SheetActionRow(listOf(
                    Triple("继续使用", M3EIconGlyph.CHECK) { showExit = false },
                    Triple("确认退出", M3EIconGlyph.EXIT_TO_APP) { ctx.findActivity()?.finish() }
                ))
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
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/** 页面路由表：窄屏单栏与宽屏双栏共用，避免两处 when 分叉。 */
@Composable
private fun PageContent(route: String, vm: MainViewModel,
                        state: io.github.miyukiru.octonya.data.UiState,
                        nav: (String) -> Unit, back: () -> Unit) {
    when (route) {
        "home" -> HomeScreen(vm, state, nav)
        "search" -> SearchScreen(vm, state, nav)
        "notifications" -> NotificationsScreen(vm, state, nav)
        "settings" -> SettingsScreen(vm, state, nav)
        "starred" -> StarredScreen(vm, state, nav, back)
        "forks" -> ForksScreen(vm, state, nav, back)
        "follow" -> FollowListScreen(vm, state, back)
        "publish" -> PublishScreen(vm, state, back)
        "repo" -> RepoDetailScreen(vm, state, nav, back)
        "file" -> FilePreviewScreen(vm, state, nav, back)
        "diff" -> DiffScreen(vm, state, back)
        "notification" -> NotificationDetailScreen(vm, state, nav, back)
        "profile" -> ProfileEditScreen(vm, state, nav, back)
        "editor" -> IdeEditorScreen(vm, state, back)
        "actions" -> ActionsScreen(vm, state, back)
        "code" -> CodeWorkspaceScreen(vm, state, nav)
    }
}

/** 宽屏右栏未打开详情页时的轻量占位，避免出现空白矩形破坏视觉节奏。 */
@Composable
private fun WidePaneHint() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            io.github.miyukiru.octonya.ui.components.M3EIcon(
                M3EIconGlyph.CODE,
                size = io.github.miyukiru.octonya.ui.components.M3EIconSize.LABEL,
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
            Spacer(Modifier.size(10.dp))
            Text("从左侧选择一个项目",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
            Text("详情会在这里打开",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f))
        }
    }
}
