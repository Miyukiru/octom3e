---

# Material 3 Expressive (M3E) Android Technical Design Specification
**Version**: 1.0 | **Target**: AI-Assisted Development | **Themes**: Catppuccin Mocha / Dracula

## 1. Core Architecture Principles

### 1.1 Strict Token Enforcement
-   **NEVER** use raw hex values (`#cba6f7`) in UI components.
-   **ALWAYS** access colors via `MaterialTheme.colorScheme.*`.
-   **ALWAYS** access shapes via `MaterialTheme.shapes.*`.
-   Raw values are ONLY permitted inside the `Theme.kt` definition file.

### 1.2 Expressive ≠ Arbitrary
-   "Expressive" means **intentional emotion**, not random styling.
-   Large radii = friendly/playful. Small radii = utilitarian/dense.
-   Every shape decision must map to Section 3 Shape System.

### 1.3 Theme Agnostic Components
-   UI components must be **color-blind**. They respond to semantic tokens, never theme names.
-   Switching between Catppuccin and Dracula requires ZERO component code changes.

---

## 2. Color System & Token Mapping

### 2.1 Semantic Color Palette Definition

```kotlin
// ColorTokens.kt - SINGLE SOURCE OF TRUTH
data class M3EColorTokens(
    val background: Color,
    val surface: Color,
    val surfaceContainer: Color,
    val primary: Color,
    val secondary: Color,
    val tertiary: Color,
    val error: Color,
    val onPrimary: Color,
    val outline: Color,
    val inverseSurface: Color
)

val CatppuccinMocha = M3EColorTokens(
    background = Color(0xFF1e1e2e),
    surface = Color(0xFF181825),
    surfaceContainer = Color(0xFF11111b),
    primary = Color(0xFFcba6f7),      // Mauve
    secondary = Color(0xFFb4befe),    // Lavender
    tertiary = Color(0xFF94e2d5),     // Teal
    error = Color(0xFFf38ba8),        // Red
    onPrimary = Color(0xFF11111b),    // Crust
    outline = Color(0xFF6c7086),      // Overlay0
    inverseSurface = Color(0xFFcdd6f4) // Text
)

val Dracula = M3EColorTokens(
    background = Color(0xFF282a36),
    surface = Color(0xFF44475a),
    surfaceContainer = Color(0xFF44475a).copy(alpha = 0.6f),
    primary = Color(0xFFbd93f9),      // Purple
    secondary = Color(0xFFff79c6),    // Pink
    tertiary = Color(0xFF8be9fd),     // Cyan
    error = Color(0xFFff5555),        // Red
    onPrimary = Color(0xFF282a36),    // Background
    outline = Color(0xFF6272a4),      // Comment
    inverseSurface = Color(0xFFf8f8f2) // Foreground
)
```

### 2.2 Contrast Safety Rules (AI MUST VERIFY)
| Scenario | Minimum Ratio | Fallback Action |
| :--- | :--- | :--- |
| Body text on background/surface | 4.5:1 | Switch to `onSurface` / `onBackground` |
| Label/Button text on primary | 4.5:1 | Use `onPrimary` token, NEVER white/black hardcoded |
| Decorative large text (>18sp bold) | 3:1 | Acceptable for headlines only |
| Outline/border on surface | 3:1 | Increase alpha if fails |

