package io.github.miyukiru.octonya.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.miyukiru.octonya.data.MainViewModel
import io.github.miyukiru.octonya.data.UiState
import io.github.miyukiru.octonya.ui.components.M3EChip
import io.github.miyukiru.octonya.ui.components.M3EIconGlyph
import io.github.miyukiru.octonya.ui.shell.ShellButton
import io.github.miyukiru.octonya.ui.shell.ShellGroup
import io.github.miyukiru.octonya.ui.shell.ShellListRow
import io.github.miyukiru.octonya.ui.shell.ShellSectionLabel
import io.github.miyukiru.octonya.ui.shell.ShellTopBar
import io.github.miyukiru.octonya.util.subjectType

/** 通知内容在 App 内原生查看：摘要 + 正文 Markdown 渲染 + 应用内网页打开。 */
@Composable
fun NotificationDetailScreen(vm: MainViewModel, state: UiState, nav: (String) -> Unit, back: () -> Unit) {
    val d = state.notificationDetail ?: return
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)) {
        item {
            ShellTopBar("通知详情", subtitle = d.repoFullName,
                leadingGlyph = M3EIconGlyph.ARROW_BACK, onLeading = back)
        }
        item {
            ShellGroup {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        M3EChip(d.subjectType(), true, {}, glyph = M3EIconGlyph.NOTIFICATIONS)
                        d.state?.let { M3EChip(it, false, {}, glyph = M3EIconGlyph.INFO) }
                    }
                    Text(d.title, style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface)
                    val meta = listOfNotNull(
                        d.user?.let { "@$it" },
                        d.reason?.let { "原因：$it" },
                        d.updatedAt?.take(10)).joinToString(" · ")
                    if (meta.isNotBlank()) Text(meta,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                }
            }
        }
        if (d.loading) item {
            LinearProgressIndicator(Modifier.fillMaxWidth().padding(horizontal = 16.dp))
        }
        item { ShellSectionLabel("内容") }
        item {
            ShellGroup {
                Column(Modifier.padding(16.dp)) {
                    if (d.body.isNullOrBlank()) {
                        Text("该类型通知没有正文，可点下方按钮在应用内打开 GitHub 网页查看完整内容。",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f))
                    } else {
                        MarkdownView(d.body!!)
                    }
                }
            }
        }
        item {
            ShellGroup {
                ShellListRow("在应用内打开 GitHub 网页",
                    subtitle = d.htmlUrl.orEmpty(),
                    glyph = M3EIconGlyph.OPEN_IN_NEW,
                    onClick = {
                        vm.openWeb(d.htmlUrl ?: "https://github.com/notifications", d.title)
                        nav("web")
                    })
            }
        }
        item { Spacer(Modifier.height(8.dp)) }
        item {
            Row(Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ShellButton("返回通知列表", back, Modifier.weight(1f),
                    filled = false, glyph = M3EIconGlyph.ARROW_BACK)
            }
        }
    }
}

private fun io.github.miyukiru.octonya.data.NotificationDetail.subjectType(): String = when (type.orEmpty().lowercase()) {
    "issue" -> "Issue"
    "pullrequest" -> "Pull Request"
    "commit" -> "提交"
    "release" -> "Release"
    else -> type.orEmpty().ifBlank { "通知" }
}
