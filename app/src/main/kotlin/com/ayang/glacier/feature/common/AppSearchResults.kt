package com.ayang.glacier.feature.common

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.ayang.glacier.GlacierApplication
import com.ayang.glacier.R
import com.ayang.glacier.domain.AppEntry
import com.ayang.glacier.ui.LocalAppPageInsets
import com.ayang.glacier.ui.LocalShellBottomBarHeight
import com.ayang.glacier.ui.appPageHorizontalInsets
import com.ayang.glacier.ui.components.EmptyState
import com.ayang.glacier.ui.components.PageMetrics
import com.ayang.glacier.ui.pageBottomPadding
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.glass.GlassPopupAnchor
import top.yukonga.miuix.kmp.glass.GlassSearchOverlayDefaults
import top.yukonga.miuix.kmp.glass.rememberGlassPopupAnchor
import top.yukonga.miuix.kmp.utils.PressFeedbackType

/** 官方搜索结果行的上下间距：`example/IconPage.kt:104`（`SearchResultVerticalPadding = 4.dp`）。 */
internal val SearchResultVerticalPadding = 4.dp

/**
 * 应用列表行与搜索结果行**共用的唯一实现**。
 *
 * 行结构是官方 `Card`（交互版）+ `BasicComponent`：`Card` 负责分组表面**和**点击/长按，
 * 行内 `AppRow` 不带 `onClick`，因此只有一层按压反馈。
 *
 * 为什么由 `Card` 而不是行内 `BasicComponent` 承担手势：`BasicComponent` 只有 `clickable`，
 * 没有长按（`miuix-ui/basic/Component.kt:148-160`）；`Card` 的交互版有官方
 * `onClick` / `onLongPress` / `showIndication` 组合（`miuix-ui/basic/Card.kt:87-154`），
 * 官方示例的长按写法就是它（`example/component/CardSection.kt:110-143`）。
 *
 * 语义：
 * - 点按 = 交给调用方（应用页是"移进/移出主页"，搜索结果里同样是这个语义）；
 *   行尾的官方 [Checkbox] 只表达"已在主页"，不是多选计数；
 * - 长按 = 弹出该应用的操作单。按下态**不做人工保持**：松手后由 `MiuixIndication`
 *   自己淡出（beta04 的 200ms 释放保持），菜单开着时不残留一行"永远按着"的灰底。
 *
 * `showIndication = true` + `pressFeedbackType = None`：反馈是 `Card` 的 squircle 表面
 * 裁切过的 `MiuixIndication` 叠层，与设置页 / 弹层行（`BasicComponent`）同一种按压语言，
 * 不引入第二套缩放反馈。
 *
 * @param onHome `null` = 不渲染勾选框；`true/false` = 在行尾渲染官方勾选框表示主页归属。
 */
@Composable
fun AppListCardRow(
    entry: AppEntry,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onHome: Boolean? = null,
    onLongClick: (() -> Unit)? = null,
    anchor: GlassPopupAnchor? = null,
) {
    Card(
        modifier = modifier,
        showIndication = true,
        pressFeedbackType = PressFeedbackType.None,
        onClick = onClick,
        onLongPress = onLongClick,
    ) {
        AppRow(
            packageName = entry.packageName,
            label = entry.label,
            summary = appRowSummary(entry),
            frozen = entry.frozen,
            onHome = onHome,
            anchor = anchor,
        )
    }
}

/**
 * 行摘要文案：包名 + 状态徽标。
 *
 * Apps 列表与搜索结果共用同一份文案，避免同一个应用在两处显示不同信息
 * （规范 §9「Home 和 Apps 统一性」、任务书 §7 第 8 项）。
 */
@Composable
fun appRowSummary(entry: AppEntry): String {
    // 每个 stringResource 都直接在 @Composable 函数体里求值，不依赖 inline 构建器的组合上下文。
    // 「是否在主页」不再写进副标题：行尾官方 Checkbox 已经用选中/未选中表达同一件事，
    // 再拼一段「· 不在主页」就是同一信息的重复展示（用户 R21 反馈）。
    val pinned = if (entry.pinned) " · " + stringResource(R.string.badge_pinned) else ""
    val whitelisted = if (entry.whitelisted) " · " + stringResource(R.string.badge_whitelisted) else ""
    return entry.packageName + pinned + whitelisted
}

