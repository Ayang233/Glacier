# R31 · 升级 MIUIX 最新基线（v0.9.5-rc08）+ 七维度自造轮子复查

日期：2026-12-30

本轮按用户要求做两件事：

1. 把 MIUIX 从上一轮记录（R30，`2cbbe810`）推进到当前官方最新 `main` / 最新 tag `v0.9.5-rc08`
   （`14a5fe7c`），并基于该基线编译、安装官方 example APK 到 Android 16 模拟器对照；
2. 以该基线 + `miuix-skills`（compose-miuix-ui/miuix-skills，对应 `0.9.5-rc07`）为参照，
   按「组件结构与布局、尺寸与间距、圆角与形状、字阶与排版、色彩与材质、动效与交互反馈、状态与可访问性」
   七个维度重新扫描 Glacier，把仍是自造轮子的地方逐项换回官方组件 / token / 动效原语。

---

## 一、基线升级

| 项 | 上一轮（R30） | 本轮（R31） |
|---|---|---|
| MIUIX commit | `2cbbe8106ba3213f2bbd5d23015d24f99b8599cb` | **`14a5fe7c8f897f65f3041bc3348b19a1b7fc89cd`** |
| 官方 tag | `v0.9.5-rc07`（`fd21be92`）；main = rc07 + 4 | **`v0.9.5-rc08`（`14a5fe7c`）；main 与 tag 重合** |
| `LIBRARY_VERSION` | `0.9.5` | `0.9.5`（未变） |
| commit 时间 / 标题 | 2026-12-29 / `library(icons): Add Font variable symbol (#561)` | 2026-12-30 / `fix: Hide IME only when closing the focused dialog` |
| 跨提交数 | — | **12 个提交**（`2cbbe810..14a5fe7c`） |
| Gradle / Kotlin / AGP | 9.9.4 / 2.5.0 / 9.5.3 | 不变（上游 `libs.versions.toml` 无版本变化） |
| activity-compose / Compose BOM | 1.13.1 / 2026.11.01 | 不变 |
| compileSdk / min / target | 37.2 / 33 / 36 | 不变 |
| 本地补丁 | `tools/miuix-composite-build.patch` 已应用 | 同一补丁，`git apply --check` 通过后重新应用 |

> 升级链路备注：`../miuix` 是 `--filter=blob:none` 的 partial clone，且本机到 github 的连接不稳定。
> 本轮先 `git fetch --filter=blob:limit=30m origin main` 把新 blob 批量取回，再
> `git checkout --detach 14a5fe7c` + `git apply` 补丁；`tools/miuix-baseline.sh verify` 校验通过。
> 已在 `MIUIX_BASELINE.md` §8 记录，供下次升级参考。

`2cbbe810..14a5fe7c` 中与本项目相关的变化：

| 提交 | 变化 | Glacier 处理 |
|---|---|---|
| `5f9d8ace` `48795841` `b87a3499` `41c85734` `db780fdf` | **Glass 混合着色器重写**：新增 `internal/GlassColorBlend.kt`（删 `GlassShader` / `GlassUniforms`），按常见材质栈特化混合、三层以上拆两遍、复用暗色 tint 着色器、默认遮罩色并进混合管线 | 库内部优化，所有 `Glass*` 组件自动受益；Glacier 无自建玻璃材质 / 着色器，无需改动 |
| `cc064acc` | `GlassNavigationBar` / `GlassNavigationRail` 徽标保持正圆并夹在胶囊内；`Badge` 字号上限 1.2×、按最大边成圆 | Glacier 不使用导航徽标 / Badge，不适用 |
| `ad63f881` | `GlassDropdownPreference` 连续快点不再卡住展开状态（`mounted` 改普通状态 + `popupOpened` 标记 + 每次挂载新 `visibleState`）；`GlassDropdownPopup` / `GlassIconDropdownMenu` / `GlassSecondaryPopup` 同步 | Glacier 的设置页工作模式 / 主题 / 图标包 / 磁贴动作 / 快捷方式动作全部走 `GlassDropdownPreference`，直接受益；实测展开的下拉浮层渲染正常（`04-settings-dropdown-light.png`） |
| `9584eaf5` | `MiuixPopupUtils` 用 `movableContentOf` 延后插入，弹层打开首帧内容即最新（#562） | 作用于走 `MiuixPopupHost` 的 `GlassDialog` / `GlassBottomSheet` 等；`GlassTransformPopup` 是就地绘制、不经过该路径，Glacier 的「菜单首项预热」保留（见 §四） |
| `40b062d8` `3834c4f7` | `squircleSurface` / `squircleClip` 改用缓存离屏层（按 64px 对齐后超 4096px / 4096×2160px² 跳过）、`squircleBackground` / `squircleBorder` 不再自动失效；`docs/guide/squircle.md` 新增「场景选型」表 | Glacier 的形状全部走官方 squircle 路径（应用图标 `squircleClip` / 占位 `squircleBackground`、关于页品牌容器 `squircleSurface`、品牌名裁切 `rememberSquircleShape(GlassShape(...))`），与「场景选型」表一致，无需换 API |
| `f68fd9fb` | 文档：squircle 平台行为与选型指引 | 对照复核，见 §二 维度 3 |
| `14a5fe7c` | `DialogContentLayout` 只在关闭「持有焦点的对话框」时隐藏 IME | 标签命名 `GlassDialog` 内含 `GlassTextField`，直接受益 |

