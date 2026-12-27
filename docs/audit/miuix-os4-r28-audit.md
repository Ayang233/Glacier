# R28 · 升级 MIUIX 最新基线 + 七维度自造轮子全量清查

日期：2026-12-27

本轮按用户要求做两件事：

1. 把 MIUIX 从上一轮记录（R27，`d15a2e27`）推进到当前官方 `main` 最新 `73b8e854`，并在模拟器上编译、安装官方 example APK 做视觉对照；
2. 以该基线为参照，按「组件结构与布局、尺寸与间距、圆角与形状、字阶与排版、色彩与材质、动效与交互反馈、状态与可访问性」七个维度重新扫描 Glacier，把仍是自造轮子的地方逐项换回官方组件 / token / 动效原语。

---

## 一、基线升级

| 项 | 上一轮（R27） | 本轮（R28） |
|---|---|---|
| MIUIX commit | `d15a2e27`（`v0.9.5-rc04` + 3） | **`73b8e854c59cb1d8e45de24fffa39ddd47e10835`** |
| 官方 tag | `v0.9.5-rc04` | **`v0.9.5-rc06`（最新 tag）；main = rc06 + 50 个提交** |
| `LIBRARY_VERSION` | `0.9.5` | `0.9.5`（未变） |
| commit 时间 / 标题 | 2026-12-04 / `chore(deps): ...` | 2026-12-27 / `fix: Release popup touches during exit animation (#556)` |
| 跨提交数 | — | **72 个提交**（`d15a2e27..73b8e854`） |
| Gradle | 9.9.3 | **9.9.4**（wrapper 已同步） |
| Kotlin / AGP | 2.5.0 / 9.5.3 | 2.5.0 / 9.5.3（不变） |
| activity-compose | 1.13.0 | **1.13.1**（与上游 `libs.versions.toml` 对齐） |
| Compose BOM | 2026.11.01 → androidx.compose 1.13.0 | 不变 |
| compileSdk / min / target | 37.2 / 33 / 36 | 不变 |

`d15a2e27..73b8e854` 中与本项目直接相关的变化：

| 提交 | 变化 | Glacier 处理 |
|---|---|---|
| `2e2ca714` | 统一控件平滑圆角与边缘光照：`GlassShape.smoothing` → `extension(1..2)`，`LocalSquircleEnabled` 覆盖 Miuix 组件与玻璃表面；example 新增 `rememberSurfaceShape(radius)` | 关于页品牌名 `textureBlur` 的裁切形状改用 `rememberSquircleShape(GlassShape(CardDefaults.CornerRadius))`；主页网格单元交给官方 `Card.squircleSurface`；对话框 / 底部弹层组件默认路径已是 `GlassDialogSurface` / `GlassBottomSheetSurface` 的 `GlassShape + rememberSquircleShape` |
| `b149b24b` | 新增官方 `GlassActionBar`；`GlassTopAppBar` 支持 `showAlternateButtons` / `alternateNavigationIcon` / `alternateActions`；`GlassNavigationBar` 新增 `capsuleMaxWidth`、`trailingAction`，并改进栏间转场 | 底部导航接入 `capsuleMaxWidth = GlassNavigationBarDefaults.maxWidth(items)` 与 `widthIn(max = ...)`，居中且大屏不无限拉宽；Glacier 顶栏动作插槽不随状态替换，暂不需要 alternate 插槽；无底部上下文操作栏，不引入 `GlassActionBar` |
| `ac88df87` / `d035bac1` / `797f6c2e` / `5c732e11` | 导航栏底部间距改由屏幕圆角半径推导（`(R × 0.38).coerceIn(12.dp, 28.dp)`），并修复大底部 inset / 固定栏 / 横向阴影 | 已开启 `defaultWindowInsetsPadding`（默认 true），本次自动受益；不再自算 inset |
| `35646348` | `GlassSearchOverlay` 支持外部 hoist `queryState` | Glacier 使用官方默认内部 `TextFieldState`（关闭即清空）；不是自造状态，保持 |
| `11f6898c` | `Checkbox` 新增 Boolean 重载（`checked` + `onCheckedChange`，可空） | 列表行 / 主页网格只读勾选框改用 Boolean 重载；三态标签分组继续用 `ToggleableState` 重载 |
| `07186eb1` | 修复底部弹层回弹关闭动画 | 库内部修复，自动受益 |
| `0897f512` / `73b8e854` | 导航中断后的 settle 物理对齐、退出动画期间释放弹层触摸 | 库内部修复，自动受益 |
| `080933fa` / `301cdfcc` | 新增大量可变符号（含 `Frost`、`SnowSnowing`、`ColdWave`、`Blizzard`、`InfoFill`） | 通过官方 example APK 实机查看：`Frost` 是「雪花 + 底部两条霜线」，`SnowSnowing` 是天气云雪；仍不是品牌用的纯雪花，保留自绘品牌标记，详见 §四 |
| 其他 | 导航栏 / 侧栏 inset 对齐、ColorPicker / Slider / NumberPicker 等演示页改动 | 与 Glacier 现有页面无直接 API 影响 |

