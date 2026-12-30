package io.github.miyukiru.octonya.ui

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.miyukiru.octonya.data.Repo
import io.github.miyukiru.octonya.ui.components.M3EIconGlyph
import io.github.miyukiru.octonya.ui.shell.AppSheet
import io.github.miyukiru.octonya.ui.shell.SheetActionRow
import io.github.miyukiru.octonya.ui.shell.ShellGroup
import io.github.miyukiru.octonya.ui.shell.ShellGroupDivider
import io.github.miyukiru.octonya.ui.shell.ShellListRow

/** 主页长按仓库后的三个管理动作，全部走二次验证。 */
enum class RepoManageAction(val label: String, val glyph: M3EIconGlyph) {
    PUBLIC("设为公开仓库", M3EIconGlyph.PUBLIC),
    PRIVATE("设为私密仓库", M3EIconGlyph.LOCK),
    DELETE("删除仓库", M3EIconGlyph.DELETE)
}

private fun RepoManageAction.confirmLabel(): String = when (this) {
    RepoManageAction.PUBLIC -> "确认设为公开"
    RepoManageAction.PRIVATE -> "确认设为私密"
    RepoManageAction.DELETE -> "确认删除"
}

private fun RepoManageAction.risk(): String = when (this) {
    RepoManageAction.PUBLIC -> "仓库将对所有人可见，源代码、Issues 与 Releases 都会被公开检索到。"
    RepoManageAction.PRIVATE -> "仓库仅你与协作者可见，原有 star、fork 与外链访问会受影响。"
    RepoManageAction.DELETE -> "仓库、代码、Issues、PR、Releases 与 Star 将被永久删除，GitHub 不提供应用内撤销。"
}

private fun RepoManageAction.hint(): String = when (this) {
    RepoManageAction.PUBLIC -> "需要令牌具备 repo 权限；确认后立即调用 GitHub API。"
    RepoManageAction.PRIVATE -> "需要令牌具备 repo 权限；确认后立即调用 GitHub API。"
    RepoManageAction.DELETE -> "需要令牌具备 delete_repo 权限；请手动输入仓库名完成二次验证。"
}

/** 第一层：仓库管理菜单，一个分组框内三行 + 底部统一取消格。 */
@Composable
fun RepoManageSheet(repo: Repo, onDismiss: () -> Unit,
                    onAction: (RepoManageAction) -> Unit) {
    AppSheet(
        title = repo.name,
        onDismiss = onDismiss,
        bottomBar = {
            SheetActionRow(listOf(Triple("取消", M3EIconGlyph.CLOSE, onDismiss)))
        }) {
        Text("仓库管理 · ${repo.fullName} · 当前${if (repo.private) "私密" else "公开"}",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
        Spacer(Modifier.height(12.dp))
        ShellGroup {
            RepoManageAction.entries.forEachIndexed { i, a ->
                if (i > 0) ShellGroupDivider()
                ShellListRow(title = a.label,
                    subtitle = when (a) {
                        RepoManageAction.PUBLIC -> "任何人都可查看与克隆"
                        RepoManageAction.PRIVATE -> "仅你与协作者可见"
                        RepoManageAction.DELETE -> "不可撤销的高危操作"
                    },
                    glyph = a.glyph,
                    onClick = { onAction(a) })
            }
        }
        Spacer(Modifier.height(12.dp))
        Text("选择后会弹出二次验证确认；删除仓库还需手动输入仓库名。",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
    }
}

/**
 * 第二层：二次验证确认弹窗。
 * 改可见性需再点一次确认；删除必须输入完整仓库名才解锁确认按钮。
 */
@Composable
fun RepoConfirmSheet(repo: Repo, action: RepoManageAction,
                     onDismiss: () -> Unit, onConfirmed: () -> Unit) {
    var typed by remember(repo.fullName, action) { mutableStateOf("") }
    val needName = action == RepoManageAction.DELETE
    val ok = !needName || typed.trim() == repo.name

    AppSheet(
        title = "二次验证 · ${action.label}",
        onDismiss = onDismiss,
        bottomBar = {
            SheetActionRow(
                listOf(
                    Triple("取消", M3EIconGlyph.CLOSE, onDismiss),
                    Triple(action.confirmLabel(), action.glyph) { if (ok) onConfirmed() }
                ),
                enabled = { i -> i == 0 || ok })
        }) {
        ShellGroup {
            ShellListRow("目标仓库", subtitle = repo.fullName,
                glyph = M3EIconGlyph.FOLDER)
            ShellGroupDivider()
            ShellListRow("即将执行", subtitle = action.label, glyph = action.glyph)
            ShellGroupDivider()
            ShellListRow("风险说明", subtitle = action.risk(),
                glyph = M3EIconGlyph.INFO)
        }
        Spacer(Modifier.height(14.dp))
        Text(action.hint(), style = MaterialTheme.typography.bodySmall,
            color = if (needName) MaterialTheme.colorScheme.error
                else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
        if (needName) {
            Spacer(Modifier.height(12.dp))
            Text("请输入仓库名 ${repo.name} 以解锁确认",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f))
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = typed,
                onValueChange = { typed = it },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                label = { Text("仓库名") },
                modifier = Modifier.fillMaxWidth())
        }
        Spacer(Modifier.height(12.dp))
        Text("此操作会立即调用 GitHub API，请在确认前核对仓库名。",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f))
    }
}
