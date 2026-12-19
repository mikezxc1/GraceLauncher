package com.galaxyrio.gracelauncher.ui.drawer

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.galaxyrio.gracelauncher.data.AppCategory
import com.galaxyrio.gracelauncher.data.AppListSectionHeaderMode
import com.galaxyrio.gracelauncher.data.LauncherApp
import com.galaxyrio.gracelauncher.data.LauncherFolder
import com.galaxyrio.gracelauncher.data.PrivateSpaceFolderId
import com.galaxyrio.gracelauncher.data.notifications.AppNotification
import com.galaxyrio.gracelauncher.R
import com.galaxyrio.gracelauncher.ui.components.AppRowGestures
import com.galaxyrio.gracelauncher.ui.components.AppListSectionHeader
import com.galaxyrio.gracelauncher.ui.components.CategoryIndicator
import com.galaxyrio.gracelauncher.ui.components.LauncherAppRow
import com.galaxyrio.gracelauncher.ui.components.FolderRow
import com.galaxyrio.gracelauncher.ui.components.LauncherLayout
import com.galaxyrio.gracelauncher.ui.components.LocalListAppearance
import com.galaxyrio.gracelauncher.ui.components.listLabelStyle
import com.galaxyrio.gracelauncher.ui.components.startPadding
import com.galaxyrio.gracelauncher.ui.components.endPadding
import com.galaxyrio.gracelauncher.ui.components.stableStatusBarInset
import com.galaxyrio.gracelauncher.ui.theme.LocalLauncherAppearance
import com.galaxyrio.gracelauncher.ui.settings.categoryLabel
import kotlinx.coroutines.flow.first

@Composable
fun AppDrawerScreen(
    model: AppListModel,
    listState: LazyListState,
    selectedLetter: String?,
    topSpace: Dp,
    onLaunchApp: (LauncherApp) -> Unit,
    onAppDetails: (LauncherApp) -> Unit,
    onAppShortcuts: (LauncherApp, Rect) -> Unit,
    modifier: Modifier = Modifier,
    rowGestures: AppRowGestures = AppRowGestures(),
    highlightedAppKey: String? = null,
    onOpenFolder: (LauncherFolder, Rect) -> Unit = { _, _ -> },
    onEditFolder: (LauncherFolder) -> Unit = {},
    onFolderDrag: (LauncherFolder, Rect, Boolean) -> Unit = { _, _, _ -> },
    onFolderDragEnd: (Boolean) -> Unit = {},
    notificationsFor: (LauncherApp) -> List<AppNotification> = { emptyList() },
    folderApps: Map<String, LauncherApp> = emptyMap(),
    appStackContent: (@Composable (LauncherFolder) -> Unit)? = null,
    privateExpanded: Boolean = false,
    privateAppsPublic: Boolean = false,
    privateLoading: Boolean = false,
    privateFailed: Boolean = false,
    onPrivateSpaceSettings: () -> Unit = {},
    onRetryPrivateSpace: () -> Unit = {},
    workExpanded: Boolean = false,
    onWorkProfileSettings: () -> Unit = {},
) {
    val listAppearance = LocalListAppearance.current
    val density = LocalDensity.current
    val bottomInset = WindowInsets.safeDrawing.asPaddingValues().calculateBottomPadding()
    val safeTop = with(density) { (stableStatusBarInset() + 12.dp)
        .coerceAtLeast(LauncherLayout.TopFadeHeight).roundToPx() }
    val letterFade = rememberDrawerLetterFade(selectedLetter)
    AppDrawerAutoExpand(
        model = model,
        listState = listState,
        privateExpanded = privateExpanded,
        workExpanded = workExpanded,
        privateLoading = privateLoading,
        appStartIndex = 0,
        topSpace = topSpace,
        safeTop = safeTop,
        bottomInset = bottomInset,
    )
    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxSize()
            .testTag("app_drawer"),
        // Scrollable leading space, not padding on the viewport: earlier groups
        // may occupy this area after jumping to a later letter. The small, real
        // bottom inset lets LazyColumn naturally clamp sections near the end
        // without clipping scrolling rows above the navigation bar.
        contentPadding = PaddingValues(start = listAppearance.startPadding, end = listAppearance.endPadding, top = topSpace, bottom = 24.dp + bottomInset),
        userScrollEnabled = selectedLetter == null,
    ) {
        appDrawerItems(
            model = model,
            selectedLetter = selectedLetter,
            letterFade = letterFade,
            onLaunchApp = onLaunchApp,
            onAppDetails = onAppDetails,
            onAppShortcuts = onAppShortcuts,
            rowGestures = rowGestures,
            highlightedAppKey = highlightedAppKey,
            onOpenFolder = onOpenFolder,
            onEditFolder = onEditFolder,
            onFolderDrag = onFolderDrag,
            onFolderDragEnd = onFolderDragEnd,
            notificationsFor = notificationsFor,
            folderApps = folderApps,
            appStackContent = appStackContent,
            privateAppsPublic = privateAppsPublic,
            privateLoading = privateLoading,
            privateFailed = privateFailed,
            onPrivateSpaceSettings = onPrivateSpaceSettings,
            onRetryPrivateSpace = onRetryPrivateSpace,
            onWorkProfileSettings = onWorkProfileSettings,
        )
    }
}

