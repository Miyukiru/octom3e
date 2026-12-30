# OctoNya

按 `M3E_DESIGN_SPEC.md`（Material 3 Expressive）实现的第三方 GitHub Android 客户端。
包名 `io.github.miyukiru.octonya`，默认启动图标为用户提供的第 4 个图标（章鱼猫），四角白边已抠为透明。

## 功能

**登录**：PAT 令牌登录；OAuth Device Flow（填写 OAuth App 的 Client ID → 展示 user_code 与验证页 → 自动轮询换取 access_token）。

**浏览**：个人资料与我的仓库、仓库搜索、通知、仓库详情（README Markdown 渲染、Issues）。
仓库详情分 6 个标签：概览 / 代码 / 提交 / PR / Releases / Issues。
- 代码：Git Tree 递归文件树，目录逐级浏览；文件预览用 **语法高亮 + JetBrains Mono 等宽字体**，可下载、复制。
- 提交 / PR：点击进入 **diff 渲染**（+/−/@@ 分色，等宽字体）。
- Releases：asset、zip/tar 源码包下载，以及 main 分支源码包下载。
- 下载支持**镜像加速**：直连 / ghproxy.net / ghproxy.com / 自定义前缀。

**个人主页管理**：PATCH /user 修改名字、简介、公司、所在地、博客、X 用户名；头像因 GitHub 不开放上传 API，提供网页端设置入口。

**设置（主题切换优化）**：
- 6 套主题预设：Catppuccin Mocha / Dracula / Nord / Tokyo Night / GitHub Dark / Monokai Pro，外加**自定义主题**（主色/背景/表面/点缀 #RRGGBB）。
- **导入图片作为背景主题**（系统文件选择器 → 复制到应用私有目录，加 scrim 保证文字对比度）。
- **界面缩放** 80%–130%（重写 LocalDensity，布局与文字同步缩放，实时生效）。
- **§4.2 More Expressive** 派生：headline +10%、圆角 +20%（色板与字族不变）。
- **4 套代码语法高亮预设**：One Dark Pro / Tokyo Night / GitHub Theme / Monokai。
- **4 种软件图标预设**（activity-alias 运行时切换，默认第 4 个）。
- 下载镜像加速设置；关于软件 / 开源声明入口。

**悬浮底栏**：底部 pill 浮于内容之上，主页面共享；详情页隐藏以留出版面。