> 说明：`tools/miuix-baseline.sh verify` 会从 `MIUIX_BASELINE.md` 抓取 40 位 commit；此前文件只写了 8 位短 hash，导致 `verify` 报「没有找到 MIUIX commit 记录」。本轮已在基线文档写入完整 40 位 SHA，复验通过。

**破坏性 API 迁移**：最新 `rememberLayerBackdrop` 移除了旧的 `{ drawRect(...); drawContent() }` lambda，改为 `rememberLayerBackdrop(backgroundColor = ...)`；旧调用在 4 处直接编译失败。已迁移：

- `ui/GlassEnvironment.kt:104-105` `rememberSurfaceBackdrop`
- `ui/GlacierShell.kt:191` `rootBackdrop`
- `feature/about/AboutScreen.kt:157` `aboutBackdrop`
- `feature/api/ApiActivity.kt:359` 独立窗口 backdrop

---

## 二、七维度审计结论

| 维度 | 审计结论 | 本轮动作 / 证据 |
|---|---|---|
| 1. 组件结构与布局 | 页面骨架是官方 `Scaffold` + `GlassTopAppBar` / `TopAppBar` + `Card` / `BasicComponent` / `GlassCard`；底栏 `GlassNavigationBar`、侧栏 `GlassNavigationRail`、页签 `GlassSegmentedTabRow` / `GlassScrollableTabRow`、搜索 `GlassSearchOverlay`、弹层 `GlassDialog` / `GlassBottomSheet` / `GlassTransformPopup` 均为官方组件。**发现**：主页网格单元自己拼 `Column + pressable + combinedClickable + indication + HoldDown emit`，重复了官方 `Card` 的交互与按压管线。 | 主页网格单元改为官方交互版 `Card`（透明底色、`insideMargin = 0`、`cornerRadius = 12dp`、`onClick` / `onLongPress`、`pressFeedbackType = Sink`、`showIndication = true`、`holdDownState = holding`）。点击/长按/指示层/下沉/保持按下全部由 Card 处理，见 `HomeScreen.kt:758-825`。 |
| 2. 尺寸与间距 | 页面横向 12dp 取 `GlassTopAppBarDefaults.HorizontalPadding`；卡片行内边距 16dp 取 `BasicComponentDefaults.InsideMargin`；列表行高 56dp、图标 40dp、弹层标题栏 padding 均由官方组件默认值给出；主页网格 80dp 单元格 / 6dp 图文距 / 8dp 横距 / 16dp 纵距来自官方 `IconPage` 与产品规范。**发现**：底栏只靠 `fillMaxWidth`，没有使用最新官方 `maxWidth(items)` / `capsuleMaxWidth`，在平板/横屏会被拉得过宽。 | 底部导航按最新 `GlassPage` 结构：外层 `Box` 负责 `appPageHorizontalInsets()` + 24dp 页边距并居中，`GlassNavigationBar` 传 `widthIn(max = maxWidth(items))` + `capsuleMaxWidth = maxWidth(items)`，见 `GlacierShell.kt:345-380`。实测 3 项胶囊在 411dp 屏收窄到 262dp 并居中。 |
| 3. 圆角与形状 | 官方组件默认 shape 全部走官方 squircle：`Card` 用 `squircleSurface`，`GlassDialogSurface` → `rememberSquircleShape(GlassShape(cornerRadius))`（`GlassDialogSurface.kt:79`），`GlassBottomSheetSurface` → `rememberSquircleShape(GlassShape(topStart/topEnd, bottom=0))`（`GlassBottomSheetSurface.kt:156-160`），均受 `LocalSquircleEnabled` 控制。**发现**：关于页品牌名模糊裁切仍是自建 `RoundedCornerShape(CardDefaults.CornerRadius)`，绕过了官方 `LocalSquircleEnabled` 与 `GlassShape`。 | 删除 `BrandLogoBlurShape`，在 `AboutBrandHeader` 内改为 `rememberSquircleShape(remember { GlassShape(CardDefaults.CornerRadius) })` 并传给 `textureBlur(shape = ...)`，见 `AboutScreen.kt:365-408`。应用图标 / 品牌容器继续用官方 `squircleClip` / `squircleSurface`；普通圆弧不强制伪 squircle。 |
| 4. 字阶与排版 | 正文、标题、按钮、设置行、弹层按钮均取 `MiuixTheme.textStyles.*`（`body2` / `footnote1` / `footnote2` / `headline1` / `button`）；关于页 35sp Bold 品牌名对齐官方 AboutPage。**发现**：`appLabelTextStyle` 在 `footnote1` 上额外写死 `FontWeight.Medium`，自造了官方 TextStyle 没有的字重。 | 删除自定义 `FontWeight.Medium` 与 `FontWeight` 导入；`appLabelTextStyle = MiuixTheme.textStyles.footnote1.copy(fontSize = ...)`，产品设置只覆盖字号，其余属性跟随官方 TextStyle，见 `AppComponents.kt:101-104`。 |
| 5. 色彩与材质 | 主题唯一入口 `MiuixTheme` + `ThemeController`；无自建色板、无第二套 Material；Glass 组件均用 `GlassDefaults.Style` / `GlassMaterials` 默认材质，无手写模糊/着色；About 页 `textureBlur` 使用官方 `BlurDefaults` + 官方 example 的 `AboutBlendTokens`。**发现**：4 处 old `rememberLayerBackdrop` 手动 `drawRect + drawContent` 与最新官方 API 不一致且编译失败。 | 全部改用 `rememberLayerBackdrop(backgroundColor = surface)` / `rememberSurfaceBackdrop(surface)`；不新增任何自建 GlassSurface / 模糊管线。 |
| 6. 动效与交互反馈 | 页面转场 `NavTransitions.MiuixDefault` + `NavDisplayEffects`；分页 `PagerNavigationSpringSpec` / `springAnimateToPage`；弹层 `DialogMotion` / `SheetMotion`（官方默认）；可见性显隐用 `CapturedAnimatedVisibility` + `GlassMotion`；关于页标题用官方 `folmeSpring(1.0f, 0.3f)`。**发现**：FAB 淡入淡出用了 `GlassMotion.barExpand()` / `barCollapse()`（栏展开弹簧）而不是淡入淡出 token；主页启动按压手写 HoldDown emit/release。 | FAB 改为 `fadeIn(GlassMotion.fadeIn()) + scaleIn(GlassMotion.scaleIn())` / `fadeOut(GlassMotion.fadeOut()) + scaleOut(GlassMotion.scaleOut())`，见 `HomeScreen.kt:386-390`。按压/保持按下交回官方 Card，不再自定义插值或手动 emit。 |
| 7. 状态与可访问性 | 禁用态由官方 `SwitchPreference` / `ArrowPreference` / `GlassDialogButton(enabled=)` 处理；多选勾选统一官方 `Checkbox`；隐藏主页名称时把 `contentDescription` 补回整格；`SheetActionRow` 只补偿 BasicComponent 未下发的图标禁用色。**发现**：只读勾选框仍用 `ToggleableState(onHome)` 手工映射；网格根节点通过手动 `semantics` 与自建手势拼可访问状态。 | 只读勾选框改用最新 Boolean 重载 `Checkbox(checked = ..., onCheckedChange = null)`（`AppComponents.kt:207`、`HomeScreen.kt:806`）；网格交互与 disabled / pressed / selected 语义由官方 Card + Checkbox 提供；仍保留隐藏名称时的整格 `contentDescription`。 |