/**
 * 搜索浮层里的结果列表。
 *
 * [top.yukonga.miuix.kmp.glass.GlassSearchOverlay] 的内容槽从 y=0 开始铺，
 * 搜索条是叠在它上面的，所以结果列表必须自己让出「状态栏 + 折叠胶囊让位 + 搜索条」的高度
 * （官方 `IconPage.kt:537-540`：`safeInsets.top + searchTop + BarHeight + VerticalPadding * 2`）。
 *
 * 行结构直接复用 [AppListCardRow]，与 Apps 列表同一实现；本文件不做任何手写 `Row + clickable`。
 *
 * 手势语义与 Apps 列表完全一致（点按交给调用方、长按 = 操作单）。
 *
 * @param onPick 点按一行。
 * @param homePicker 是否是"应用页的挑选器"：`true` 时每行渲染官方勾选框（= 已在主页），
 *   `false` 时（主页搜索）不渲染，点了直接启动应用——同一个列表组件不能用同一种手势表达两件事。
 * @param onLongPick 长按一行；`null` = 该入口不支持长按。
 */
@Composable
fun AppSearchResults(
    query: String,
    onPick: (AppEntry) -> Unit,
    listState: LazyListState = rememberLazyListState(),
    homePicker: Boolean = false,
    onLongPick: ((AppEntry, GlassPopupAnchor) -> Unit)? = null,
) {
    val context = LocalContext.current
    val app = context.applicationContext as GlacierApplication
    val repository = app.repository
    // repository.apps(query) 读模糊搜索/九键/筛选/排序这些普通 SharedPreferences 属性；
    // 只靠 query + snapshot 做 key 会一直缓存旧结果，补 revision 才能在设置变更后刷新。
    val revision = app.preferences.revision.intValue
    val results = remember(query, repository.snapshot, revision) {
        if (query.isBlank()) emptyList() else repository.apps(query)
    }
    // 换查询词回到列表顶部：官方 `IconPage.kt:652-657` 在搜索内容槽里做同一件事。
    // 少了它，上一次搜索滚到中间时改关键词，新结果会从中间开始显示（列表状态是同一个）。
    LaunchedEffect(query) {
        if (listState.firstVisibleItemIndex != 0 || listState.firstVisibleItemScrollOffset != 0) {
            listState.scrollToItem(0)
        }
    }
    // 勾选框（应用页挑选器）要读主页归属，这里与 Apps 列表同一份 home 集合，避免逐行 O(n) 查找。
    // 副标题不再需要它：Checkbox 的选中态已经是「在不在主页」的唯一表达。
    val homePackages = remember(repository.snapshot) {
        repository.snapshot.home.mapTo(HashSet()) { it.packageName }
    }

    // 与官方 `IconPage.kt:537-540` 同一公式：safeInsets.top + searchTop + 搜索条高度。
    // safeInsets 已经是「系统安全区 ∪ 宿主 padding」，不再自己拼 WindowInsets。
    val pageInsets = LocalAppPageInsets.current
    val topInset = pageInsets.safeInsets.asPaddingValues().calculateTopPadding()
    // 宽屏侧栏折叠成顶部胶囊时的让位（官方 `pageInsets.searchTop()`）。
    val searchTop = pageInsets.searchTop()
    val barSpace = GlassSearchOverlayDefaults.BarHeight + GlassSearchOverlayDefaults.VerticalPadding * 2
    // 底部留白走官方 pageBottomPadding：宿主底栏与系统手势区取较大值，不相加。
    val bottomPadding = pageBottomPadding(
        outerPadding = PaddingValues(bottom = LocalShellBottomBarHeight.current),
        extraBottom = PageMetrics.BottomGap,
    )

    if (results.isEmpty()) {
        // 查询为空时不画任何东西：搜索条自身的 placeholder 已经是"搜索应用"，
        // 正文再复读一遍同样的字只是噪音（官方 `IconPage` 的搜索结果区在空查询下也是空的）。
        if (query.isBlank()) return
        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(Modifier.appPageHorizontalInsets())
                .padding(top = topInset + searchTop + barSpace),
        ) {
            EmptyState(text = stringResource(R.string.empty_search))
        }
        return
    }

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .then(Modifier.appPageHorizontalInsets()),
        contentPadding = PaddingValues(
            top = topInset + searchTop + barSpace,
            bottom = bottomPadding.calculateBottomPadding(),
        ),
    ) {
        items(results, key = { it.packageName }) { entry ->
            // 长按菜单的锚点：每行图标一个，随长按回调交给页面里的 GlassTransformPopup。
            val anchor = rememberGlassPopupAnchor()
            AppListCardRow(
                entry = entry,
                onClick = { onPick(entry) },
                // 挑选器里勾选框表达主页归属；主页搜索不显示（那里点了是启动应用）。
                onHome = if (homePicker) entry.packageName in homePackages else null,
                onLongClick = onLongPick?.let { pick -> { pick(entry, anchor) } },
                anchor = anchor.takeIf { onLongPick != null },
                // 官方搜索结果行间距：横向页面留白 12dp + 上下 4dp（`IconPage.kt:221`）。
                modifier = Modifier.padding(
                    horizontal = PageMetrics.Horizontal,
                    vertical = SearchResultVerticalPadding,
                ),
            )
        }
    }
}