**关于声明弹窗**：参考 [Miyukiru/InkMark](https://github.com/Miyukiru/InkMark) 的结构，首次启动展示，设置页可随时查阅；含开源声明（禁止商用与倒卖、保留署名、免责声明）、开发者信息、隐私与数据、第三方组件致谢。

## 云端构建

GitHub Actions 在 ubuntu-latest 装 JDK 17 / Gradle 8.7 / Android SDK 34，现场生成 wrapper 后
`./gradlew assembleDebug`，APK 上传为 artifact 并同步到 `apk/octom3e-debug.apk`；构建日志写入 `ci-logs/build.log`。

## 规范落实与偏差

- §1.1 / §7：颜色字面量只在 `theme/ColorTokens.kt`；圆角数值只在 `theme/ShapeTokens.kt`；无 `tween(linear)`。
- §1.3：组件不判断主题名，图标字形由 `LocalM3EIconFont` 注入；语法配色由 `LocalSyntaxPalette` 注入。
- §3.2：形状映射集中在 `ui/components/M3EComponents.kt`；悬浮底栏用 `shapes.large`。
- §5.2：主题切换只重组 `M3ETheme` 的 Crossfade(spring(300))，不重启 Activity。
- §2.2 偏差：Dracula outline 实测 1.94:1 不达标，已在令牌层提亮；Dracula Green 警告与实测（10.38:1 / 6.67:1）不符，代码仍按 §7 保持 primary=Purple。Compose `spring` 无 `damping` 参数，取 stiffness=300。
- §4.1：Geist/Inter 未打包，JetBrains Mono 静态字体已打包用于代码渲染。

## 令牌与隐私

令牌仅存本机 DataStore，不进代码、CI、日志或发行物；请求以 `Authorization: Bearer` 发送。
建议使用最小权限、有限期的令牌或 Device Flow。曾出现在对话中的令牌按已泄露处理，应及时 revoke。

## 图标说明（安装器 / 白边 / 名称）

- `<application>` 提供 `android:icon` 与 `android:roundIcon`，安装界面不再显示 Android 默认绿色机器人。
- 4 套图标均为 **adaptive-icon**（`mipmap-anydpi-v26`）：foreground 由原图内切圆裁切后铺满 108dp 画布（四角透明、无白边），background 采样原图边缘深色，桌面启动器只做 mask、不再额外加白色底板并把图案缩小。
- 低版本沿用同批圆形裁切的 `mipmap-*dpi` PNG。
- 4 个 activity-alias 的 label 统一为 `@string/app_name`（OctoNya），桌面不再显示中文别名。

## 调试日志与崩溃报告

- 启动检查点写入 Logcat（tag `OctoNya`）与 `filesDir/octonya_debug.log`：Application.onCreate → MainActivity.onCreate → setContent → ViewModel.init → settings 读取 → M3ETheme → LoginScreen。
- 全局 `Thread.setDefaultUncaughtExceptionHandler` 捕获崩溃，把设备信息、启动检查点与完整堆栈写入 `filesDir/crash_log.txt`；**下次启动自动弹出「上次启动崩溃报告」**，可一键复制或分享，无需 adb。
- 图标别名切换只在设置页由用户主动触发时执行，启动期不再调用 `setComponentEnabledSetting`。

### 崩溃诊断增强（原生层）

- 崩溃捕获写在 `OctoNyaApplication`，`MainActivity.onCreate` 在 `setContent` **之前**用平台 `AlertDialog` + 可选中 `TextView` 展示上次崩溃堆栈，提供「复制全文 / 分享 / 清除并继续」，完全不经过 Compose，即使 Compose 组合阶段崩溃也能拿到日志。
- 若存在崩溃记录，默认进入**安全模式页**（纯 Compose 文本，不加载图标字体、DataStore、主题），点「进入应用」才加载完整界面。
- 启动检查点覆盖到 `LoginScreen` / `AboutDialog` / `M3EIcon`（含字体资源 id），崩溃报告里能看到最后执行到的组件。
- 图标字体改为**静态实例化的 Material Symbols 子集**（Rounded / Outlined 各约 10KB），不再依赖 Android 可变字体 `FontVariation` 加载路径，规避部分 ROM 的 Typeface 解析异常；active 态仍用 spring 动画。

### 启动崩溃根因与修复（OPPO / Android 11 / sdk=30 实测）

崩溃报告显示 `ArrayIndexOutOfBoundsException: length=18; index=37` at `Color.getColorSpace-impl` ← `Color.copy` ← `customTokens`。
原因：`Color(ULong)` 接收的是 Compose **内部 64 位编码**（含 colorSpace 索引），把 `#RRGGBB` 直接塞进去会得到非法编码，`copy(alpha=)` 读取色彩空间时数组越界。
修复：令牌文件全部改用 `Color(color: Int)` 的 ARGB 构造（`0xAARRGGBB.toInt()`），`customTokens` 的字符串解析同步改为 Int 并保留兜底；语法高亮 4 套配色一并修正。

### 第二轮实测修复（OPPO / Android 11）

- **设置页点击闪退**：`painterResource(R.mipmap.ic_launcher_N)` 在 `mipmap-anydpi-v26` 下拿到 adaptive-icon XML，Compose 的 `painterResource` 不支持该类型并抛 `IllegalArgumentException`。改为专用的 `drawable-nodpi/ic_launcher_preview_N.png` 纯位图。
- **点击通知闪退**：Gson 经 Unsafe 构造 Kotlin data class，非空 String 字段实际可能为 null；`Subject.url` 为 null 时调用 `.replace` 触发 NPE。字段改为可空并在使用处 `orEmpty()`，同时重写通知 URL 映射与空值兜底。
- **日志刷屏 / 动画卡顿**：去掉组合期每帧写文件的调试打点（动画每帧重组会同步 IO），只保留启动关键检查点。
- **UI 与动画**：新增 `SectionCard` / `PageHeader` / `M3EEmptyState` 统一分组与页面层级；按钮按压弹簧缩放、选中 chip 弹性放大、列表项渐显上移、页面切换 `Crossfade(spring)`、导航图标弹性缩放；`M3EChip` / `M3EPillButton` 不再强制 `uppercase()`，中英混排更整齐。
- **README 渲染**：改为结构化块解析（`parseMarkdown` + `MarkdownView`），标题/列表/引用/代码块分别排版，代码块独立铺底并用等宽语法高亮，链接只显示文字不再把 URL 拼进正文。
- **头像与网页登录**：GitHub REST API 不提供头像上传接口，应用内无法修改头像；跳浏览器打开 `github.com/settings/profile` 需要**单独在浏览器登录 GitHub 网页账号**，App 的访问令牌不会同步到浏览器。设置页文案已明确说明。应用内登录仍支持 PAT 与 OAuth Device Flow 两种方式。

### 全面屏手势、浅色模式与内容渲染修复

- **全面屏手势**：API 29+ 将左右边缘上部划为 `systemGestureExclusionRects` 应用独占区（底部上滑回桌面不受影响）；Compose `BackHandler` 始终接管返回，顺序为「关弹窗 → 退路由栈 → 回主页 → 弹出退出确认」，侧滑不再一下退出应用。退出弹窗提供「确认退出 / 继续使用」。
- **浅色模式**：由暗色令牌派生 `lightTokens`，设置页新增「浅色模式」开关，`M3ETheme(light=)` 驱动 `lightColorScheme`。
- **链接搜索**：搜索框支持 `https://github.com/owner/repo`（含 tree/blob 子路径、.git）与 `owner/name` 直接打开仓库。
- **项目目录结构**：git/trees 递归结果里的目录项按 `type=tree` 判定，不再把 `app` 这类目录当文件打开并显示「二进制或无法解码的文件」。
- **Markdown 表格 / .md 渲染**：`parseMarkdown` 新增 `Table` 块（表头铺底、行间分隔、对齐、横向滚动），`MarkdownView` 渲染表格；文件预览页对 `.md` 提供「渲染预览 / 查看源码」切换。
- **diff 色块**：改为 `parseDiffLines` 逐行模型，`+` / `−` / `@@` 行整行铺红绿/紫底色块，不再只给文字上色。
- **UI 重构**：细描边玻璃卡片、1px hairline、分组卡统一节奏、固定高度按钮、按压弹簧与页面 Crossfade；收敛为简洁克制的大厂风格。参考 M3E-Skills（Material 3 Expressive 动效/形状/分组原则）与 prism_ui（iOS 风格玻璃质感、连续圆角、克制动效）的设计思路，以 Jetpack Compose 原生实现（prism_ui 为 Flutter 库，不直接引入）。

### 全面 UI 重构（弃用原模板）

- 新增 `ui/shell/` 壳层：`ShellTopBar`（56dp 紧凑单行）、`ShellGroup` / `ShellListRow` / `ShellSectionLabel`（分组列表范式）、`ShellDock`（248×56dp 居中缩小悬浮栏）、`ShellButton` / `ShellIconButton`（弹簧按压）、`AppSheet`（底部弹层）、`IdeEditor`（IDE 风格全屏编辑器）。主页、搜索、通知、设置、个人主页、仓库详情、关于声明全部改用新壳层，不再使用 PageHeader / SectionCard / M3EFloatingBar / 大 hero 卡 / 居中 AlertDialog 模板。
- **IDE 全屏预览**：代码预览与 diff 均改为标签栏 + 行号槽 + 语法高亮 + 状态栏；diff 的 `+`/`−`/`@@` 整行铺红绿/紫色块，多文件用顶部按钮切换；文件页不显示 Dock 且铺满整屏。
- **Markdown 表格 bug**：横向滚动 Column 内使用 `weight(1f)`/`fillMaxWidth()` 会导致列宽坍塌与表头错位，改为固定列宽 + 外层横向滚动；Release 说明也改走结构化 Markdown 渲染（原先是纯文本）。
- **Stars 收藏**：`GET /user/starred` 历史收藏列表页、仓库详情 Star 切换（`PUT`/`DELETE /user/starred/{owner}/{repo}`）、打开他人仓库时补查收藏状态，乐观更新失败回滚。
- **仓库分享**：顶栏与详情区通过系统分享面板发送 `owner/repo` + 链接。
- **Fork 复刻**：`POST /repos/{owner}/{repo}/forks`，成功后刷新仓库列表。
- **推送上传项目**：新建「发布项目」页 → `POST /user/repos` 建仓 → `PUT /repos/{owner}/{repo}/contents/{path}` 逐文件提交（支持多选本地文件、base64）。注意这是 Contents API 逐文件提交，非完整 git push，适合少量文本文件。

### 弹层/表格/图标/缩放/预览与文案修正

- 关于声明弹层：整体不透明、遮罩加深，去掉动画期 alpha 透传，底层文字不再重叠。
- Markdown 表格：按每列最长单元格测量期望宽度后按可用宽度等比铺满，超宽才横向滚动；徽章（`<img>` / `![](...)` 多行）用 Coil + SVG 解码单独成行显示，HTML 包裹标签剥离，不再把 `<p align=...>` 当正文。
- 按钮：关键操作补 Material Symbols 矢量前导图标；新增纯图标胶囊按钮；软件图标点图直接切换、去掉数字符号、居中排布不拥挤。
- 界面缩放：换成胶囊刻度滑块（参考图），拖动只更新本地 state、松手落盘，解决卡顿。
- 可视化预览：外观预览放在「主题预设」名字上方，语法高亮预览紧贴语法 chips 下方，均不单独开页面。
- 文案：代码预览的「返回编辑器」改为「返回代码预览」并配返回矢量图标；「令牌仅存本机」改「令牌仅保存在本机」。

### 弹层层级、图标、主题联动与网页会话

- **声明弹层透字根因**：弹层此前在内容层之前绘制，被登录页/设置页内容盖住，并非背景色透明。现把弹层移到 `M3ETheme` 内容层之后（后绘制即上层），并消费点击避免穿透；Surface 完全不透明。
- 所有 Chip / 仓库 Tab / 关于分页 / 按钮统一带 Material Symbols 矢量图标，不再出现纯文字图标。
- 胶囊刻度滑块去掉额外的大白 thumb：那排圆点本身就是刻度，当前档位由该点放大高亮表示。
- 主题预览重做为「拟真应用卡片」（迷你顶栏 + 列表行 + 主按钮 + 强调色），随主题实时变化；语法预览随预设变化，新增 **VSCode Dark** 预设。
- 代码/diff/语法预览主题联动：`M3ETheme` 的 Crossfade key 纳入 syntax/light/expressive/scale，浅色模式下由 `SyntaxPalette.forLight()` 派生浅色代码配色，代码与 diff 页随主题切换。
- **通知内容应用内查看**：`GET /notifications` 的 subject.url 通用请求详情（Issue/PR/Commit/Release），新增通知详情页原生展示标题/状态/作者/正文 Markdown，并可在应用内打开网页。
- **应用内网页登录**：新增 WebView 网页会话页，入口在「管理个人主页」与「设置 → GitHub 网页登录」，默认打开 `github.com/login?return_to=...settings/profile`（账号密码/通行密钥）。Cookie 保存在 App 私有目录，登录一次即可在应用内访问 GitHub 网页设置（改头像等），不再跳外部浏览器单独登录。注意：网页登录不产生 Personal Access Token，App 的 API 访问仍用令牌/设备码登录；网页登录若遇验证码等限制可点顶栏外链按钮用系统浏览器完成。

### 图标体系、声明弹层、网页登录入口与分组排版

- **图标根因修复**：原图标字体仅含 34 个字形，后续新增的 glyph（DESCRIPTION / SHARE / CHECK / IMAGE 等）codepoint 缺失，导致「开源声明」「概览」「导入图片」等处显示不出矢量图标。现改用 `material-icons-extended` 的 ImageVector 真矢量渲染，所有枚举都有轮廓，`M3EIcon` 不再依赖子集字体。
- 关于声明：单条分组框内用 1px 分隔线分条，去掉三条椭圆框；「复制仓库链接」与「我知道了」合并到底部同一行；四个分页标签均有矢量图标。
- **默认登录页加入网页登录**：新增「网页登录」方式，直接打开 `github.com/login?return_to=...settings/profile`（账号密码 / 通行密钥），网页会话改为全局覆盖层，未登录时也能使用，不再只在软件内部可见。
- 仓库页 Tab：6 个独立圆框改为一条分组框内的等宽分段，概览补矢量图标。
- 设置页：主题预览的主按钮去掉文字改为纯矢量图标按钮；背景图片的两个椭圆按钮改为一个分组框内两行列表操作，均带矢量图标。

### 丝滑转场动效

- 新增统一 `PageMotion` 规格（近临界阻尼、低刚度 spring），全应用共用同一套物理参数。
- 页面切换由纯 `Crossfade` 换成**方向感知**的 `AnimatedContent`：前进从右滑入、返回从左回退、同级 Tab 切换纯淡入，叠合淡入淡出 + 轻微缩放 + `SizeTransform(clip=false)`；不再只有生硬的淡入淡出。
- 登录 → 主界面、主题切换、底部弹层、Dock 选中指示、按钮按压全部改为弹簧过渡：弹层升入带轻微缩放，Dock 指示是唯一胶囊平滑平移到目标槽位，主题切换整屏柔和淡入缩放。
- 提供 `Modifier.staggerReveal(index)` 交错入场（淡入 + 上移 + 微放大，按 index 递增延迟），供列表/卡片分层浮现。

### 可拖动滑动胶囊 Dock 与本轮细节修正

- **Dock 滑动胶囊**：选中胶囊改用单个 `Animatable` 连续表达位置。在 Dock 上横向拖动时胶囊 `snapTo` 跟手移动，松手吸附到最近槽位并切换页面；点击图标槽仍可直接切换，两者不冲突。保持原来的胶囊形状与阴影层级，未改成方框；胶囊宽度严格等于一个槽位，中心与图标+文字对齐。
- 主题层去掉 `AnimatedContent/Crossfade` 包装 content 树，避免切换语法高亮时 LazyColumn 重组导致跳回设置页顶部，同时消除整屏缩放弹跳；所有 spring 统一为无回弹阻尼。
- 收藏页只保留右上角刷新按钮，去掉下方文字刷新按钮；`/user/starred` 改用 `Accept: application/vnd.github.star+json` 取 `starred_at`，列表副标题显示「收藏于 YYYY-MM-DD」。
- 关于声明弹层底部两个按钮合并进一个分组框内的等宽两格，统一矢量图标与文字风格。
- Releases 下载项（附件 / zip 源码 / tar 源码）由实心胶囊 + 两枚描边椭圆框改为一个分组框内逐行统一列表，风格一致。
- Markdown 图片：单张 `<img>` 或 `![](...)` 不再一律当 20dp 徽章行；相对路径按 `raw.githubusercontent.com/{owner}/{repo}/{branch}/` 补全，正文图片按原比例自适应高度，SVG 徽章仍走 Coil SVG 解码。

### 徽章尺寸、第 5/6 套图标与液态玻璃 Dock

- **徽章回到 20dp 扁条**：SVG 徽章（shields.io 等）被 Coil 解码后 intrinsic size 接近 1:1，之前按 `FillWidth` 铺满会把 20dp 徽章放大成巨大方块压住 README 正文。现在徽章统一固定 20dp 高 + 按比例宽度（`FillHeight`），正文图片才 `FillWidth` 自适应（限高 400dp）；`[![alt](badge)](link)` 链接包裹图片语法单独解析，不再残留 `](LICENSE)` 之类的方括号尾巴。
- **新增两套应用图标**（第 5、6 套），默认使用新提供的第一张（第 5 套）：生成 5 档密度圆形 PNG、adaptive-icon 前景/深色背景、设置页预览，Manifest 新增 `.Icon5`/`.Icon6` alias，`IconSwitcher` 覆盖 1..6，设置页图标用居中的 FlowRow 自动换行、直接点图切换、无数字符号。原图四角白边用圆形蒙版抠成透明，adaptive 背景取样边缘深紫而非白色，避免系统遮罩外露白圈。
- **液态玻璃 Dock**：参考 Glasmio（iOS 27 Liquid Glass 的 Jetpack Compose 复刻）、MeiloX、HyperPods-X 的双风格玻璃面板思路，用 Compose 原生近似实现玻璃材质：半透明渐变基底、顶部高光弧线、底部内阴影、跟随胶囊位置移动的折射光带；滑动胶囊本身带渐变高光与视差折射亮斑，拖动时按速度轻微横向拉伸（≤7%，表面张力感），松手无回弹吸附。形状、对齐、点击与拖动交互保持不变。
- 说明：Glasmio 要求 API 33+ / JDK 21 / Android SDK 37 / NDK + CMake（AGSL 折射需 API 33），本工程 compileSdk 34、minSdk 26、目标设备 API 30，无法直接接入其 Maven 模块；因此取其视觉与交互原则用原生绘制近似，未引入依赖，也未使用任何受字体许可约束的资源。

### Dock 滑动到「我的」不跳转 & 深色玻璃浑浊

- 根因一：`Animatable.snapTo` 是 suspend，拖动事件里用 `scope.launch` 异步更新 `pos`，松手时 `onDragEnd` 直接读 `pos.value` 会拿到滞后值；一口气滑到最左槽时尤其明显，判成中间槽位。现改为同步维护 `lastDragPos`，拖动累加与松手吸附判定都用它，不依赖异步结果。
- 根因二：滑到最左「我的」槽时手指贴近屏幕边缘，部分 ROM 把该次拖动派发为 `onDragCancel` 而非 `onDragEnd`，旧实现在 cancel 里无条件弹回原页面。现在 end / cancel 统一走同一个 `settle()`，按手指离开的位置吸附并切换。
- 深色玻璃：原先固定 `Color.White` 大 alpha 的顶部渐变、高光弧线与折射光带叠在深色 surface 上，糊成一层灰白雾，浅色则天然通透。现按 `surfaceContainer.luminance()` 分深浅两套参数：深色改为主色微染 + 低不透明度（描边 0.09、高光 0.18、折射 0.07），浅色维持原明亮质感。

### 滑到「我的」仍不跳转：pointerInput 闭包快照（真正根因）

上一版只修了异步位置与 `onDragCancel`，但 `.pointerInput(slots)` 的 key 只有 `slots`，手势闭包会一直持有**首次组合时**的 `selected` 与 `onSelect` 快照。首次组合在 `home`（selected=0），之后点到「设置」时 `pointerInput` 并不会重启，闭包里的 `selected` 永远等于 0。于是从设置滑回「我的」时 `target=0`，`target != selected` 判成 false，只把胶囊动画吸附到 0 槽，却**不调用 `onSelect`**，页面保持在设置——正是「胶囊过去了、页面没过去、还得手动点一下」。

修复：`onSelect` 用 `rememberUpdatedState` 包装，闭包内读到的始终是当前 lambda；`settle()` 改为无条件 `currentOnSelect(target)`（`onSelect` 内部对同值幂等），并自己启动 `pos.animateTo(target)`，不再依赖 `LaunchedEffect(selected)` 的触发时机，也不再用闭包内过期的 `selected` 做相等判定。

### 粉丝 / 关注列表

- 新增 `GET /user/followers`、`/user/following`，以及 `/users/{user}/...` 便于查看他人；解析为 `User` 列表（头像、昵称、简介、主页链接）。
- 新页面 `FollowListScreen`：一个分组框内两格矢量分段（粉丝 / 关注，各带资料条总数），用户行展示圆形头像、login、姓名或简介，点击在应用内网页会话打开其 GitHub 主页；右上角单一刷新入口。
- 主页资料条右侧新增矢量入口进入该页，默认落在「粉丝」；切换分段会重新拉取，不跳回顶部。
- 同时修复 Dock 手势闭包快照问题：`pointerInput(slots)` 不随 selected/onSelect 重启，闭包持有首次组合的 `selected=0`，导致滑回「我的」时只吸附胶囊、不调用切页回调；改用 `rememberUpdatedState` 且松手无条件切页。

### 按钮风格统一：去掉实心紫色背景

- `ShellButton` 不再按 `filled` 分成「主色实心胶囊」与「描边胶囊」两套外观，全应用统一为：透明容器 + 1dp 细描边 + 主色矢量图标 + 普通文字色，仅保留按压缩放反馈。`filled` 参数保留以兼容既有调用点，但不再造成视觉分叉。
- 抽出公共 `SheetActionRow`：一个分组框内等宽两格、1px 分隔线、每格统一「矢量图标 + 文字」，供「关于声明」「退出 OctoNya」「退出登录」三处弹层共用。退出弹窗原先在 `Box` 里直接放两枚按钮加 `Spacer`，没有 Row 包裹导致重叠成「白椭圆框套紫色按钮」，现在彻底消失。

### 发布项目页：按钮统一成一个框 + 公开仓库开关

- 原先「选择文件」「清空」「创建仓库并上传」是三枚独立椭圆按钮，散在两个层级里；现在全部收进**一个分组框内逐行 1px 分隔**的列表（与 Releases 下载项同一范式），每行统一矢量图标 + 标题 + 说明，输入框也补了矢量前导图标。
- 仓库可见性原先只有「私有仓库」一个 Switch，没有明确对应「公开仓库」的开关。现改为**公开仓库 / 私有仓库**同一行等宽两格矢量分段（PUBLIC / LOCK），选中态与其他分段控件一致；值仍映射到 `createRepo` 的 `private` 字段。
- 新增 `M3EIconGlyph.LOCK`（`Icons.Rounded.Lock`），补齐可见性语义图标。

### 多账号添加与切换

- 账号以 JSON 数组存进 DataStore（含 id、login、token），另有 activeAccountId；老版本单 token 在首次读取时无缝迁移为第一个账号，不丢登录态。令牌仍只存本机。
- 设置页新增「多账号」分组：每行显示 `@用户名`、当前账号标记与矢量删除按钮，点击任意一行即刻切换；底部「添加账号」弹层粘贴 PAT 或 Device Flow 拿到的 access_token，添加前先调 `/user` 校验令牌并自动取用户名作显示名，成功后立即切过去。
- 切换时复用既有「token 变化即刷新」链路，但先清空上一个账号的 user / repos / notifications / starred，避免切换瞬间闪出旧账号内容；「退出登录」改为只清当前令牌与激活态，已保存账号仍可一键切回。
- 顺带把设置页「账号与关于」区从三枚堆叠椭圆按钮改成一个分组框内逐行列表，风格与其他页面一致。

### 阅读体验批次（网页重叠 / 图片查看 / 复制 / 缩放 / 状态保留 / 账号头像）

- **网页会话顶栏重叠**：`WebSessionScreen` 是全局覆盖层，根 Column 原先透明，底层页面顶栏文字会透上来（打开他人主页最明显）。现改为整块不透明 `background` + `statusBarsPadding`，底部说明避开导航栏。
- **README 图片查看与文字复制**：正文用 `SelectionContainer` 包裹，长按/拖选即可复制；点击图片（含徽章）弹出全屏查看器，支持双指缩放与拖动、矢量关闭按钮。
- **语法高亮增强**：`highlightCode` 增加可选 `lang`，按扩展名选用 12 类语言关键字表（Kotlin/Java/Python/JS-TS/Go/Rust/C 系/Shell/Ruby/PHP/SQL/配置/纯文本），并识别字符串（含反引号）、注解、十六进制/浮点/后缀数字、全大写常量、内置类型、大写类型、函数名调用；代码块与文件预览都传入语言。
- **diff 表格与文本缩放**：diff 中以 `|` 开头的表格行把竖线染成列边界色、单元格做语法高亮、行号槽显示 `▦`，红绿 +/− 整行色块保留；`IdeEditor` 内部支持双指捏合缩放（70%~220%，只在多指时消费事件，单指滚动不受影响）、顶部 TUNE 按钮一键复位、状态栏显示比例，代码预览与 diff 共用。
- **窗口状态保留**：仓库页 tab 提升到 `UiState.repoTab`（`setRepoTab`），从代码预览 / diff / 通知详情返回不再掉回概览；`openRepo` 立即清空上一仓库数据并把 6 个接口拆成独立并发请求，README 谁先回来谁先渲染，不再被最慢接口拖住（切仓库时显示「正在加载 README…」占位）。代码目录「上一级」改为纯矢量图标按钮。
- **Releases 信息**：发布时间精确到分钟（ISO 中 T 替换为空格），附件行显示 `%.2f MiB`（字节 / 1048576）与时间；zip/tar 源码归档也带日期。
- **多账号页**：账号行显示 GitHub 已设置的头像（圆形，与主页资料条一致），无头像才回退矢量图标；「添加账号」行改用同一套 16dp 内边距 + 36dp 图标槽，加号不再偏右；老单 token 迁移的账号在 `loadHome` 成功后自动回填头像。

### 差异对比视图（diff-view.html 参考实现）与完整深浅主题

- **默认 diff 视图换成 HTML 参考版**：把 `diff-view.html` 的 13 套主题 × 深/浅共 26 套 CSS 变量（每套 33 个变量）直译成 `DiffPalette`，全部原始色值集中在 `ColorTokens.kt` 的 `DIFF_HTML`，`DiffTheme.kt` 只放类型、枚举与映射逻辑，不扩散 raw hex。
- **样式可切换、原版保留**：视图主题列表第一项为 `Classic（原版）`，选它时走原来的 `LocalSyntaxPalette` IDE 视图一行不改；其余项走 HTML 风格三列表（Line / ± / Content）。三个开关对应 HTML 的 `data-hunk-style`（胶囊/纯文本）、`data-inline-style`（背景/纯文字下划线）、`data-hunk-color`（专用色/强调色/关键字色），`data-mode` 由应用深浅模式驱动。
- **真实 patch 上也做行内字符差异**：相邻 −/+ 行按公共前后缀求出差异区间，套用 HTML 的 `.inline-del/.inline-add` 配色；语法高亮复用 `highlightCode`，把 HTML 的 syn-* 八色映射到 `SyntaxPalette`。Hunk 头按 `@@ -a,b +c,d @@` 解析并维护新旧行号，胶囊微染背景跟随 currentColor。
- **页面内与设置页双入口**：diff 页顶栏 PALETTE 打开样式弹层；设置页「差异对比视图」分组含主题、三档开关和 `DiffPreviewPanel` 实时预览（不另开页面）。
- **应用主题补齐完整深浅两套**：7 个预设（默认 / Catppuccin / Dracula / Nord / Tokyo Night / GitHub / Monokai Pro / 自定义）每个都有显式 dark 与 light 令牌，`mapToMaterialColorScheme` 从算法派生改为 `lightTokensFor` 精确取对应浅色令牌；新增 DEFAULT 预设取自 HTML 的 `[data-theme="default"]` 深/浅。
- **默认跟随系统**：新增 `themeMode = system / light / dark`，全新安装默认 `system`（用 `isSystemInDarkTheme()` 决定），老版本数据按原 `lightMode` 平滑迁移不突变；设置页「浅色模式」开关换成三格矢量分段「跟随系统 / 浅色 / 深色」。diff 视图深浅同步跟随。

### Diff View 完全参照 diff-view.html（表格渲染修复）

- **内嵌表格 bug 修复**：旧版把 `|` 当普通文本用 `split("|")` 染色，会产生首尾空段、列不对齐、表头无底色。现在按 HTML 的 `.nested-table` 做结构化单元格：`isTableLine` / `isTableSeparator` / `splitCells` 统一切列、跳过 `| --- |` 分隔行、连续块首行作表头，单元格有 1px 边框、表头铺底、随 +/− 行语义变色。
- **行级 + 单元格级 CSV Diff**：对应 HTML 的「CSV 单元格级 Diff」页签，按首列 key 对齐新旧行，输出表头 / removed / added / modified / context 五类行；修改过的单元格用 `old → new`（删除线 + 新增绿）展示并叠 `synDec` 16% 底色，图例与状态栏齐全。
- **页签切换**：`DiffViewTabs`（代码 Diff / CSV 单元格级 Diff）只在检测到 CSV/表格内容时出现；CSV 面板走全屏视图，标签栏、图例、单元格表格、状态栏配色都由当前 DiffPalette 驱动，13 主题深浅与三个样式开关同步生效。
- 修掉上次编译失败：DiffScreen 缺 `Text` / `dp` / `padding` / `ExperimentalLayoutApi` 导入与 FlowRow 包名。

### 文件树图标、README 语言切换与代码块复制

- **文件树按扩展名区分矢量图标**：字体（ttf/otf/woff…）、Markdown（md/mdx/rst…）、纯文本与配置（txt/log/yml/json/csv…）、代码、图片、PDF、音视频、压缩包/二进制、diff 各有对应 Material Symbols 矢量图标，全部复用 material-icons-extended，无文字图标。
- **README 语言切换**：扫描仓库根目录文件（contents API）挑出 `README.zh-CN.md` / `README_en.md` / `README-ja.md` 等多语言文档，只有在仓库里确实存在多份时才显示入口；chip 组带 LANGUAGE 矢量图标，标签自动映射成「简体中文 / English / 日本語…」，切换时按路径读取并 base64 解码，相对图片仍按默认分支补全。
- **代码块复制按钮**：每个代码块右上角新增 CONTENT_COPY 矢量图标按钮，点击把整块原文写入剪贴板，短时切换成 CHECK 对勾；原来的长按拖选复制能力保留。
- 修掉上次云端构建失败：DiffTables.kt 缺 `widthIn` 导入。

### README 渲染修复与滑动性能

- **HTML 标签不再露源码**：`stripHtml` 覆盖 details/summary/sub/sup/table/tr/td/th/thead、figure/picture/source、small/kbd/mark 等 80+ 常见标签，`<br>` 转空格；HTML 实体（`&amp;` `&#39;` `&#x1F600;` 等）统一解码，截图里那些 `</td> </tr> <td valign="top">` 尾巴消失。
- **`<details><summary>` 折叠块**：解析成可展开的分组卡片，EXPAND_MORE/LESS 矢量图标，内部 Markdown 递归渲染（代码块、表格、图片照样生效）。
- **动图与图片**：接入 coil-gif + ImageDecoderDecoder（API 28+），GIF / 动画 WebP / APNG 可播放，与 SVG 徽章共存；跨行 `<img>` 先压成单行再抽 src，支持无引号 src 与 `<source srcset>`，剥离 Markdown 图片 title 与 URL 里的实体编码。
- **滑动卡顿根因**：`CapsuleScaleSlider` 的 `pointerInput` 之前拿 `range` 对象当 key，调用方每帧重组都会新建一个 `0.8f..1.3f`，手势协程被反复取消重启。改成固定 key + `rememberUpdatedState` 承载 range/回调，拖动不再断触。
- **主题切换卡顿根因**：ThemeProvider 每次重组都新建 `Density` / `DiffStyle` / `ColorScheme` 实例，导致整棵树无效重组；全部用 `remember` 按依赖稳定住，图片 `ImageRequest` 也按 url 缓存，切主题不再重复发起图片请求。

### Star 收藏刷新与多端同步修复

- **只增不减的 ID 集合**：`loadStarred()` 旧实现把服务端结果并进 `starredIds`，取消收藏后 ID 永久残留；`checkStarred` 又只在「不在集合里」时才查，导致详情页 star 图标再也无法核对服务端真实状态。现在以 `/user/starred` 返回为权威集合替换，并用 `pendingStars` 保留正在请求中的乐观项避免图标闪回。
- **点 Star 后不完整刷新**：`toggleStar()` 成功后现在会拉一次权威列表，补齐 `starred_at` 收藏时间、按时间重排、纠正 repo 字段不一致；失败仍回滚并提示。
- **双向核对**：打开任意仓库无条件 `checkStarred`，服务端说没 star 就从集合中移除，能纠正本地陈旧状态；主页「刷新」按钮现在同时 `loadHome()` + `loadStarred()`，网页端/其它设备的 star 变更也能同步过来；切换账号清空收藏时间并重新同步。

### 版本时间戳与前一阶段修复合集

- **版本号格式**：`1.YYMMDD.HH`，按 Asia/Shanghai 构建时间自动生成（例：2026-12-25 19 点 → `1.261225.19`）。`versionCode` 同步为 `YYMMDDHH` 整数，`versionName` 在「关于 → 开发者」页可见。
- **Fork 页**：仓库详情「派生」查 `/repos/{o}/{r}/forks`，主页顶栏 CALL_MERGE 矢量按钮查「我复刻的项目」，点行进仓库详情。
- **网页登录闭环**：WebView 检测会话 Cookie 回传登录页；已登录网页账号后可直接生成 PAT 一键登录，或走应用内设备码授权；令牌创建页顶栏提供矢量「一键登录」。
- **Star 同步**：`/user/starred` 权威集合替换、乐观项 pending 保护、成功后重新拉取、打开仓库双向核对、主页刷新同步收藏、切账号清空。
- **README 编译修复**：抽离 `MarkdownBlocks` 后残留 `viewer` 引用与 `remember` 内非法 Composable 调用修正。

### Diff 视图、Fork 术语与 Star 刷新修复（版本 1.261230.17 保持不变）

- **版本号固定**：`buildStamp` 改为常量 `26123017`，`versionName` 稳定为 `1.261230.17`，不随构建时间变化。
- **去掉 `Line ± Content` 表头**：IdeEditor 与设置页 DiffPreviewPanel 的表头行一并移除。
- **@@ 阴影可自定义**：新增 `diffHunkShade`（默认关）。关闭时 hunk 行不加 `bgHunk` 整行底色、胶囊也不再微染背景，纯文字显示；设置页与页面内「差异视图样式」均可切「无底色 / 有底色」。
- **正文自动换行**：新增 `diffWrap`（默认开）。开启时代码区去掉横向滚动，行高用 `heightIn` 自适应，Text 取消 `maxLines=1/softWrap=false`；顶部矢量按钮与设置页可切回「横向滚动」。
- **表格渲染成完整表格**：`isTableLine` 不再要求首尾都有竖线（`名称 | 说明` 这类 README 表格也能识别）；按连续表格块预计算每列最大字符数生成统一列宽，写入 `DiffTable.columnWidths`，所有行同列等宽；单元格高度自适应、内容可在单元格内换行，不再是「一长一短」的散块。
- **Fork 标准术语**：设置页「Fork 术语」可选 **复刻（默认）/ 派生 / Fork**，影响列表标题、分区标签、按钮文案、空态提示与派生来源文案；`forkOfRepo` 结构化状态替代文案推断，刷新派生列表不再误判。
- **复刻项目的 Issues 与讨论**：GitHub 默认关闭 fork 仓库 Issues（API 410），现在自动从 `parent` 原仓库读取 Issues 并在界面标明来源；提供「讨论 Discussions」应用内网页入口、「打开原仓库」入口，Issue 点击也改为应用内网页会话，便于参与讨论。
- **Star 刷新**：`toggleStar` 成功后本地主页/搜索/详情/收藏列表的 star 计数即时 ±1，「我的收藏」页进入时自动向服务端同步一次；配合已有的 `/user/starred` 权威集合与 pending 乐观项保护。

### 主页仓库长按管理（版本 1.261230.17 保持不变）

- **长按项目行**：`ShellListRow` 增加 `onLongClick`（`combinedClickable`），主页仓库列表长按弹出「仓库管理」弹层，显示当前可见性。
- **三个选项**：设为公开仓库 / 设为私密仓库 / 删除仓库，统一放进一个分组框内逐行分隔，矢量图标，底部统一「取消」格。
- **高危操作二次验证**：所有选项都不直接执行，先关菜单再弹「二次验证 · xxx」确认弹层，列出目标仓库、风险说明与权限要求（repo / delete_repo）；删除仓库还需手动输入仓库名才解锁「确认删除」，取消与返回键均可随时退出。
- **接口**：`PATCH /repos/{owner}/{repo}` 改 private 并回填更新后的 Repo 到本地列表/详情；`DELETE /repos/{owner}/{repo}` 成功后移除本地仓库、收藏并刷新主页，HTTP 非 2xx 会提示权限不足。
- **主页可见性标识**：仓库行右侧显示「公开」或「私密」（保留 star 计数），与长按改可见性后的服务端回填即时一致。

### README 图片、资源预览与目录跳转（版本 1.261230.17 保持不变）

- **正文图片空白 bug**：`RemoteImage` 原来用 `wrapContentHeight()`，在 webp/avif/动图/无 intrinsic 尺寸的 SVG 上会把 AsyncImage 测成 0 高度，表现为大片空白。改为 `heightIn(min=140dp,max=400dp)` + `ContentScale.Fit`；解码失败不再留白，显示「图片无法在此设备解码」+ 矢量外链按钮。
- **URL 归一化**：抽出 `resolveReadmeImageUrl`，覆盖 `github.com/.../blob|raw/...`、`?raw=true`、`/assets/...` 绝对路径、`./assets/...` 相对路径与 `data:` URI；README 在子目录时基准按 `readmePath` 所在目录补，不再一律用仓库根。
- **保存到相册**：README 全屏查看器与 assets 图片预览右上矢量按钮，OkHttp 取字节后经 MediaStore 写入 `Pictures/OctoNya`（API 29+ 分区存储无权限，API≤28 声明 maxSdk 28 的写权限）；SVG 转 PNG 落盘，GIF/动画 WebP 保留原始字节不破坏动图。
- **assets 图片与字体预览**：`openFile` 按扩展名分流到 `AssetPreviewScreen`。图片走全屏缩放预览（双指缩放/拖动/复位），不再把 base64 当文本塞进 IDE 编辑器；`ttf/otf/ttc` 下载到 cache 后用 `Typeface.createFromFile` 渲染四档示例字样，`woff/woff2` 明确提示 Web 字体无法原生渲染并给下载入口。
- **复刻列表头像**：`ShellListRow` 新增 `avatar`，复刻列表优先显示圆形用户头像，缺失时回落矢量图标。
- **README 目录跳转**：自动收集标题生成「目录」分组框，每个标题绑定 `BringIntoViewRequester`，点击由外层滚动容器平滑定位，不再需要手动翻找。
- **主页可见性前置**：`ShellListRow` 新增 `badge`，「公开 / 私密」以标题前小胶囊常驻显示，无需长按；尾部只保留 star 计数，避免信息堆叠。
- **复刻项目讨论与 Issues**：详情页顶栏新增矢量讨论入口，Issues 页补「参与讨论 / 发起新讨论 / 新建 Issue」直达原仓库网页会话（GitHub 对 fork 仓库默认关闭 Issues，API 返回 410，这是平台限制而非应用缺失）。

### 字体预览字样本与自定义文本（版本 1.261230.17 保持不变）

- **默认字样本**换成完整的字形覆盖文本：大小写字母、数字与数学符号、中英日韩 CJK、标点、字形辨识串与编程字形，含 `<divider/>`、`<title size="lg" weight="normal">`、`**粗体**`、`` `代码行` `` 轻量标记。
- **标记解析**：`<divider/>` 渲染细分隔线，`<title>` 按 size/weight 调整字号字重，粗体行与代码行分别加字重与铺底色块，其余行用当前加载的 Typeface 渲染。
- **自定义文本**：字体预览顶栏矢量编辑按钮展开输入框，输入即实时预览并落盘到本机 SharedPreferences；提供「恢复默认」与「完成」，自定义文本同样支持上述标记。

### 方案 B+C：CommonMark 主引擎 + MDR 可切换，图片/字体管线优化（版本 1.261230.17 保持不变）

- **默认主题改为跟随系统**：`themeId` 缺省从 `catppuccin` 改为 `default`（DefaultDark/DefaultLight 深浅两套），`themeMode` 缺省恒为 `system`，不再由旧版 `light_mode` 推断成固定深色；`M3ETheme` 默认参数同步改为 `ThemePreset.DEFAULT`。用户显式选过 Catppuccin 的仍保留。
- **B 主引擎**：接入 `commonmark-java 0.24.0` + GFM tables/strikethrough/autolink/task-list 扩展，把标准 AST 收敛成工程已有的 `MdBlock` 列表，仍由 Compose 原生 `MarkdownView` 渲染；表格列宽、代码块矢量复制、目录跳转、图片查看器与主题令牌全部复用。`<details>` 先切块递归解析，HTML 块走白名单（折叠块 / 图片 / `<divider/>` / 纯文本），解析异常回退原自研解析。
- **C 可切换引擎**：`com.mikepenz:multiplatform-markdown-renderer-m3:0.15.0`（与 Kotlin 1.9.24 / Compose 1.6.x 对齐），设置页「富文本渲染」分组框内三档 Chips：CommonMark（默认）/ MDR 引擎 / 原渲染，可随时回退；颜色与排版映射到当前 M3E 主题。
- **图片管线**：全应用唯一 `AppImageLoader`（统一 SVG / 动图解码器与内存缓存）与唯一 `AppNetwork` OkHttp 实例；图片地址归一化后只对 GitHub 域名套镜像，shields.io 等第三方徽章直连；请求统一降采样、去掉逐图 crossfade、加最小高度占位。
- **字体缓存**：`FontCache` 按 URL 命中磁盘文件 + Typeface LRU，`createFromFile` 移到 IO 线程，不再每次进预览重下大号 CJK 字体。
- **混合分层**：代码预览、语法高亮、diff 视图、字体预览页结构与玻璃悬浮底栏均不参与引擎切换，永远原生。