---

## 三、代码改动清单

| 文件 | 改动 |
|---|---|
| `app/src/main/kotlin/com/ayang/glacier/ui/GlassEnvironment.kt` | `rememberSurfaceBackdrop` 改用 `rememberLayerBackdrop(backgroundColor = color)` |
| `app/src/main/kotlin/com/ayang/glacier/ui/GlacierShell.kt` | 根录制层迁移新 API；底栏按最新 `GlassPage` 加外层居中 `Box`、`widthIn(max = maxWidth(items))`、`capsuleMaxWidth = maxWidth(items)` |
| `app/src/main/kotlin/com/ayang/glacier/feature/about/AboutScreen.kt` | aboutBackdrop 迁移新 API；品牌名模糊裁切形状改为官方 `GlassShape + rememberSquircleShape`，删除 `RoundedCornerShape` 与 `BrandLogoBlurShape` |
| `app/src/main/kotlin/com/ayang/glacier/feature/api/ApiActivity.kt` | 独立窗口 backdrop 迁移新 API |
| `app/src/main/kotlin/com/ayang/glacier/feature/common/AppComponents.kt` | 标签样式去掉自定义 `FontWeight.Medium`；列表只读勾选框改用 Boolean 重载 |
| `app/src/main/kotlin/com/ayang/glacier/feature/home/HomeScreen.kt` | 网格单元从手写按压栈改为官方交互 `Card`（Sink + Indication + HoldDown）；选中 Checkbox 用 Boolean 重载；FAB 淡入淡出改用 `GlassMotion.fadeIn/fadeOut`；清理不再需要的 interactionSource / 协程导入与手写 HoldDown 代码（点击触感保留为回调内的官方 `LocalHapticFeedback` + `ContextClick`） |
| `gradle/libs.versions.toml` | `activityCompose` 1.13.0 → 1.13.1（对齐上游） |
| `gradle/wrapper/gradle-wrapper.properties` | Gradle 9.9.3 → 9.9.4（对齐上游） |
| `MIUIX_BASELINE.md` | 基线、工具链、组件使用表、定制边界、已知差异、升级流程与变更记录同步至 `73b8e854` |
| `docs/audit/miuix-os4-r28-audit.md` | 本文件 |

