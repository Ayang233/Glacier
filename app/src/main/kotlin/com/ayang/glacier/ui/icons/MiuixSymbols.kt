package com.ayang.glacier.ui.icons

import androidx.compose.ui.graphics.vector.ImageVector
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Add
import top.yukonga.miuix.kmp.icon.symbol.Back
import top.yukonga.miuix.kmp.icon.symbol.ChevronBackward
import top.yukonga.miuix.kmp.icon.symbol.Close1
import top.yukonga.miuix.kmp.icon.symbol.Copy
import top.yukonga.miuix.kmp.icon.symbol.Delete
import top.yukonga.miuix.kmp.icon.symbol.Edit
import top.yukonga.miuix.kmp.icon.symbol.Extract
import top.yukonga.miuix.kmp.icon.symbol.Filter
import top.yukonga.miuix.kmp.icon.symbol.GridView
import top.yukonga.miuix.kmp.icon.symbol.HomeScreen
import top.yukonga.miuix.kmp.icon.symbol.Info
import top.yukonga.miuix.kmp.icon.symbol.Lock
import top.yukonga.miuix.kmp.icon.symbol.MultiSelect
import top.yukonga.miuix.kmp.icon.symbol.Pin
import top.yukonga.miuix.kmp.icon.symbol.Play
import top.yukonga.miuix.kmp.icon.symbol.QuietMode
import top.yukonga.miuix.kmp.icon.symbol.Remove1
import top.yukonga.miuix.kmp.icon.symbol.Search
import top.yukonga.miuix.kmp.icon.symbol.Security1
import top.yukonga.miuix.kmp.icon.symbol.Settings
import top.yukonga.miuix.kmp.icon.symbol.Sort1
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
 * **命名**：属性名沿用 v0.9.5-rc04 之前的旧图标名（`MiuixIcons.Glass.X` / `MiuixIcons.extended.X`），
 * 便于对照迁移。官方在删除旧模块时给"同一语义有多个字形"的图标加了数字后缀，
 * 旧的未编号名一律对应 `…1`（旧 `extended` 集里 `Close` + `Close2` 并存，新集是
 * `Close1` / `Close2` / `Close3`，同一约定），因此 `Remove`→`Remove1`、`Security`→`Security1`、
 * `Sort`→`Sort1`、`Close`→`Close1`。
 */
object MiuixSymbols {

    // ---- 顶栏 / 导航 ----
    val Search: ImageVector by lazy { MiuixIcons.Symbol.Search.toImageVector() }
    val Back: ImageVector by lazy { MiuixIcons.Symbol.Back.toImageVector() }
    val ChevronBackward: ImageVector by lazy { MiuixIcons.Symbol.ChevronBackward.toImageVector() }
    val Home: ImageVector by lazy { MiuixIcons.Symbol.HomeScreen.toImageVector() }
    val GridView: ImageVector by lazy { MiuixIcons.Symbol.GridView.toImageVector() }
    val Settings: ImageVector by lazy { MiuixIcons.Symbol.Settings.toImageVector() }
    val MultiSelect: ImageVector by lazy { MiuixIcons.Symbol.MultiSelect.toImageVector() }
    val Sort: ImageVector by lazy { MiuixIcons.Symbol.Sort1.toImageVector() }
    val Filter: ImageVector by lazy { MiuixIcons.Symbol.Filter.toImageVector() }

    // ---- 应用操作 ----
    val Add: ImageVector by lazy { MiuixIcons.Symbol.Add.toImageVector() }
    val Close: ImageVector by lazy { MiuixIcons.Symbol.Close1.toImageVector() }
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
    val Remove: ImageVector by lazy { MiuixIcons.Symbol.Remove1.toImageVector() }
    val Security: ImageVector by lazy { MiuixIcons.Symbol.Security1.toImageVector() }
    val Tags: ImageVector by lazy { MiuixIcons.Symbol.Tags.toImageVector() }
    val Timer: ImageVector by lazy { MiuixIcons.Symbol.Timer.toImageVector() }
}
