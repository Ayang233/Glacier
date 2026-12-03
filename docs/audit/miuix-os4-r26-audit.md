# R26 · 基线升到 `v0.9.5-rc04` + 全项目自造轮子再清查

本轮两件事，按用户要求一起做：

1. **升级基线**：`e7c108ee`（main，`v0.9.5-rc01` + 10）→ **官方 tag `v0.9.5-rc04`**（`02da3840`）。
   rc04 是官方公布的里程碑版本：Kotlin **2.5.0**、Compose Multiplatform **1.13.0 正式版**，
   并删除了两个旧图标模块。
2. **全项目再扫一遍自造轮子**（UI / 界面 / 动画 / 尺寸 / 间距 / 边距），把官方已有能力换回去。
   本轮对照物是官方 `docs/miuix-glass-migration.md`（迁移指南）的逐条清单 +
   rc04 的官方 example 源码行号，不凭印象。

---

## 一、基线升级

| 项 | 上一轮（R21） | 本轮（R26） |
|---|---|---|
| MIUIX commit | `e7c108ee`（main，rc01 + 10） | **`02da3840`（tag `v0.9.5-rc04`）** |
| `LIBRARY_VERSION` | `0.9.5` | `0.9.5` |
| Kotlin | 2.4.21 | **2.5.0** |
| Compose Multiplatform | 1.13.0-rc01 | **1.13.0（正式版）** |
| Gradle wrapper | 9.9.1 | **9.9.3** |
| AGP | 9.5.3 | 9.5.3（不变） |
| compileSdk | 37.2 | 37.2（不变） |
| 图标模块 | `miuix-icons` + `miuix-glass-icons` | **`miuix-icons-symbol`（前两者已删除）** |

`e7c108ee..v0.9.5-rc04` 共 **55 个提交**。与本项目直接相关的：

| commit | 内容 | Glacier 处理 |
|---|---|---|
| `b830b65d` | Kotlin 2.5.0 | `libs.versions.toml` 同步；`compose-compiler` 插件跟着 `version.ref = kotlin` 自动对齐 |
| `9bcfdf54` | CMP 1.13.0 正式版 | Android 侧仍是 androidx compose 1.13.0 线，BOM `2026.11.01` 无需改动 |
| `2e6265d0` | Gradle 9.9.3 | wrapper 同步（composite build 以 Glacier 的 wrapper 为准） |
| `b4a43ceb` | **删除 `:miuix-icons` 模块**（`MiuixIcons.Light/Normal/Regular/...` 命名空间） | 全部图标迁到 `MiuixIcons.Symbol.*` |
| `801c5184` | **`miuix-glass-icons` → 内置可变符号** | 同上；Glass 组件内部也改用符号（`GlassNavigationRail` / `GlassPopup` 已换） |
| `d6d53af5` / `4dee8c17` | 库内与 example 的内置图标全部换符号 | 参考其选择：导航栏首项用 `Symbol.HomeScreen`、设置用 `Symbol.Settings` |
| `b79f4457` / `f9b76e22` / `0a4929ff` | Glass 着色器/采样边界修复（clip backdrop texture、progress blur 裁剪、stale padding） | 库内部，Glacier 自动受益（不做任何自建模糊） |
| `575b1d10` | `GlassTopAppBar` 渐进模糊过渡平滑 | 库内部，自动受益 |
| `f763b5aa` | 浮层夹在安全区内 + 锚点展开对齐（`pivotY` 重写） | 库内部；Glacier 已交回官方内容驱动宽度，无需改 |
| `82736322` | `GlassIconButton` 恢复按压反馈 | 库内部，自动受益 |
| `36224bc4` | 离屏 backdrop 效果 tile 剔除/逐出（4096 上限） | 库内部，内存收益 |
| `ec9c4773` | 部分小米 MediaTek 设备恢复后重建 graphics 资源 | 库内部 |
| `66f39e7e` | 主题化按压反馈集中化（浅色 20/255、深色 36/255） | `MiuixTheme` 通过 `LocalIndication` 下发；Glacier 的 `LocalIndication.current` 自动拿到新值 |

**本地补丁**：`tools/miuix-composite-build.patch` 仍然需要（rc04 的 `BuildConfig.kt` 未变），
`pin` 时已应用（`workingDir = rootDir` 两行）。

### 1.1 图标迁移（本轮最大改动）

