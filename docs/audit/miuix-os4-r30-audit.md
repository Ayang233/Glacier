# R30 · 升级 MIUIX 最新基线（v0.9.5-rc07 + 4）+ 七维度自造轮子复查

日期：2026-12-29

本轮按用户要求做两件事：

1. 把 MIUIX 从上一轮记录（R28，`73b8e854`）推进到当前官方 `main` 最新 `2cbbe810`，
   并基于该基线编译、安装官方 example APK 到 Android 16 模拟器对照；
2. 以该基线 + `miuix-skills`（compose-miuix-ui/miuix-skills，对应 `0.9.5-rc07`）为参照，
   按「组件结构与布局、尺寸与间距、圆角与形状、字阶与排版、色彩与材质、动效与交互反馈、状态与可访问性」
   七个维度重新扫描 Glacier，把仍是自造轮子的地方逐项换回官方组件 / token / 动效原语。

---

## 一、基线升级

| 项 | 上一轮（R28/R29） | 本轮（R30） |
|---|---|---|
| MIUIX commit | `73b8e854c59cb1d8e45de24fffa39ddd47e10835` | **`2cbbe8106ba3213f2bbd5d23015d24f99b8599cb`** |
| 官方 tag | `v0.9.5-rc06`（最新） | `v0.9.5-rc07`（`fd21be92`）；main = rc07 + 4 个提交 |
| `LIBRARY_VERSION` | `0.9.5` | `0.9.5`（未变） |
| commit 时间 / 标题 | 2026-12-27 / `fix: Release popup touches during exit animation (#556)` | 2026-12-29 / `library(icons): Add Font variable symbol (#561)` |
| 跨提交数 | — | **24 个提交**（`73b8e854..2cbbe810`） |
| Gradle / Kotlin / AGP | 9.9.4 / 2.5.0 / 9.5.3 | 不变（上游 `libs.versions.toml` 无版本变化） |
| activity-compose / Compose BOM | 1.13.1 / 2026.11.01 | 不变 |
| compileSdk / min / target | 37.2 / 33 / 36 | 不变 |

`73b8e854..2cbbe810` 中与本项目直接相关的变化：

| 提交 | 变化 | Glacier 处理 |
|---|---|---|
| `45e8c6bc` | **符号名规范化**：统一描边/填充对（`X` / `XFill`），去掉数字后缀与内部词缀。`HomeScreen`→`HomeFill`、`Sort1`→`Sort`、`Close1`→`Close`、`Security1`→`SecurityBolt`、`Remove1`→`Export`（字形逐字节相同，仅改名） | `ui/icons/MiuixSymbols.kt` 迁移 5 个名字；按 `miuix-skills` 图标规范拆出 `HomeFill`（导航目的地用填充）与 `Home`（菜单动作「添加到主屏幕」用描边）；「从主页移除」改用 `RemoveCircle`（旧 `Remove1` 字形实为 `Export`） |
| `bc8c16f1` | 新增 `miuix-preference` 的 `TextFieldPreference`（设置行：标题在起始端、输入靠结束端） | 不适用：Glacier 的文本输入都在 `GlassDialog`（标签命名）里，继续用官方 `GlassTextField` / `TextField` |
| `fafcda2e` / `bd59d5be` | `GlassBottomSheet` 静态标题栏为 `startAction` / `endAction` 提供 resting `GlassHeaderContext`；渐进遮罩改取 `surfaceContainer`；`containerColor` 默认回到 `GlassBottomSheetDefaults.containerColor()` | Glacier 未覆盖 `containerColor`，自动继承；标题栏按钮本来就是 `GlassIconButton`，直接受益于新的 resting 上下文 |
| `b461048b` | `GlassTopAppBar` 渐进模糊半径 32dp → 20dp、新增 `ProgressiveBlurOverhang = 18dp`；`GlassSearchOverlay` 复用该 overhang | 数值是库默认值，Glacier 未写死；`progressiveBlur = true` 与 `glassSearchBarTransition` 无需改动 |
| `b4d4fc0a` `7dd643f7` `4e515834` `3072499a` `9d4a4042` `4129aef7` `4297de6d` `c169fe86` `b6fe0599` `3552609e` `332b4480` `fefae382` `abf5e6d5` `923ed380` 等 | 模糊 / 玻璃 / squircle 着色器、边缘描边、离屏 tile、缓存优化（Android + Skiko），无公开 API 变化 | 库内部优化，自动受益 |
| `c27bc93b` | `NumberPicker` 拖拽与惯性释放时回传值 | Glacier 未使用 `NumberPicker` |
| `853eaa33` / `fd21be92` / `ab8cf257` 等 | CI、发布聚合、example 演示（底部弹层标题栏按钮改 `GlassIconButton` + 28dp 图标） | 与 Glacier 现状一致，无需改动 |

