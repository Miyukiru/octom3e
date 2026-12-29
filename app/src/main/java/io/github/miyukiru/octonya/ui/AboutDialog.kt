package io.github.miyukiru.octonya.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.miyukiru.octonya.ui.components.M3EIcon
import io.github.miyukiru.octonya.ui.components.M3EIconGlyph
import io.github.miyukiru.octonya.ui.components.M3EIconSize
import io.github.miyukiru.octonya.ui.shell.AppSheet
import io.github.miyukiru.octonya.ui.shell.ShellButton
import io.github.miyukiru.octonya.ui.shell.ShellGroup
import io.github.miyukiru.octonya.ui.shell.ShellGroupDivider
import io.github.miyukiru.octonya.ui.shell.ShellListRow

private val TITLES = listOf("开源声明", "开发者", "隐私", "致谢")
private const val REPO_URL = "https://github.com/Miyukiru/octom3e"

/** 参考 InkMark 的声明结构：一个分组框内用分隔线分条，底部操作同一行。 */
@Composable
fun AboutDialog(onDismiss: () -> Unit) {
    var page by remember { mutableStateOf(0) }
    val clip = LocalClipboardManager.current
    AppSheet(
        title = "关于 OctoNya",
        onDismiss = onDismiss,
        tabs = TITLES,
        tabGlyphs = listOf(M3EIconGlyph.DESCRIPTION, M3EIconGlyph.PERSON,
            M3EIconGlyph.INFO, M3EIconGlyph.CHECK_CIRCLE),
        selectedTab = page,
        onTabSelected = { page = it },
        bottomBar = {
            // 一个方框、两等宽格：风格完全一致，矢量图标 + 文字，中间 1px 分隔
            ShellGroup {
                Row(Modifier.fillMaxWidth().height(48.dp)) {
                    SheetAction("复制仓库链接", M3EIconGlyph.CONTENT_COPY,
                        Modifier.weight(1f)) { clip.setText(AnnotatedString(REPO_URL)) }
                    Box(Modifier.width(1.dp).height(48.dp).background(
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.14f)))
                    SheetAction("我知道了", M3EIconGlyph.CHECK,
                        Modifier.weight(1f), onDismiss)
                }
            }
        }) {
        when (page) {
            0 -> {
                Headline("开源免费", "Apache License 2.0", M3EIconGlyph.INFO)
                Para("OctoNya 是一款开源免费的第三方 GitHub Android 客户端，源代码公开于 GitHub。"
                    + "任何个人或组织都可以免费下载、使用、学习、修改和分发本软件，但请遵守以下约定。")
                ShellGroup {
                    Statement("禁止商用与倒卖", "禁止付费分发、捆绑销售、以本软件名义收费，或倒卖本软件及其修改版本。",
                        M3EIconGlyph.CHECK_CIRCLE)
                    ShellGroupDivider()
                    Statement("尊重他人劳动成果", "转载、二次开发或分发时请保留原作者署名、版权信息、本声明与原始仓库链接。",
                        M3EIconGlyph.CHECK_CIRCLE)
                    ShellGroupDivider()
                    Statement("免责声明", "本软件按「现状」提供，不附带任何明示或默示的担保；因使用或无法使用产生的损失，作者不承担责任。",
                        M3EIconGlyph.CHECK_CIRCLE)
                }
            }
            1 -> {
                Headline("开发者", "Miyukiru", M3EIconGlyph.PERSON)
                ShellGroup {
                    ShellListRow("GitHub", subtitle = "@Miyukiru", glyph = M3EIconGlyph.PERSON)
                    ShellGroupDivider()
                    ShellListRow("项目仓库", subtitle = REPO_URL, glyph = M3EIconGlyph.FOLDER)
                }
                Spacer(Modifier.height(12.dp))
                Para("欢迎提交 Issue 与 Pull Request，帮助 OctoNya 继续完善。")
            }
            2 -> {
                Headline("隐私与数据", "本地优先", M3EIconGlyph.INFO)
                ShellGroup {
                    Statement("令牌存储", "访问令牌仅保存在本机应用私有目录，不会上传到除 GitHub 官方 API 之外的任何服务。", M3EIconGlyph.CHECK_CIRCLE)
                    ShellGroupDivider()
                    Statement("网络请求", "应用仅与 api.github.com、github.com 及你自行配置的下载镜像通信。", M3EIconGlyph.LANGUAGE)
                    ShellGroupDivider()
                    Statement("无追踪", "不包含广告、埋点或第三方统计 SDK。", M3EIconGlyph.CHECK_CIRCLE)
                    ShellGroupDivider()
                    Statement("头像修改", "GitHub 不开放头像上传 API，需在应用内的网页会话中登录 GitHub 网页端修改。", M3EIconGlyph.OPEN_IN_NEW)
                }
            }
            else -> {
                Headline("致谢", "站在这些项目之上", M3EIconGlyph.FAVORITE)
                ShellGroup {
                    Statement("M3E-Skills", "Material 3 Expressive 设计原则与形状/动效/分组规范的参考。", M3EIconGlyph.PALETTE)
                    ShellGroupDivider()
                    Statement("prism_ui", "iOS 风格玻璃质感、连续圆角与克制动效的设计参考（Flutter 库，未直接引入）。", M3EIconGlyph.TUNE)
                    ShellGroupDivider()
                    Statement("InkMark", "开源声明与隐私说明的结构参考。", M3EIconGlyph.DESCRIPTION)
                    ShellGroupDivider()
                    Statement("Jetpack Compose / AndroidX", "Apache-2.0 许可。", M3EIconGlyph.CODE)
                    ShellGroupDivider()
                    Statement("Material Symbols / JetBrains Mono", "图标与等宽代码字体。", M3EIconGlyph.EDIT)
                }
            }
        }
    }
}

@Composable
private fun Headline(title: String, caption: String, glyph: M3EIconGlyph) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        M3EIcon(glyph, size = M3EIconSize.LABEL,
            tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.size(8.dp))
        Column {
            Text(title, style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.W600, color = MaterialTheme.colorScheme.onSurface)
            Text(caption, style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f))
        }
    }
    Spacer(Modifier.height(12.dp))
}

@Composable
private fun Para(text: String) {
    Text(text, style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.82f))
    Spacer(Modifier.height(14.dp))
}

/** 单框内的一条声明：矢量图标 + 标题 + 说明，不再每条一个椭圆框。 */
@Composable
private fun Statement(title: String, body: String, glyph: M3EIconGlyph) {
    ShellListRow(title, subtitle = body, glyph = glyph)
}

/** 弹层底部方格操作：统一底色/文字/图标，无实心与描边的风格差异。 */
@Composable
private fun SheetAction(label: String, glyph: M3EIconGlyph,
                        modifier: Modifier = Modifier, onClick: () -> Unit) {
    Row(modifier.fillMaxHeight().clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center) {
        M3EIcon(glyph, size = M3EIconSize.INLINE,
            tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.size(8.dp))
        Text(label, style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface)
    }
}