**破坏性 API 迁移**：无。12 个提交没有公开签名 / 默认值破坏，基线切换后 `:app:assembleDebug` 直接通过。

---

## 二、七维度审计结论

| 维度 | 审计结论 | 本轮动作 / 证据 |
|---|---|---|
| 1. 组件结构与布局 | 页面骨架是官方 `Scaffold` + `GlassTopAppBar` / `TopAppBar` + `Card` / `BasicComponent` / `GlassCard`；底栏 `GlassNavigationBar`、侧栏 `GlassNavigationRail`、页签 `GlassSegmentedTabRow` / `GlassScrollableTabRow` / `TabRow`、搜索 `GlassSearchOverlay`、弹层 `GlassDialog` / `GlassBottomSheet` / `GlassTransformPopup` / `GlassDropdownPreference`、FAB `GlassFloatingActionButton`、设置行 `SwitchPreference` / `ArrowPreference` / `SliderPreference` / `RadioButtonPreference`、多选 `Checkbox` 全部为官方组件。**未发现**自绘对话框、底部弹层、列表项、卡片、Tab 行或按钮。 | 仅一处按 miuix-skills `optional.md#icon-style` 调整导航目的地图标（见维度 5）；`PageFrame` / `PageInsets` / `TopLayer` 仍是官方 example 页面级组合的移植（库不导出），见 §四 |
| 2. 尺寸与间距 | 页面横向留白取 `GlassTopAppBarDefaults.HorizontalPadding`（12dp）；行内边距 16dp、最小行高 56dp 取 `BasicComponentDefaults`；顶栏动作图标 24dp / 28dp、行图标 40dp、网格图标 56dp；主页网格 6dp 图文距 / 8dp 横距 / 16dp 纵距 / 12dp 圆角对齐官方 `IconPage`；弹层底部用 `rememberSheetBottomPadding()` 并入手势区与屏幕圆角；触摸目标由官方 `IconButton`（40dp）、`GlassIconButton`（44dp）、`GlassDialogButton`、`BasicComponent` 兜底。 | **发现并修复**：Shell 的 `searchTop` 漏了侧栏 `MinTopInset` 顶部让位（`railInset = (GlassNavigationRailDefaults.MinTopInset - safeTop).coerceAtLeast(0.dp)`），与官方 `AppContent.kt:268-276` 不一致；已按官方公式补上并改用官方 token。其余无偏差 |
| 3. 圆角与形状 | 普通圆角与 squircle 全部走官方路径：`Card` 内部 `squircleSurface`；`GlassDialogSurface` / `GlassBottomSheetSurface` 默认 `rememberSquircleShape(GlassShape(...))`；关于页品牌容器 `squircleSurface(24dp)`、品牌名 `textureBlur` 裁切 `rememberSquircleShape(GlassShape(CardDefaults.CornerRadius))`；应用图标 `squircleClip` / `squircleBackground`；全项目 `grep RoundedCornerShape\|CircleShape` 只命中注释。 | 对照最新 `docs/guide/squircle.md`「场景选型」：静态卡片 / 滚动列表项用 `squircleSurface` / `squircleClip`、仅背景用 `squircleBackground`、自定义绘制才用 `Path.addSquircleRect` —— Glacier 现有选型均落在推荐行；无自建 `clip` / `RoundedCornerShape`。对话框和底部弹层未覆盖 `cornerRadius` / `shape`，自动走 squircle 路径 |
| 4. 字阶与排版 | 正文 / 标题 / 按钮 / 设置行 / 弹层按钮全部取 `MiuixTheme.textStyles.*`；`appLabelTextStyle` 只在官方 `footnote1` 上覆盖字号（产品设置「主页图标字号」），不自定义字重；关于页 35sp Bold 品牌名、版本 `body2` 逐条对齐官方 `AboutPage.kt`。 | 未发现自造 TextStyle / FontWeight（仅 `AboutScreen` 的官方同款 35sp Bold）。`grep TextStyle(\|FontWeight` 仅命中该处与 `appLabelTextStyle` |
| 5. 色彩与材质 | 唯一主题入口 `MiuixTheme` + `ThemeController`，无第二套色板 / Material；Glass 组件用 `GlassDefaults` / 默认材质，无手写 `.blur()`、`graphicsLayer` 模糊或着色；录制层统一 `rememberLayerBackdrop(backgroundColor = surface)` / `layerBackdrop`；玻璃弹层内的卡片用 `GlassCard`；关于页动态背景是官方 `AboutPage` 的 `BgEffect` 移植 + 官方 `textureBlur` / `BlurDefaults` / `AboutBlendTokens`。 | **发现并修复**：底栏 / 侧栏的「设置」目的地用的是描边 `Settings`，miuix-skills `optional.md#icon-style` 与官方 `AppContent` 的导航项都要求**目的地用填充字形**（官方底栏用 `SettingsFill`，实测官方 example APK 底栏正是黑色实心六边形）。已换成官方 `SettingsFill`；「主页」保持 `HomeFill`，「应用」无填充符号保留 `GridView`，菜单动作仍用描边 `Home` |
| 6. 动效与交互反馈 | 页面转场 `NavTransitions.MiuixDefault` + `NavDisplayEffects`；分页 `PagerNavigationSpringSpec` / `springAnimateToPage`；弹层 `DialogMotion` / `SheetMotion` 由官方组件默认驱动；显隐 `CapturedAnimatedVisibility` + `GlassMotion.fadeIn/fadeOut/scaleIn/scaleOut/barExpand/barCollapse`；关于页标题 `folmeSpring(1.0f, 0.3f)`；主页网格按压为官方交互版 `Card`（`Sink` + `holdDownState`，`showIndication = false` 为 R29 既定取舍）；无自定义 `tween` / `spring` 插值，无手写 `interactionSource` / `indication`。 | **发现并修复**：`GlassScrollableTabRow`（>4 个标签的玻璃档）自带 `horizontalScroll`，但没按 miuix-skills `layout.md#overscroll` 接官方弹性回弹。已按 `GlassNavigation.kt` 示例给它挂 `Modifier.overScrollHorizontal()`，并只在该组件外包 `CompositionLocalProvider(LocalOverscrollFactory provides null)`，避免与 Compose 默认横向回弹叠两层。实测 7 个标签时可横向滚到「学习 / 工具」，且不误切分页 |
| 7. 状态与可访问性 | 禁用态由官方 `BasicComponent` / `GlassDialogButton(enabled=)` / `Preference` 组件默认行为处理；只读勾选 `Checkbox(checked, onCheckedChange = null)`；按压 / 悬停 / 选中由官方 `Card` + `Checkbox` 承担；图标按钮都有 `contentDescription`；隐藏主页名称时标签节点保留行高并 `clearAndSetSemantics {}`、整格补 `contentDescription`。 | 未发现自绘选中描边 / 自造禁用态 / 自建按压层；本轮无改动 |