**破坏性 API 迁移**：仅 `miuix-icons-symbol` 的 5 个符号重命名让 `MiuixSymbols.kt` 编译失败，
按 `git diff -M` 的 `R` 对应关系改名后 `:app:assembleDebug` 直接通过；没有其他签名 / 默认值破坏。

---

## 二、七维度审计结论

| 维度 | 审计结论 | 本轮动作 / 证据 |
|---|---|---|
| 1. 组件结构与布局 | 页面骨架是官方 `Scaffold` + `GlassTopAppBar` / `TopAppBar` + `Card` / `BasicComponent` / `GlassCard`；底栏 `GlassNavigationBar`、侧栏 `GlassNavigationRail`、页签 `GlassSegmentedTabRow` / `GlassScrollableTabRow` / `TabRow`、搜索 `GlassSearchOverlay`、弹层 `GlassDialog` / `GlassBottomSheet` / `GlassTransformPopup`、FAB `GlassFloatingActionButton`、设置行 `SwitchPreference` / `ArrowPreference` / `SliderPreference` / `RadioButtonPreference` / `GlassDropdownPreference`、多选 `Checkbox` 全部为官方组件。**未发现**自绘对话框、底部弹层、列表项、卡片、Tab 行或按钮。 | 无新增自造；本轮仅按上游重命名迁移 `MiuixSymbols`（见 §一）。`PageFrame` / `PageInsets` / `TopLayer` 仍是官方 example 页面级组合的移植（库不导出），见 §四。 |
| 2. 尺寸与间距 | 页面横向留白取 `GlassTopAppBarDefaults.HorizontalPadding`（12dp）；行内边距 16dp、最小行高 56dp 取 `BasicComponentDefaults`；顶栏动作图标 24dp / 28dp、行图标 40dp、网格图标 56dp；主页网格 6dp 图文距 / 8dp 横距 / 16dp 纵距 / 12dp 圆角对齐官方 `IconPage`；弹层底部用 `rememberSheetBottomPadding()` 并入手势区与屏幕圆角；触摸目标由官方 `IconButton`（40dp）、`GlassIconButton`（44dp）、`GlassDialogButton`、`BasicComponent` 兜底。 | 未发现偏差；无新增硬编码常量。 |
| 3. 圆角与形状 | 普通圆角与 squircle 全部走官方路径：`Card` 内部 `squircleSurface`；`GlassDialogSurface` / `GlassBottomSheetSurface` 默认 `rememberSquircleShape(GlassShape(...))`；关于页品牌容器 `squircleSurface(24dp)`、品牌名 `textureBlur` 裁切 `rememberSquircleShape(GlassShape(CardDefaults.CornerRadius))`；应用图标 `squircleClip` / `squircleBackground`；全项目 `grep RoundedCornerShape|CircleShape` 只命中注释。 | 未发现 `RoundedCornerShape` / 自建 `clip`；RTL 物理角由最新 `GlassShape` 内部处理，无需调用方改动。 |
| 4. 字阶与排版 | 正文 / 标题 / 按钮 / 设置行 / 弹层按钮全部取 `MiuixTheme.textStyles.*`；`appLabelTextStyle` 只在官方 `footnote1` 上覆盖字号（产品设置「主页图标字号」），不自定义字重；关于页 35sp Bold 品牌名、版本 `body2` 逐条对齐官方 `AboutPage.kt`。 | 未发现自造 TextStyle / FontWeight（仅 `AboutScreen` 的官方同款 35sp Bold）。 |
| 5. 色彩与材质 | 唯一主题入口 `MiuixTheme` + `ThemeController`，无第二套色板 / Material；Glass 组件用 `GlassDefaults` / 默认材质，无手写 `.blur()`、`graphicsLayer` 模糊或着色；录制层统一 `rememberLayerBackdrop(backgroundColor = surface)` / `layerBackdrop`；玻璃弹层内的卡片用 `GlassCard`；关于页动态背景是官方 `AboutPage` 的 `BgEffect` 移植 + 官方 `textureBlur` / `BlurDefaults` / `AboutBlendTokens`。 | 未发现自建 GlassSurface / 模糊管线。`GlassBottomSheet` 遮罩色与 `containerColor` 默认值变更由库内部处理，Glacier 无覆盖。 |
| 6. 动效与交互反馈 | 页面转场 `NavTransitions.MiuixDefault` + `NavDisplayEffects`；分页 `PagerNavigationSpringSpec` / `springAnimateToPage`；弹层 `DialogMotion` / `SheetMotion` 由官方组件默认驱动；显隐 `CapturedAnimatedVisibility` + `GlassMotion.fadeIn/fadeOut/scaleIn/scaleOut/barExpand/barCollapse`；关于页标题 `folmeSpring(1.0f, 0.3f)`；主页网格按压为官方交互版 `Card`（`Sink` + `holdDownState`，`showIndication = false` 为 R29 既定取舍）；无自定义 `tween` / `spring` 插值，无手写 `interactionSource` / `indication`。 | 未发现自造动效；`BgEffect` 内的 `Animatable + spring(0.9, 35)` 为官方 example 原样移植。 |
| 7. 状态与可访问性 | 禁用态由官方 `BasicComponent` / `GlassDialogButton(enabled=)` / `Preference` 组件默认行为处理；只读勾选 `Checkbox(checked, onCheckedChange = null)`；按压 / 悬停 / 选中由官方 `Card` + `Checkbox` 承担；图标按钮都有 `contentDescription`；隐藏主页名称时标签节点保留行高并 `clearAndSetSemantics {}`、整格补 `contentDescription`。 | 未发现自绘选中描边 / 自造禁用态 / 自建按压层；本轮无改动。 |

