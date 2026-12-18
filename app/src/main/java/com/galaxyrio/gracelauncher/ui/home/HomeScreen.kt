package com.galaxyrio.gracelauncher.ui.home

import android.text.format.DateFormat
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.layout
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.zIndex
import com.galaxyrio.gracelauncher.data.HomeLayout
import com.galaxyrio.gracelauncher.data.GraceWidget
import com.galaxyrio.gracelauncher.data.AppStackInset
import com.galaxyrio.gracelauncher.data.homeContentOwner
import com.galaxyrio.gracelauncher.ui.LauncherActions
import com.galaxyrio.gracelauncher.ui.overlays.FavoritesReorderState
import com.galaxyrio.gracelauncher.ui.overlays.rememberReorderTranslation
import com.galaxyrio.gracelauncher.ui.overlays.PopupWidgetItem
import com.galaxyrio.gracelauncher.ui.overlays.PopupWidgetControls
import kotlinx.coroutines.isActive
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.indication
import androidx.compose.foundation.overscroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberOverscrollEffect
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Surface
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.galaxyrio.gracelauncher.R
import com.galaxyrio.gracelauncher.data.LauncherApp
import com.galaxyrio.gracelauncher.data.PopupItem
import com.galaxyrio.gracelauncher.data.CategoryIcon
import com.galaxyrio.gracelauncher.data.LauncherFolder
import com.galaxyrio.gracelauncher.data.ScheduleEvent
import com.galaxyrio.gracelauncher.data.ClockStyle
import com.galaxyrio.gracelauncher.data.ClockColorPart
import com.galaxyrio.gracelauncher.data.GraceButtonGesture
import com.galaxyrio.gracelauncher.data.nextVisibleEvent
import com.galaxyrio.gracelauncher.data.media.MediaCommand
import com.galaxyrio.gracelauncher.data.IconDesign
import com.galaxyrio.gracelauncher.data.media.NowPlaying
import com.galaxyrio.gracelauncher.data.media.IdleMediaSessionId
import com.galaxyrio.gracelauncher.data.weather.WeatherCurrent
import com.galaxyrio.gracelauncher.ui.LauncherUiState
import com.galaxyrio.gracelauncher.ui.components.observeBlankDoubleTaps
import com.galaxyrio.gracelauncher.ui.components.observeListGestures
import com.galaxyrio.gracelauncher.ui.components.rememberLauncherListGestureConnection
import com.galaxyrio.gracelauncher.ui.components.AppRowGestures
import com.galaxyrio.gracelauncher.ui.components.LauncherAppRow
import com.galaxyrio.gracelauncher.ui.components.favoriteUsageLabel
import com.galaxyrio.gracelauncher.ui.components.FolderRow
import com.galaxyrio.gracelauncher.ui.components.AppStack
import com.galaxyrio.gracelauncher.ui.components.LauncherLayout
import com.galaxyrio.gracelauncher.ui.components.startPadding
import com.galaxyrio.gracelauncher.ui.components.endPadding
import com.galaxyrio.gracelauncher.ui.components.stableStatusBarInset
import com.galaxyrio.gracelauncher.ui.components.eventRemainingText
import com.galaxyrio.gracelauncher.ui.theme.LocalLauncherAppearance
import com.galaxyrio.gracelauncher.ui.theme.rememberBatteryPercent
import com.galaxyrio.gracelauncher.ui.theme.resolvedFontColor
import com.galaxyrio.gracelauncher.ui.weather.HomeWeather
import com.galaxyrio.gracelauncher.ui.widgets.HomeWidget
import com.galaxyrio.gracelauncher.ui.widgets.HomeEditHandle
import com.galaxyrio.gracelauncher.ui.widgets.rememberHostedWidget
import java.time.Instant
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    uiState: LauncherUiState,
    topSpace: Dp,
    onLaunchApp: (LauncherApp) -> Unit,
    onAppDetails: (LauncherApp) -> Unit,
    onAppShortcuts: (LauncherApp, Rect) -> Unit,
    onDateClick: () -> Unit,
    onClockClick: () -> Unit,
    modifier: Modifier = Modifier,
    rowGestures: AppRowGestures = AppRowGestures(),
    highlightedAppKey: String? = null,
    onOpenFolder: (LauncherFolder, Rect) -> Unit = { _, _ -> },
    onEditFolder: (LauncherFolder) -> Unit = {},
    onFolderDrag: (LauncherFolder, Rect, Boolean) -> Unit = { _, _, _ -> },
    onFolderDragEnd: (Boolean) -> Unit = {},
    onMediaCommand: (String, MediaCommand) -> Unit = { _, _ -> },
    onDismissMedia: (String, Long) -> Boolean = { _, _ -> false },
    onWidgetMenu: () -> Unit = {},
    onCustomWidgetMenu: () -> Unit = {},
    editingLayout: Boolean = false,
    widgetInputEnabled: Boolean = true,
    onTopOffsetChange: (Float) -> Unit = {},
    onWidgetHeightChange: (Int) -> Unit = {},
    onHomeGesture: (GraceButtonGesture, Offset) -> Unit = { _, _ -> },
    actions: LauncherActions = LauncherActions(),
    onWidgetEditingChange: (Boolean) -> Unit = {},
    onWeatherClick: () -> Unit = {},
    fixedHeader: Boolean = false,
    providedListState: LazyListState? = null,
    appListContent: (LazyListScope.() -> Unit)? = null,
    appListCount: Int = 0,
    onHomeItemCountChanged: (Int) -> Unit = {},
    selectedLetter: String? = null,
) {
    val now by rememberHomeTime()
    val headphones by rememberHeadphonesConnected()
    val localTime = now.atZone(java.time.ZoneId.systemDefault()).toLocalTime()
    val homeContent = uiState.visibleHomeContent(headphones, localTime.hour * 60 + localTime.minute)
    val event = if (uiState.settings.calendarAgenda) nextVisibleEvent(uiState.events, now,
        deprioritizeAllDay = uiState.settings.calendar.deprioritizeAllDay) else null
    val allEntries = homeContent.items
    val entries = if (fixedHeader) allEntries.filterNot {
        it.key == GraceWidget.ClockCalendar.key || it.key == GraceWidget.Baseline.key
    } else allEntries
    val categoryIcons = uiState.appCategories.associate { it.key to it.icon }
    val entriesByKey = entries.associateBy { it.key }
    val mergedAppListContent = if (fixedHeader) appListContent else null
    val favoriteFolders = (uiState.folders + uiState.favoriteFolders).associateBy { it.id }
    var idleMediaDismissed by rememberSaveable(uiState.settings.mediaAlwaysVisible, uiState.settings.mediaPlayer) { mutableStateOf(false) }
    LaunchedEffect(uiState.homeMedia?.sessionId, uiState.homeMedia?.revision) {
        if (uiState.homeMedia != null) idleMediaDismissed = false
    }
    val media = uiState.homeMedia ?: if (uiState.settings.mediaPlayer && uiState.settings.mediaAlwaysVisible &&
        !idleMediaDismissed && !uiState.isLoadingSettings && !uiState.settingsLoadFailed) NowPlaying(
        sessionId = IdleMediaSessionId, playerName = stringResource(R.string.settings_media_player),
        title = stringResource(R.string.media_idle_title), artist = stringResource(R.string.media_idle_summary),
        playing = false, canToggle = true, canPrevious = false, canNext = false,
    ) else null
    val fallbackListState = rememberLazyListState()
    val listState = providedListState ?: fallbackListState
    val homeLayout = uiState.settings.homeLayout
    var topOffset by remember(homeLayout.topOffsetDp) { mutableFloatStateOf(homeLayout.topOffsetDp) }
    var capturedBaseline by rememberSaveable { mutableStateOf<Float?>(null) }
    var baselinePinned by rememberSaveable { mutableStateOf(true) }
    val itemHeights = remember { mutableStateMapOf<String, Int>() }
    val density = LocalDensity.current
    val context = LocalContext.current
    val haptics by rememberUpdatedState(LocalHapticFeedback.current)
    val saveOrder by rememberUpdatedState<(List<String>) -> Unit>({ keys ->
        // A category remains one sortable homepage item even though it renders several rows.
        actions.reorderFavorites(keys.map { homeContent.owners[it] ?: it }.distinct())
    })
    val reorder = remember(listState) {
        FavoritesReorderState(listState, entries.map { it.key }, { saveOrder(it) }) {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }
    val homeItemCount = if (fixedHeader) 0 else reorder.keys.count { it in entriesByKey } +
        if (mergedAppListContent != null && appListCount > 0) 1 else 0
    val reportHomeItemCount by rememberUpdatedState(onHomeItemCountChanged)
    LaunchedEffect(fixedHeader, homeItemCount) {
        if (fixedHeader) reportHomeItemCount(homeItemCount)
    }
    var selectedWidget by rememberSaveable { mutableStateOf<String?>(null) }
    var fixedDragKey by remember { mutableStateOf<String?>(null) }
    var resizing by remember { mutableStateOf(false) }
    var dragged by remember { mutableStateOf(false) }
    // 2026-11-11 新增：桌面组件拖拽时的横向实时位移（dp）。
    // 只对小组件这一行生效，松手时写回 widget.homeOffsetXDp 并归零。
    var dragOffsetX by remember { mutableFloatStateOf(0f) }
    // 2026-11-11 新增：拖拽方向判定的累计位移与锁定状态。
    // dragAxis：0 = 未判定，1 = 横向（只改位置），2 = 纵向（走列表重排）
    var totalXD by remember { mutableFloatStateOf(0f) }
    var totalYD by remember { mutableFloatStateOf(0f) }
    var dragAxis by remember { mutableIntStateOf(0) }
    val drafts = remember { mutableStateMapOf<String, HomeLayout>() }
    val updateWidget: (String, HomeLayout, Boolean) -> Unit = { key, layout, save ->
        drafts[key] = layout
        if (save) actions.updatePopup(homeContentOwner(), emptyList()) { current ->
            current.map { if (it.key == key && it.widget != null) it.copy(widget = layout) else it }
        }
    }
    val saveWidget by rememberUpdatedState(updateWidget)
    // 2026-11-11 新增：拖拽时实时更新横向偏移（dp）。
    // 放在 updateWidget 之后定义，Kotlin 局部变量不支持前向引用。
    val applyOffsetX: (String, Float) -> Unit = { key, dx ->
        val current = drafts[key] ?: entries.firstOrNull { it.key == key }?.widget
        if (current != null) updateWidget(key, current.copy(homeOffsetXDp = dx.coerceIn(-160f, 160f)), false)
    }
    val latestOffsetX by rememberUpdatedState(applyOffsetX)
    val finishEditing = {
        selectedWidget?.let { key -> drafts[key]?.let { saveWidget(key, it, true) } }
        selectedWidget = null
    }
    BackHandler(enabled = selectedWidget != null) { finishEditing() }
    LaunchedEffect(entries) {
        reorder.synchronize(entries.map { it.key })
        drafts.keys.toList().forEach { key ->
            if (entries.none { it.key == key } || entriesByKey[key]?.widget == drafts[key]) drafts.remove(key)
        }
        if (entriesByKey[selectedWidget]?.widget == null) selectedWidget = null
    }
    val widgetEditing = selectedWidget != null || reorder.draggingKey != null
    val editingCallback by rememberUpdatedState(onWidgetEditingChange)
    LaunchedEffect(widgetEditing) { editingCallback(widgetEditing) }
    DisposableEffect(Unit) { onDispose { editingCallback(false) } }
    LaunchedEffect(widgetInputEnabled, editingLayout, homeLayout.editingLocked) {
        if (!widgetInputEnabled || editingLayout || homeLayout.editingLocked) {
            reorder.finish(true)
            finishEditing()
        }
    }
    LaunchedEffect(reorder.draggingKey, density) {
        if (reorder.draggingKey == null) return@LaunchedEffect
        val edge = with(density) { 64.dp.toPx() }
        val speed = with(density) { 640.dp.toPx() }
        var previous = withFrameNanos { it }
        while (isActive && reorder.draggingKey != null) {
            val frame = withFrameNanos { it }
            if (dragged) reorder.autoScroll(edge, speed * ((frame - previous) / 1_000_000_000f).coerceIn(0f, .032f))
            previous = frame
        }
    }
    val startDrag: (String) -> Unit = { key ->
        if (!homeLayout.editingLocked) { dragged = false; reorder.start(key) }
    }
    val drag: (Float) -> Unit = { delta -> if (delta != 0f) dragged = true; reorder.drag(delta) }
    val doubleTapSlop = remember(context, density) { android.view.ViewConfiguration.get(context).scaledDoubleTapSlop.toFloat() }
    val minimumTop = stableStatusBarInset() + 8.dp
    val bottomInset = WindowInsets.safeDrawing.asPaddingValues().calculateBottomPadding()
    LaunchedEffect(fixedHeader, editingLayout, homeLayout.homeOrder) {
        baselinePinned = true
        if (editingLayout && !homeLayout.baselineEnabled) listState.scrollToItem(0)
    }
    val userIsEditing by rememberUpdatedState(widgetEditing || resizing || editingLayout)
    LaunchedEffect(listState) {
        snapshotFlow { listState.isScrollInProgress }.collect {
            if (it && !userIsEditing && !fixedHeader) baselinePinned = false
        }
    }
    val overscroll = rememberOverscrollEffect()
    val gesturesEnabled = widgetInputEnabled && !editingLayout && !widgetEditing && uiState.settings.homeGestures.enabled &&
        !uiState.isLoadingSettings && !uiState.settingsLoadFailed && (!fixedHeader || selectedLetter == null)
    val doubleTapEnabled = gesturesEnabled && uiState.settings.homeGestures.doubleTap.active
    val latestGestures by rememberUpdatedState(uiState.settings.homeGestures)
    val latestEnabled by rememberUpdatedState(gesturesEnabled)
    val latestOnGesture by rememberUpdatedState(onHomeGesture)
    var windowOffset by remember { mutableStateOf(Offset.Zero) }
    var pointerPosition by remember { mutableStateOf(Offset.Zero) }
    val scrollConnection = rememberLauncherListGestureConnection(
        overscroll, listState, uiState.settings.homeGestures.swipeSensitivity,
        canTrigger = { latestEnabled && latestGestures.target(it).active },
        onGesture = { latestOnGesture(it, windowOffset + pointerPosition) },
        protectSwipeUp = uiState.settings.homeGestures.protectSwipeUp,
        protectSwipeDown = uiState.settings.homeGestures.protectSwipeDown,
        onPullReady = { haptics.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate) },
    )
    LaunchedEffect(gesturesEnabled) { if (!gesturesEnabled) scrollConnection.cancelGesture() }
    BoxWithConstraints(modifier.fillMaxSize()
        .onGloballyPositioned { windowOffset = it.positionInWindow() }
        .observeListGestures(scrollConnection) { pointerPosition = it }
        .pointerInput(doubleTapEnabled, doubleTapSlop, latestGestures.doubleTapIntervalMs) {
            if (!doubleTapEnabled) return@pointerInput
            observeBlankDoubleTaps(doubleTapSlop, latestGestures.doubleTapIntervalMs) { position ->
                if (latestEnabled && latestGestures.doubleTap.active) latestOnGesture(GraceButtonGesture.DoubleTap, windowOffset + position)
            }
        }) {
        val availableHeight = (maxHeight - bottomInset).coerceAtLeast(0.dp)
        val maximumTop = (availableHeight - 56.dp).coerceAtLeast(minimumTop)
        val headerBaseTop = if (fixedHeader) minimumTop else topSpace
        val resolvedTop = (headerBaseTop + topOffset.dp).coerceIn(minimumTop, maximumTop)
        val baselineOffset = homeLayout.baselineOffsetDp ?: capturedBaseline
        val baselineTop = (topSpace + topOffset.dp + (baselineOffset ?: 0f).dp).coerceIn(minimumTop, maximumTop)
        val baselineIndex = reorder.keys.indexOf(GraceWidget.Baseline.key)
        val aboveHeights = reorder.keys.take(baselineIndex.coerceAtLeast(0)).map { itemHeights[it] }
        val prefixHeight = if (aboveHeights.all { it != null }) with(density) { aboveHeights.filterNotNull().sum().toDp() } else null
        // Once measured, use real leading space, not scrollable virtual padding.
        // A short home list must still stretch immediately at its top boundary.
        val anchoredOrigin = if (baselineIndex >= 0 && baselineOffset != null && prefixHeight != null) baselineTop - prefixHeight else null
        val selectedLayout = selectedWidget?.let { drafts[it] ?: entriesByKey[it]?.widget }
        val toolbarHeight = if (selectedLayout != null) minimumTop + 104.dp else 0.dp
        val inputEnabled = widgetInputEnabled && !editingLayout && !uiState.isLoadingSettings && !uiState.settingsLoadFailed
        val showFixedHeader = fixedHeader && allEntries.any { it.key == GraceWidget.ClockCalendar.key }
        var fixedHeaderHeight by remember { mutableStateOf(0.dp) }
        @Composable
        fun HomeClockContent(modifier: Modifier = Modifier) {
            HomeClockHeader(now, event, onDateClick, onClockClick,
                showBattery = true,
                clockStyle = uiState.settings.clockStyle,
                weather = uiState.weather.snapshot?.current.takeIf { uiState.settings.weatherEnabled &&
                    !uiState.isLoadingSettings && !uiState.settingsLoadFailed },
                weatherSnapshot = uiState.weather.snapshot.takeIf { uiState.settings.weatherEnabled &&
                    !uiState.isLoadingSettings && !uiState.settingsLoadFailed },
                modifier = modifier,
                showClock = uiState.settings.clockEnabled, showCalendar = uiState.settings.calendarAgenda,
                agendaEvents = if (uiState.settings.calendarAgenda) uiState.events else emptyList(),
                tasks = uiState.tasks.tasks, showTasks = uiState.settings.calendar.tasksOrg.enabled,
                taskPreferences = uiState.settings.calendar.tasksOrg,
                onTaskClick = { onDateClick() },
                calendarAboveClock = uiState.settings.calendarAboveClock,
                deprioritizeAllDay = uiState.settings.calendar.deprioritizeAllDay,
                interactive = inputEnabled, onLongClick = {}, onWeatherClick = onWeatherClick,
                clockActive = inputEnabled)
        }
        @Composable
        fun HomeEntryContent(entry: PopupItem, inFixedColumn: Boolean) {
            val grace = GraceWidget.fromKey(entry.key)
            val widget = drafts[entry.key] ?: entry.widget
            val app = uiState.findItem(entry.key)
            when {
                grace == GraceWidget.Baseline -> Spacer(Modifier.fillMaxWidth().height(2.dp)
                    .testTag("home_baseline").onGloballyPositioned {
                        if (baselineOffset == null && baselinePinned && !listState.isScrollInProgress && inputEnabled) {
                            val measured = ((it.positionInWindow().y - windowOffset.y) / density.density - resolvedTop.value).coerceIn(0f, 1600f)
                            capturedBaseline = measured
                            actions.updateSettings { current ->
                                if (current.homeLayout.baselineOffsetDp != null) current else
                                    current.copy(homeLayout = current.homeLayout.copy(baselineOffsetDp = measured))
                            }
                        }
                    })
                grace == GraceWidget.ClockCalendar -> HomeClockContent()
                grace == GraceWidget.Media -> Box(Modifier.fillMaxWidth().animateContentSize(
                    animationSpec = spring(dampingRatio = 1f, stiffness = 400f),
                )) {
                    if (media != null) HomeMediaPlayer(media, onMediaCommand,
                        style = uiState.settings.mediaStyle,
                        iconDesign = uiState.settings.iconDesign?.design ?: IconDesign(),
                        albumContainerColor = rememberMediaAlbumContainerColor(media.artworkSeedColor, uiState.settings),
                        keepWhilePlaying = uiState.settings.mediaKeepWhilePlaying,
                        dismissResistance = uiState.settings.dismissResistance,
                        dismissThresholdDp = uiState.settings.dismissThresholdDp,
                        onDismiss = { id, revision ->
                            if (id == IdleMediaSessionId) { idleMediaDismissed = true; true }
                            else onDismissMedia(id, revision).also { if (it) idleMediaDismissed = true }
                        })
                }
                widget != null -> PopupWidgetItem(widget, selected = selectedWidget == entry.key,
                    enabled = inputEnabled, editable = !homeLayout.editingLocked, haptics = uiState.settings.allowHapticFeedback,
                    horizontalInset = 0.dp,
                    horizontalBleed = 24.dp,
                    outerVerticalPadding = if (inFixedColumn) 2.dp else 8.dp,
                    maxHeight = 1600,
                    onChange = { layout, save -> updateWidget(entry.key, layout, save) },
                    onResizing = { resizing = it },
                    onDragStart = {
                        dragOffsetX = 0f; dragged = false
                        if (inFixedColumn) {
                            totalXD = 0f; totalYD = 0f; dragAxis = 0
                            fixedDragKey = entry.key
                        } else reorder.start(entry.key)
                    },
                    onDrag = { dx, dy ->
                        if (inFixedColumn) {
                            if (dx != 0f || dy != 0f) dragged = true
                            totalXD += dx; totalYD += dy
                            if (dragAxis == 0 && kotlin.math.abs(totalXD) > kotlin.math.abs(totalYD) * 1.5f && kotlin.math.abs(totalXD) > 12f) {
                                dragAxis = 1
                            }
                            if (dragAxis == 1) {
                                dragOffsetX = (dragOffsetX + dx).coerceIn(-160f, 160f)
                            }
                        } else {
                            if (dx != 0f || dy != 0f) dragged = true
                            totalXD += dx; totalYD += dy
                            if (dragAxis == 0 && kotlin.math.abs(totalXD) > kotlin.math.abs(totalYD) * 1.5f && kotlin.math.abs(totalXD) > 12f) {
                                dragAxis = 1
                            }
                            if (dragAxis == 1) {
                                dragOffsetX = (dragOffsetX + dx).coerceIn(-160f, 160f)
                            } else {
                                reorder.drag(dy)
                            }
                        }
                    },
                    onDragEnd = { cancelled ->
                        if (inFixedColumn) {
                            if (dragAxis == 1) {
                                val base = widget?.homeOffsetXDp ?: 0f
                                latestOffsetX(entry.key, base + dragOffsetX / density.density)
                            }
                            dragOffsetX = 0f; totalXD = 0f; totalYD = 0f; dragAxis = 0; fixedDragKey = null
                            if (!cancelled && !homeLayout.editingLocked) selectedWidget = entry.key
                        } else {
                            if (dragAxis == 1) {
                                val base = widget?.homeOffsetXDp ?: 0f
                                val deltaDp = dragOffsetX / density.density
                                latestOffsetX(entry.key, base + deltaDp)
                            }
                            dragOffsetX = 0f; totalXD = 0f; totalYD = 0f; dragAxis = 0
                            reorder.finish(cancelled)
                            if (!cancelled && !homeLayout.editingLocked) selectedWidget = entry.key
                        }
                    })
                app != null -> {
                    val categoryIcon = categoryIcons[homeContent.owners[entry.key]] ?: CategoryIcon.None
                    val folder = app.folderId?.let(favoriteFolders::get)
                    if (folder?.isAppStack == true) AppStack(folder, uiState,
                        onLaunch = { item, bounds -> rowGestures.onLaunchAt?.invoke(item, bounds) ?: onLaunchApp(item) },
                        onOpenPopup = { item, bounds -> onAppShortcuts(item, bounds) },
                        onDetails = onAppDetails, onEdit = { onEditFolder(folder) },
                        modifier = Modifier.padding(horizontal = LauncherLayout.ContentInset - AppStackInset.dp, vertical = 4.dp))
                    else if (folder != null) FolderRow(folder, app = app,
                        highlighted = highlightedAppKey == folder.key,
                        notifications = uiState.notificationPreviewsFor(app),
                        onOpen = { onOpenFolder(folder, it) }, onLongClick = { onEditFolder(folder) },
                        onDrag = { bounds, expanded -> onFolderDrag(folder, bounds, expanded) },
                        onDragEnd = onFolderDragEnd,
                        onSwipeLeft = rowGestures.onOpenFirst?.let { open -> { bounds -> open(app, bounds) } },
                        showLabel = uiState.settings.listAppearance.showNames(favorites = true),
                        categoryIcon = categoryIcon)
                    else LauncherAppRow(app, onClick = { onLaunchApp(app) }, onLongClick = { onAppDetails(app) },
                        usageText = favoriteUsageLabel(app, uiState),
                        onSwipeRight = { onAppShortcuts(app, it) }, gestures = rowGestures,
                        highlighted = highlightedAppKey == app.key,
                        notifications = uiState.notificationPreviewsFor(app),
                        showLabel = uiState.settings.listAppearance.showNames(favorites = true),
                        categoryIcon = categoryIcon)
                }
            }
        }
        if (fixedHeader) {
            val minListHeight = 160.dp
            val minContentHeight = 96.dp
            val available = (maxHeight - resolvedTop).coerceAtLeast(0.dp)
            val headerMaxHeight = (available - minListHeight - minContentHeight).coerceAtLeast(0.dp)
            val visibleHeaderHeight = if (showFixedHeader) fixedHeaderHeight else 0.dp
            val fixedContentMaxHeight = (available - visibleHeaderHeight - minListHeight).coerceAtLeast(0.dp)
            val clockStyle = uiState.settings.clockStyle
            val configuredHeight = clockStyle.mergedHeaderHeightDp?.takeIf { it > 0 }
                ?.coerceAtMost(headerMaxHeight.value.toInt())
            Column(Modifier.fillMaxSize().padding(top = resolvedTop)) {
                if (showFixedHeader) {
                    val headerModifier = if (configuredHeight != null) {
                        Modifier.fillMaxWidth()
                            .height(configuredHeight.dp)
                            .onSizeChanged { fixedHeaderHeight = with(density) { it.height.toDp() } }
                    } else {
                        Modifier.fillMaxWidth()
                            .heightIn(max = headerMaxHeight)
                            .onSizeChanged { fixedHeaderHeight = with(density) { it.height.toDp() } }
                            .verticalScroll(rememberScrollState())
                    }
                    Box(headerModifier.clipToBounds().testTag("home_fixed_clock")) {
                        Box(Modifier.fillMaxWidth()
                            .padding(start = uiState.settings.listAppearance.startPadding,
                                end = uiState.settings.listAppearance.endPadding)) {
                            HomeClockContent(Modifier.fillMaxWidth())
                        }
                    }
                }
                Column(Modifier.fillMaxWidth()
                    .heightIn(max = fixedContentMaxHeight)
                    .verticalScroll(rememberScrollState())
                    .padding(start = uiState.settings.listAppearance.startPadding,
                        end = uiState.settings.listAppearance.endPadding)
                    .testTag("home_fixed_content")) {
                    reorder.keys.mapNotNull(entriesByKey::get).forEach { entry ->
                        val widget = drafts[entry.key] ?: entry.widget
                        val widgetY = widget?.homeOffsetYDp ?: 0f
                        val dragX = if (fixedDragKey == entry.key) dragOffsetX else 0f
                        val offsetY = with(density) { widgetY.dp.roundToPx() }
                        Box(Modifier.fillMaxWidth()
                            .layout { measurable, constraints ->
                                val placeable = measurable.measure(constraints)
                                val height = (placeable.height + offsetY).coerceAtLeast(0)
                                layout(placeable.width, height) { placeable.placeRelative(0, offsetY) }
                            }
                            .graphicsLayer {
                                translationX = (widget?.homeOffsetXDp ?: 0f).dp.toPx() + dragX
                            }
                            .testTag("home_item:${entry.key}")
                        ) {
                            HomeEntryContent(entry, inFixedColumn = true)
                        }
                    }
                }
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxWidth().weight(1f)
                        .overscroll(overscroll).nestedScroll(scrollConnection).testTag("app_list_scroll"),
                    contentPadding = PaddingValues(start = uiState.settings.listAppearance.startPadding,
                        end = uiState.settings.listAppearance.endPadding,
                        bottom = 24.dp + bottomInset),
                    userScrollEnabled = !editingLayout && reorder.draggingKey == null && !resizing &&
                        !(fixedHeader && selectedLetter != null),
                    overscrollEffect = null,
                ) {
                    mergedAppListContent?.invoke(this)
                }
            }
        } else {
        // When an off-screen prefix has not been measured yet, align by the
        // marker's key. Measured prefixes use ordinary padding and scroll bounds.
        LaunchedEffect(reorder.keys, aboveHeights, baselineTop, baselineOffset, toolbarHeight, baselinePinned, reorder.draggingKey) {
            if (baselinePinned && baselineIndex >= 0 && baselineOffset != null && reorder.draggingKey == null) {
                if (anchoredOrigin != null) listState.requestScrollToItem(0,
                    with(density) { (toolbarHeight - anchoredOrigin).coerceAtLeast(0.dp).roundToPx() })
                else listState.requestScrollToItem(baselineIndex, 0)
            }
        }
        val listTopPadding = if (fixedHeader) {
            maxOf(if (showFixedHeader) resolvedTop + fixedHeaderHeight else resolvedTop, toolbarHeight)
        } else toolbarHeight
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().padding(top = listTopPadding)
                .overscroll(overscroll).nestedScroll(scrollConnection).testTag("home_content"),
            contentPadding = PaddingValues(start = uiState.settings.listAppearance.startPadding,
                end = uiState.settings.listAppearance.endPadding,
                top = if (fixedHeader) 0.dp else ((anchoredOrigin ?: if (baselineIndex >= 0) baselineTop else resolvedTop) - toolbarHeight).coerceAtLeast(0.dp),
                bottom = if (fixedHeader) 24.dp + bottomInset else if (baselineIndex >= 0 && (anchoredOrigin == null || anchoredOrigin < toolbarHeight))
                    (availableHeight - baselineTop).coerceAtLeast(72.dp + bottomInset) else 72.dp + bottomInset),
            userScrollEnabled = !editingLayout && reorder.draggingKey == null && !resizing &&
                !(fixedHeader && selectedLetter != null),
            overscrollEffect = null,
        ) {
            items(reorder.keys.mapNotNull(entriesByKey::get), key = { FavoritesReorderState.itemKey(it.key) }) { entry ->
                val grace = GraceWidget.fromKey(entry.key)
                val widget = drafts[entry.key] ?: entry.widget
                val app = uiState.findItem(entry.key)
                val dragging = reorder.draggingKey == entry.key
                val offset by rememberReorderTranslation(reorder, entry.key)
                var coordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }
                val currentStart by rememberUpdatedState(startDrag)
                val currentDrag by rememberUpdatedState(drag)
                // 2026-11-11：桌面上组件的横向偏移。
                // 只有小组件这一行应用它，其他行（时钟、应用、文件夹）保持左对齐不变。
                // 拖拽中额外叠加拖拽位移，松手后归位到 widget.homeOffsetXDp。
                val widgetX = (widget?.homeOffsetXDp ?: 0f)
                val dragX = if (widget != null && reorder.draggingKey == entry.key) dragOffsetX else 0f
                val widgetXState by rememberUpdatedState(widgetX)
                // 2026-11-11 新增：桌面上组件的纵向偏移。
                //
                // 用户要「每个小组件可以单独上下调节，并且可以和时间叠加」。
                // 这个值走 graphicsLayer 的 translationY，和拖拽的 offset 相加：
                //   · 不拖拽时 translationY = 保存的偏移，组件停在用户调好的位置
                //   · 拖拽时 translationY = 偏移 + 拖拽位移，跟手且不丢已保存的量
                // 相加而不是覆盖，否则一拖拽就会跳回原位。
                val widgetY = (widget?.homeOffsetYDp ?: 0f)
                val widgetYState by rememberUpdatedState(widgetY)
                // 2026-11-11：横向可拖范围的上限，dp 常量 160 换算成像素后的值。
                // 用像素换算而不是写死 160，是因为 dragOffsetX 全程是像素。
                val maxOffsetPx = with(density) { 160.dp.toPx() }
                Box(Modifier.fillMaxWidth()
                    .then(if (dragging) Modifier else Modifier.animateItem())
                    .zIndex(if (dragging || reorder.drop?.key == entry.key) 1f else 0f)
                    .graphicsLayer {
                        // 纵向 = 换行翻译 + 组件自身纵向偏移（仅小组件行）。
                        // 两者必须相加：offset 是拖拽换行的实时位移，
                        // widgetY 是用户调好并存下来的固定偏移，缺一个都会出错。
                        translationY = offset + (if (widget != null) widgetYState.dp.toPx() else 0f)
                        translationX = if (widget != null) widgetX.dp.toPx() + dragX else 0f
                    }
                    .onGloballyPositioned { coordinates = it }
                    .onSizeChanged { itemHeights[entry.key] = it.height }
                    .testTag("home_item:${entry.key}")
                    .pointerInput(grace, inputEnabled, homeLayout.editingLocked) {
                        if (grace != null && grace != GraceWidget.Baseline && inputEnabled && !homeLayout.editingLocked) {
                            var previous = Offset.Zero
                            detectDragGesturesAfterLongPress(
                                onDragStart = {
                                    previous = coordinates?.localToRoot(it) ?: it
                                    dragOffsetX = 0f; totalXD = 0f; totalYD = 0f; dragAxis = 0
                                    currentStart(entry.key)
                                },
                                onDragEnd = {
                                    // 2026-11-11 修正：与下面 PopupWidgetItem 的 onDragEnd 同理。
                                    // dragOffsetX 是像素，homeOffsetXDp 是 dp，写回必须换算。
                                    // 这一处是外层整行手势的收尾，原生子视图没吃掉事件时会走这里。
                                    if (dragAxis == 1 && widget != null) {
                                        latestOffsetX(entry.key, widgetXState + dragOffsetX / density.density)
                                    }
                                    dragOffsetX = 0f; totalXD = 0f; totalYD = 0f; dragAxis = 0
                                    reorder.finish(false)
                                },
                                onDragCancel = {
                                    dragOffsetX = 0f; totalXD = 0f; totalYD = 0f; dragAxis = 0
                                    reorder.finish(true)
                                },
                            ) { change, _ ->
                                val root = coordinates?.localToRoot(change.position) ?: change.position
                                // 2026-11-11 修正：这里全程保持**像素**，只在写回 dp 字段时换算。
                                //
                                // 为什么不能在这里除密度：
                                // · 纵向路径要喂给 FavoritesReorderState，它的 top 直接对应
                                //   LazyListState 的 item.offset，两者都是像素。除密度会让
                                //   上下拖动的速度变成 1/3。
                                // · 横向路径要叠进 graphicsLayer.translationX，那里是
                                //   widgetX.dp.toPx() + dragOffsetX，dragOffsetX 必须是像素。
                                //
                                // 上一版的真实错误只有一个：松手时把「像素」当成「dp」
                                // 写进 homeOffsetXDp，480dpi 屏等于放大 3 倍，
                                // 所以拖哪松手就跳到 3 倍远的地方。修在 onDragEnd 那一行。
                                val dxPx = root.x - previous.x
                                val dyPx = root.y - previous.y
                                change.consume()
                                totalXD += dxPx; totalYD += dyPx
                                // 2026-11-11：判定阈值。原来是裸的 12f（=12 像素≈4dp），
                                // 4dp 太容易误判成横向；改成 8dp + 1.3 倍占比，
                                // 既比原版 12f 更跟手，又不会被手指抖动带偏。
                                val lockSlopPx = 8.dp.toPx()
                                val justLocked = dragAxis == 0 && widget != null &&
                                    kotlin.math.abs(totalXD) > kotlin.math.abs(totalYD) * 1.3f && kotlin.math.abs(totalXD) > lockSlopPx
                                if (justLocked) dragAxis = 1
                                when {
                                    dragAxis == 1 && justLocked ->
                                        // 锁定帧：totalXD 已经把本帧 dxPx 算进去了，
                                        // 直接取 totalXD。若再走下面的 +dxPx 会重复累加一帧。
                                        dragOffsetX = totalXD.coerceIn(-maxOffsetPx, maxOffsetPx)
                                    dragAxis == 1 ->
                                        dragOffsetX = (dragOffsetX + dxPx).coerceIn(-maxOffsetPx, maxOffsetPx)
                                    else -> currentDrag(dyPx)
                                }
                                previous = root
                            }
                        }
                    }) {
                    HomeEntryContent(entry, inFixedColumn = false)
                }
            }
        }
        }
        if (selectedLayout != null) Surface(Modifier.fillMaxWidth()
            .padding(horizontal = 16.dp).offset(y = minimumTop).zIndex(4f),
            shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surface) {
            PopupWidgetControls(selectedLayout,
                onChange = { layout, save -> selectedWidget?.let { updateWidget(it, layout, save) } }, onDone = finishEditing)
        }
        if (editingLayout) HomeEditHandle(
            label = stringResource(R.string.homepage_adjust_height), changed = topOffset != 0f, tag = "home_position_handle",
            onReset = { topOffset = 0f; onTopOffsetChange(0f) },
            onDelta = { delta ->
                val anchorOffset = if (baselineIndex >= 0) baselineOffset ?: 0f else 0f
                val topBase = if (fixedHeader) minimumTop.value else topSpace.value
                val current = (topBase + topOffset + anchorOffset).coerceIn(minimumTop.value, maximumTop.value)
                topOffset = (current + delta).coerceIn(minimumTop.value, maximumTop.value) - topBase - anchorOffset
            }, onFinished = { onTopOffsetChange(topOffset) },
            modifier = Modifier.padding(start = uiState.settings.listAppearance.startPadding, end = uiState.settings.listAppearance.endPadding)
                .offset(y = (if (baselineIndex >= 0) baselineTop else resolvedTop) - 20.dp))
    }
}