---

## 四、保留项及理由（复核后仍不是自造轮子）

| 项 | 保留理由 |
|---|---|
| `ui/icons/SnowflakeFilledIcon.kt` | 最新官方符号库新增了 `Frost` / `SnowSnowing` / `ColdWave` / `Blizzard`。已在最新官方 example APK 的 Icon 页搜索并查看：`Frost` 是「雪花 + 底部两条霜线」，`SnowSnowing` 是天气「云 + 雪」，`ColdWave` / `Blizzard` 是气象语义；仍没有纯六向雪花。品牌标记 / FAB 需要与品牌图形一致的纯雪花，继续使用同一几何生成的 `SnowflakeFilledIcon`。证据见 `docs/verification/r28/15-miuix-example-search-frost.png`、`16-miuix-frost-icon-crop.png`。 |
| `ui/PageInsets.kt`、`ui/TopLayer.kt`、`ui/effect/*` | 官方 example 私有能力 / 效果的等价移植：库不导出这些 API。`TopLayer.kt` 与最新官方版本一致；`PageInsets.kt` 是旧版 `PageUtils` 的页面级契约子集，最新版新增的 `useDefaultBarInsets` / `whenHidden` 在 Glacier 不使用（顶栏始终显式 `defaultWindowInsetsPadding=false` + `appPageTopBarInsets()`）；`effect` 是官方 AboutPage 的动态背景移植，仅做包名与主题判定适配。 |
| `rememberSheetBottomPadding()` | `GlassBottomSheet` 的最新文档仍把主体导航栏内边距交给调用方（`insideMargin` 底部为 0）；该 helper 只用官方 `getRoundedCorner()` 并并入手势区 `mandatorySystemGestures`，不是自建弹层。 |
| `PageMetrics.SectionGap/BottomGap/ListAppIcon/GridAppIcon`、`HomeGridMetrics` | MIUIX 不导出间距 token；数值逐条对齐官方 example（12dp 卡片间距、40dp 行图标、80dp 网格单元等）。 |
| 关于页品牌名 35sp Bold / 88dp 容器 / 24dp 圆角 | 逐条对齐最新官方 `AboutPage.kt` 的品牌展示区，不是自造排版层。 |
| `UiFeedback.toast()` | 调用点含 Worker / Receiver / 快捷方式等无 Composition 上下文；页面级浮层会遮挡 Snackbar。系统 Toast 不是自建 UI。 |
| 主页点击触感 | 1.9.0 已有的产品反馈，使用官方 `LocalHapticFeedback` + `HapticFeedbackType.ContextClick`；视觉按压层 / 下沉 / 启动中保持按下仍由官方交互版 `Card` 负责。 |
| `TopBarAction` 薄封装 | 只是按 `LocalGlassActive` 在官方 `GlassIconButton` / `IconButton` 之间选一个；两个组件、尺寸和按压反馈都是官方的。 |
| `GlassActionBar` / `GlassTopAppBar` alternate 插槽 | 最新官方能力，但 Glacier 目前没有「底栏切换为上下文操作栏」或「顶栏动作插槽按模式替换」的交互，不为了用 API 而改产品结构。 |
| `GlassSearchOverlay` 的 `queryState` | 当前使用官方默认内部状态（关闭即清空）；hoist 是可选的调用方能力，当前没有跨浮层读写 query 的需求。 |
| 二级页切 Tab 不走 `InstantNavTransition`、Toast、隐藏应用名称、预测性返回开关 | 与 R11/R16/R22 结论一致：官方库不导出对应能力或属产品决策，保持原实现与说明。 |

