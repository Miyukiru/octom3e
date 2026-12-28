package io.github.miyukiru.octom3e.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import io.github.miyukiru.octom3e.data.MainViewModel
import io.github.miyukiru.octom3e.ui.components.M3EFeaturedContainer
import io.github.miyukiru.octom3e.ui.components.M3EIcon
import io.github.miyukiru.octom3e.ui.components.M3EIconGlyph
import io.github.miyukiru.octom3e.ui.components.M3EIconSize
import io.github.miyukiru.octom3e.ui.components.M3EPillButton
import io.github.miyukiru.octom3e.ui.components.M3ESearchField
import io.github.miyukiru.octom3e.ui.components.M3ESnackbar

@Composable
fun LoginScreen(vm: MainViewModel, error: String?) {
    var token by remember { mutableStateOf("") }
    var visible by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // §3.1 extraLarge = featured content
        M3EFeaturedContainer(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(24.dp)) {
                M3EIcon(
                    M3EIconGlyph.ACCOUNT_CIRCLE,
                    size = M3EIconSize.HERO,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    "OctoM3E",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "一个 Material 3 Expressive 的 GitHub 客户端",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Spacer(Modifier.height(28.dp))

        M3ESearchField(
            value = token,
            onValueChange = { token = it },
            placeholder = "粘贴 GitHub Personal Access Token",
            modifier = Modifier.fillMaxWidth(),
            leadingGlyph = M3EIconGlyph.LOGIN,
            visualTransformation = if (visible) VisualTransformation.None
            else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { visible = !visible }) {
                    M3EIcon(
                        if (visible) M3EIconGlyph.VISIBILITY_OFF else M3EIconGlyph.VISIBILITY,
                        size = M3EIconSize.LABEL
                    )
                }
            }
        )

        Spacer(Modifier.height(16.dp))
        M3EPillButton(
            onClick = { vm.login(token) },
            label = "登录",
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(16.dp))
        Text(
            "建议只授予 repo / read:user 等最小权限，令牌仅保存在本机 DataStore。",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        if (error != null) {
            Spacer(Modifier.height(12.dp))
            M3ESnackbar(error)
        }
    }
}