---

## 三、代码改动清单

| 文件 | 改动 |
|---|---|
| `app/src/main/kotlin/com/ayang/glacier/ui/icons/MiuixSymbols.kt` | 迁到 R30 官方符号名：`HomeScreen`→`HomeFill`、`Sort1`→`Sort`、`Close1`→`Close`、`Security1`→`SecurityBolt`、`Remove1`→`Export`；`Remove` 改用 `RemoveCircle`；拆出 `HomeFill`（导航目的地）与 `Home`（菜单动作），并更新命名说明 |
| `app/src/main/kotlin/com/ayang/glacier/ui/GlacierShell.kt` | 底栏/侧栏的「主页」导航项改用 `MiuixSymbols.HomeFill`（填充字形） |
| `MIUIX_BASELINE.md` | 基线表、主线追踪、图标计数、已知差异、升级流程、R30 上游注意事项与 §10 变更记录同步至 `2cbbe810` |
| `docs/audit/miuix-os4-r30-audit.md` | 本文件 |
| `docs/verification/r30/*.png` | 本轮模拟器验证截图 |

`feature/common/AppActions.kt` 不变：菜单里的「添加到主屏幕」继续用 `MiuixSymbols.Home`，现在解析为官方描边 `Home`。

---

## 四、保留项及复核理由

| 项 | 保留理由 |
|---|---|
| `ui/icons/SnowflakeFilledIcon.kt` | 新基线新增了 `Font` 等符号；`Snow`（云 + 雪）、`Frost`（雪花 + 霜线）仍不是纯六向雪花，品牌标记 / 冻结 FAB 继续使用同一几何生成的填充雪花（与 R28 实测结论一致） |
| `ui/PageInsets.kt`、`ui/TopLayer.kt`、`ui/effect/*` | 官方 example 私有能力 / 效果的等价移植，库不导出；`ui/effect` 是官方 `AboutPage` 动态背景，参数原样 |
| `rememberSheetBottomPadding()` | 官方 `GlassBottomSheet` 仍把主体导航栏内边距交给调用方；该 helper 只用官方 `getRoundedCorner()` 并入手势区，不是自建弹层 |
| `PageMetrics` / `HomeGridMetrics` | MIUIX 不导出间距 token；数值逐条对齐官方 example（12dp 页面横向、40/56dp 图标、6/8/16dp 网格间距、12dp 单元圆角） |
| 关于页品牌区 35sp Bold / 88dp / 24dp | 逐条对齐官方 `AboutPage.kt` |
| `UiFeedback.toast()`、主页点击触感（`LocalHapticFeedback` + `ContextClick`） | R11 / 1.9.0 既有产品决策；系统 Toast 与官方触感 API 均不是自造 UI |
| `TopBarAction` / `SheetActionRow` / `AppRow` / `AppIconView` 薄封装 | 只在官方组件（`GlassIconButton` / `IconButton` / `BasicComponent` / `Checkbox` / `squircleClip`）上做状态选择与业务数据绑定，不重实现底层能力 |
| `GlassActionBar`、`GlassTopAppBar` alternate 插槽、`TextFieldPreference`、`GlassSearchOverlay.queryState` | 最新官方能力，但 Glacier 没有对应交互需求（无底部上下文操作栏、无按模式替换顶栏按钮、输入框在弹窗内、query 无需跨浮层读写），不为了用 API 而改产品结构 |