旧的两个图标模块被删除后，`MiuixIcons.Glass.*` / `MiuixIcons.extended.*` 全部失效。新 API 是：

```kotlin
MiuixIcons.Symbol.Search                    // VariableSymbol（可变字重 150..700）
MiuixIcons.Symbol.Search.toImageVector()    // 静态 ImageVector（需要 ImageVector 的 API 用）
rememberSymbolPainter(MiuixIcons.Symbol.X)  // 直接给 Icon(painter = ...) 用
```

Glacier 的替换方式：

- 新增 `ui/icons/MiuixSymbols.kt`：把用到的 26 个符号materialize 成**惰性** `ImageVector`
  （`by lazy`）。这不是自造图标层——官方 `GlassSearchOverlay.kt` 对默认搜索/关闭图标就是
  `private val DefaultGlassSearchIcon: ImageVector by lazy { MiuixIcons.Symbol.Search.toImageVector(...) }`。
  之所以必须集中一次：`toImageVector()` **不缓存**，写在组合体里每次重组都会新建 `ImageVector`，
  而顶栏动作区是高频重组点；`GlassNavigationItem.icon` / `GlassPopupItem.icon` /
  `GlassSearchOverlay.searchIcon` 又只接受 `ImageVector`。
- 调用点从 `MiuixIcons.Glass.Search` 改成 `MiuixSymbols.Search`，语义一一对应。

**新旧名称对照**（官方给"同一语义多个字形"加了数字后缀，旧的未编号名 → `…1`；
证据：旧 `extended` 集里 `Close` 与 `Close2` 并存，新集是 `Close1/Close2/Close3`）：

| 旧 | 新 | 说明 |
|---|---|---|
| `Glass.Search` | `Symbol.Search` | |
| `Glass.Close` | `Symbol.Close1` | 官方搜索浮层自己的关闭图标就是 `Close1` |
| `Glass.Add` / `Copy` / `Delete` / `Edit` / `Extract` / `Filter` / `GridView` / `Info` | 同名 | |
| `Glass.HomeOutline` | `Symbol.HomeScreen` | 官方导航栏首项用 `HomeScreen` |
| `Glass.SettingsOutline` | `Symbol.Settings` | |
| `Glass.LockOutline` | `Symbol.Lock` | 新set无 Outline 变体 |
| `Glass.UnlockOutline` | `Symbol.Unlock` | |
| `Glass.MultiSelect` / `Pin` / `Unpin` / `Play` / `QuietMode` / `Tags` / `Timer` | 同名 | |
| `Glass.Remove` | `Symbol.Remove1` | |
| `Glass.Security` | `Symbol.Security1` | |
| `Glass.Sort` | `Symbol.Sort1` | |
| `Glass.ChevronBackward` | `Symbol.ChevronBackward` | |
| `extended.Back` | `Symbol.Back` | |

符号默认字重 = `SymbolWeights.Regular`（330），与旧 `Glass` 图标的 Regular 档观感一致；
字宽比例由 `toImageVector()` 按 `advanceWidth / emHeight` 推出，非方形字形在
`Modifier.size(...)` 里按 `Fit` 居中（官方渲染路径同）。

---

## 二、自造轮子清查：本轮真正替换的 6 处

### P0-1 底部导航胶囊：自算底部留白 → 官方组件内建 inset

**旧实现**（`GlacierShell.kt`，已删）：

```kotlin
GlassNavigationBar(..., defaultWindowInsetsPadding = false)
Box(Modifier.fillMaxWidth().appPageHorizontalInsets().padding(horizontal = 24.dp)
    .layout { measurable, constraints ->
        val bottom = maxOf(24.dp, safeBottom + 8.dp)     // ← 自造规则
        ... })
```

**问题**：`GlassNavigationBar` 的 `defaultWindowInsetsPadding` 本来就负责
「悬浮底部留白 + navigation/caption bar inset」：

```kotlin
// miuix-glass/GlassNavigationBar.kt:326-348（rc04）
val bottomPaddingProvider = if (defaultWindowInsetsPadding) {
    val systemBottom = maxOf(navigationBarBottom, animatedCaptionBarHeight)
    when {
        systemBottom <= 16.dp -> 20.dp
        systemBottom >= 28.dp -> systemBottom
        else -> 12.dp + systemBottom
    }
}
val horizontalInsetsModifier = Modifier.windowInsetsPadding(cutout.union(navBars).only(Horizontal))
```

