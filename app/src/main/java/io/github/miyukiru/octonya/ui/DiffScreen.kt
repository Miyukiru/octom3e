package io.github.miyukiru.octonya.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.miyukiru.octonya.data.MainViewModel
import io.github.miyukiru.octonya.data.UiState
import io.github.miyukiru.octonya.theme.LocalSyntaxPalette
import io.github.miyukiru.octonya.ui.components.M3EFeaturedContainer
import io.github.miyukiru.octonya.ui.components.M3EPillButton
import io.github.miyukiru.octonya.util.CodeFont
import io.github.miyukiru.octonya.util.renderDiff

@Composable
fun DiffScreen(vm: MainViewModel, state: UiState, back: () -> Unit) {
    val palette = LocalSyntaxPalette.current
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text(state.diffTitle, style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground) }
        item { M3EPillButton(onClick = back, label = "返回") }
        if (state.diffFiles.isEmpty()) item {
            Text("暂无 diff 内容", style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface) }
        items(state.diffFiles, key = { it.filename + it.status }) { f ->
            M3EFeaturedContainer { Column(Modifier.padding(12.dp)) {
                Row { Text(f.filename, style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary)
                    Text("  +${f.additions} -${f.deletions} · ${f.status}",
                        style = MaterialTheme.typography.labelMedium, color = palette.comment) }
                Text(text = renderDiff(f.patch ?: "（无文本 diff）", palette),
                    fontFamily = CodeFont, style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.horizontalScroll(rememberScrollState()))
            } }
        }
    }
}
