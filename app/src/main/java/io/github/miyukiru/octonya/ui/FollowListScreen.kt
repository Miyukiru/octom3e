package io.github.miyukiru.octonya.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import io.github.miyukiru.octonya.data.MainViewModel
import io.github.miyukiru.octonya.data.UiState
import io.github.miyukiru.octonya.data.User
import io.github.miyukiru.octonya.ui.components.M3EIcon
import io.github.miyukiru.octonya.ui.components.M3EIconGlyph
import io.github.miyukiru.octonya.ui.components.M3EIconSize
import io.github.miyukiru.octonya.ui.shell.ShellGroup
import io.github.miyukiru.octonya.ui.shell.ShellIconButton
import io.github.miyukiru.octonya.ui.shell.ShellSectionLabel
import io.github.miyukiru.octonya.ui.shell.ShellTopBar

/** 粉丝 / 关注列表：一个分组框内两格矢量分段，用户行带头像、昵称与简介。 */
@Composable
fun FollowListScreen(vm: MainViewModel, state: UiState, back: () -> Unit) {
    val tab = state.followTab
    val who = state.followUser?.takeIf { it.isNotBlank() }
        ?: state.user?.login?.takeIf { it.isNotBlank() } ?: "我"
    val tabs = listOf("粉丝" to M3EIconGlyph.PERSON, "关注" to M3EIconGlyph.FAVORITE)

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)) {
        item {
            ShellTopBar("粉丝与关注",
                subtitle = "@$who · ${state.followList.size} 位${tabs[tab].first}",
                leadingGlyph = M3EIconGlyph.ARROW_BACK, onLeading = back,
                actions = { ShellIconButton(M3EIconGlyph.REFRESH) { vm.loadFollow() } })
        }
        item {
            ShellGroup(Modifier.padding(vertical = 4.dp)) {
                Row(Modifier.fillMaxWidth().padding(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    tabs.forEachIndexed { i, (label, glyph) ->
                        val on = tab == i
                        Surface(onClick = { vm.setFollowTab(i) },
                            modifier = Modifier.weight(1f).height(44.dp),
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
                                Spacer(Modifier.width(6.dp))
                                // 资料条里的总数，和主页显示保持一致
                                Text(if (i == 0) "${state.user?.followers ?: 0}"
                                    else "${state.user?.following ?: 0}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f))
                            }
                        }
                    }
                }
            }
        }
        item { ShellSectionLabel(tabs[tab].first,
            trailing = if (state.followLoading) "加载中" else "${state.followList.size} 位") }
        if (state.followList.isEmpty() && !state.followLoading) item {
            Text(if (tab == 0) "还没有粉丝" else "还没有关注任何人",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp))
        }
        items(state.followList, key = { it.login }) { user ->
            ShellGroup { FollowRow(user) { vm.openWeb(user.htmlUrl.ifBlank {
                "https://github.com/${user.login}" }, "@${user.login}") } }
            Spacer(Modifier.height(2.dp))
        }
    }
}

@Composable
private fun FollowRow(user: User, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth()
        .clip(MaterialTheme.shapes.small)
        .clickable(onClick = onClick)
        .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically) {
        if (user.avatarUrl.isNotBlank()) {
            AsyncImage(model = user.avatarUrl, contentDescription = null,
                modifier = Modifier.size(40.dp).clip(CircleShape))
        } else {
            Box(Modifier.size(40.dp).clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center) {
                M3EIcon(M3EIconGlyph.PERSON, size = M3EIconSize.LABEL,
                    tint = MaterialTheme.colorScheme.primary)
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(user.login, style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface)
            val sub = user.name?.takeIf { it.isNotBlank() }
                ?: user.bio?.takeIf { it.isNotBlank() } ?: "@${user.login}"
            Text(sub, style = MaterialTheme.typography.labelMedium, maxLines = 1,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
        }
        M3EIcon(M3EIconGlyph.ARROW_FORWARD, size = M3EIconSize.INLINE,
            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f))
    }
}