Glacier 把它关掉后自己写了一套 `max(24dp, safeBottom + 8dp)`，**漏了 `captionBar`**
（横屏/折叠屏的底部 caption 条）和**横向 `displayCutout ∪ navigationBars`**，
数值也与官方斜坡不同（官方无 inset 时 20dp，Glacier 24dp）。

**现在**：完全照官方 `GlassPage.kt:292-337`——`appPageHorizontalInsets()` + `24.dp` 页边距，
底部留白交回组件（`defaultWindowInsetsPadding` 用默认 `true`）。`LocalShellBottomBarHeight`
仍由宿主实测，页面底部让位自动跟着变。

### P0-2 关于页首帧高度：自造 300dp 兜底 → 官方单遍 `Layout`

**旧实现**：`var logoHeight = 300.dp` 默认值 + `onSizeChanged` 回填，占位高度用 Dp 相加。

**问题**：首帧一定按 300dp 排一次（真实品牌区不是 300dp），露一帧错误高度；
这正是迁移指南 §8 点名的「logoSpacer 高度需先测 Hero 再测列表」问题。

**现在**：照官方 `AboutPage.kt:423-436` 的 `Layout` 测量策略：

```kotlin
Layout(modifier = Modifier.fillMaxSize(), content = { AboutBrandHeader(...); Box { LazyColumn { ... } } }) {
    measurables, constraints ->
    val logoPlaceable = measurables[0].measure(relaxed)      // 先量头图
    if (logoHeightPx != logoPlaceable.height) logoHeightPx = logoPlaceable.height
    val listPlaceable = measurables[1].measure(relaxed)      // 再量列表
    ...
}
```

占位 item 在 `layout{}`（测量期）里读 `logoHeightPx - scrollPadding.top + 126.dp`，
与头图同一次测量，**首帧即最终高度**。旧的 Dp 相加公式代数上与官方等价
（`inner + 52 + 40 + 126` = `(scrollTop+92+inner) - scrollTop + 126`），换的只是"何时拿到真值"。

### P1-3 锚点浮层自设间隙 8dp → 官方 0dp

`GlassTransformPopup(gap = 8.dp)`：官方 example 传 `gap = 0.dp`（也是默认值，
`GlassTransformPopup.kt:621`），面板就是从被按的那一格原地长出来。已删掉这个覆盖。

### P1-4 窗口底色 ≠ 主题 surface

`res/values/colors.xml` 的 `glacier_window_background` 是 `#FFF7F7F9`，
而官方 `lightColorScheme().surface = Color(0xFFF7F7F7)`（`theme/Colors.kt:375`）。
窗口底色只在冷启动首帧 / 窗口重建时可见，"差 2 个蓝通道"就是一次可见的色偏闪动，
也与 R20「底色与 windowBackground 同色」的注释自相矛盾。已改为 `#FFF7F7F7`
（深色档 `Color.Black` 本来就一致）。

### P1-5 搜索换词后不回顶

官方搜索内容槽里有 `LaunchedEffect(query) { if (index != 0 || offset != 0) scrollToItem(0) }`
（`IconPage.kt:652-657`）。Glacier 缺这一步：上一次搜索滚到中间时改关键词，
新结果从中间开始显示。已补在 `AppSearchResults`（主页与应页共用同一实现，一处生效两页）。

### P1-6 顶栏「返回」图标的旧命名

`PageFrame` 非玻璃档注释与实现仍写 `MiuixIcons.Back`（旧 `extended` 命名空间），
已随迁移改成 `Symbol.Back`，注释同步官方 `BackNavigationIcon.kt` 的行号。

---

## 三、逐条核对迁移指南（结论：无遗漏项）

