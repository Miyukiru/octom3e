@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package io.github.miyukiru.octonya.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import io.github.miyukiru.octonya.theme.DiffHunkColor
import io.github.miyukiru.octonya.theme.DiffHunkStyle
import io.github.miyukiru.octonya.theme.DiffInlineStyle
import io.github.miyukiru.octonya.theme.DiffStyle
import io.github.miyukiru.octonya.theme.DiffThemePreset
import io.github.miyukiru.octonya.ui.shell.DiffPreviewPanel
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import io.github.miyukiru.octonya.data.Account
import io.github.miyukiru.octonya.ui.components.M3EField
import io.github.miyukiru.octonya.ui.components.M3EIcon
import io.github.miyukiru.octonya.ui.components.M3EIconSize
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import io.github.miyukiru.octonya.R
import io.github.miyukiru.octonya.data.ForkTerm
import io.github.miyukiru.octonya.data.MainViewModel
import io.github.miyukiru.octonya.data.UiState
import io.github.miyukiru.octonya.debug.DebugLog
import io.github.miyukiru.octonya.theme.SyntaxPreset
import io.github.miyukiru.octonya.theme.ThemePreset
import io.github.miyukiru.octonya.ui.components.M3EChip
import io.github.miyukiru.octonya.ui.components.M3EIconGlyph
import io.github.miyukiru.octonya.ui.shell.AppSheet
import io.github.miyukiru.octonya.ui.shell.CapsuleScaleSlider
import io.github.miyukiru.octonya.ui.shell.SheetActionRow
import io.github.miyukiru.octonya.ui.render.MarkdownEngine
import io.github.miyukiru.octonya.ui.shell.ShellButton
import io.github.miyukiru.octonya.ui.shell.ShellIconAction
import io.github.miyukiru.octonya.ui.shell.SyntaxPreviewPanel
import io.github.miyukiru.octonya.ui.shell.ThemePreviewPanel
import io.github.miyukiru.octonya.ui.shell.ShellGroup
import io.github.miyukiru.octonya.ui.shell.ShellIconButton
import io.github.miyukiru.octonya.ui.shell.ShellGroupDivider
import io.github.miyukiru.octonya.ui.shell.ShellListRow
import io.github.miyukiru.octonya.ui.shell.ShellSectionLabel
import io.github.miyukiru.octonya.ui.shell.ShellTopBar
import io.github.miyukiru.octonya.util.IconSwitcher
import io.github.miyukiru.octonya.util.MIRRORS
import java.io.File

