@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package io.github.miyukiru.octonya.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import io.github.miyukiru.octonya.R
import io.github.miyukiru.octonya.data.MainViewModel
import io.github.miyukiru.octonya.data.UiState
import io.github.miyukiru.octonya.debug.DebugLog
import io.github.miyukiru.octonya.theme.SyntaxPreset
import io.github.miyukiru.octonya.theme.ThemePreset
import io.github.miyukiru.octonya.ui.components.M3EChip
import io.github.miyukiru.octonya.ui.components.M3EField
import io.github.miyukiru.octonya.ui.components.M3EIconGlyph
import io.github.miyukiru.octonya.ui.shell.AppSheet
import io.github.miyukiru.octonya.ui.shell.CapsuleScaleSlider
import io.github.miyukiru.octonya.ui.shell.SheetActionRow
import io.github.miyukiru.octonya.ui.shell.ShellButton
import io.github.miyukiru.octonya.ui.shell.ShellIconAction
import io.github.miyukiru.octonya.ui.shell.SyntaxPreviewPanel
import io.github.miyukiru.octonya.ui.shell.ThemePreviewPanel
import io.github.miyukiru.octonya.ui.shell.ShellGroup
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
                ToggleRow("浅色模式", s.lightMode, vm::setLightMode)
                ShellGroupDivider()
                ToggleRow("More Expressive", s.expressive, vm::setExpressive)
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
                        range = 0.8f..1.3f,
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

        item { ShellSectionLabel("账号与关于") }
        item {
            ShellGroup {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("@${state.user?.login ?: "未加载"}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    ShellButton("GitHub 网页登录 / 网页会话", {
                        vm.openWeb(GITHUB_WEB_LOGIN, "GitHub 网页登录")
                    }, Modifier.fillMaxWidth(), glyph = M3EIconGlyph.LOGIN)
                    ShellButton("关于软件 / 开源声明", vm::showAbout, Modifier.fillMaxWidth(),
                        glyph = M3EIconGlyph.INFO)
                    ShellButton("退出登录", { confirmLogout = true }, Modifier.fillMaxWidth(),
                        filled = false, glyph = M3EIconGlyph.LOGOUT)
                }
            }
        }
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Chips(items: List<Pair<String, String>>, current: String,
                  onSelect: (String) -> Unit, glyph: M3EIconGlyph? = null) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)) {
        items.forEach { (id, label) -> M3EChip(label, current == id, { onSelect(id) }, glyph = glyph) }
    }
}
