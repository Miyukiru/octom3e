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
import io.github.miyukiru.octonya.data.ForkTerm
import io.github.miyukiru.octonya.data.MainViewModel
import io.github.miyukiru.octonya.data.UiState
import io.github.miyukiru.octonya.ui.components.M3EIconGlyph
import io.github.miyukiru.octonya.ui.shell.ShellGroup
import io.github.miyukiru.octonya.ui.shell.ShellIconButton
import io.github.miyukiru.octonya.ui.shell.ShellListRow
import io.github.miyukiru.octonya.ui.shell.ShellSectionLabel
import io.github.miyukiru.octonya.ui.shell.ShellTopBar

/**
 * Fork 页：两种来源共用一套列表
 * - 「派生自 owner/repo」：GET /repos/{o}/{r}/forks，看谁复刻了这个仓库；
 * - 「我复刻的项目」：/user/repos 里 fork=true，parent 显示原仓库全名。
 * 点任意一行直接在应用内打开该仓库详情。
 */
@Composable
fun ForksScreen(vm: MainViewModel, state: UiState, nav: (String) -> Unit, back: () -> Unit) {
    val term = ForkTerm.of(state.settings.forkTerm)

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)) {
        item {
            ShellTopBar(state.forkTitle, subtitle = "${state.forkList.size} 个仓库",
                leadingGlyph = M3EIconGlyph.ARROW_BACK, onLeading = back,
                actions = { ShellIconButton(M3EIconGlyph.REFRESH) { vm.refreshForks() } })
        }
        item { ShellSectionLabel(term.sectionLabel,
            trailing = if (state.forkLoading) "加载中" else "") }
        if (state.forkList.isEmpty() && !state.forkLoading) item {
            Text(if (state.forkOfRepo != null) "还没有人${term.action}这个仓库"
                else when (term) { ForkTerm.FORK -> "No forks yet"; else -> "还没有${term.action}过项目" },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp))
        }
        items(state.forkList, key = { it.fullName.ifBlank { it.id.toString() } }) { repo ->
            ShellGroup {
                val parent = repo.parent?.fullName
                ShellListRow(
                    title = repo.fullName.ifBlank { repo.name },
                    subtitle = when {
                        parent != null -> term.fromParent(parent)
                        repo.description?.isNotBlank() == true -> repo.description!!
                        else -> repo.updatedAt.take(10)
                    },
                    glyph = M3EIconGlyph.CALL_MERGE,
                    avatar = repo.owner.avatarUrl.takeIf { it.isNotBlank() },
                    trailing = "★ ${repo.stars}",
                    onClick = { vm.openRepo(repo); nav("repo") })
            }
            Spacer(Modifier.height(2.dp))
        }
    }
}