@Composable
fun SettingsScreen(vm: MainViewModel, state: UiState, nav: (String) -> Unit) {
    val s = state.settings
    val ctx = LocalContext.current
    var cp by remember { mutableStateOf(s.customPrimary) }
    var cb by remember { mutableStateOf(s.customBackground) }
    var cs by remember { mutableStateOf(s.customSurface) }
    var ca by remember { mutableStateOf(s.customAccent) }
    var mirrorCustom by remember { mutableStateOf(s.mirrorCustom) }
    var confirmLogout by remember { mutableStateOf(false) }
    var showAddAccount by remember { mutableStateOf(false) }
    var newToken by remember { mutableStateOf("") }
    var localScale by remember(s.scale) { mutableStateOf(s.scale) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri ?: return@rememberLauncherForActivityResult
        runCatching {
            val out = File(ctx.filesDir, "background_theme.png")
            ctx.contentResolver.openInputStream(uri)?.use { input -> out.outputStream().use { input.copyTo(it) } }
            vm.setBackgroundImage(out.absolutePath)
        }
    }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)) {
        item { ShellTopBar("设置", subtitle = "主题 · 外观 · 代码 · 下载") }

        item { ShellSectionLabel("富文本渲染") }
        item {
            ShellGroup {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("渲染引擎", style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    Chips(MarkdownEngine.entries.map { it.id to it.label },
                        s.markdownEngine, vm::setMarkdownEngine, M3EIconGlyph.CODE)
                    Text("默认 CommonMark 解析 + 原生渲染；MDR 为第二套引擎，原渲染可随时回退。代码 / 差异 / 字体预览始终原生。",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                }
            }
        }
        item { ShellSectionLabel("外观") }
        item {
            ShellGroup {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ThemePreviewPanel(Modifier.padding(bottom = 2.dp))
                    Text("主题预设", style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    Chips(ThemePreset.entries.map { it.id to it.label }, s.themeId, vm::setTheme,
                        M3EIconGlyph.PALETTE)
                    if (ThemePreset.of(s.themeId) == ThemePreset.CUSTOM) {
                        M3EField(cp, { cp = it }, "主色 #RRGGBB", Modifier.fillMaxWidth())
                        M3EField(cb, { cb = it }, "背景 #RRGGBB", Modifier.fillMaxWidth())
                        M3EField(cs, { cs = it }, "表面 #RRGGBB", Modifier.fillMaxWidth())
                        M3EField(ca, { ca = it }, "点缀 #RRGGBB", Modifier.fillMaxWidth())
                        ShellButton("应用自定义", { vm.setCustom(cp, cb, cs, ca); vm.setTheme("custom") },
                            glyph = M3EIconGlyph.PALETTE)
                    }
                }
                ShellGroupDivider()
                AppearanceModeRow(s.themeMode, vm::setThemeMode)
                ShellGroupDivider()
                ToggleRow("More Expressive", s.expressive, vm::setExpressive)
                ShellGroupDivider()
                ToggleRow("宽屏双栏布局（平板 / 横屏）", s.dualPane, vm::setDualPane)
                ShellGroupDivider()
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("界面缩放", style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface)
                        Spacer(Modifier.weight(1f))
                        Text("${(localScale * 100).toInt()}%",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary)
                    }
                    CapsuleScaleSlider(
                        value = localScale,
                        range = SCALE_RANGE,
                        onValueChange = { localScale = it },
                        onCommit = { vm.setScale(localScale) },
                        modifier = Modifier.padding(top = 8.dp))
                }
                ShellGroupDivider()
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("背景图片", style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface)
                    Text(s.backgroundImage?.let { "已导入自定义背景" } ?: "未导入，使用纯色背景",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f))
                    // 一个分组框内两行操作：不再两个独立椭圆按钮，且都带矢量图标
                    ShellGroup {
                        ShellListRow("导入图片", subtitle = "从系统文件选择器挑选背景图",
                            glyph = M3EIconGlyph.IMAGE,
                            onClick = { picker.launch(arrayOf("image/*")) })
                        ShellGroupDivider()
                        ShellListRow("清除背景", subtitle = "恢复当前主题的纯色背景",
                            glyph = M3EIconGlyph.DELETE,
                            onClick = { vm.setBackgroundImage(null) })
                    }
                }
            }
        }

        item { ShellSectionLabel("代码与下载") }
        item {
            ShellGroup {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("语法高亮（等宽字体渲染）", style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    Chips(SyntaxPreset.entries.map { it.id to it.label }, s.syntaxId, vm::setSyntax,
                        M3EIconGlyph.CODE)
                    SyntaxPreviewPanel(Modifier.padding(top = 4.dp))
                }
                ShellGroupDivider()
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("下载镜像加速", style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    Chips(MIRRORS, s.mirrorId, vm::setMirror, M3EIconGlyph.LANGUAGE)
                    if (s.mirrorId == "custom") {
                        M3EField(mirrorCustom, { mirrorCustom = it },
                            "例如 https://ghproxy.net", Modifier.fillMaxWidth())
                        ShellButton("保存前缀", { vm.setMirrorCustom(mirrorCustom) },
                            glyph = M3EIconGlyph.CHECK)
                    }
                }
            }
        }

        item { ShellSectionLabel("差异对比视图", trailing = "可切换样式") }
        item {
            ShellGroup {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("视图主题（含原版 Classic）", style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    Chips(listOf("classic" to "Classic（原版）") +
                        DiffThemePreset.all.map { it.id to it.label },
                        s.diffThemeId, vm::setDiffTheme, M3EIconGlyph.CODE)
                    DiffPreviewPanel(
                        DiffStyle(
                            themeId = if (s.diffThemeId == "classic") "default" else s.diffThemeId,
                            hunkStyle = DiffHunkStyle.of(s.diffHunkStyle),
                            inlineStyle = DiffInlineStyle.of(s.diffInlineStyle),
                            hunkColor = DiffHunkColor.of(s.diffHunkColor),
                            hunkShade = s.diffHunkShade,
                            light = s.themeMode == "light" ||
                                (s.themeMode == "system" && !isSystemInDarkTheme())),
                        Modifier.padding(top = 4.dp))
                }
                ShellGroupDivider()
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Hunk 头样式", style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    Chips(DiffHunkStyle.entries.map { it.id to it.label },
                        s.diffHunkStyle, vm::setDiffHunkStyle, M3EIconGlyph.BOOKMARK)
                    Text("行内字符差异", style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    Chips(DiffInlineStyle.entries.map { it.id to it.label },
                        s.diffInlineStyle, vm::setDiffInlineStyle, M3EIconGlyph.EDIT)
                    Text("@@ 标记颜色", style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    Chips(DiffHunkColor.entries.map { it.id to it.label },
                        s.diffHunkColor, vm::setDiffHunkColor, M3EIconGlyph.PALETTE)
                    Text("@@ 行底色", style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    Chips(listOf("off" to "无底色（纯文字）", "on" to "有底色"),
                        if (s.diffHunkShade) "on" else "off",
                        { vm.setDiffHunkShade(it == "on") }, M3EIconGlyph.TUNE)
                    Text("正文自动换行", style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    Chips(listOf("on" to "自动换行", "off" to "横向滚动"),
                        if (s.diffWrap) "on" else "off",
                        { vm.setDiffWrap(it == "on") }, M3EIconGlyph.DESCRIPTION)
                }
            }
        }

        item { ShellSectionLabel("Fork 术语", trailing = "默认复刻") }
        item {
            ShellGroup {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("复刻 / 派生 / Fork 的标准叫法", style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    Chips(ForkTerm.entries.map { it.id to it.label },
                        s.forkTerm, vm::setForkTerm, M3EIconGlyph.CALL_MERGE)
                }
            }
        }

        item { ShellSectionLabel("软件图标", trailing = "点图标直接切换") }
        item {
            ShellGroup {
                // 6 个图标用流式居中排布，一行放不下自动换行，不挤成一排、不显示数字符号
                FlowRow(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    (1..6).forEach { i ->
                        val selected = s.iconPreset == i
                        val scale by androidx.compose.animation.core.animateFloatAsState(
                            if (selected) 1.08f else 1f,
                            androidx.compose.animation.core.spring(stiffness = 380f), label = "icon-sel")
                        Surface(
                            onClick = {
                                DebugLog.d("user switch icon -> $i")
                                runCatching { IconSwitcher.apply(ctx, i) }
                                    .onFailure { DebugLog.e("IconSwitcher.apply failed", it) }
                                vm.setIcon(i)
                            },
                            modifier = Modifier.size(56.dp)
                                .scale(scale)
                                .clip(MaterialTheme.shapes.medium)
                                .then(if (selected) Modifier.background(
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
                                    MaterialTheme.shapes.medium) else Modifier),
                            shape = MaterialTheme.shapes.medium,
                            color = Color.Transparent) {
                            Image(painter = painterResource(
                                when (i) {
                                    1 -> R.drawable.ic_launcher_preview_1
                                    2 -> R.drawable.ic_launcher_preview_2
                                    3 -> R.drawable.ic_launcher_preview_3
                                    4 -> R.drawable.ic_launcher_preview_4
                                    5 -> R.drawable.ic_launcher_preview_5
                                    else -> R.drawable.ic_launcher_preview_6
                                }), contentDescription = "软件图标 $i",
                                modifier = Modifier.fillMaxSize())
                        }
                    }
                }
            }
        }

        item { ShellSectionLabel("多账号", trailing = "${s.accounts.size} 个") }
        item {
            ShellGroup {
                if (s.accounts.isEmpty()) {
                    ShellListRow("还没有添加账号", subtitle = "添加后可在此一键切换",
                        glyph = M3EIconGlyph.PERSON)
                } else s.accounts.forEachIndexed { i, acc ->
                    if (i > 0) ShellGroupDivider()
                    AccountRow(acc, current = acc.id == s.activeAccountId,
                        onSwitch = { vm.switchAccount(acc.id) },
                        onRemove = { vm.removeAccount(acc.id) })
                }
                ShellGroupDivider()
                AddAccountRow(onClick = { showAddAccount = true })
            }
        }
        item { ShellSectionLabel("账号与关于") }
        item {
            ShellGroup {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("@${state.user?.login ?: "未加载"}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                }
                ShellGroupDivider()
                ShellListRow("GitHub 网页登录 / 网页会话",
                    subtitle = "应用内网页会话，用于改头像等网页设置",
                    glyph = M3EIconGlyph.LOGIN,
                    onClick = { vm.openWeb(GITHUB_WEB_LOGIN, "GitHub 网页登录") })
                ShellGroupDivider()
                ShellListRow("关于软件 / 开源声明", glyph = M3EIconGlyph.INFO,
                    onClick = vm::showAbout)
                ShellGroupDivider()
                ShellListRow("退出登录", subtitle = "清除当前令牌，已保存账号仍可切回",
                    glyph = M3EIconGlyph.LOGOUT, onClick = { confirmLogout = true })
            }
        }
    }
    if (showAddAccount) AppSheet(title = "添加账号",
        onDismiss = { showAddAccount = false },
        bottomBar = {
            SheetActionRow(listOf(
                Triple("取消", M3EIconGlyph.CLOSE) { showAddAccount = false },
                Triple("添加并切换", M3EIconGlyph.CHECK) {
                    if (newToken.isNotBlank()) { vm.login(newToken); newToken = "" }
                    showAddAccount = false
                }
            ))
        }) {
        Text("粘贴 GitHub 个人访问令牌（PAT），或 OAuth Device Flow 登录拿到的 access_token。"
            + "会先校验令牌并读取用户名，令牌仅保存在本机。",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f))
        Spacer(Modifier.height(12.dp))
        M3EField(newToken, { newToken = it }, "访问令牌", Modifier.fillMaxWidth(),
            leadingGlyph = M3EIconGlyph.LOGIN)
    }
    if (confirmLogout) AppSheet(title = "退出登录？", onDismiss = { confirmLogout = false },
        bottomBar = {
            SheetActionRow(listOf(
                Triple("继续使用", M3EIconGlyph.CHECK) { confirmLogout = false },
                Triple("确认退出", M3EIconGlyph.LOGOUT) { confirmLogout = false; vm.logout() }
            ))
        }) {
        Text("本机保存的访问令牌将被清除，下次启动需重新登录。",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

private val SCALE_RANGE = 0.8f..1.3f

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Chips(items: List<Pair<String, String>>, current: String,
                  onSelect: (String) -> Unit, glyph: M3EIconGlyph? = null) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)) {
        items.forEach { (id, label) -> M3EChip(label, current == id, { onSelect(id) }, glyph = glyph) }
    }
}