| 指南条目 | Glacier 现状 |
|---|---|
| §2.1 录制层先 `drawRect(surface)` 再 `drawContent()` | `rememberSurfaceBackdrop()` / `GlacierShell.rootBackdrop` / `ApiRoot.backdrop` 三处都按此顺序 |
| §2.1 禁止自采样 | 页面录制层不向页面内提供 `LocalPageBackdrop`；弹层走根录制层；锚点浮层经 `TopLayer` 提到录制层之外 |
| §2.2 浮层宿主 | 子页面不以 `PageBackdropBox` 承载弹层；弹层由根 `Scaffold` 的 popup 宿主绘制，天然在页面录制层之外 |
| §2.3 无模糊降级 | `isRuntimeShaderSupported()` 统一门控在 `LocalGlassActive`；关玻璃时 `backdrop = null`、`surfaceAlpha = 0f`（页签轨道静止态） |
| §3 组件替换清单 | 顶栏/底栏/侧栏/按钮/标签栏/弹窗/抽屉/搜索/输入框/卡片 全部为官方组件，无一处 `RoundedCornerShape` 覆盖 shape |
| §3.1 顶栏水平边距 12dp | `PageMetrics.Horizontal = GlassTopAppBarDefaults.HorizontalPadding` |
| §4.1 侧栏在 `NavDisplay` 外、`TopLayerHost` 在侧栏之后 | `GlacierShell` 结构一致；二级页 `selectedIndex = -1` |
| §4.2 背景满屏、只让内容避让 | `NavDisplay` 恒 `fillMaxSize()`；让位走 `AppPageInsets.contentInsets` + `appPageTopBarInsets()` |
| §5.1 `layerBackdrop` 先于 inset/padding | `PageFrame` 的 `.layerBackdrop(backdrop)` 紧跟 `.fillMaxSize()` |
| §5.2 禁止组合期读帧率级状态 | `overlayStart()` / `searchTop()` / `titleAlpha` / `LocalTopBarObstructionStart` 都是 lambda；`obstructionStart` 与官方一样在组合期取一次（官方 `PageUtils.kt:269` 同写法） |
| §5.3 避免起始缩进叠加 | 顶栏只消费 `appPageTopBarInsets()` 一次 |
| §5.4 滚动阈值防抖 | 用 `canScrollBackward \|\| overscrollOffset < -1f`（不是 `< 0f`） |
| §6 `derivedStateOf`→`computedStateOf`、`AnimatedVisibility`→`CapturedAnimatedVisibility` | 全项目已无 `derivedStateOf` / `AnimatedVisibility` |
| §6 输入框 `TextFieldState` | `TagNameDialog` 用 `rememberTextFieldState` + `GlassTextField`/`TextField(state=)` |
| §7 搜索三段式（页面淡出 / 顶栏转场 / 结果让位） | `rememberGlassSearchBarAlpha` 挂 Scaffold、`glassSearchBarTransition` 只挂 `contentModifier`、结果列表按 `safeTop + searchTop + BarHeight + 2*VerticalPadding` 让位 |
| §8 关于页范式 | `expandable = false`、`GlassCard`、`textureBlur(DstIn)` 品牌名、`alpha = 1 - progress` 门控动效、`overscrollEffect = null`、单遍 `Layout` |
| §9 构建变更（`compose.desktop.currentOs` 废弃） | Android-only，不涉及 |

## 四、保留但已论证「不是自造轮子」的项

| 项 | 为什么保留 |
|---|---|
| `ui/icons/SnowflakeFilledIcon.kt`（自绘雪花，R26 追加时改为填充字形，见 §七） | `miuix-icons-symbol` 全量 581 个符号里**没有**雪花/冻结语义：`FreezePanes` 是表格冻结窗格、`QuietMode` 是勿扰、`NotSusceptibleToCold`/`VerySusceptibleToCold` 是洗涤标签禁忌符；按形状做的六重旋转对称扫描（581 个全量栅格化）也没有。品牌图标属产品资产 |
| `rememberSheetBottomPadding()` | `GlassBottomSheet` 明确「底角保持直角、底部安全区由调用方提供」（`GlassBottomSheet.kt:84-87`），这是**调用方职责**实现，并且只用了官方 `getRoundedCorner()` 原语 |
| `PageMetrics.SectionGap/BottomGap = 12.dp`、`ListAppIcon = 40.dp` 等 | MIUIX 没有导出间距 token（`MiuixTheme` 只有 colors/textStyles/indication），这些值逐条取自官方 example 行号（12dp 卡片外边距、40dp 行图标），不是凭感觉 |
| `HomeGridMetrics`（80dp 单元 / 8dp 横距 / 16dp 纵距 / 6dp 图文间距） | 库没有桌面图标网格组件；列宽公式与官方 `IconPage.kt:383` 一致（`(可用宽度 / 80dp).coerceIn(3, 8)`），6dp 图文间距与官方一致 |
| `AppLabelTextStyle` | 「主页标签字号」是产品设置项，只覆盖 `footnote1` 的 `fontSize`，字重/颜色仍取官方 token |
| FAB 进出动画（`CapturedAnimatedVisibility` + `GlassMotion`） | 官方 example 是 `if (show)` 硬切、无动画；Glacier 用官方曲线 + 官方可见性组件组合，不重实现任何组件 |
| `UiFeedback.toast()` | 调用点含 Worker / Receiver / 快捷方式（无 Composition），且页面级浮层会盖住 Snackbar；属系统反馈件 |
| 二级页切 Tab 不走 `InstantNavTransition` | 该 helper 是官方 example 私有实现，库不导出（`AppContent.kt:320/1155`） |
| `PageInsets.kt` / `TopLayer.kt` / `ui/effect/` | 官方 example 逐字节移植（Apache-2.0）。**本轮复核：`BgEffectModifier/Painter/Config/Background/DeviceType` 与 rc04 官方文件仍逐字节一致**，仅包名与两处已记录的环境替换 |

