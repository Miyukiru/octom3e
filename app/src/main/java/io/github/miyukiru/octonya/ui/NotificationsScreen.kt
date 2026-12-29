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
import io.github.miyukiru.octonya.ui.components.M3EIcon
import io.github.miyukiru.octonya.ui.components.M3EIconGlyph
import io.github.miyukiru.octonya.ui.components.M3EIconSize
import io.github.miyukiru.octonya.ui.components.M3EPillButton
import io.github.miyukiru.octonya.ui.components.M3ERow

@Composable
fun NotificationsScreen(vm: MainViewModel, state: UiState) {
    val ctx = LocalContext.current
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item { Text("通知", style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground) }
        item { M3EPillButton(onClick = vm::loadNotifications, label = "刷新通知") }
        if (state.notifications.isEmpty()) item {
            Text("暂无未读通知", style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface) }
        items(state.notifications, key = { it.id }) { n ->
            M3ERow(onClick = {
                val url = n.subject.url.replace("api.github.com/repos", "github.com")
                    .replace("https://api.github.com/", "https://github.com/")
                runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW,
                    (if (url.startsWith("http")) url else "https://github.com/notifications").toUri())) }
            },
                headline = { Text(n.subject.title, style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface) },
                supporting = { Text("${n.repository.fullName} · ${n.reason} · ${n.subject.type}",
                    style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface) },
                leading = { M3EIcon(M3EIconGlyph.NOTIFICATIONS, size = M3EIconSize.LABEL,
                    tint = if (n.unread) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface) })
        }
    }
}