---

## 五、验证闭环

### 5.1 官方 MIUIX 最新基线 APK（先编译、再查看）

```bash
cd ../miuix
./gradlew :example:android:assembleDebug
# BUILD SUCCESSFUL in 1m 53s
# example/android/build/outputs/apk/debug/Miuix-v1.1.0(1606)-debug.apk
adb install -r .../Miuix-v1.1.0(1606)-debug.apk
```

在 Android 16 模拟器实际打开官方 example：

- Home（`docs/verification/r28/13-miuix-example-home.png`）：5 项 `GlassNavigationBar` 实测胶囊宽约 340dp（官方 `maxWidth(5)=344dp`）；
- Icon 页（`14-miuix-example-icon-grid.png`）：网格单元 corner 12dp、标签 `footnote2`、无额外卡片底；
- 搜索 `Frost`（`15-miuix-example-search-frost.png`、`16-miuix-frost-icon-crop.png`）：确认新增符号字形，作为雪花是否可替换的依据。

### 5.2 Glacier 构建与静态检查

```bash
./gradlew :app:assembleDebug          # BUILD SUCCESSFUL
./gradlew :app:testDebugUnitTest      # BUILD SUCCESSFUL（全部单测通过）
./gradlew :app:lintDebug              # BUILD SUCCESSFUL：0 errors, 76 warnings, 1 hint
```

> lint 的 1 个 hint 仍是 `ui/effect/BgEffectModifier.kt` 的 `ModifierNodeInspectableProperties`，来自官方 example 原样移植；warnings 与上一轮（75→76）的差异为上游/工具版本变化，无新增 lint error。

### 5.3 Android 16 模拟器（`emulator-5554`，1080×2400 / 420dpi，GPU 渲染）

已安装 `app/build/outputs/apk/debug/Glacier-debug.apk` 并完成以下真实操作与截图（均在 `docs/verification/r28/`）：

| 场景 | 结果 | 证据 |
|---|---|---|
| 主页（浅色） | 底部胶囊按 `maxWidth(3)=262dp` 居中收窄；网格图标/标签正常、无截断；FAB 在胶囊上方不重叠 | `01-glacier-home.png` |
| 应用页 | 卡片行、勾选框、排序/筛选按钮布局正常 | `02-glacier-apps.png` |
| 设置页 | 分组卡片、下拉/开关行内边距正常 | `03-glacier-settings.png` |
| 关于页 | 品牌容器 squircle、模糊品牌名、信息卡正常；模糊裁切形状切换后无异常 | `04-glacier-about.png` |
| 主页长按锚点菜单 | 从被按格原地展开，`GlassTransformPopup` 圆角/宽度/滚动正常 | `05-glacier-home-popup.png` |
| 标签编辑底部弹层 | 顶部 squircle、底部留白、卡片与按钮正常 | `06-glacier-tag-sheet.png` |
| 新建标签对话框 | 玻璃对话框 squircle、输入框/按钮/禁用态正常 | `07-glacier-tag-dialog.png` |
| 多选 + 批量锚点菜单 | 副标题显示已选数量；选中勾选框与批量菜单正常 | `08-glacier-batch-menu.png` |
| 深色主页 / 设置 | 对比度、胶囊、卡片材质正常 | `09-glacier-home-dark.png`、`10-glacier-settings-dark.png` |
| 横屏设置 | 折叠玻璃侧栏位于顶部居中，内容让位正常，无覆盖 | `11-glacier-landscape.png` |
| 动效录屏（2fps 抽帧） | 长按菜单展开/关闭、水平分页切换均连续；无空白帧、闪烁、卡住 | `12-glacier-motion-contact-sheet.png` |

日志检查（`adb logcat -d`）：`FATAL EXCEPTION` 命中 **0**、`Process: com.ayang.glacier` 崩溃 **0**、`Miuix: Skipping backdrop`（自采样保护命中）**0**。

### 5.4 基线校验

```bash
tools/miuix-baseline.sh verify
# 基线校验通过：73b8e854c59cb1d8e45de24fffa39ddd47e10835
```

### 5.5 仍需真机确认

- 真机硬件光学（尤其玻璃折射、边缘光、动态模糊）与模拟器 GPU 仍有观感差异，L3 像素结论仍以真机为准；
- 冻结业务六条后端、自动冻结 Worker、通知/使用情况权限等系统链路仍需真机 / 授权环境验证（与 R26 结论一致，本轮未触碰业务层）。