## 五、编译期与 lint 门禁顺带修掉的问题

升级 Kotlin 2.5.0 / Compose 1.13.0 后 `lintDebug` 从"能过"变成 **4 个 error**。
它们不全是新问题，但都会挡住 `lintVitalRelease`，一并修掉：

| 位置 | 问题 | 处理 |
|---|---|---|
| `FreezeTileService.kt` | API 34 的 `startActivityAndCollapse(PendingIntent)` 在 `minSdk 33` 上是 `NewApi` 错误；而 API 33 只有已废弃的 `Intent` 重载 | 按 SDK 版本分两支：≥34 用 `PendingIntent`，33 用 `Intent`（`@SuppressLint("StartActivityAndCollapseDeprecated")` + 注释说明"不是为消警告而删分支"）。**这同时是一个真实崩溃修复**：旧代码在 Android 13 上点磁贴会 `NoSuchMethodError` |
| `HomeScreen.kt:649`、`SessionLock.kt:100-101` | Compose 1.13 新增 lint 规则 `LocalContextGetResourceValueCall`：在组合作用域里用 `LocalContext.current.getString` 不感知 configuration 变化 | `HomeScreen` 改用官方 `LocalResources.current`（configuration 感知）；`SessionLock` 把 `app_name` / `biometric_login` 用 `stringResource` 在组合期取好，再传进 `LaunchedEffect` |
| `GlacierShell.kt` | 用 `LocalConfiguration.screenWidthDp` 判断"窗口变宽了要复位分页偏移" | 改读 `LocalWindowInfo.current.containerSize.width`：分屏/自由窗口下屏幕宽度不变而窗口变了，用屏幕宽会漏判；这也与官方宽屏断点 `isWideLayout()` 同源 |
| `HomeScreen` / `SessionLock` / `SettingsPages`（5 处） | `mutableStateOf(0)` / `mutableStateOf(0f)` 装箱（`AutoboxingStateCreation`）；其中两个是滑块的逐帧值 | 换 `mutableIntStateOf` / `mutableFloatStateOf`，拖动滑块不再每帧装箱 |
| `AppComponents.kt` | `@Composable fun AppLabelTextStyle(...): TextStyle` 返回类型应为小写开头（`ComposableNaming`） | 改名 `appLabelTextStyle` |
| `PageFrame.kt` | `PageTopBar` 的 `modifier` 不是第一个可选参数（`ModifierParameter`） | 参数顺序调整（调用点全为具名参数，无影响） |
| `GlacierShell.kt` / `PageFrame.kt` | `systemBars` / `union` / `captionBar` / `displayCutout` / `Arrangement` / `Row` 六个导入是前几轮留下的死导入 | 删掉（对应代码早就不在了，只剩注释里提到这些名字） |

结果：`./gradlew :app:lintDebug` → **0 errors**（warnings 78 → 75，hints 6 → 1）。
剩下的 hint 是 `BgEffectElement` 未覆写 `inspectableProperties()`——官方 example 原样如此，
属"逐字节移植"的一部分，不改。

## 六、验证

```bash
./gradlew :app:compileDebugKotlin      # Kotlin 2.5.0 + rc04，零错误
./gradlew :app:assembleDebug           # BUILD SUCCESSFUL
./gradlew :app:testDebugUnitTest       # 全部通过
./gradlew :app:lintDebug               # 0 errors
```