---

## 三、代码改动清单

| 文件 | 改动 |
|---|---|
| `app/src/main/kotlin/com/ayang/glacier/ui/icons/MiuixSymbols.kt` | 按 miuix-skills 图标规范新增官方 `SettingsFill`（导航目的地填充字形），移除不再使用的描边 `Settings` |
| `app/src/main/kotlin/com/ayang/glacier/ui/GlacierShell.kt` | 底栏 / 侧栏「设置」目的地改用 `MiuixSymbols.SettingsFill`；`searchTop` 改为 `(safeTop: Dp) -> Dp`，按官方 `AppContent.kt:268-276` 公式补 `GlassNavigationRailDefaults.MinTopInset` 侧栏让位 |
| `app/src/main/kotlin/com/ayang/glacier/ui/PageInsets.kt` | `rememberAppPageInsets` 的 `searchTop` 对齐官方最新 `(safeTop: Dp) -> Dp` 契约，在 `remember` 内用 `safeInsets.getTop(density)` 求值 |
| `app/src/main/kotlin/com/ayang/glacier/feature/home/HomeScreen.kt` | `TagRow` 的 `GlassScrollableTabRow` 补 `Modifier.overScrollHorizontal()`，并只在该分支外提供 `LocalOverscrollFactory provides null` |
| `MIUIX_BASELINE.md` | 基线表、R31 要点、组件使用表（页签 / 图标 / 宿主让位）、定制边界、已知差异、升级流程与上游注意事项、§10 变更记录同步至 `14a5fe7c`（`v0.9.5-rc08`） |
| `README.md` | 构建前的 `pin` 示例、当前基线说明、审计记录入口更新到 `v0.9.5-rc08` / `14a5fe7c`，补 R31 审计链接 |
| `docs/audit/miuix-os4-r31-audit.md` | 本文件 |
| `docs/verification/r31/*.png` | 本轮模拟器验证截图（16 张，含 1.12.0 release 覆盖安装后的主页） |