/**
 * One shared fade clock for the drawer's alphabet scrub mask.
 * The same state is reused when the app list is rendered inside the home list.
 */
@Composable
internal fun rememberDrawerLetterFade(selectedLetter: String?): DrawerLetterFade {
    var lastSelectedLetter by remember { mutableStateOf(selectedLetter) }
    SideEffect { if (selectedLetter != null) lastSelectedLetter = selectedLetter }
    return DrawerLetterFade(
        lastSelectedLetter = lastSelectedLetter,
        releasedItemsAlpha = animateFloatAsState(
            targetValue = if (selectedLetter == null) 1f else 0f,
            animationSpec = if (selectedLetter == null) tween(180) else snap(),
            label = "alphabetReleaseFade",
        ),
    )
}

internal data class DrawerLetterFade(
    val lastSelectedLetter: String?,
    val releasedItemsAlpha: State<Float>,
)

@Composable
internal fun AppDrawerAutoExpand(
    model: AppListModel,
    listState: LazyListState,
    privateExpanded: Boolean,
    workExpanded: Boolean,
    privateLoading: Boolean,
    appStartIndex: Int = 0,
    topSpace: Dp,
    safeTop: Int,
    bottomInset: Dp,
) {
    val currentModel by rememberUpdatedState(model)
    val currentPrivateLoading by rememberUpdatedState(privateLoading)
    val density = LocalDensity.current
    LaunchedEffect(privateExpanded, workExpanded, appStartIndex, topSpace, safeTop, bottomInset) {
        if (!privateExpanded && !workExpanded) return@LaunchedEffect
        val expandedId = if (workExpanded) com.galaxyrio.gracelauncher.data.WorkProfileFolderId else PrivateSpaceFolderId
        withFrameNanos { }
        // Position this opening once, after its initial contents have been laid
        // out. Later package/icon refreshes must leave the user's scroll alone.
        snapshotFlow {
            (workExpanded || !currentPrivateLoading || currentModel.items.any { it is DrawerItem.PrivateApp }) &&
                listState.layoutInfo.totalItemsCount == appStartIndex + currentModel.items.size &&
                listState.layoutInfo.viewportEndOffset > listState.layoutInfo.viewportStartOffset
        }.first { it }
        val expandedModel = currentModel
        val index = expandedModel.items.indexOfFirst {
            it is DrawerItem.Folder && it.section == FolderSection && it.folder.id == expandedId
        }
        if (index < 0) return@LaunchedEffect
        val viewport = listState.layoutInfo.viewportEndOffset - listState.layoutInfo.viewportStartOffset
        val itemKey = "drawer:${expandedModel.items[index].key}"
        val rowHeight = listState.layoutInfo.visibleItemsInfo.firstOrNull { it.key == itemKey }?.size
            ?: with(density) { LauncherLayout.RowMinHeight.roundToPx() }
        val blockSize = 1 + expandedModel.items.drop(index + 1).takeWhile { it.section == FolderSection && it !is DrawerItem.Folder }.size
        val blockHeight = rowHeight * blockSize
        val desiredTop = (viewport - blockHeight - with(density) { (24.dp + bottomInset).roundToPx() }).coerceAtLeast(safeTop)
        // Short lists settle against the real bottom inset; tall lists start with
        // the Private row in view and continue below it in this same LazyColumn.
        listState.animateScrollToItem(appStartIndex + index, with(density) { topSpace.roundToPx() } - desiredTop)
    }
}

