package io.github.miyukiru.octonya.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.miyukiru.octonya.data.MainViewModel
import io.github.miyukiru.octonya.data.UiState
import io.github.miyukiru.octonya.ui.components.M3EIconGlyph
import io.github.miyukiru.octonya.ui.shell.ShellGroup
import io.github.miyukiru.octonya.ui.shell.ShellIconButton
import io.github.miyukiru.octonya.ui.shell.ShellListRow
import io.github.miyukiru.octonya.ui.shell.ShellSectionLabel
import io.github.miyukiru.octonya.ui.shell.ShellTopBar

@Composable
fun NotificationsScreen(vm: MainViewModel, state: UiState, nav: (String) -> Unit) {
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)) {
        item {
            ShellTopBar("通知", subtitle = "未读事项与订阅动态",
                actions = { ShellIconButton(M3EIconGlyph.REFRESH) { vm.loadNotifications() } })
        }
        item { ShellSectionLabel("未读", trailing = "${state.notifications.size} 条 · 点击在应用内查看") }
        if (state.notifications.isEmpty()) item {
            Text("暂无未读通知", style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp))
        }
        items(state.notifications, key = { it.id.orEmpty() + it.subject.title.orEmpty() }) { n ->
            ShellGroup {
                ShellListRow(
                    title = n.subject.title.orEmpty().ifBlank { "(无标题)" },
                    subtitle = "${n.repository.fullName} · ${n.reason.orEmpty()} · ${n.updatedAt.orEmpty().take(10)}",
                    glyph = M3EIconGlyph.NOTIFICATIONS,
                    onClick = { vm.openNotification(n); nav("notification") })
            }
            Spacer(Modifier.height(2.dp))
        }
    }
}
