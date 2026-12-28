package io.github.miyukiru.octom3e.ui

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
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.miyukiru.octom3e.data.UiState
import io.github.miyukiru.octom3e.ui.components.M3EFeaturedContainer
import io.github.miyukiru.octom3e.ui.components.M3EIcon
import io.github.miyukiru.octom3e.ui.components.M3EIconGlyph
import io.github.miyukiru.octom3e.ui.components.M3EIconSize
import io.github.miyukiru.octom3e.ui.components.M3ERepoRow

@Composable
fun RepoDetailScreen(state: UiState, onBack: () -> Unit) {
    val repo = state.selectedRepo ?: return

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    M3EIcon(M3EIconGlyph.ARROW_BACK, size = M3EIconSize.NAV)
                }
                Text(
                    "仓库详情",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }
        item {
            // §3.1 extraLarge = featured content
            M3EFeaturedContainer(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        repo.name,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        repo.fullName,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    repo.description?.let {
                        Spacer(Modifier.height(8.dp))
                        Text(it, style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface)
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Label(M3EIconGlyph.STAR, "${repo.stars} stars")
                        Label(M3EIconGlyph.CALL_MERGE, "${repo.forks} forks")
                        repo.language?.let { Label(M3EIconGlyph.CODE, it) }
                    }
                }
            }
        }
        item {
            Text("开放的 Issue", style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground)
        }
        if (state.issues.isEmpty()) {
            item {
                Text("暂无开放 Issue", style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface)
            }
        } else {
            items(state.issues, key = { it.number }) { issue ->
                M3ERepoRow(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { },
                    headline = {
                        Text(issue.title, style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface)
                    },
                    supporting = {
                        Text("#${issue.number} · ${issue.user?.login.orEmpty()}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface)
                    },
                    leading = {
                        M3EIcon(M3EIconGlyph.INFO, size = M3EIconSize.LABEL,
                            tint = MaterialTheme.colorScheme.tertiary)
                    }
                )
            }
        }
        state.readme?.let { readme ->
            item {
                Text("README（纯文本）", style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground)
            }
            item {
                Text(
                    readme.take(2000),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun Label(glyph: M3EIconGlyph, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        M3EIcon(glyph, size = M3EIconSize.INLINE, tint = MaterialTheme.colorScheme.tertiary)
        Text(text, style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface)
    }
}
