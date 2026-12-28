package io.github.miyukiru.octom3e.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.RowScope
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
import androidx.compose.material3.NavigationBar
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
import io.github.miyukiru.octom3e.theme.full
import io.github.miyukiru.octom3e.theme.navigationTray

/**
 * §3.2 Component-to-Shape Mapping (MANDATORY) 的集中落地。
 * 本文件没有任何圆角数值字面量，全部来自 MaterialTheme.shapes.*。
 */

@Composable
fun M3EHeroCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    // §3.2：Card 用 medium/large，hero/featured 用 large
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        content = { content() }
    )
}

@Composable
fun M3EFeaturedContainer(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    // §3.1：extraLarge = Hero cards, featured content
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainer,
        content = content
    )
}

@Composable
fun M3EDialog(
    onDismiss: () -> Unit,
    title: @Composable () -> Unit,
    text: @Composable () -> Unit,
    confirm: @Composable () -> Unit
) {
    // §3.2：Dialog / AlertDialog = medium
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.medium,
        title = title,
        text = text,
        confirmButton = confirm
    )
}

@Composable
fun M3ESearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    leadingGlyph: M3EIconGlyph? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingIcon: @Composable (() -> Unit)? = null
) {
    // §3.2：TextField / OutlinedTextField = small
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        singleLine = true,
        placeholder = { Text(placeholder) },
        visualTransformation = visualTransformation,
        trailingIcon = trailingIcon,
        leadingIcon = leadingGlyph?.let {
            { M3EIcon(it, size = M3EIconSize.LABEL) }
        }
    )
}

@Composable
fun M3EFilterChip(label: String, selected: Boolean, onClick: () -> Unit) {
    // §3.2：FilterChip / AssistChip = small（pill-like 但不全圆）
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label.uppercase(), style = MaterialTheme.typography.labelMedium) },
        shape = MaterialTheme.shapes.small,
        colors = FilterChipDefaults.filterChipColors()
    )
}

@Composable
fun M3ERepoRow(
    modifier: Modifier = Modifier,
    headline: @Composable () -> Unit,
    supporting: @Composable () -> Unit,
    leading: @Composable () -> Unit,
    trailing: @Composable () -> Unit = {},
    onClick: () -> Unit
) {
    // §3.2：ListItem = extraSmall（dense information, minimal rounding）
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.extraSmall,
        color = Color.Transparent,
        onClick = onClick,
        content = {
            ListItem(
                headlineContent = headline,
                supportingContent = supporting,
                leadingContent = leading,
                trailingContent = trailing
            )
        }
    )
}

@Composable
fun M3ENavigationBar(modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) {
    // §3.2：NavigationBar 顶角 large、底角 0dp（tray aesthetic）
    // NavigationBarItem 是 RowScope 的扩展函数，因此必须把 RowScope 透传给调用方。
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.navigationTray,
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        NavigationBar(
            containerColor = Color.Transparent,
            content = content
        )
    }
}

@Composable
fun M3EFab(onClick: () -> Unit, glyph: M3EIconGlyph) {
    // §3.2：FloatingActionButton = full，M3E 中恒为 pill
    FloatingActionButton(
        onClick = onClick,
        shape = MaterialTheme.shapes.full,
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary
    ) { M3EIcon(glyph, size = M3EIconSize.NAV) }
}

@Composable
fun M3EPillButton(onClick: () -> Unit, label: String, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick,
        modifier = modifier,
        shape = MaterialTheme.shapes.full   // §3.1 full 同时用于 pills
    ) { Text(label.uppercase(), style = MaterialTheme.typography.labelMedium) }
}

@Composable
fun M3EPillProgress(modifier: Modifier = Modifier) {
    // §3.2：Slider / LinearProgressIndicator = full，track 与 thumb 皆 pill。
    // Material3 1.2 的 LinearProgressIndicator 无 shape 参数，改为自绘并 clip(full)。
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(MaterialTheme.shapes.full)
            .background(MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Box(
            modifier = Modifier
                .size(width = 64.dp, height = 8.dp)
                .clip(MaterialTheme.shapes.full)
                .background(MaterialTheme.colorScheme.primary)
        )
    }
}

@Composable
fun M3ESnackbar(message: String, modifier: Modifier = Modifier) {
    // §3.2：Snackbar = extraSmall（utility element，不做 expressive 焦点）
    Snackbar(
        modifier = modifier,
        shape = MaterialTheme.shapes.extraSmall,
        containerColor = MaterialTheme.colorScheme.inverseSurface,
        contentColor = MaterialTheme.colorScheme.background
    ) { Text(message) }
}
