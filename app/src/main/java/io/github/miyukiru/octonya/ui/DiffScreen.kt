package io.github.miyukiru.octonya.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import io.github.miyukiru.octonya.ui.components.PageHeader
import io.github.miyukiru.octonya.util.CodeFont
import io.github.miyukiru.octonya.util.DiffKind
import io.github.miyukiru.octonya.util.parseDiffLines

@Composable
fun DiffScreen(vm: MainViewModel, state: UiState, back: () -> Unit) {
    val palette = LocalSyntaxPalette.current
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { PageHeader(state.diffTitle.ifBlank { "变更对比" }, "+ / − 行按语法配色铺整行色块") }
        item { M3EPillButton(onClick = back, label = "返回") }
        if (state.diffFiles.isEmpty()) item {
            Text("暂无 diff 内容", style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface) }
        items(state.diffFiles, key = { it.filename + it.status }) { f ->
            M3EFeaturedContainer(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row {
                        Text(f.filename, style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                        Text("+${f.additions} −${f.deletions} · ${f.status}",
                            style = MaterialTheme.typography.labelMedium, color = palette.comment)
                    }
                    Column(Modifier.horizontalScroll(rememberScrollState())) {
                        parseDiffLines(f.patch ?: "（无文本 diff）").forEach { dl ->
                            val (bg, fg) = when (dl.kind) {
                                DiffKind.ADD -> palette.added.copy(alpha = 0.18f) to palette.added
                                DiffKind.DELETE -> palette.deleted.copy(alpha = 0.18f) to palette.deleted
                                DiffKind.HUNK -> palette.keyword.copy(alpha = 0.14f) to palette.keyword
                                DiffKind.META -> palette.type.copy(alpha = 0.10f) to palette.type
                                DiffKind.CONTEXT -> palette.bg to palette.fg
                            }
                            Text(dl.text.ifEmpty { " " }, fontFamily = CodeFont,
                                style = MaterialTheme.typography.bodySmall, color = fg,
                                modifier = Modifier.fillMaxWidth().background(bg)
                                    .padding(horizontal = 8.dp, vertical = 1.dp))
                        }
                    }
                }
            }
        }
    }
}
