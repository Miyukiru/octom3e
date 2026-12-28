package io.github.miyukiru.octom3e.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.miyukiru.octom3e.data.MainViewModel
import io.github.miyukiru.octom3e.data.UiState
import io.github.miyukiru.octom3e.theme.M3EThemeType
import io.github.miyukiru.octom3e.ui.components.M3EDialog
import io.github.miyukiru.octom3e.ui.components.M3EFilterChip
import io.github.miyukiru.octom3e.ui.components.M3EHeroCard
import io.github.miyukiru.octom3e.ui.components.M3EPillButton

@Composable
fun SettingsScreen(state: UiState, vm: MainViewModel) {
    var confirmLogout by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "设置",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )

        // §3.2：Card = large for hero/featured
        M3EHeroCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    "外观主题",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    M3EFilterChip(
                        label = "Catppuccin Mocha",
                        selected = state.theme == M3EThemeType.CATPPUCCIN_MOCHA,
                        onClick = { vm.setTheme(M3EThemeType.CATPPUCCIN_MOCHA) }
                    )
                    M3EFilterChip(
                        label = "Dracula",
                        selected = state.theme == M3EThemeType.DRACULA,
                        onClick = { vm.setTheme(M3EThemeType.DRACULA) }
                    )
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    "切换只重组 ThemeProvider，不重启页面；图标字形随主题在 Rounded / Outlined 间切换。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        M3EHeroCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    "账号",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "@${state.user?.login ?: "未加载"}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(12.dp))
                M3EPillButton(onClick = { confirmLogout = true }, label = "退出登录")
            }
        }
    }

    if (confirmLogout) {
        // §3.2：Dialog = medium
        M3EDialog(
            onDismiss = { confirmLogout = false },
            title = { Text("退出登录？") },
            text = { Text("本机保存的访问令牌将被清除。") },
            confirm = {
                M3EPillButton(
                    onClick = { confirmLogout = false; vm.logout() },
                    label = "确认"
                )
            }
        )
    }
}