@Composable
internal fun LegacyHomeClockHeader(
    now: Instant,
    event: ScheduleEvent?,
    onDateClick: () -> Unit,
    onClockClick: () -> Unit,
    showBattery: Boolean,
    clockStyle: ClockStyle,
    weather: WeatherCurrent?,
    modifier: Modifier = Modifier,
    interactive: Boolean = true,
    clockTag: String = "home_clock",
    dateTag: String = "home_date",
    onLongClick: () -> Unit = {},
    onAnchorOffsetChange: (Int) -> Unit = {},
    showClock: Boolean = true,
    showCalendar: Boolean = true,
    calendarAboveClock: Boolean = false,
    onWeatherClick: () -> Unit = {},
) {
    val appearance = LocalLauncherAppearance.current
    val visibility = clockStyle.effectiveVisibility
    val week = clockStyle.layout.week
    val clockVisible = showClock && visibility.showClock
    val weekdayVisible = showCalendar && visibility.showWeekday
    val dateVisible = showCalendar && visibility.showDate
    val battery = if (showCalendar && showBattery && visibility.showBattery) rememberBatteryPercent() else null
    val visibleWeather = weather?.takeIf { visibility.showWeather && it.temperature != null }
    val colors = ClockColorPart.entries.associateWith { resolvedFontColor(clockStyle.colors[it], onWallpaper = true) }
    val digitColors = listOf(ClockColorPart.HourTens, ClockColorPart.HourOnes, ClockColorPart.MinuteTens, ClockColorPart.MinuteOnes,
        ClockColorPart.SecondTens, ClockColorPart.SecondOnes)
        .map(colors::getValue)
    val context = LocalContext.current
    val locale = LocalConfiguration.current.locales[0]
    val clockText = formatHomeClock(now, DateFormat.is24HourFormat(context), locale, leadingZero = clockStyle.face.showLeadingZero)
    val weekdayLocale = remember(locale, week, clockStyle.face.useLatinLetters) {
        clockCalendarLocale(locale, week && clockStyle.face.useLatinLetters)
    }
    val weekday = clockCalendarDate(now, weekdayLocale, true, false,
        colors.getValue(ClockColorPart.Weekday), colors.getValue(ClockColorPart.Month), colors.getValue(ClockColorPart.Day)).text
    val dateText = clockCalendarDate(now, locale, weekdayVisible && !week, dateVisible,
        colors.getValue(ClockColorPart.Weekday), colors.getValue(ClockColorPart.Month), colors.getValue(ClockColorPart.Day))
    val calendarText = buildAnnotatedString {
        append(dateText)
        if (battery != null) {
            if (length > 0) append("  ")
            withStyle(SpanStyle(color = colors.getValue(ClockColorPart.Battery))) { append("$battery%") }
        }
    }
    val completeDate = clockCalendarDate(now, locale, true, true,
        colors.getValue(ClockColorPart.Weekday), colors.getValue(ClockColorPart.Month), colors.getValue(ClockColorPart.Day)).text
    val dateDescription = stringResource(R.string.date_calendar_action, completeDate)
    val clockDescription = stringResource(R.string.clock_action, clockText)
    val largeFaceVisible = if (week) weekdayVisible else clockVisible
    val smallClockVisible = week && clockVisible
    val agendaVisible = showCalendar && event != null
    val rowVisible = smallClockVisible || calendarText.isNotEmpty() || visibleWeather != null
    val calendarContentVisible = rowVisible || agendaVisible
    val calendarAction = showCalendar && (calendarText.isNotEmpty() || agendaVisible)

    val clockContent: @Composable () -> Unit = {
        if (largeFaceVisible) ClockFace(
            time = if (week) weekday else clockText,
            style = clockStyle,
            modifier = Modifier
                .fillMaxWidth()
                .testTag(clockTag)
                .semantics { contentDescription = if (week) dateDescription else clockDescription }
                .then(if (interactive) Modifier.combinedClickable(
                    interactionSource = remember { MutableInteractionSource() }, indication = null,
                    onClick = if (week) onDateClick else onClockClick,
                    onLongClick = onLongClick,
                ) else Modifier)
                .padding(horizontal = LauncherLayout.ContentInset),
            color = if (week) colors.getValue(ClockColorPart.Weekday) else appearance.text,
            digitColors = digitColors.takeUnless { week },
        )
    }
    val calendarContent: @Composable () -> Unit = {
        val shape = LauncherLayout.RowShape
        val interactions = remember { MutableInteractionSource() }
        if (calendarContentVisible) Box(
            modifier = Modifier
                .fillMaxWidth()
                .testTag(dateTag)
                .then(if (calendarAction) Modifier.semantics { contentDescription = dateDescription } else Modifier)
                .then(if (interactive && calendarAction) Modifier.combinedClickable(
                    interactionSource = interactions,
                    indication = null,
                    role = Role.Button,
                    onClick = onDateClick,
                    onLongClick = onLongClick,
                ) else Modifier),
            propagateMinConstraints = true,
        ) {
            val dateStyle = MaterialTheme.typography.bodyLarge.copy(
                fontWeight = FontWeight.Normal,
                shadow = appearance.textShadow,
            )
            CompositionLocalProvider(LocalContentColor provides appearance.text) {
                Column(Modifier.padding(vertical = LauncherLayout.ContentInset)) {
                    if (rowVisible) Row(Modifier.padding(horizontal = LauncherLayout.ContentInset, vertical = 2.dp)) {
                        if (smallClockVisible) {
                            ClockTimeLabel(
                                time = clockText, style = clockStyle, textStyle = dateStyle,
                                modifier = Modifier.alignByBaseline().testTag("${clockTag}_time")
                                    .semantics { contentDescription = clockDescription }
                                    .then(if (interactive) Modifier.combinedClickable(
                                        interactionSource = remember { MutableInteractionSource() }, indication = null,
                                        onClick = onClockClick,
                                        onLongClick = onLongClick,
                                    ) else Modifier),
                                color = appearance.text,
                                digitColors = digitColors,
                            )
                            if (calendarText.isNotEmpty()) Text(" · ", modifier = Modifier.alignByBaseline(), color = appearance.text, style = dateStyle)
                        }
                        if (calendarText.isNotEmpty()) Text(
                            text = calendarText,
                            modifier = Modifier.weight(1f, fill = false).alignByBaseline().testTag("${dateTag}_text"),
                            color = appearance.text,
                            style = dateStyle,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (visibleWeather != null) {
                            if (smallClockVisible || calendarText.isNotEmpty()) Spacer(Modifier.width(10.dp))
                            HomeWeather(visibleWeather, colors.getValue(ClockColorPart.Weather), dateStyle, Modifier.alignByBaseline(),
                                onClick = onWeatherClick.takeIf { interactive }, onLongClick = onLongClick.takeIf { interactive },
                                iconColor = colors.getValue(ClockColorPart.WeatherIcon))
                        }
                    }
                    if (agendaVisible) {
                        ScheduleLine(event = event, now = now, color = colors.getValue(ClockColorPart.Agenda))
                    }
                }
            }
            if (interactive && calendarAction) {
                // Keep the legacy calendar's rounded ripple separate from its text and icons.
                Box(Modifier.matchParentSize().clip(shape)
                    .indication(interactions, ripple(color = appearance.text)))
            }
        }
    }
    Column(modifier) {
        if (calendarAboveClock) calendarContent() else clockContent()
        Spacer(Modifier.height(if (largeFaceVisible && calendarContentVisible) 2.dp else 0.dp)
            .onGloballyPositioned { onAnchorOffsetChange(it.positionInParent().y.roundToInt()) })
        if (calendarAboveClock) clockContent() else calendarContent()
    }
}

@Composable
internal fun ScheduleLine(event: ScheduleEvent, now: Instant, color: Color = LocalLauncherAppearance.current.text) {
    val appearance = LocalLauncherAppearance.current
    val remaining = eventRemainingText(event, now)
    val style = MaterialTheme.typography.bodyLarge.copy(
        fontWeight = FontWeight.Normal,
        shadow = appearance.textShadow,
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("schedule_line")
            .padding(horizontal = LauncherLayout.ContentInset, vertical = 2.dp),
    ) {
        Text(
            text = event.title,
            // CJK fallback and Latin fonts can have different ascents at the same size.
            modifier = Modifier.weight(1f, fill = false).alignByBaseline().testTag("schedule_title"),
            style = style,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.width(5.dp))
        Text(
            text = "· $remaining",
            modifier = Modifier.alignByBaseline().testTag("schedule_remaining"),
            style = style,
            color = color,
            maxLines = 1,
        )
    }
}
