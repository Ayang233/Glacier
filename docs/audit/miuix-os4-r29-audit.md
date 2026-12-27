# R29 · 主页网格按压态：去掉整格按压叠层，只留官方 `Card` 的 Sink

日期：2026-12-27

本轮由用户反馈「主页点击的效果很丑」触发。讨论后用户选定方案 A：**按 MIUIX 最新基线、不自造轮子**，只调整官方交互版 `Card` 的一个参数。全程没有新增任何自建交互代码。

---

## 一、问题定位（实测数据）

现状：`HomeScreen.kt` 的 `HomeAppItem` 是一张官方交互版 `Card`
（透明 `colors`、`insideMargin = 0.dp`、`cornerRadius = 12.dp`、`showIndication = true`、
`pressFeedbackType = PressFeedbackType.Sink`、`holdDownState = holding`）。
点击/长按/叠层/下沉/保持按下全部由官方 `Card` 承担——这一点本身没问题，问题出在**叠层画在了什么形状上**。

对按下态截图做像素测量（用户提供截图 929×1920，2.18px/dp；模拟器 1080×2400 / 420dpi，2.625px/dp，两者一致）：

| 项 | 实测 | 说明 |
|---|---|---|
| 图标 | 56×56dp | `PageMetrics.GridAppIcon`，白底图标整块 56dp（147px @2.625） |
| 按压叠层 | **88×82dp**（192×180px @2.18） | `Card` 的矩形 = 整个格子：列宽（约 88dp）×（图标 56 + 图文距 6 + 标签行高约 20） |
| 横向留白 | 每侧约 16dp | 图标在列宽内居中，叠层比图标宽一圈 |
| 纵向留白 | 上 0、下约 26dp | 名称隐藏时标签节点保留行高（`alpha(0f)` 占位），图标贴在叠层上沿，**不居中** |
| 面积比 | 约 2.3 倍 | 88×82 ÷ 56² |
| 叠层颜色 | 20/255 `onSurface`（浅色背景 247 → 228） | 官方 `MiuixIndication` 的浅色 press alpha，本身很轻 |
| 圆角 | 12dp | 12/88 = 13.6%，而图标自身约 12.3/56 = 22% ——外框比图标更「方」，读成外方内圆的双层轮廓 |
| 持续时间 | 整个启动过程 + 200ms | `holdDownState` 在 `launchingPackage` 期间保持 `HoldDownInteraction`，`MiuixIndication` 另有 200ms 释放保持（`MiuixIndication.kt` 的 `PRESS_RELEASE_HOLD_MS`） |

结论：官方叠层语言是「叠层 = 控件剪影」——官方 example 图标格 `clip(12dp squircle) + combinedClickable` 的内边距只有 4dp / 10dp
（`example/shared/src/commonMain/kotlin/IconPage.kt:466-477`，28dp 图标 + 4/10dp 内边距、叠层紧贴内容），
`GlassIconButton` 的叠层裁成控件自身轮廓（`shape = size/2` 圆形 + 0.10 `pressedOverlay`）。
Glacier 这一格是 88×82dp 的整格、图标只有 56dp 且不居中，叠层就变成一块偏心的灰卡片，没有官方先例。

## 二、改动清单

| 文件 | 改动 |
|---|---|
| `app/src/main/kotlin/com/ayang/glacier/feature/home/HomeScreen.kt` | `HomeAppItem` 的 `Card`：`showIndication = true → false`（现第 798 行）；保留 `pressFeedbackType = PressFeedbackType.Sink`（795）、`holdDownState = holding`（799）、`cornerRadius = HomeGridMetrics.CellCorner`、点击触感；`HomeAppItem` 的 KDoc 与 `CellCorner` 注释改写为「按压态只有下沉，不画叠层」并写明原因 |
| `MIUIX_BASELINE.md` | §5「主页网格单元」「动效」两行去掉 `showIndication = true` 口径；§7 新增「主页网格按压态」行；§10 追加本轮变更记录 |
| `docs/verification/r29/01-04-*.png` | 本轮模拟器验证图 |
| `docs/audit/miuix-os4-r29-audit.md` | 本文件 |

