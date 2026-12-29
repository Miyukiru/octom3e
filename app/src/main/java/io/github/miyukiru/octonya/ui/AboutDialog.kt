package io.github.miyukiru.octonya.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.miyukiru.octonya.debug.DebugLog
import io.github.miyukiru.octonya.ui.components.M3EChip
import io.github.miyukiru.octonya.ui.components.M3EDialog
import io.github.miyukiru.octonya.ui.components.M3EPillButton

/** 参考 InkMark 的开源声明结构：首次启动展示，设置页可随时查阅。 */
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun AboutDialog(onDismiss: () -> Unit) {
    var page by remember { mutableStateOf(0) }
    val titles = listOf("开源声明", "开发者", "隐私", "致谢")
    M3EDialog(
        onDismiss = onDismiss,
        title = { Text("关于 OctoNya", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column {
                androidx.compose.foundation.layout.FlowRow(
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)) {
                    titles.forEachIndexed { i, t -> M3EChip(t, page == i) { page = i } }
                }
                Spacer(Modifier.height(12.dp))
                Column(Modifier.fillMaxWidth().height(240.dp).verticalScroll(rememberScrollState())) {
                    Text(
                        when (page) {
                            0 -> "OctoNya 是一款开源免费的第三方 GitHub Android 客户端，源代码以 Apache License 2.0 协议公开于 GitHub。任何个人或组织都可以免费下载、使用、学习、修改和分发本软件，但请遵守以下约定。\n\n" +
                                "禁止商用与倒卖：本软件禁止用于任何形式的商业用途，包括但不限于付费分发、捆绑销售、以本软件名义收取费用，以及将本软件或其修改版本进行倒卖。\n\n" +
                                "尊重他人劳动成果：转载、二次开发或分发本软件时，请保留原作者署名、版权信息、本声明以及原始仓库链接，不得删除或篡改上述内容，也不得将他人的劳动成果据为己有。\n\n" +
                                "免责声明：本软件按「现状」提供，不附带任何明示或默示的担保。因使用或无法使用本软件而产生的任何损失，作者不承担责任。\n\n" +
                                "GitHub REST API 的使用受 GitHub 服务条款约束；本软件与 GitHub, Inc. 无隶属或背书关系。"
                            1 -> "开发者：Evelyn\n\nQQ：3633190269\n邮箱：evelynrose520@sina.com\nGitHub：https://github.com/Miyukiru\n\n仓库：https://github.com/Miyukiru/octom3e（OctoNya）\n\n如果 OctoNya 恰好帮到了你，欢迎前往 GitHub 仓库点亮一颗 Star。你的每一次 Star、每一条 Issue 与每一个 Pull Request，都是让这个项目继续走下去的理由。"
                            2 -> "隐私与数据：OctoNya 需要网络权限以访问 GitHub REST API。\n\n" +
                                "访问令牌、主题偏好与自定义背景图片仅保存在应用私有目录（DataStore 与私有文件），不上传、不写入日志、不包含在 CI 或发行物中。\n\n" +
                                "应用不包含广告、埋点或第三方分析 SDK；不会收集通讯录、位置、相册等与功能无关的数据。\n\n" +
                                "导入的背景图片只在本机渲染，不会离开设备。下载文件与 Release 资源时，若启用镜像加速，下载地址会经过所选镜像服务，请自行评估信任程度。\n\n" +
                                "建议为登录使用最小权限、有限期的 OAuth Device Flow 或 fine-grained PAT。"
                            else -> "Jetpack Compose / AndroidX：Apache-2.0 许可。\n\n" +
                                "Material Symbols 可变字体：Google，Apache-2.0 许可（子集化后仅含所需字形）。\n\n" +
                                "JetBrains Mono：SIL Open Font License 1.1，用于代码与 diff 的等宽渲染。\n\n" +
                                "Retrofit / OkHttp / Gson / Coil / DataStore / Navigation Compose：各自遵循其开源许可。\n\n" +
                                "M3E 设计规范：Catppuccin Mocha、Dracula、Nord、Tokyo Night、GitHub Dark、Monokai Pro 配色，以及 One Dark Pro、Tokyo Night、GitHub Theme、Monokai 语法高亮配色，版权与许可归各自作者所有。\n\n" +
                                "软件图标：4 套预设由用户提供，仅用于本应用。"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface)
                }
            }
        },
        confirm = { M3EPillButton(onClick = onDismiss, label = "我知道了") })
}
