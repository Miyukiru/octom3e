package io.github.miyukiru.octonya.ui

import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import io.github.miyukiru.octonya.theme.M3EShapes
import io.github.miyukiru.octonya.theme.SyntaxPreset
import io.github.miyukiru.octonya.theme.ThemePreset
import io.github.miyukiru.octonya.ui.components.M3EChip
import io.github.miyukiru.octonya.ui.components.M3EField
import io.github.miyukiru.octonya.ui.components.M3EHeroCard
import io.github.miyukiru.octonya.ui.components.M3EPillButton
import io.github.miyukiru.octonya.debug.DebugLog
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

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("设置", style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground) }

        item { M3EHeroCard(Modifier.fillMaxWidth()) { Column(Modifier.padding(20.dp)) {
            SectionTitle("主题预设")
            Chips(ThemePreset.entries.map { it.id to it.label }, s.themeId, vm::setTheme)
            if (ThemePreset.of(s.themeId) == ThemePreset.CUSTOM) {
                Spacer(Modifier.height(12.dp))
                Text("自定义颜色（#RRGGBB）", style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface)
                M3EField(value = cp, onValueChange = { cp = it }, placeholder = "主色 #RRGGBB",
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
                M3EField(value = cb, onValueChange = { cb = it }, placeholder = "背景 #RRGGBB",
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
                M3EField(value = cs, onValueChange = { cs = it }, placeholder = "表面 #RRGGBB",
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
                M3EField(value = ca, onValueChange = { ca = it }, placeholder = "点缀 #RRGGBB",
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
                Spacer(Modifier.height(8.dp))
                M3EPillButton(onClick = { vm.setCustom(cp, cb, cs, ca); vm.setTheme("custom") }, label = "应用自定义主题")
            }
            Spacer(Modifier.height(16.dp))
            SectionTitle("背景图片主题")
            Text(s.backgroundImage?.let { "已导入自定义背景" } ?: "未导入，使用纯色背景",
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
            Row(Modifier.padding(top = 8.dp)) {
                M3EPillButton(onClick = { picker.launch(arrayOf("image/*")) }, label = "导入图片")
                M3EPillButton(onClick = { vm.setBackgroundImage(null) }, label = "清除")
            }
        } } }

        item { M3EHeroCard(Modifier.fillMaxWidth()) { Column(Modifier.padding(20.dp)) {
            SectionTitle("界面缩放")
            Text("${(s.scale * 100).toInt()}%", style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary)
            Slider(value = s.scale, onValueChange = vm::setScale, valueRange = 0.8f..1.3f)
            Text("缩放同时作用于布局与文字，切换实时生效，不重启页面。",
                style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
            Spacer(Modifier.height(12.dp))
            SectionTitle("§4.2 More Expressive")
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("headline +10% / 圆角 +20%", style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                Switch(checked = s.expressive, onCheckedChange = vm::setExpressive)
            }
        } } }

        item { M3EHeroCard(Modifier.fillMaxWidth()) { Column(Modifier.padding(20.dp)) {
            SectionTitle("代码语法高亮")
            Chips(SyntaxPreset.entries.map { it.id to it.label }, s.syntaxId, vm::setSyntax)
            Spacer(Modifier.height(8.dp))
            Text("代码与 diff 使用 JetBrains Mono 等宽字体渲染。",
                style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
        } } }

        item { M3EHeroCard(Modifier.fillMaxWidth()) { Column(Modifier.padding(20.dp)) {
            SectionTitle("软件图标预设")
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                (1..4).forEach { i ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Image(painter = painterResource(
                            when (i) { 1 -> R.mipmap.ic_launcher_1; 2 -> R.mipmap.ic_launcher_2
                                3 -> R.mipmap.ic_launcher_3; else -> R.mipmap.ic_launcher_4 }),
                            contentDescription = "图标 $i",
                            modifier = Modifier.size(64.dp).clip(M3EShapes.medium))
                        M3EChip("图标$i", s.iconPreset == i) {
                            DebugLog.d("user switch icon -> $i")
                            runCatching { IconSwitcher.apply(ctx, i) }
                                .onFailure { DebugLog.e("IconSwitcher.apply failed", it) }
                            vm.setIcon(i)
                        }
                    }
                }
            }
            Text("默认使用第 4 个图标；切换后桌面图标可能需稍等刷新。",
                style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
        } } }

        item { M3EHeroCard(Modifier.fillMaxWidth()) { Column(Modifier.padding(20.dp)) {
            SectionTitle("下载镜像加速")
            Chips(MIRRORS, s.mirrorId, vm::setMirror)
            if (s.mirrorId == "custom") {
                M3EField(value = mirrorCustom, onValueChange = { mirrorCustom = it },
                    placeholder = "例如 https://ghproxy.net", modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
                M3EPillButton(onClick = { vm.setMirrorCustom(mirrorCustom) }, label = "保存前缀")
            }
            Text("仅影响文件、Release 与源码包下载链接。",
                style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
        } } }

        item { M3EHeroCard(Modifier.fillMaxWidth()) { Column(Modifier.padding(20.dp)) {
            SectionTitle("关于与账号")
            M3EPillButton(onClick = vm::showAbout, label = "关于软件 / 开源声明")
            Spacer(Modifier.height(8.dp))
            Text("@${state.user?.login ?: "未加载"}  ·  ${state.settings.themeId}",
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
            Spacer(Modifier.height(8.dp))
            M3EPillButton(onClick = { confirmLogout = true }, label = "退出登录")
        } } }
    }
    if (confirmLogout) io.github.miyukiru.octonya.ui.components.M3EDialog(
        onDismiss = { confirmLogout = false },
        title = { Text("退出登录？") },
        text = { Text("本机保存的访问令牌将被清除。") },
        confirm = { M3EPillButton(onClick = { confirmLogout = false; vm.logout() }, label = "确认") })
}

@Composable private fun SectionTitle(t: String) {
    Text(t, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
    Spacer(Modifier.height(8.dp))
}
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable private fun Chips(items: List<Pair<String, String>>, current: String, onSelect: (String) -> Unit) {
    androidx.compose.foundation.layout.FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)) {
        items.forEach { (id, label) -> M3EChip(label, current == id) { onSelect(id) } }
    }
}