> ⚠️ **Dracula Warning**: Dracula Green (#50fa7b) FAILS contrast on dark backgrounds for body text. RESERVED for code/success states only. Primary MUST be Purple.

---

## 3. Shape System (Expressive Radii)

### 3.1 Shape Tokens Definition

```kotlin
// ShapeTokens.kt
val M3EShapes = Shapes(
    extraSmall = RoundedCornerShape(12.dp),   // Menu items, list rows
    small = RoundedCornerShape(16.dp),        // Chips, text fields
    medium = RoundedCornerShape(24.dp),       // Cards, dialogs
    large = RoundedCornerShape(28.dp),        // Bottom sheets, expressive containers
    extraLarge = RoundedCornerShape(32.dp),   // Hero cards, featured content
    full = RoundedCornerShape(percent = 50)   // FABs, pills, sliders, icon buttons
)
```

### 3.2 Component-to-Shape Mapping (MANDATORY)
| Component | Shape Token | Notes |
| :--- | :--- | :--- |
| FloatingActionButton | `full` | Always pill-shaped in M3E |
| Card / ElevatedCard | `medium` or `large` | Use `large` for hero/featured cards |
| TextField / OutlinedTextField | `small` | Consistent input affordance |
| FilterChip / AssistChip | `small` | Pill-like but not fully round |
| NavigationBar | Top: `large`, Bottom: `0.dp` | Tray aesthetic |
| ListItem | `extraSmall` | Dense information, minimal rounding |
| Slider / LinearProgressIndicator | `full` | Track AND thumb both pill |
| Dialog / AlertDialog | `medium` | Softer than M2's 28dp default |
| Snackbar | `extraSmall` | Utility element, not expressive focal point |

> 🚫 **FORBIDDEN**: Arbitrary radii (4dp, 6dp, 10dp, 14dp, etc.). ALL radii must reference `M3EShapes` tokens.

---

## 4. Typography Scale (Expressive Adjustments)

### 4.1 Font Selection
| Role | Catppuccin | Dracula | Variable Axes |
| :--- | :--- | :--- | :--- |
| Display / Headline | Geist / Inter | JetBrains Mono | `wght` 400→700 |
| Body / Label | Inter | Inter / Roboto | `wght` 400→500 |
| Code / Monospace | JetBrains Mono | JetBrains Mono | N/A |

### 4.2 Type Scale Overrides (vs Standard M3)
| Token | Standard M3 | M3E Override | Rationale |
| :--- | :--- | :--- | :--- |
| headlineLarge | 32sp | **36sp**, lineHeight=1.1 | More emotional impact |
| headlineMedium | 28sp | **30sp**, lineHeight=1.15 | Balanced hierarchy |
| titleLarge | 22sp | **24sp**, weight=600 | Stronger section headers |
| bodyMedium | 14sp | **14sp**, weight=**500** | Dark bg readability boost |
| labelMedium | 12sp | **12sp**, tracking=0.5sp, uppercase | Chip/button precision |

> 💡 **AI Rule**: When user says "more expressive", increase headline sizes by +10% and corner radii by +20%. NEVER change color palette or font family.

---

## 5. Self-Built Theme Provider Implementation

### 5.1 CompositionLocal Setup

```kotlin
// ThemeProvider.kt
val LocalM3EColors = compositionLocalOf<M3EColorTokens> { error("No M3E colors provided") }
val LocalM3EShapes = compositionLocalOf<Shapes> { error("No M3E shapes provided") }

@Composable
fun M3ETheme(
    theme: M3EThemeType = M3EThemeType.CATPPUCCIN_MOCHA,
    content: @Composable () -> Unit
) {
    val colors = when (theme) {
        M3EThemeType.CATPPUCCIN_MOCHA -> CatppuccinMocha
        M3EThemeType.DRACULA -> Dracula
    }

    CompositionLocalProvider(
        LocalM3EColors provides colors,
        LocalM3EShapes provides M3EShapes
    ) {
        MaterialTheme(
            colorScheme = mapToMaterialColorScheme(colors),
            shapes = M3EShapes,
            typography = M3ETypography,
            content = content
        )
    }
}

enum class M3EThemeType { CATPPUCCIN_MOCHA, DRACULA }
```

### 5.2 Runtime Theme Switching Contract
-   Theme state MUST be persisted via DataStore/Preferences.
-   Theme change triggers **recomposition only at ThemeProvider level**, not full activity restart.
-   Animated theme transition: `crossfade(spring(stiffness=300, damping=25))` over 300ms max.

---

## 6. Material Symbols Integration

### 6.1 Icon Style Rules
| Theme | Style | Weight | Fill | Grade |
| :--- | :--- | :--- | :--- | :--- |
| Catppuccin | Rounded | 400 | 0 | 0 |
| Dracula | Outlined | 400 | 0 | 0 |
| Active/Selected State | Same style | **700** | **1** | 0 |

### 6.2 Usage Constraints
-   **ALWAYS** use variable font icons (`material-symbols-rounded-variable`).
-   Size tokens: `16dp` (inline), `20dp` (label), `24dp` (nav/button), `32dp` (hero).
-   Tint: ALWAYS `MaterialTheme.colorScheme.onSurface` or semantic variant. NEVER hardcoded white.
-   Animation: Icon weight/fill transitions MUST use `animateFloatAsState` with spring physics.

---

## 7. AI Development Checklist (Pre-Commit Validation)

Before generating or accepting any UI code, verify:

- [ ] No raw hex/color literals outside `ColorTokens.kt`
- [ ] All corner radii reference `M3EShapes` tokens
- [ ] Text on colored backgrounds passes WCAG AA contrast check
- [ ] Icons use variable font with correct style per active theme
- [ ] Animations use `spring()`, never `tween(linear)`
- [ ] New components added to Section 3.2 mapping table
- [ ] Theme switch requires zero component modifications
- [ ] Dracula primary is Purple, NOT Green
- [ ] Catppuccin surface hierarchy: Base > Mantle > Crust (never reversed)

---

## 8. Anti-Patterns (REJECT THESE)

| ❌ Wrong | ✅ Correct | Reason |
| :--- | :--- | :--- |
| `Color(0xFFcba6f7)` | `MaterialTheme.colorScheme.primary` | Breaks theme switching |
| `RoundedCornerShape(8.dp)` | `MaterialTheme.shapes.extraSmall` | Violates M3E shape system |
| `tween(durationMillis = 300)` | `spring(stiffness = 300, damping = 25)` | Linear ≠ Expressive |
| White text on primary | `MaterialTheme.colorScheme.onPrimary` | Contrast failure risk |
| Global radius override | Per-component shape token | Destroys semantic hierarchy |
| Dracula green as primary | Dracula purple as primary | Accessibility violation |

---

 `.cursorrules`：
```
Always read and strictly follow M3E_DESIGN_SPEC.md before generating any UI code.
```