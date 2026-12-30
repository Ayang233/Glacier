package com.ayang.glacier.ui.icons

import androidx.compose.ui.graphics.vector.ImageVector
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Add
import top.yukonga.miuix.kmp.icon.symbol.Back
import top.yukonga.miuix.kmp.icon.symbol.ChevronBackward
import top.yukonga.miuix.kmp.icon.symbol.Close
import top.yukonga.miuix.kmp.icon.symbol.Copy
import top.yukonga.miuix.kmp.icon.symbol.Delete
import top.yukonga.miuix.kmp.icon.symbol.Edit
import top.yukonga.miuix.kmp.icon.symbol.Extract
import top.yukonga.miuix.kmp.icon.symbol.Filter
import top.yukonga.miuix.kmp.icon.symbol.GridView
import top.yukonga.miuix.kmp.icon.symbol.Home
import top.yukonga.miuix.kmp.icon.symbol.HomeFill
import top.yukonga.miuix.kmp.icon.symbol.Info
import top.yukonga.miuix.kmp.icon.symbol.Lock
import top.yukonga.miuix.kmp.icon.symbol.MultiSelect
import top.yukonga.miuix.kmp.icon.symbol.Pin
import top.yukonga.miuix.kmp.icon.symbol.Play
import top.yukonga.miuix.kmp.icon.symbol.QuietMode
import top.yukonga.miuix.kmp.icon.symbol.RemoveCircle
import top.yukonga.miuix.kmp.icon.symbol.Search
import top.yukonga.miuix.kmp.icon.symbol.SecurityBolt
import top.yukonga.miuix.kmp.icon.symbol.SettingsFill
import top.yukonga.miuix.kmp.icon.symbol.Sort
import top.yukonga.miuix.kmp.icon.symbol.Tags
import top.yukonga.miuix.kmp.icon.symbol.Timer
import top.yukonga.miuix.kmp.icon.symbol.Unlock
import top.yukonga.miuix.kmp.icon.symbol.Unpin
import top.yukonga.miuix.kmp.symbol.toImageVector

/**
 * 全项目用到的 MIUIX 可变符号图标（`miuix-icons-symbol`）的静态快照。
 *
 * **为什么需要这一层**：`MiuixIcons.Symbol.*` 的类型是 `VariableSymbol`（编码轮廓 + 可变字重轴），
 * 而 MIUIX 的若干 API 只接受 [ImageVector]——`GlassNavigationItem.icon`、
 * `GlassPopupItem.icon`、`GlassSearchOverlay.searchIcon/closeIcon` 都是如此。
 * 官方提供的桥梁就是 `VariableSymbol.toImageVector()`；它不是缓存版，每次调用都会新建
 * 一个 `ImageVector`，所以**不能写在组合体内**（每次重组都重新分配，且顶栏动作区是高频重组点）。
 *
 * **这一层的写法取自官方自己**：`GlassSearchOverlay.kt` 对默认搜索/关闭图标同样是
 * `private val DefaultGlassSearchIcon: ImageVector by lazy { MiuixIcons.Symbol.Search.toImageVector(...) }`。
 * 这里只是把同一写法集中到一处，不做任何额外加工——图标几何、默认字重（`Regular` 330）、
 * 画布尺寸全部由官方 `toImageVector()` 决定。
 *
 * **命名**：与官方 `MiuixIcons.Symbol.*` 同名（`Sort` / `Close` / `HomeFill` / `SecurityBolt`）。
 * 官方在 0.9.5-rc07 后统一了符号名（`HomeScreen`→`HomeFill`、`Sort1`→`Sort`、`Close1`→`Close`、
 * `Security1`→`SecurityBolt`、`Remove1`→`Export`），这里随之改名；「从主页移除」改取语义正确的
 * `RemoveCircle`（旧 `Remove1` 实为 `Export` 字形）。
 */
object MiuixSymbols {

    // ---- 顶栏 / 导航 ----
    val Search: ImageVector by lazy { MiuixIcons.Symbol.Search.toImageVector() }
    val Back: ImageVector by lazy { MiuixIcons.Symbol.Back.toImageVector() }
    val ChevronBackward: ImageVector by lazy { MiuixIcons.Symbol.ChevronBackward.toImageVector() }
    /** 底部导航/侧栏的「主页」目的地（官方图标规范：目的地用填充字形）。 */
    val HomeFill: ImageVector by lazy { MiuixIcons.Symbol.HomeFill.toImageVector() }

    /** 菜单里的「添加到主屏幕」动作（官方图标规范：动作/菜单行用描边字形）。 */
    val Home: ImageVector by lazy { MiuixIcons.Symbol.Home.toImageVector() }
    val GridView: ImageVector by lazy { MiuixIcons.Symbol.GridView.toImageVector() }
    /** 底部导航/侧栏的「设置」目的地（官方图标规范：目的地用填充字形，`SettingsFill`）。 */
    val SettingsFill: ImageVector by lazy { MiuixIcons.Symbol.SettingsFill.toImageVector() }
    val MultiSelect: ImageVector by lazy { MiuixIcons.Symbol.MultiSelect.toImageVector() }
    val Sort: ImageVector by lazy { MiuixIcons.Symbol.Sort.toImageVector() }
    val Filter: ImageVector by lazy { MiuixIcons.Symbol.Filter.toImageVector() }

    // ---- 应用操作 ----
    val Add: ImageVector by lazy { MiuixIcons.Symbol.Add.toImageVector() }
    val Close: ImageVector by lazy { MiuixIcons.Symbol.Close.toImageVector() }
    val Copy: ImageVector by lazy { MiuixIcons.Symbol.Copy.toImageVector() }
    val Delete: ImageVector by lazy { MiuixIcons.Symbol.Delete.toImageVector() }
    val Edit: ImageVector by lazy { MiuixIcons.Symbol.Edit.toImageVector() }
    val Extract: ImageVector by lazy { MiuixIcons.Symbol.Extract.toImageVector() }
    val Info: ImageVector by lazy { MiuixIcons.Symbol.Info.toImageVector() }
    val Lock: ImageVector by lazy { MiuixIcons.Symbol.Lock.toImageVector() }
    val Unlock: ImageVector by lazy { MiuixIcons.Symbol.Unlock.toImageVector() }
    val Pin: ImageVector by lazy { MiuixIcons.Symbol.Pin.toImageVector() }
    val Unpin: ImageVector by lazy { MiuixIcons.Symbol.Unpin.toImageVector() }
    val Play: ImageVector by lazy { MiuixIcons.Symbol.Play.toImageVector() }
    val QuietMode: ImageVector by lazy { MiuixIcons.Symbol.QuietMode.toImageVector() }
    val Remove: ImageVector by lazy { MiuixIcons.Symbol.RemoveCircle.toImageVector() }
    val Security: ImageVector by lazy { MiuixIcons.Symbol.SecurityBolt.toImageVector() }
    val Tags: ImageVector by lazy { MiuixIcons.Symbol.Tags.toImageVector() }
    val Timer: ImageVector by lazy { MiuixIcons.Symbol.Timer.toImageVector() }
}
