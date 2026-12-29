package io.github.miyukiru.octonya.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Snackbar
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import io.github.miyukiru.octonya.theme.full
import io.github.miyukiru.octonya.theme.navigationTray

/** §3.2 形状映射表的集中落地：本文件无任何圆角数值字面量。 */
@Composable fun M3EHeroCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) =
    Card(modifier = modifier, shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        content = { content() })

@Composable fun M3EFeaturedContainer(modifier: Modifier = Modifier, content: @Composable () -> Unit) =
    Surface(modifier = modifier, shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainer, content = content)

@Composable fun M3EDialog(onDismiss: () -> Unit, title: @Composable () -> Unit,
                          text: @Composable () -> Unit, confirm: @Composable () -> Unit) =
    AlertDialog(onDismissRequest = onDismiss, shape = MaterialTheme.shapes.medium,
        title = title, text = text, confirmButton = confirm)

@Composable
fun M3EField(value: String, onValueChange: (String) -> Unit, placeholder: String,
             modifier: Modifier = Modifier, leadingGlyph: M3EIconGlyph? = null,
             visualTransformation: VisualTransformation = VisualTransformation.None,
             trailingIcon: @Composable (() -> Unit)? = null) =
    OutlinedTextField(value = value, onValueChange = onValueChange, modifier = modifier,
        shape = MaterialTheme.shapes.small, singleLine = true, placeholder = { Text(placeholder) },
        visualTransformation = visualTransformation, trailingIcon = trailingIcon,
        leadingIcon = leadingGlyph?.let { { M3EIcon(it, size = M3EIconSize.LABEL) } })

@Composable fun M3EChip(label: String, selected: Boolean, onClick: () -> Unit) =
    FilterChip(selected = selected, onClick = onClick, shape = MaterialTheme.shapes.small,
        label = { Text(label.uppercase(), style = MaterialTheme.typography.labelMedium) },
        colors = FilterChipDefaults.filterChipColors())

@Composable
fun M3ERow(modifier: Modifier = Modifier, headline: @Composable () -> Unit,
           supporting: @Composable () -> Unit = {}, leading: @Composable () -> Unit = {},
           trailing: @Composable () -> Unit = {}, onClick: () -> Unit = {}) =
    Surface(modifier = modifier, shape = MaterialTheme.shapes.extraSmall,
        color = Color.Transparent, onClick = onClick) {
        ListItem(headlineContent = headline, supportingContent = supporting,
            leadingContent = leading, trailingContent = trailing)
    }

/** 悬浮底栏：整块 pill 浮于内容之上，四角 large，符合 §3.2 的 tray 语义但完全悬浮。 */
@Composable
fun M3EFloatingBar(modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) =
    Surface(modifier = modifier, shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainer,
        shadowElevation = 8.dp, tonalElevation = 3.dp,
        content = { androidx.compose.foundation.layout.Row(content = content) })

@Composable fun M3ENavigationBar(modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) =
    Surface(modifier = modifier, shape = MaterialTheme.shapes.navigationTray,
        color = MaterialTheme.colorScheme.surfaceContainer) {
        androidx.compose.material3.NavigationBar(containerColor = Color.Transparent, content = content)
    }

@Composable fun M3EFab(onClick: () -> Unit, glyph: M3EIconGlyph, modifier: Modifier = Modifier) =
    FloatingActionButton(onClick = onClick, modifier = modifier, shape = MaterialTheme.shapes.full,
        containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary) {
        M3EIcon(glyph, size = M3EIconSize.NAV) }

@Composable fun M3EPillButton(onClick: () -> Unit, label: String, modifier: Modifier = Modifier) =
    Button(onClick = onClick, modifier = modifier, shape = MaterialTheme.shapes.full) {
        Text(label.uppercase(), style = MaterialTheme.typography.labelMedium) }

@Composable fun M3EPillProgress(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxWidth().height(8.dp).clip(MaterialTheme.shapes.full)
        .background(MaterialTheme.colorScheme.surfaceContainer)) {
        Box(Modifier.size(width = 64.dp, height = 8.dp).clip(MaterialTheme.shapes.full)
            .background(MaterialTheme.colorScheme.primary))
    }
}

@Composable fun M3ESnackbar(message: String, modifier: Modifier = Modifier) =
    Snackbar(modifier = modifier, shape = MaterialTheme.shapes.extraSmall,
        containerColor = MaterialTheme.colorScheme.inverseSurface,
        contentColor = MaterialTheme.colorScheme.background) { Text(message) }