---

## 四、保留项及复核理由

| 项 | 保留理由 |
|---|---|
| `ui/icons/SnowflakeFilledIcon.kt` | 官方最新符号库仍没有品牌用纯六向雪花（`Frost` / `SnowSnowing` / `ColdWave` / `Blizzard` 语义不符，R28 实机对照结论仍成立）；品牌标记 / 冻结 FAB 继续使用同一几何生成的填充雪花 |
| `ui/PageInsets.kt` 的 `useDefaultBarInsets` / `whenHidden` 未移植 | Glacier 顶栏始终显式 `defaultWindowInsetsPadding = false` + `appPageTopBarInsets()`，等价于官方 `useDefaultBarInsets = false` 分支；侧栏折叠由 `GlassNavigationRail` 自管、不经过 `NavDisplay` 预测性返回快照，无需 `whenHidden` 冻结值 |
| `ui/PageInsets.kt`、`ui/TopLayer.kt`、`ui/effect/*` | 官方 example 私有能力 / 效果的等价移植，库不导出；`ui/effect` 是官方 `AboutPage` 动态背景，参数原样 |
| `rememberSheetBottomPadding()` | 官方 `GlassBottomSheet` 仍把主体导航栏内边距交给调用方（默认只 `navigationBarsPadding() + 16dp`）；该 helper 只用官方 `getRoundedCorner()` 并入手势区 / 屏幕圆角，不是自建弹层 |
| `PageMetrics` / `HomeGridMetrics` | MIUIX 不导出间距 token；数值逐条对齐官方 example（12dp 页面横向、40/56dp 图标、6/8/16dp 网格间距、12dp 单元圆角） |
| 关于页品牌区 35sp Bold / 88dp / 24dp | 逐条对齐官方 `AboutPage.kt` |
| `UiFeedback.toast()`、主页点击触感（`LocalHapticFeedback` + `ContextClick`） | R11 / 1.9.0 既有产品决策；系统 Toast 与官方触感 API 均不是自造 UI |
| `TopBarAction` / `SheetActionRow` / `AppRow` / `AppIconView` 薄封装 | 只在官方组件（`GlassIconButton` / `IconButton` / `BasicComponent` / `Checkbox` / `squircleClip`）上做状态选择与业务数据绑定，不重实现底层能力 |
| 主页网格「整格 `Card` + `showIndication = false`」 | R29 既定取舍：整格（约 88×82dp）叠层比 56dp 图标大一圈且不同心，官方无「叠层大于控件剪影」先例；保留官方 `Card` 的 `Sink` 下沉 + `holdDownState`。官方最新 `IconPage` 改成了「分组 `Card` + 行内 `clip(shape) + combinedClickable`」的符号目录布局，属目录型页面范式，Glacier 的主页是应用启动网格，继续用官方交互版 `Card` 逐格承载，形状仍是官方 12dp squircle |
| 锚点菜单「首项预热」 | 上游 #562 的 `movableContentOf` 修复只作用于走 `MiuixPopupUtils` 的弹层；`GlassTransformPopup` 是就地绘制，不经过该路径，首帧固有尺寸缓存问题仍在，预热逻辑保留 |
| `GlassActionBar`、`GlassTopAppBar` alternate 插槽、`TextFieldPreference`、`GlassSearchOverlay.queryState`、`isContentScrolled` 重载 | 官方能力，但 Glacier 没有对应交互需求（无底部上下文操作栏、无按模式替换顶栏按钮、输入框在弹窗内、query 无需跨浮层读写、网格滚动状态已由 `MiuixScrollBehavior` 驱动顶栏），不为了用 API 而改产品结构 |

---

## 五、验证

### 5.1 构建与静态检查

