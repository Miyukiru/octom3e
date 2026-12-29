package io.github.miyukiru.octonya.ui

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import io.github.miyukiru.octonya.data.MainViewModel
import io.github.miyukiru.octonya.data.UiState
import io.github.miyukiru.octonya.ui.components.M3EEmptyState
import io.github.miyukiru.octonya.ui.components.M3EIcon
import io.github.miyukiru.octonya.ui.components.M3EIconGlyph
import io.github.miyukiru.octonya.ui.components.M3EIconSize
import io.github.miyukiru.octonya.ui.components.M3EPillButton
import io.github.miyukiru.octonya.ui.components.PageHeader
import io.github.miyukiru.octonya.ui.components.M3ERow

@Composable
fun NotificationsScreen(vm: MainViewModel, state: UiState) {
    val ctx = LocalContext.current
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { PageHeader("通知", "未读事项与订阅动态") }
        item { M3EPillButton(onClick = vm::loadNotifications, label = "刷新通知") }
        if (state.notifications.isEmpty()) item {
            M3EEmptyState(M3EIconGlyph.CHECK_CIRCLE, "暂无未读通知", "有新动态时会出现在这里") }
        items(state.notifications, key = { it.id.orEmpty() + it.subject.title.orEmpty() }) { n ->
            M3ERow(onClick = {
                val raw = n.subject.url.orEmpty()
                val url = when {
                    raw.isBlank() -> "https://github.com/notifications"
                    raw.contains("api.github.com/repos") -> raw.replace("https://api.github.com/repos", "https://github.com")
                    raw.startsWith("https://api.github.com/") -> raw.replace("https://api.github.com/", "https://github.com/")
                    raw.startsWith("http") -> raw
                    else -> "https://github.com/notifications"
                }
                runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, url.toUri())) }
            },
                headline = { Text(n.subject.title.orEmpty().ifBlank { "(无标题)" },
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface) },
                supporting = { Text("${n.repository.fullName.orEmpty()} · ${n.reason.orEmpty()} · ${n.subject.type.orEmpty()} · ${n.updatedAt.orEmpty().take(10)}",
                    style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)) },
                leading = { M3EIcon(M3EIconGlyph.NOTIFICATIONS, size = M3EIconSize.LABEL,
                    tint = if (n.unread) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)) })
        }
    }
}