**没有自造轮子**：不改 `interactionSource`、不写 `indication`、不加任何自定义 `Modifier`、没有新类。
`showIndication = false` 后 `Card` 内部 `indicationToUse = null`（`miuix-ui/.../basic/Card.kt:119`），`combinedClickable` 不再挂 `MiuixIndication`；
`SinkFeedback` 与 `HoldDownObserver` 不受影响：`SinkFeedbackNode` 的目标缩放 = `if (isPressed || isHoldDown) sinkAmount else 1f`
（`miuix-ui/.../utils/PressFeedback.kt:64-73`），即按下时官方默认 `0.94`，启动中 `holdDownState` 继续维持同一目标值。

## 三、验证

### 3.1 构建与静态检查

```bash
./gradlew assembleDebug         # BUILD SUCCESSFUL（EXIT=0）
./gradlew testDebugUnitTest     # 3 个测试类 / 13 个用例，failures 0 / errors 0
./gradlew lintDebug             # 0 errors, 76 warnings, 1 hint（与 R28 相同）
tools/miuix-baseline.sh verify  # 基线校验通过：73b8e854c59cb1d8e45de24fffa39ddd47e10835
```

### 3.2 模拟器（`emulator-5554`，Android 16，1080×2400 / 420dpi，GPU 渲染）

已安装本轮 `app/build/outputs/apk/debug/Glacier-debug.apk`。按下态用事件注入抓帧：
`adb shell "input motionevent DOWN 125 510; sleep 0.35; screencap -p …; input motionevent CANCEL 125 510"`。

| 场景 | 结果 | 证据 |
|---|---|---|
| 浅色主页按下 | 图标 147px → 139px（56.0dp → 52.95/52.57dp，比值约 0.945；官方 Sink 默认 0.94，单元尺寸 <160dp 时强度系数为 1）；图标中心基本不动（125 → 125 / 510 → 511.5px）；**格子周围不再出现 88×82dp 的 228 灰块**，圆角、边缘完好 | `docs/verification/r29/01-glacier-home-press-light.png`（上：未按下；下：按住） |
| 深色主页按下 | 56.0dp → 52.95/52.57dp（0.946 / 0.939）；无任何亮块 / 灰底 | `docs/verification/r29/02-glacier-home-press-dark.png` |
| 长按 | 持续按住超过长按阈值后锚点菜单照常从格子原地展开，菜单正常；被按格无残留灰块 | `docs/verification/r29/03-glacier-home-longpress-popup.png` |
| 点按启动 | 点按 GifToolkit 正常启动（`GlacierLaunch: startActivity com.ayang.giftoolkit requested=true in 8ms`）；返回主页后无残留缩放 | `docs/verification/r29/04-glacier-tap-launched.png` |
| 日志 | `adb logcat -d -b crash` 为空；`FATAL EXCEPTION` 命中 0 | — |

> 说明：GifToolkit 启动只耗时 8ms，`holding` 窗口太短未单独截到「启动中保持按下」的帧；
> 该状态与按压态共用 `SinkFeedback` 的同一目标值（见上 `PressFeedback.kt:64-73`），在代码级确认。

### 3.3 已知取舍

- 方案 A 的已知取舍（讨论时已向用户说明）：系统关闭动画（开发者选项动画缩放 0 / 无障碍减弱动效）时弹簧直接到位，只剩触感与启动本身，没有静态的着色按压态。
- 本轮只在模拟器验证；真机观感（尤其深色 OLED）未验证。

## 四、复用与后续

- 应用页列表行（`AppsScreen.kt`）、搜索结果行（`AppSearchResults.kt`）的叠层是行级 `Card`（内容本身填满整行），不属于「叠层大于控件剪影」，本轮未动。
- 如后续产品上想保留一点可见染色，需回到讨论里的方案 B（图标大小叠层）并接受其与「不自造轮子」基线的冲突；当前未做。