---

## 五、验证

### 5.1 构建与静态检查

```bash
./gradlew :app:assembleDebug         # BUILD SUCCESSFUL
./gradlew :app:testDebugUnitTest     # 3 个测试类 / 13 个用例，failures 0 / errors 0
./gradlew :app:lintDebug             # 0 errors, 76 warnings, 1 hint
tools/miuix-baseline.sh verify       # 基线校验通过：2cbbe8106ba3213f2bbd5d23015d24f99b8599cb
```

### 5.2 官方 example APK（最新基线实机对照）

```bash
cd ../miuix && ./gradlew :example:android:assembleDebug   # BUILD SUCCESSFUL
adb install -r example/android/build/outputs/apk/debug/Miuix-v1.1.0(1630)-debug.apk
```

安装为 `top.yukonga.miuix.uitest.debug`，启动正常；对照了主页（OS3 列表）与图标网格页
（`13-miuix-example-home.png`、`14-miuix-example-icon-grid.png`），渲染无异常。

### 5.3 Glacier 模拟器（`emulator-5554`，Android 16 / API 36，1080×2400 / 420dpi，GPU 渲染）

已安装本轮 `app/build/outputs/apk/debug/Glacier-debug.apk`（`com.ayang.glacier.debug`）。

| 场景 | 结果 | 证据 |
|---|---|---|
| 主页（浅色） | 顶栏三动作、应用网格、雪花 FAB、玻璃底栏正常 | `docs/verification/r30/01-home-light.png` |
| 应用页 | 列表行、冻结徽标、主页归属勾选框正常 | `02-apps-light.png` |
| 设置页 | 分组卡片、Preference 行正常 | `03-settings-light.png` |
| 主题设置二级页 | 返回按钮（28dp `ChevronBackward`）、开关 / 下拉 / 滑块正常 | `05-theme-settings-light.png` |
| 关于页 | 品牌容器 squircle、品牌名模糊、`GlassCard` 信息卡正常 | `06-about-light.png` |
| 长按锚点菜单 | 从图标原地展开，图标齐全；滚动到底部「添加到主屏幕」为描边 `Home`、「从主页移除」为 `RemoveCircle`、「加入白名单」为 `SecurityBolt` | `07-home-popup-light.png`、`15-home-popup-scrolled-light.png` |
| 标签编辑底部弹层 | 顶部 squircle、底部避让手势区，标题栏按钮正常 | `08-tag-sheet-light.png` |
| 新建标签对话框 | `GlassDialog` squircle、`GlassTextField`、`GlassDialogButton` 正常 | `09-tag-dialog-light.png` |
| 主页多选态 | 副标题「已选 1 个 · 默认」、图标右上角 `Checkbox`、FAB 正常 | `10-multiselect-light.png` |
| 深色主页（系统 night yes） | 深色 surface、玻璃底栏胶囊正常 | `11-home-dark.png` |
| 横屏（2400×1080） | 宽屏断点触发，顶部折叠玻璃侧栏胶囊、FAB、手势区正常 | `12-home-landscape.png` |
| 官方 example APK | 最新基线 example 主页 / 图标网格页正常 | `13-miuix-example-home.png`、`14-miuix-example-icon-grid.png` |
| 日志 | `adb logcat -d -b crash` 为空，`FATAL EXCEPTION` 命中 0 | — |

> 未验证项：真机玻璃光学（L3）仍只代表模拟器 GPU 渲染；冻结业务链路的多后端（Shizuku / Dhizuku / DeviceOwner 等）不在本轮范围。
