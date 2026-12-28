package io.github.miyukiru.octom3e.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.miyukiru.octom3e.data.MainViewModel
import io.github.miyukiru.octom3e.data.Repo
import io.github.miyukiru.octom3e.data.UiState
import io.github.miyukiru.octom3e.ui.components.M3EIcon
import io.github.miyukiru.octom3e.ui.components.M3EIconGlyph
import io.github.miyukiru.octom3e.ui.components.M3EIconSize
import io.github.miyukiru.octom3e.ui.components.M3EPillButton
import io.github.miyukiru.octom3e.ui.components.M3EPillProgress
import io.github.miyukiru.octom3e.ui.components.M3ERepoRow
import io.github.miyukiru.octom3e.ui.components.M3ESearchField

@Composable
fun SearchScreen(state: UiState, vm: MainViewModel, onRepo: (Repo) -> Unit) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            "搜索仓库",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        M3ESearchField(
            value = state.searchQuery,
            onValueChange = vm::onSearchQueryChange,
            placeholder = "owner/name 或关键词",
            modifier = Modifier.fillMaxWidth(),
            leadingGlyph = M3EIconGlyph.SEARCH
        )
        M3EPillButton(
            onClick = vm::search,
            label = "搜索",
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp)
        )
        if (state.searching) M3EPillProgress(modifier = Modifier.padding(top = 12.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(state.searchResults, key = { it.id }) { repo ->
                M3ERepoRow(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onRepo(repo) },
                    headline = {
                        Text(repo.fullName, style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface)
                    },
                    supporting = {
                        Text(
                            repo.description?.take(100).orEmpty().ifBlank { "暂无描述" },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    },
                    leading = {
                        M3EIcon(M3EIconGlyph.PUBLIC, size = M3EIconSize.HERO,
                            tint = MaterialTheme.colorScheme.secondary)
                    },
                    trailing = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            M3EIcon(M3EIconGlyph.STAR, size = M3EIconSize.INLINE,
                                tint = MaterialTheme.colorScheme.tertiary)
                            Text("${repo.stars}", style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                )
            }
        }
    }
}
