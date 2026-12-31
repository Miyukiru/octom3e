package io.github.miyukiru.octonya.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.miyukiru.octonya.data.MainViewModel
import io.github.miyukiru.octonya.data.UiState
import io.github.miyukiru.octonya.data.Workflow
import io.github.miyukiru.octonya.ui.components.M3EIconGlyph
import io.github.miyukiru.octonya.ui.shell.AppSheet
import io.github.miyukiru.octonya.ui.shell.SheetActionRow
import io.github.miyukiru.octonya.ui.shell.ShellButton
import io.github.miyukiru.octonya.ui.shell.ShellGroup
import io.github.miyukiru.octonya.ui.shell.ShellGroupDivider
import io.github.miyukiru.octonya.ui.shell.ShellIconButton
import io.github.miyukiru.octonya.ui.shell.ShellListRow
import io.github.miyukiru.octonya.ui.shell.ShellSectionLabel
import io.github.miyukiru.octonya.ui.shell.ShellTopBar

/** GitHub Actions：手动触发云端编译、查看运行记录与作业日志。 */
@Composable
fun ActionsScreen(vm: MainViewModel, state: UiState, back: () -> Unit) {
    var pending by remember { mutableStateOf<Workflow?>(null) }
    BackHandler(enabled = pending != null) { pending = null }
    Box(Modifier.fillMaxSize()) {
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)) {
            item {
                ShellTopBar("Actions", subtitle = state.actionsRepo.ifBlank { "云端编译" },
                    leadingGlyph = M3EIconGlyph.ARROW_BACK, onLeading = back,
                    actions = {
                        ShellIconButton(M3EIconGlyph.REFRESH) { vm.refreshRuns() }
                    })
            }
            item { ShellSectionLabel("工作流", trailing = "${state.workflows.size} 个") }
            item {
                ShellGroup {
                    Column(Modifier.padding(12.dp)) {
                        if (state.workflows.isEmpty()) Text(
                            if (state.actionsLoading) "正在加载工作流…" else "没有可触发的工作流",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                        state.workflows.forEachIndexed { i, wf ->
                            if (i > 0) ShellGroupDivider()
                            ShellListRow(title = wf.name,
                                subtitle = "${wf.path} · ${wf.state}",
                                glyph = M3EIconGlyph.PLAY_ARROW,
                                trailing = "触发",
                                onClick = { pending = wf })
                        }
                    }
                }
            }
            item { ShellSectionLabel("最近运行", trailing = "${state.runs.size} 次") }
            item {
                ShellGroup {
                    Column(Modifier.padding(12.dp)) {
                        if (state.runs.isEmpty()) Text(
                            "暂无运行记录，触发一次工作流后会显示在这里。",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                        state.runs.forEachIndexed { i, run ->
                            if (i > 0) ShellGroupDivider()
                            ShellListRow(
                                title = run.name.ifBlank { "运行 #${run.id}" },
                                subtitle = "${run.conclusion ?: run.status} · ${run.headBranch} · ${run.createdAt.take(16).replace('T', ' ')}",
                                glyph = M3EIconGlyph.TERMINAL,
                                trailing = run.event,
                                onClick = { vm.openRun(run.id) })
                        }
                    }
                }
            }
            if (state.runJobs.isNotEmpty()) {
                item { ShellSectionLabel("作业") }
                item {
                    ShellGroup {
                        Column(Modifier.padding(12.dp)) {
                            state.runJobs.forEachIndexed { i, job ->
                                if (i > 0) ShellGroupDivider()
                                ShellListRow(title = job.name,
                                    subtitle = job.conclusion ?: job.status,
                                    glyph = M3EIconGlyph.TERMINAL,
                                    onClick = { vm.viewJobLogs(job.id) })
                            }
                        }
                    }
                }
            }
            state.runLogs?.let { logs ->
                item { ShellSectionLabel("运行日志", trailing = "可长按复制") }
                item {
                    Surface(shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier.fillMaxWidth()) {
                        SelectionContainer {
                            Text(logs, modifier = Modifier.padding(12.dp),
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = FontFamily.Monospace, fontSize = 11.sp,
                                    lineHeight = 16.sp),
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f))
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
        pending?.let { wf ->
            AppSheet(title = "触发 ${wf.name}？", onDismiss = { pending = null },
                bottomBar = {
                    SheetActionRow(listOf(
                        Triple("取消", M3EIconGlyph.CHECK) { pending = null },
                        Triple("确认触发", M3EIconGlyph.PLAY_ARROW) {
                            vm.triggerWorkflow(wf.id); pending = null
                        }
                    ))
                }) {
                Text("将向 ${state.actionsRepo} 的 ${state.selectedRepo?.defaultBranch ?: "main"} 分支发起一次 workflow_dispatch 运行，消耗云端构建额度。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.height(6.dp))
                Text("工作流需声明 workflow_dispatch 触发器，且令牌具备 actions 写权限。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f))
            }
        }
    }
}