```bash
tools/miuix-baseline.sh verify       # 基线校验通过：14a5fe7c8f897f65f3041bc3348b19a1b7fc89cd
./gradlew :app:assembleDebug         # BUILD SUCCESSFUL
./gradlew :app:testDebugUnitTest     # 3 个测试类 / 13 个用例，failures 0 / errors 0
./gradlew :app:lintDebug             # 0 errors / 77 warnings（改动文件 0 条警告）
```

### 5.2 官方 example APK（最新基线实机对照）

```bash
cd ../miuix && ./gradlew :example:android:assembleDebug   # BUILD SUCCESSFUL
adb install -r example/android/build/outputs/apk/debug/Miuix-v1.1.0(1642)-debug.apk
```

安装为 `top.yukonga.miuix.uitest.debug`，启动正常；主页面渲染无异常，底栏导航项实测为
「主页实心 / … / 设置实心六边形（`SettingsFill`）」，与 Glacier 调整后的底栏图标规范一致
（`15-miuix-example-home.png`）。

### 5.3 Glacier 模拟器（`emulator-5554`，Android 16 / API 36，1080×2400 / 420dpi，GPU 渲染）

已安装本轮 `app/build/outputs/apk/debug/Glacier-debug.apk`（`com.ayang.glacier.debug`）。

| 场景 | 结果 | 证据 |
|---|---|---|
| 主页（浅色） | 顶栏三动作、应用网格、雪花 FAB、玻璃底栏：主页 `HomeFill` / 应用 `GridView` / 设置 **`SettingsFill`** 正常 | `01-home-light.png` |
| 应用页 | 列表行、冻结徽标、主页归属勾选框正常 | `02-apps-light.png` |
| 设置页 | 分组卡片、Preference 行正常 | `03-settings-light.png` |
| 设置页 + 工作模式下拉浮层 | 新版 `GlassDropdownPreference` 展开正常：玻璃浮层、选中勾、无遮挡（上游 `ad63f881` 修复） | `04-settings-dropdown-light.png` |
| 搜索设置二级页（非玻璃档返回按钮、开关行） | 返回箭头、卡片行正常 | `05-search-settings-light.png` |
| 关于页 | 品牌容器 squircle、品牌名模糊、`GlassCard` 信息卡正常 | `06-about-light.png` |
| 主页长按锚点菜单 | 从图标原地展开，玻璃面板与圆角正常，菜单项完整、可滚动 | `07-home-popup-light.png` |
| 7 个标签时的 `GlassScrollableTabRow` | 显示为横向滚动的玻璃胶囊页签，右侧截断可滚动 | `08-home-tabs-scrollable.png` |
| 页签行横向滑动（`overScrollHorizontal` + `LocalOverscrollFactory provides null`） | 露出「影音 / 学习 / 工具」，不误触发分页切换，无重叠裁切 | `09-home-tabs-scrolled.png` |
| 横屏（2400×1080） | 宽屏断点触发，顶部折叠玻璃侧栏胶囊、FAB、网格正常 | `10-home-landscape.png` |
| 横屏 + 搜索 | 搜索条位于折叠胶囊下方（官方 `MinTopInset` 让位公式），不重叠，取消按钮正常 | `11-home-landscape-search.png` |
| 深色主页（系统 night yes） | 深色 surface、玻璃页签 / 底栏胶囊、`SettingsFill` 清晰 | `12-home-dark.png` |
| 标签编辑底部弹层（深色） | 顶部 squircle、渐进模糊标题栏、`GlassCard` 行、底部避让手势区正常 | `13-tag-sheet-dark.png` |
| 新建标签 `GlassDialog`（深色） | squircle、`GlassTextField`、`GlassDialogButton`（保存禁用态）正常 | `14-tag-dialog-dark.png` |
| 官方 example APK（最新基线） | 主页渲染正常，底栏 `SettingsFill` 对照 | `15-miuix-example-home.png` |
| 覆盖安装 1.12.0 release（从已装 1.11.0 / versionCode 20） | 同签名覆盖成功，`dumpsys package` 显示 versionCode 21 / versionName 1.12.0，主页正常 | `16-release-1.12.0-home.png` |
| 日志 | `adb logcat -d -b crash`：`FATAL EXCEPTION` 命中 0 | — |

> 验证用标签数据（7 个标签）通过 `run-as` 临时写入 debug 包的 `files/v1/tags.json`，截完即删除，未改动仓库资源。
> 未验证项：真机玻璃光学（L3）仍只代表模拟器 GPU 渲染；冻结业务链路的多后端（Shizuku / Dhizuku / DeviceOwner 等）不在本轮范围；
> 1200dp 以上常驻展开侧栏未在模拟器（横屏 914dp）触发，仅有源码级对照。
