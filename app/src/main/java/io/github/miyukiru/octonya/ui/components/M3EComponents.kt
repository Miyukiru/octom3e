package io.github.miyukiru.octonya.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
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

/** 统一分组卡：标题行（图标 + 标题 + 说明）与内容之间留固定节奏，避免页面元素散乱堆叠。 */
@Composable
fun SectionCard(title: String, modifier: Modifier = Modifier, glyph: M3EIconGlyph? = null,
                caption: String? = null, content: @Composable () -> Unit) {
    M3EHeroCard(modifier.fillMaxWidth()) {
        Column(Modifier.padding(horizontal = 18.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (glyph != null) {
                    M3EIcon(glyph, size = M3EIconSize.LABEL,
                        tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.size(10.dp))
                }
                Text(title, style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface)
            }
            if (caption != null) Text(caption, style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f))
            content()
        }
    }
}

/** 统一页头：大标题 + 副标题 + 主色短条，页面层级一眼可读。 */
@Composable
fun PageHeader(title: String, subtitle: String? = null, modifier: Modifier = Modifier) {
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { shown = true }
    val a by animateFloatAsState(if (shown) 1f else 0f, spring(stiffness = 260f), label = "header")
    Column(modifier.graphicsLayer { alpha = a; translationY = (1f - a) * 24f }) {
        Box(Modifier.size(width = 36.dp, height = 4.dp).clip(MaterialTheme.shapes.full)
            .background(MaterialTheme.colorScheme.primary))
        Spacer(Modifier.height(12.dp))
        Text(title, style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground)
        if (subtitle != null) {
            Spacer(Modifier.height(4.dp))
            Text(subtitle, style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
        }
    }
}

@Composable
fun M3EEmptyState(glyph: M3EIconGlyph, title: String, caption: String? = null,
                  modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth().padding(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        M3EIcon(glyph, size = M3EIconSize.HERO,
            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f))
        Text(title, style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface)
        caption?.let { Text(it, style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)) }
    }
}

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

@Composable fun M3EChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val scale by animateFloatAsState(if (selected) 1.04f else 1f,
        spring(stiffness = 420f), label = "chip")
    FilterChip(selected = selected, onClick = onClick,
        modifier = Modifier.scale(scale), shape = MaterialTheme.shapes.small,
        label = { Text(label, style = MaterialTheme.typography.labelMedium) },
        colors = FilterChipDefaults.filterChipColors())
}

/** 列表项进场：spring 驱动的渐显 + 轻微上移，替代生硬的瞬间出现。 */
@Composable
fun M3ERow(modifier: Modifier = Modifier, headline: @Composable () -> Unit,
           supporting: @Composable () -> Unit = {}, leading: @Composable () -> Unit = {},
           trailing: @Composable () -> Unit = {}, onClick: () -> Unit = {}) {
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { shown = true }
    val a by animateFloatAsState(if (shown) 1f else 0f, spring(stiffness = 300f), label = "row")
    Surface(modifier = modifier.graphicsLayer { alpha = a; translationY = (1f - a) * 18f },
        shape = MaterialTheme.shapes.extraSmall, color = Color.Transparent, onClick = onClick) {
        ListItem(headlineContent = headline, supportingContent = supporting,
            leadingContent = leading, trailingContent = trailing)
    }
}

/** 悬浮底栏：整块 pill 浮于内容之上，四角 large，符合 §3.2 的 tray 语义但完全悬浮。 */
@Composable
fun M3EFloatingBar(modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) =
    Surface(modifier = modifier, shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainer,
        shadowElevation = 12.dp, tonalElevation = 4.dp,
        content = { Row(verticalAlignment = Alignment.CenterVertically, content = content) })

@Composable fun M3ENavigationBar(modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) =
    Surface(modifier = modifier, shape = MaterialTheme.shapes.navigationTray,
        color = MaterialTheme.colorScheme.surfaceContainer) {
        androidx.compose.material3.NavigationBar(containerColor = Color.Transparent, content = content)
    }

@Composable fun M3EFab(onClick: () -> Unit, glyph: M3EIconGlyph, modifier: Modifier = Modifier) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.9f else 1f,
        spring(stiffness = 400f), label = "fab")
    FloatingActionButton(onClick = onClick, modifier = modifier.scale(scale),
        interactionSource = interaction, shape = MaterialTheme.shapes.full,
        containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary) {
        M3EIcon(glyph, size = M3EIconSize.NAV) }
}

/** 按压时弹簧收缩，松手回弹；不再是一成不变的静态按钮。 */
@Composable fun M3EPillButton(onClick: () -> Unit, label: String, modifier: Modifier = Modifier,
                              filled: Boolean = true) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.94f else 1f,
        spring(stiffness = 420f), label = "button")
    if (filled) {
        Button(onClick = onClick, modifier = modifier.scale(scale),
            interactionSource = interaction, shape = MaterialTheme.shapes.full) {
            Text(label, style = MaterialTheme.typography.labelMedium) }
    } else {
        androidx.compose.material3.OutlinedButton(onClick = onClick, modifier = modifier.scale(scale),
            interactionSource = interaction, shape = MaterialTheme.shapes.full) {
            Text(label, style = MaterialTheme.typography.labelMedium) }
    }
}

@Composable fun M3EPillProgress(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxWidth().height(6.dp).clip(MaterialTheme.shapes.full)
        .background(MaterialTheme.colorScheme.surfaceContainer)) {
        Box(Modifier.size(width = 64.dp, height = 6.dp).clip(MaterialTheme.shapes.full)
            .background(MaterialTheme.colorScheme.primary))
    }
}

@Composable fun M3ESnackbar(message: String, modifier: Modifier = Modifier) =
    Snackbar(modifier = modifier, shape = MaterialTheme.shapes.extraSmall,
        containerColor = MaterialTheme.colorScheme.inverseSurface,
        contentColor = MaterialTheme.colorScheme.background) { Text(message) }