/** 账号行：GitHub 已设置的头像（与主界面资料条一致）+ 当前账号标记 + 矢量移除。 */
@Composable
private fun AccountRow(acc: Account, current: Boolean,
                       onSwitch: () -> Unit, onRemove: () -> Unit) {
    Row(Modifier.fillMaxWidth()
        .clip(MaterialTheme.shapes.small)
        .clickable(onClick = onSwitch)
        .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically) {
        if (acc.avatarUrl.isNotBlank()) {
            coil.compose.AsyncImage(model = acc.avatarUrl, contentDescription = null,
                modifier = Modifier.size(36.dp).clip(androidx.compose.foundation.shape.CircleShape))
        } else {
            Box(Modifier.size(36.dp).clip(MaterialTheme.shapes.small)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center) {
                M3EIcon(if (current) M3EIconGlyph.CHECK_CIRCLE else M3EIconGlyph.PERSON,
                    size = M3EIconSize.LABEL, tint = MaterialTheme.colorScheme.primary)
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("@${acc.login}", style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.W600, maxLines = 1,
                color = MaterialTheme.colorScheme.onSurface)
            Text(if (current) "当前账号 · 点击其他账号可切换" else "点击切换到此账号",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
        }
        ShellIconButton(M3EIconGlyph.DELETE, onClick = onRemove)
    }
}

/** 添加账号行：与账号行同一套 16dp 左内边距、36dp 图标槽，彻底对齐不再偏右。 */
@Composable
private fun AddAccountRow(onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth()
        .clip(MaterialTheme.shapes.small)
        .clickable(onClick = onClick)
        .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(36.dp).clip(MaterialTheme.shapes.small)
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center) {
            M3EIcon(M3EIconGlyph.ADD, size = M3EIconSize.LABEL,
                tint = MaterialTheme.colorScheme.primary)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("添加账号", style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.W600,
                color = MaterialTheme.colorScheme.onSurface)
            Text("粘贴访问令牌或 OAuth 设备码登录所得 token",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
        }
        ShellIconButton(M3EIconGlyph.ARROW_FORWARD, onClick = onClick)
    }
}


/** 外观模式：跟随系统 / 浅色 / 深色，三格矢量分段，与全应用分组框风格一致。 */
@Composable
private fun AppearanceModeRow(current: String, onChange: (String) -> Unit) {
    val opts = listOf(
        Triple("system", "跟随系统", M3EIconGlyph.SETTINGS),
        Triple("light", "浅色", M3EIconGlyph.LIGHT_MODE),
        Triple("dark", "深色", M3EIconGlyph.DARK_MODE))
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)) {
        Text("外观模式", style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface)
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth().height(40.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            opts.forEach { (id, label, glyph) ->
                val on = current == id
                Surface(onClick = { onChange(id) }, modifier = Modifier.weight(1f).height(40.dp),
                    shape = MaterialTheme.shapes.small,
                    color = if (on) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                    else Color.Transparent) {
                    Row(verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center) {
                        M3EIcon(glyph, size = M3EIconSize.INLINE,
                            tint = if (on) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                        Spacer(Modifier.width(6.dp))
                        Text(label, style = MaterialTheme.typography.labelMedium,
                            color = if (on) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                    }
                }
            }
        }
    }
}
