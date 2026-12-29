package io.github.miyukiru.octonya.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.material3.Slider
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
import io.github.miyukiru.octonya.ui.components.M3EDialog
import io.github.miyukiru.octonya.ui.components.M3EField
import io.github.miyukiru.octonya.ui.components.M3EIconGlyph
import io.github.miyukiru.octonya.ui.components.M3EPillButton
import io.github.miyukiru.octonya.ui.components.PageHeader
import io.github.miyukiru.octonya.ui.components.SectionCard
import io.github.miyukiru.octonya.util.IconSwitcher
import io.github.miyukiru.octonya.util.MIRRORS
import java.io.File

@Composable
fun SettingsScreen(vm: MainViewModel, state: UiState) {
    val s = state.settings
    val ctx = LocalContext.current
    var cp by remember { mutableStateOf(s.customPrimary) }
    var cb by remember { mutableStateOf(s.customBackground) }
    var cs by remember { mutableStateOf(s.customSurface) }
    var ca by remember { mutableStateOf(s.customAccent) }
    var mirrorCustom by remember { mutableStateOf(s.mirrorCustom) }
    var confirmLogout by remember { mutableStateOf(false) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri ?: return@rememberLauncherForActivityResult
        runCatching {
            val out = File(ctx.filesDir, "background_theme.png")
            ctx.contentResolver.openInputStream(uri)?.use { input -> out.outputStream().use { input.copyTo(it) } }
            vm.setBackgroundImage(out.absolutePath)
        }
    }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(horizontal = 16.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { PageHeader("设置", "主题、外观、代码与下载偏好") }

        item { SectionCard("主题预设", glyph = M3EIconGlyph.PALETTE,
            caption = "切换只重组主题层，不重启页面") {
            Chips(ThemePreset.entries.map { it.id to it.label }, s.themeId, vm::setTheme)
            if (ThemePreset.of(s.themeId) == ThemePreset.CUSTOM) {
                Text("自定义颜色（#RRGGBB）", style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                M3EField(cp, { cp = it }, "主色", Modifier.fillMaxWidth(), M3EIconGlyph.PALETTE)
                M3EField(cb, { cb = it }, "背景", Modifier.fillMaxWidth(), M3EIconGlyph.DARK_MODE)
                M3EField(cs, { cs = it }, "表面", Modifier.fillMaxWidth(), M3EIconGlyph.LIGHT_MODE)
                M3EField(ca, { ca = it }, "点缀", Modifier.fillMaxWidth(), M3EIconGlyph.STAR)
                M3EPillButton(onClick = { vm.setCustom(cp, cb, cs, ca); vm.setTheme("custom") },
                    label = "应用自定义主题", modifier = Modifier.fillMaxWidth())
            }
        } }

        item { SectionCard("背景图片主题", glyph = M3EIconGlyph.VISIBILITY,
            caption = s.backgroundImage?.let { "已导入自定义背景，文字层自动加深以保证可读" } ?: "未导入，当前使用纯色背景") {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                M3EPillButton(onClick = { picker.launch(arrayOf("image/*")) }, label = "导入图片")
                M3EPillButton(onClick = { vm.setBackgroundImage(null) }, label = "清除", filled = false)
            }
        } }

        item { SectionCard("界面缩放", glyph = M3EIconGlyph.SETTINGS,
            caption = "布局与文字同步缩放，实时生效") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("${(s.scale * 100).toInt()}%", style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary)
                Slider(value = s.scale, onValueChange = vm::setScale, valueRange = 0.8f..1.3f,
                    modifier = Modifier.weight(1f).padding(start = 12.dp))
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("浅色模式", style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                Switch(checked = s.lightMode, onCheckedChange = vm::setLightMode)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("More Expressive", style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                Switch(checked = s.expressive, onCheckedChange = vm::setExpressive)
            }
            Text("headline +10% / 圆角 +20%（§4.2 派生）", style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
        } }

        item { SectionCard("代码语法高亮", glyph = M3EIconGlyph.CODE,
            caption = "代码与 diff 使用 JetBrains Mono 等宽字体渲染") {
            Chips(SyntaxPreset.entries.map { it.id to it.label }, s.syntaxId, vm::setSyntax)
        } }

        item { SectionCard("软件图标预设", glyph = M3EIconGlyph.ACCOUNT_CIRCLE,
            caption = "默认第 4 个图标；切换后桌面图标可能稍等刷新") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                (1..4).forEach { i ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Image(painter = painterResource(
                            when (i) { 1 -> R.drawable.ic_launcher_preview_1; 2 -> R.drawable.ic_launcher_preview_2
                                3 -> R.drawable.ic_launcher_preview_3; else -> R.drawable.ic_launcher_preview_4 }),
                            contentDescription = "图标 $i",
                            modifier = Modifier.size(58.dp).clip(MaterialTheme.shapes.medium))
                        Spacer(Modifier.size(6.dp))
                        M3EChip("图标$i", s.iconPreset == i) {
                            DebugLog.d("user switch icon -> $i")
                            runCatching { IconSwitcher.apply(ctx, i) }
                                .onFailure { DebugLog.e("IconSwitcher.apply failed", it) }
                            vm.setIcon(i)
                        }
                    }
                }
            }
        } }

        item { SectionCard("下载镜像加速", glyph = M3EIconGlyph.DOWNLOAD,
            caption = "仅影响文件、Release 与源码包下载链接") {
            Chips(MIRRORS, s.mirrorId, vm::setMirror)
            if (s.mirrorId == "custom") {
                M3EField(mirrorCustom, { mirrorCustom = it }, "例如 https://ghproxy.net", Modifier.fillMaxWidth())
                M3EPillButton(onClick = { vm.setMirrorCustom(mirrorCustom) }, label = "保存前缀")
            }
        } }

        item { SectionCard("关于与账号", glyph = M3EIconGlyph.INFO,
            caption = "@${state.user?.login ?: "未加载"}  ·  ${s.themeId}") {
            M3EPillButton(onClick = vm::showAbout, label = "关于软件 / 开源声明", modifier = Modifier.fillMaxWidth())
            M3EPillButton(onClick = { confirmLogout = true }, label = "退出登录", filled = false,
                modifier = Modifier.fillMaxWidth())
        } }
    }
    if (confirmLogout) M3EDialog(
        onDismiss = { confirmLogout = false },
        title = { Text("退出登录？") },
        text = { Text("本机保存的访问令牌将被清除。") },
        confirm = { M3EPillButton(onClick = { confirmLogout = false; vm.logout() }, label = "确认") })
}

@OptIn(ExperimentalLayoutApi::class)
@Composable private fun Chips(items: List<Pair<String, String>>, current: String, onSelect: (String) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)) {
        items.forEach { (id, label) -> M3EChip(label, current == id) { onSelect(id) } }
    }
}
