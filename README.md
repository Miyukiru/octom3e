# OctoM3E

一个按 `M3E_DESIGN_SPEC.md`（Material 3 Expressive）实现的第三方 GitHub Android 客户端。
包名：`io.github.miyukiru.octom3e`（`io.github.<GitHub 用户名小写>.<项目名小写>`）。

## 功能（MVP）

- 使用 Personal Access Token 登录，令牌存于本机 DataStore
- 个人资料、我的仓库列表、仓库详情（开放 Issue / README 纯文本）
- 仓库搜索
- Catppuccin Mocha / Dracula 双主题运行时切换

## 云端构建

本仓库**不提交 `gradle-wrapper.jar`**。GitHub Actions（`.github/workflows/build.yml`）在
`ubuntu-latest` 上装 JDK 17、Gradle 8.7 与 Android SDK 34，现场生成 wrapper 后执行
`./gradlew assembleDebug`，产物通过 `upload-artifact` 以 `octom3e-debug-apk` 上传。

触发方式：`push` 到 main、PR、或手动 `workflow_dispatch`。

技术栈：Kotlin 1.9.24 / AGP 8.5.2 / Compose BOM 2024.06.00 / Material3 /
Retrofit + Gson / DataStore / Navigation Compose / Coil。

## 规范落实情况

| 规范 | 落地位置 |
| :--- | :--- |
| §1.1 严格 token | 只有 `theme/ColorTokens.kt` 含 `Color(0xFF...)`；组件一律 `MaterialTheme.colorScheme.*` / `MaterialTheme.shapes.*` |
| §1.2 / §3.1 形状令牌 | `theme/ShapeTokens.kt` 是唯一定义圆角数值的地方 |
| §1.3 主题无关组件 | 组件不引用主题名；图标字形差异由 `LocalM3EIconFont` 注入 |
| §3.2 形状映射表 | `ui/components/M3EComponents.kt` 集中封装：FAB=full、Card=large、TextField=small、Chip=small、NavigationBar=navigationTray、ListItem=extraSmall、Dialog=medium、Snackbar=extraSmall、Progress=full |
| §4.2 排版覆盖 | `theme/TypeTokens.kt`：headlineLarge 36sp、headlineMedium 30sp、titleLarge 24sp/600、bodyMedium 14sp/500、labelMedium 12sp/0.5sp |
| §5.1 / §5.2 | `theme/ThemeProvider.kt`：CompositionLocal + Crossfade(spring(300))；主题存 DataStore，切换不重启 Activity |
| §6 可变字体图标 | `res/font/ms_rounded_var.ttf` / `ms_outlined_var.ttf`：官方 Material Symbols 可变字体子集，仅含 34 个用到的字形、保留 FILL/GRAD/opsz/wght 四轴；`M3EIcon` 用 `animateFloatAsState` + `spring` 过渡 weight/fill |
| §7 清单 | 无 raw hex 外泄、无随意半径、无 `tween(linear)`、Dracula primary 为 Purple、Catppuccin 层级不反转 |

## 规范与实测/API 的三处冲突（已在代码注释标明）

1. **Dracula outline 对比度**：§2.2 要求 outline 在 surface 上 ≥3:1，但 `#6272a4` on
   `#44475a` 实测 **1.94:1**。按该节的 Fallback Action 在令牌层提亮为 `#a2aad0`（4.01:1），
   组件零改动。其余组合均达标（Catppuccin onPrimary/primary 9.23:1、Dracula 5.90:1）。
2. **Dracula Green 警告**：§2.2 称 `#50fa7b` 在深色背景正文不合格，实测在
   background 为 **10.38:1**、surface 为 **6.67:1**，均通过 4.5:1。代码仍按 §7 保持
   primary = Purple，Green 未进入配色。
3. **`spring(stiffness=300, damping=25)`**：Compose 的 `spring` 没有 `damping` 参数
   （只有 `dampingRatio` 与 `stiffness`），取 `stiffness=300f`、默认 `dampingRatio=1f`，
   严格不用 `tween(linear)`。

另有两处 API 限制的等价实现：`Shapes` 只有 5 个字段，`full` 与 `navigationTray` 以扩展属性提供；
Material3 1.2 的 `LinearProgressIndicator` 无 `shape` 参数，改为自绘 `clip(shapes.full)` 的 pill 进度条。
§4.1 的 Geist / Inter / JetBrains Mono 可变字体未打包，`TypeTokens.kt` 预留了三个 `FontFamily` 常量，
放入 `res/font/` 后替换即可，组件侧无需改动。

## 令牌安全

- 令牌只写入本机 `DataStore`，不进代码、不进 CI、不进日志；OkHttp interceptor 以
  `Authorization: Bearer` 发送。
- 建议使用**最小权限 + 有限期**的 fine-grained PAT（如只读仓库与用户信息）。
- 当前为明文存储，生产版应改为 Android Keystore / EncryptedSharedPreferences。
- 若某枚令牌曾在聊天、日志或终端里出现过，按已泄露处理，立即 revoke 并重新生成。

## 后续可做

OAuth Device Flow 登录、代码/提交/PR 浏览、通知、Markdown 渲染、
§4.2 的 "more expressive" 派生 Shapes（headline +10% / 半径 +20%）、Release 签名配置。