编译期唯一需要新导入的是 `Constraints.constrainWidth/constrainHeight`
（Compose 1.13 起是 `androidx.compose.ui.unit` 的扩展函数）。

**仍需真机确认**（模拟器无法替代）：

1. 底部导航胶囊的底部留白从 24dp 变成官方 20dp（手势导航）/ `12+n`（三键），
   以及横屏带 caption bar 时的表现；
2. 新符号图标的观感（比旧 Glass 图标更接近系统图标：字重 330、无玻璃描边），
   特别是 `QuietMode`（冻结）与自绘雪花 FAB 图标放在一起时的视觉一致性；
3. `Remove1` / `Security1` / `Sort1` 三个带数字后缀的变体是否就是期望字形
   （旧集里它们没有编号，官方新集按"多字形加序号"命名，取 1 号）。

## 七、雪花统一为填充字形（R26 当日追加）

起因：菜单里「冻结」一行原本用官方 `QuietMode`（三条波浪线），和 FAB 的雪花语义不搭；
把自绘雪花放回同一行后，又出现两个观感问题——**它比邻居大一号**、**是线稿风格**。

### 7.1 官方到底有几套"填充"标准

先量了官方 `miuix-icons-symbol`（weight 330）的真实参数，不凭感觉：

| 指标 | 官方实测 | 旧自绘雪花 |
|---|---|---|
| 笔画宽度 | 1.5–1.6dp（`Info` / `Unlock` / `Search` 的水平中线量最细墨迹） | 1.9dp |
| 光学尺寸 | 16–19dp（`Info` 18.6、`Search` 18.1、`Tags` 18.1） | 22dp |
| 构造 | 可变字体轮廓，闭合实心路径 | `stroke` 描边 |

所以"达到官方填充"不是把 `stroke` 调粗，而是换构造：每段骨架生成**跑道形**（两端半圆）
闭合轮廓，所有子路径统一顺时针绕向，靠 `NonZero` 填充规则自然并集成一个实心字形。

### 7.2 做法与参数

- 几何沿用原雪花（3 主轴 + 12 分枝，分枝与相邻主轴平行，六向对称），按 0.88 等比缩到官方光学尺寸；
- 笔画取 **1.7dp**：官方是 1.5–1.6dp，但雪花全是斜线，同宽度下视觉更细，1.7dp 与 1.6dp 的波浪/三角并排才等重；
- 外沿 **19.4dp**（24dp 画布留 2.3dp 呼吸），与 `Info` 18.6 / `Tags` 18.1 同档；
- 15 段 → 15 个闭合子路径 → 单个 `ImageVector`（`fill = SolidColor`，无双色、无描边）。

### 7.3 全项目统一

`SnowflakeIcon.kt`（描边版）已删除，`SnowflakeFilledIcon.kt` 成为唯一来源：

| 位置 | 尺寸 | 说明 |
|---|---|---|
| 主页 FAB | 30dp 盒（字形 24.2dp） | 24dp 盒时字形只有 19.4dp，占 56dp 按钮 35%，实机偏小；30dp 盒 → 43%，与系统 FAB 比例一致 |
| 冻结菜单行 | 24dp 盒（字形 19.4dp） | 与 `Play` / `Timer` / `Pin` 同档，不再"大一号" |
| `ic_launcher_foreground` | 48.6 / 108 | 外接尺寸与上一版一致，只换填充语言 |
| `ic_brand_mark`（关于页） | 48.6 / 72 | 与启动器图标同源裁剪 |
| `ic_tile_frozen`（磁贴 / 通知小图标 / 快捷方式） | 18 / 24 | 上一版只有 10.8dp，放进磁贴比系统图标（信号/蓝牙约 18–20dp）明显偏小 |

三个 VectorDrawable 由同一份几何按各自比例生成（`pathData` 直接是跑道形轮廓，
`fillColor` 单色，磁贴再加 `tint`），不再是"三段 stroke 拼出来"的线稿。

### 7.4 验证

`assembleDebug` / `assembleRelease` / `testDebugUnitTest` / `lintDebug`（0 errors）全绿；
模拟器实拍核对 FAB、长按菜单、关于页品牌区、启动器图标、快捷设置磁贴五处，尺寸与笔画一致，无裁切。