internal fun LazyListScope.appDrawerItems(
    model: AppListModel,
    selectedLetter: String?,
    letterFade: DrawerLetterFade,
    onLaunchApp: (LauncherApp) -> Unit,
    onAppDetails: (LauncherApp) -> Unit,
    onAppShortcuts: (LauncherApp, Rect) -> Unit,
    rowGestures: AppRowGestures = AppRowGestures(),
    highlightedAppKey: String? = null,
    onOpenFolder: (LauncherFolder, Rect) -> Unit = { _, _ -> },
    onEditFolder: (LauncherFolder) -> Unit = {},
    onFolderDrag: (LauncherFolder, Rect, Boolean) -> Unit = { _, _, _ -> },
    onFolderDragEnd: (Boolean) -> Unit = {},
    notificationsFor: (LauncherApp) -> List<AppNotification> = { emptyList() },
    folderApps: Map<String, LauncherApp> = emptyMap(),
    appStackContent: (@Composable (LauncherFolder) -> Unit)? = null,
    privateAppsPublic: Boolean = false,
    privateLoading: Boolean = false,
    privateFailed: Boolean = false,
    onPrivateSpaceSettings: () -> Unit = {},
    onRetryPrivateSpace: () -> Unit = {},
    onWorkProfileSettings: () -> Unit = {},
) {
    itemsIndexed(
        items = model.items,
        key = { _, it -> "drawer:${it.key}" },
        contentType = { _, it -> when (it) { is DrawerItem.Header -> "header"; is DrawerItem.App, is DrawerItem.PrivateApp -> "app"; is DrawerItem.Folder -> "folder"; DrawerItem.PrivateStatus, DrawerItem.WorkStatus -> "status" } },
    ) { index, item ->
        val listAppearance = LocalListAppearance.current
        val appearance = LocalLauncherAppearance.current
        val mode = LocalListAppearance.current.sectionHeaderMode
        val drawSideLetter = mode == AppListSectionHeaderMode.Side &&
            item !is DrawerItem.Header &&
            model.items.getOrNull(index - 1) is DrawerItem.Header &&
            listAppearance.startPadding >= 16.dp
        // Keep every item's key and measured height. Hiding a group must
        // not change scroll bounds or move the selected header on release.
        Box(Modifier.retainItemSpace(selectedLetter == null || item.section == selectedLetter)
            .graphicsLayer {
                alpha = if (selectedLetter == null && item.section != letterFade.lastSelectedLetter) letterFade.releasedItemsAlpha.value else 1f
            }) {
            Box(Modifier.then(if (drawSideLetter) Modifier.fillMaxWidth() else Modifier)) {
                when (item) {
                    is DrawerItem.Header -> {
                        if (mode == AppListSectionHeaderMode.Top) {
                            val category = model.categorySections[item.section]
                            AppListSectionHeader(
                                label = if (category != null) categoryLabel(category) else when (item.section) {
                                    FolderSection -> stringResource(R.string.drawer_folders)
                                    GraceSection -> stringResource(R.string.app_name)
                                    else -> item.section
                                },
                                modifier = Modifier.testTag("section:${item.section}"), icon = category?.icon,
                            )
                        } else Box(Modifier.height(0.dp))
                    }
                    is DrawerItem.App -> LauncherAppRow(
                        showLabel = listAppearance.showNames(favorites = false, insideFolder = item.section == FolderSection),
                        app = item.app,
                        onClick = { onLaunchApp(item.app) },
                        onLongClick = { onAppDetails(item.app) },
                        onSwipeRight = { onAppShortcuts(item.app, it) },
                        gestures = rowGestures,
                        highlighted = highlightedAppKey == item.app.key,
                        notifications = notificationsFor(item.app),
                    )
                    is DrawerItem.Folder -> if (item.folder.isAppStack && appStackContent != null) appStackContent(item.folder) else FolderRow(
                        showLabel = listAppearance.showNames(favorites = false),
                        folder = item.folder,
                        app = folderApps[item.folder.id] ?: item.folder.asApp(),
                        notifications = notificationsFor(folderApps[item.folder.id] ?: item.folder.asApp()),
                        highlighted = highlightedAppKey == item.folder.key,
                        onOpen = { onOpenFolder(item.folder, it) },
                        onLongClick = { onEditFolder(item.folder) },
                        onDrag = { bounds, expanded -> onFolderDrag(item.folder, bounds, expanded) },
                        onDragEnd = onFolderDragEnd,
                        onSwipeLeft = rowGestures.onOpenFirst?.let { open -> { bounds ->
                            open(folderApps[item.folder.id] ?: item.folder.asApp(), bounds)
                        } },
                    )
                    is DrawerItem.PrivateApp -> LauncherAppRow(
                        showLabel = listAppearance.showNames(favorites = false, insideFolder = true),
                        app = item.app, onClick = { onLaunchApp(item.app) }, onLongClick = { onAppDetails(item.app) },
                        onSwipeRight = { if (privateAppsPublic) onAppShortcuts(item.app, it) },
                        gestures = if (privateAppsPublic) rowGestures else AppRowGestures(onLaunchAt = rowGestures.onLaunchAt),
                        highlighted = highlightedAppKey == item.app.key,
                        modifier = Modifier.animateItem(fadeOutSpec = null),
                    )
                    DrawerItem.WorkStatus -> Column(Modifier.padding(start = LauncherLayout.ContentInset, bottom = 12.dp)) {
                        Text(stringResource(R.string.work_profile_no_apps), Modifier.padding(vertical = 12.dp), color = appearance.text,
                            style = MaterialTheme.typography.bodyMedium.copy(shadow = appearance.textShadow))
                        TextButton(onClick = onWorkProfileSettings) { Text(stringResource(R.string.work_profile_setup), color = appearance.text) }
                    }
                    DrawerItem.PrivateStatus -> Column(Modifier.padding(start = LauncherLayout.ContentInset, bottom = 12.dp)) {
                        Text(stringResource(when { privateLoading -> R.string.private_space_loading
                            privateFailed -> R.string.private_space_unavailable; else -> R.string.private_space_empty }),
                            Modifier.padding(vertical = 12.dp), color = appearance.text,
                            style = MaterialTheme.typography.bodyMedium.copy(shadow = appearance.textShadow))
                        if (!privateLoading) TextButton(onClick = if (privateFailed) onRetryPrivateSpace else onPrivateSpaceSettings) {
                            Text(stringResource(if (privateFailed) R.string.retry else R.string.private_space_setup), color = appearance.text)
                        }
                    }
            }
                if (drawSideLetter) {
                    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
                    val gutter = listAppearance.startPadding
                    Box(Modifier.matchParentSize()) {
                        Box(
                            Modifier.align(Alignment.CenterStart).width(gutter)
                                .absoluteOffset(x = if (rtl) gutter else -gutter)
                                .testTag("section_side:${item.section}"),
                            contentAlignment = Alignment.Center,
                        ) {
                            val category = model.categorySections[item.section]
                            SideSectionLetter(
                                label = if (category != null) categoryLabel(category) else when (item.section) {
                                    FolderSection -> "◇"
                                    GraceSection -> "G"
                                    else -> item.section
                                },
                                category = category,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SideSectionLetter(label: String, category: AppCategory?) {
    val labelStyle = listLabelStyle()
    if (category != null) {
        CategoryIndicator(
            category.icon,
            modifier = Modifier.size(16.dp),
            tint = labelStyle.color,
            contentDescription = label,
        )
    } else {
        Text(
            label,
            color = labelStyle.color,
            style = TextStyle(fontFamily = labelStyle.fontFamily, fontSize = 16.sp, lineHeight = 20.sp,
                fontWeight = FontWeight.Normal, shadow = LocalLauncherAppearance.current.textShadow),
            maxLines = 1, softWrap = false, textAlign = TextAlign.Center, overflow = TextOverflow.Ellipsis,
        )
    }
}

private fun Modifier.retainItemSpace(visible: Boolean): Modifier =
    // Unlike alpha=0, not placing a child also removes its invisible hit targets.
    // Clear descendants from TalkBack while retaining the complete list geometry.
    then(if (visible) Modifier else Modifier.clearAndSetSemantics {}).layout { measurable, constraints ->
        val placeable = measurable.measure(constraints)
        layout(placeable.width, placeable.height) {
            if (visible) placeable.placeRelative(0, 0)
        }
    }
