package com.mouzamappro.feature.tool.bontok.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.exponentialDecay
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FitScreen
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material.icons.outlined.ZoomIn
import androidx.compose.material.icons.outlined.ZoomOut
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PointMode
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mouzamappro.core.designsystem.common.CanvasFloatingDock
import com.mouzamappro.core.designsystem.common.FloatingDockChipButton
import com.mouzamappro.core.designsystem.common.FloatingDockIconButton
import com.mouzamappro.core.designsystem.common.FloatingDockSeparator
import com.mouzamappro.core.designsystem.theme.MmpRadius
import com.mouzamappro.core.designsystem.theme.MmpSpacing
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.ui.ButtonVariant
import com.mouzamappro.feature.tool.bontok.engine.BontokAreaCalculator
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.hypot
import kotlin.math.roundToInt

private const val MIN_CANVAS_SCALE = 0.30f
private const val MAX_CANVAS_SCALE = 4.0f
private const val ZOOM_STEP = 0.30f
private const val MIN_FLING_SPEED_PX = 120f
private val BASE_DOT_GRID_STEP = 22.dp

/**
 * Free-form 60fps Canva-style A4 viewport with synced dot-grid backdrop, finger-centroid zoom,
 * 360-degree inertia panning, double-tap zoom, floating zoom pill, and selected-row bar.
 */
@Composable
internal fun BontokCanvasViewport(
    uiState: BontokUiState,
    selectedRowId: String?,
    onClearSelection: () -> Unit,
    onHeaderClick: () -> Unit,
    onColumnHeaderClick: () -> Unit,
    onRowClick: (String) -> Unit,
    onBlankRowClick: () -> Unit,
    onFooterClick: () -> Unit,
    onAddFirstRow: () -> Unit,
    onLoadSample: () -> Unit,
    onEditSelectedRow: (String) -> Unit,
    onDuplicateSelectedRow: (String) -> Unit,
    onMoveSelectedRowUp: (String) -> Unit,
    onMoveSelectedRowDown: (String) -> Unit,
    onDeleteSelectedRow: (String) -> Unit,
    onAddRow: () -> Unit,
    onEditMetadata: () -> Unit,
    onOpenSettings: () -> Unit,
    onPrintPdf: () -> Unit,
    onShareReport: () -> Unit,
    onCopyReport: () -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MmpTheme.colors
    val density = LocalDensity.current
    val coroutineScope = rememberCoroutineScope()
    val gridDotColor = colors.border.copy(alpha = 0.60f)
    val canvasBackdrop = colors.muted.copy(alpha = 0.45f)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .clipToBounds()
            .background(canvasBackdrop),
    ) {
        val paperWidthPx = with(density) { BONTOK_PAPER_WIDTH.toPx() }
        val paperMinHeightPx = with(density) { BONTOK_PAPER_MIN_HEIGHT.toPx() }
        val maxWidthPx = with(density) { maxWidth.toPx() }
        val maxHeightPx = with(density) { maxHeight.toPx() }
        val topPaddingPx = with(density) { 14.dp.toPx() }
        val horizontalMarginPx = with(density) { 20.dp.toPx() }
        val bottomDockClearancePx = with(density) { 82.dp.toPx() }
        val stubMaxPx = with(density) { 110.dp.toPx() }
        val baseStepPx = with(density) { BASE_DOT_GRID_STEP.toPx() }
        val minStepPx = with(density) { 14.dp.toPx() }
        val maxStepPx = with(density) { 48.dp.toPx() }
        val dotDiameterPx = with(density) { 2.dp.toPx() }

        var measuredPaperHeightPx by remember { mutableFloatStateOf(0f) }
        val activePaperHeightPx = if (measuredPaperHeightPx > 0f) measuredPaperHeightPx else paperMinHeightPx

        val fitScale = ((maxWidthPx - horizontalMarginPx) / paperWidthPx)
            .coerceIn(MIN_CANVAS_SCALE, 1.15f)

        val latestActiveHeightPx by rememberUpdatedState(activePaperHeightPx)
        val latestFitScale by rememberUpdatedState(fitScale)
        val latestOnClearSelection by rememberUpdatedState(onClearSelection)

        fun centeredOffsetFor(targetScale: Float): Offset {
            val scaledW = paperWidthPx * targetScale
            val scaledH = latestActiveHeightPx * targetScale
            val usableHeightPx = (maxHeightPx - bottomDockClearancePx).coerceAtLeast(topPaddingPx * 2f)
            val x = (maxWidthPx - scaledW) / 2f
            val y = if (scaledH < usableHeightPx - topPaddingPx * 2f) {
                (usableHeightPx - scaledH) / 2f
            } else {
                topPaddingPx
            }
            return Offset(x, y)
        }

        fun clampPan(raw: Offset, targetScale: Float): Offset {
            val visibleStubX = minOf(maxWidthPx * 0.25f, stubMaxPx)
            val visibleStubY = minOf(maxHeightPx * 0.25f, stubMaxPx)
            val scaledW = paperWidthPx * targetScale
            val scaledH = latestActiveHeightPx * targetScale
            return Offset(
                x = raw.x.coerceIn(visibleStubX - scaledW, maxWidthPx - visibleStubX),
                y = raw.y.coerceIn(visibleStubY - scaledH, maxHeightPx - visibleStubY),
            )
        }

        var scale by remember { mutableFloatStateOf(fitScale) }
        var panOffset by remember { mutableStateOf(centeredOffsetFor(fitScale)) }
        var canvasAnimJob by remember { mutableStateOf<Job?>(null) }
        val gridPoints = remember { ArrayList<Offset>(1024) }

        fun applyAnchoredTransform(
            targetScale: Float,
            anchor: Offset,
            panDelta: Offset = Offset.Zero,
        ): Pair<Float, Offset> {
            val oldScale = scale.coerceAtLeast(MIN_CANVAS_SCALE)
            val clampedScale = targetScale.coerceIn(MIN_CANVAS_SCALE, MAX_CANVAS_SCALE)
            val zoomFactor = clampedScale / oldScale
            val nextPan = clampPan(
                panOffset + panDelta + (anchor - panOffset) * (1f - zoomFactor),
                clampedScale,
            )
            return clampedScale to nextPan
        }

        fun animateCanvasTo(targetScale: Float, targetPan: Offset) {
            canvasAnimJob?.cancel()
            val startScale = scale
            val startPan = panOffset
            val finalScale = targetScale.coerceIn(MIN_CANVAS_SCALE, MAX_CANVAS_SCALE)
            val finalPan = clampPan(targetPan, finalScale)
            canvasAnimJob = coroutineScope.launch {
                val progress = Animatable(0f)
                progress.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                ) {
                    val t = value
                    scale = startScale + (finalScale - startScale) * t
                    panOffset = Offset(
                        x = startPan.x + (finalPan.x - startPan.x) * t,
                        y = startPan.y + (finalPan.y - startPan.y) * t,
                    )
                }
            }
        }

        val zoomPercent by remember { derivedStateOf { (scale * 100f).roundToInt() } }

        val selectedRowIndex = remember(selectedRowId, uiState.snapshot.rows) {
            if (selectedRowId == null) -1 else uiState.snapshot.rows.indexOfFirst { it.id == selectedRowId }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    val stepPx = (baseStepPx * scale).coerceIn(minStepPx, maxStepPx)
                    val startX = ((panOffset.x % stepPx) + stepPx) % stepPx
                    val startY = ((panOffset.y % stepPx) + stepPx) % stepPx
                    gridPoints.clear()
                    var x = startX
                    while (x < size.width) {
                        var y = startY
                        while (y < size.height) {
                            gridPoints.add(Offset(x, y))
                            y += stepPx
                        }
                        x += stepPx
                    }
                    if (gridPoints.isNotEmpty()) {
                        drawPoints(
                            points = gridPoints,
                            pointMode = PointMode.Points,
                            color = gridDotColor,
                            strokeWidth = dotDiameterPx,
                            cap = StrokeCap.Round,
                        )
                    }
                }
                .pointerInput(Unit) {
                    detectCanvasPanZoomAndFling(
                        onGestureStart = { canvasAnimJob?.cancel() },
                        onTransform = { zoomChange, panChange, centroid ->
                            val (nextScale, nextPan) = applyAnchoredTransform(
                                targetScale = scale * zoomChange,
                                anchor = centroid,
                                panDelta = panChange,
                            )
                            scale = nextScale
                            panOffset = nextPan
                        },
                        onFling = { velocity ->
                            canvasAnimJob?.cancel()
                            val startOffset = panOffset
                            val animatable = Animatable(startOffset, Offset.VectorConverter)
                            canvasAnimJob = coroutineScope.launch {
                                val decay = exponentialDecay<Offset>(frictionMultiplier = 2.2f)
                                animatable.animateDecay(initialVelocity = velocity, animationSpec = decay) {
                                    val clamped = clampPan(value, scale)
                                    val hitX = clamped.x != value.x
                                    val hitY = clamped.y != value.y
                                    panOffset = clamped
                                    if (hitX && hitY) {
                                        canvasAnimJob?.cancel()
                                    }
                                }
                            }
                        },
                    )
                }
                .pointerInput(Unit) {
                    detectTapGestures(
                        onTap = { latestOnClearSelection() },
                        onDoubleTap = { tapPos ->
                            val currentFit = latestFitScale
                            val zoomedTarget = (currentFit * 2.1f).coerceIn(1.35f, 2.4f)
                            if (scale < zoomedTarget * 0.85f) {
                                val (nextScale, nextPan) = applyAnchoredTransform(zoomedTarget, tapPos)
                                animateCanvasTo(nextScale, nextPan)
                            } else {
                                animateCanvasTo(currentFit, centeredOffsetFor(currentFit))
                            }
                        },
                    )
                },
            contentAlignment = Alignment.TopStart,
        ) {
            PaperChithaSheet(
                snapshot = uiState.snapshot,
                displayTotalArea = uiState.totalAreaLabelBn,
                displayShareArea = uiState.totalShareLabelBn,
                selectedRowId = selectedRowId,
                onHeaderClick = onHeaderClick,
                onColumnHeaderClick = onColumnHeaderClick,
                onRowClick = onRowClick,
                onBlankRowClick = onBlankRowClick,
                onFooterClick = onFooterClick,
                onAddFirstRow = onAddFirstRow,
                onLoadSample = onLoadSample,
                modifier = Modifier
                    .wrapContentSize(align = Alignment.TopStart, unbounded = true)
                    .onSizeChanged { measuredPaperHeightPx = it.height.toFloat() }
                    .graphicsLayer {
                        transformOrigin = TransformOrigin(0f, 0f)
                        scaleX = scale
                        scaleY = scale
                        translationX = panOffset.x
                        translationY = panOffset.y
                    },
            )
        }

        AnimatedVisibility(
            visible = selectedRowId != null && selectedRowIndex >= 0,
            enter = fadeIn() + slideInVertically { -it / 2 },
            exit = fadeOut() + slideOutVertically { -it / 2 },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(horizontal = MmpSpacing.sm, vertical = MmpSpacing.sm),
        ) {
            if (selectedRowId != null && selectedRowIndex >= 0) {
                SelectedRowFloatingBar(
                    rowIndex = selectedRowIndex,
                    rowCount = uiState.snapshot.rows.size,
                    onEdit = { onEditSelectedRow(selectedRowId) },
                    onDuplicate = { onDuplicateSelectedRow(selectedRowId) },
                    onMoveUp = { onMoveSelectedRowUp(selectedRowId) },
                    onMoveDown = { onMoveSelectedRowDown(selectedRowId) },
                    onDelete = { onDeleteSelectedRow(selectedRowId) },
                    onClose = onClearSelection,
                )
            }
        }

        CanvasFloatingDock(
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            FloatingDockIconButton(
                icon = Icons.Outlined.Add,
                contentDescription = "নতুন সারি যোগ করুন",
                variant = ButtonVariant.Default,
                onClick = onAddRow,
            )
            FloatingDockIconButton(
                icon = Icons.Outlined.Edit,
                contentDescription = "মৌজা ও শিরোনাম তথ্য",
                onClick = onEditMetadata,
            )
            FloatingDockIconButton(
                icon = Icons.Outlined.Tune,
                contentDescription = "কলাম ও সেটিংস",
                onClick = onOpenSettings,
            )

            FloatingDockSeparator()

            FloatingDockIconButton(
                icon = Icons.Outlined.Print,
                contentDescription = "A4 প্রিন্ট বা PDF",
                onClick = onPrintPdf,
            )
            FloatingDockIconButton(
                icon = Icons.Outlined.Share,
                contentDescription = "রিপোর্ট শেয়ার করুন",
                onClick = onShareReport,
            )
            FloatingDockIconButton(
                icon = Icons.Outlined.ContentCopy,
                contentDescription = "রিপোর্ট কপি করুন",
                onClick = onCopyReport,
            )
            FloatingDockIconButton(
                icon = Icons.Outlined.Download,
                contentDescription = "ব্যাকআপ ডাউনলোড",
                onClick = onExportBackup,
            )
            FloatingDockIconButton(
                icon = Icons.Outlined.UploadFile,
                contentDescription = "ব্যাকআপ রিস্টোর",
                onClick = onImportBackup,
            )

            FloatingDockSeparator()

            FloatingDockIconButton(
                icon = Icons.Outlined.ZoomOut,
                contentDescription = "জুম আউট",
                onClick = {
                    canvasAnimJob?.cancel()
                    val center = Offset(maxWidthPx / 2f, maxHeightPx / 2f)
                    val (nextScale, nextPan) = applyAnchoredTransform(scale - ZOOM_STEP, center)
                    animateCanvasTo(nextScale, nextPan)
                },
            )
            FloatingDockChipButton(
                text = "${BontokAreaCalculator.formatBengaliDigits(zoomPercent)}%",
                leadingIcon = Icons.Outlined.FitScreen,
                variant = ButtonVariant.Outline,
                onClick = {
                    animateCanvasTo(fitScale, centeredOffsetFor(fitScale))
                },
            )
            FloatingDockIconButton(
                icon = Icons.Outlined.ZoomIn,
                contentDescription = "জুম ইন",
                onClick = {
                    canvasAnimJob?.cancel()
                    val center = Offset(maxWidthPx / 2f, maxHeightPx / 2f)
                    val (nextScale, nextPan) = applyAnchoredTransform(scale + ZOOM_STEP, center)
                    animateCanvasTo(nextScale, nextPan)
                },
            )
        }
    }
}

/**
 * Intercepts drags past touch slop and multi-finger pinch gestures on [PointerEventPass.Initial]
 * so panning/zooming never triggers accidental clicks on underlying paper rows, while leaving pure taps untouched.
 */
private suspend fun PointerInputScope.detectCanvasPanZoomAndFling(
    onGestureStart: () -> Unit,
    onTransform: (zoomChange: Float, panChange: Offset, centroid: Offset) -> Unit,
    onFling: (velocity: Offset) -> Unit,
) {
    val touchSlop = viewConfiguration.touchSlop
    awaitEachGesture {
        val firstDown = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
        onGestureStart()

        val velocityTracker = VelocityTracker()
        velocityTracker.addPosition(firstDown.uptimeMillis, firstDown.position)

        var gestureLocked = false
        var accumulatedZoom = 1f
        var accumulatedPan = Offset.Zero
        var lastPointerCount = 1

        while (true) {
            val event = awaitPointerEvent(pass = PointerEventPass.Initial)
            val activePointers = event.changes.count { it.pressed }
            if (activePointers == 0) {
                if (gestureLocked && lastPointerCount == 1) {
                    event.changes.forEach { it.consume() }
                    val velocity = velocityTracker.calculateVelocity()
                    if (hypot(velocity.x, velocity.y) > MIN_FLING_SPEED_PX) {
                        onFling(Offset(velocity.x, velocity.y))
                    }
                }
                break
            }

            if (activePointers == 1) {
                val tracked = event.changes.firstOrNull { it.pressed }
                if (tracked != null) {
                    velocityTracker.addPosition(tracked.uptimeMillis, tracked.position)
                }
            }

            val zoomChange = event.calculateZoom()
            val panChange = event.calculatePan()
            val centroid = event.calculateCentroid(useCurrent = false)

            if (!gestureLocked) {
                accumulatedZoom *= zoomChange
                accumulatedPan += panChange
                val centroidSize = event.changes
                    .firstOrNull { it.pressed }
                    ?.let { touchSlop }
                    ?: touchSlop
                if (activePointers >= 2 ||
                    accumulatedPan.getDistance() > centroidSize ||
                    kotlin.math.abs(1f - accumulatedZoom) > 0.04f
                ) {
                    gestureLocked = true
                    onTransform(accumulatedZoom, accumulatedPan, centroid)
                    event.changes.forEach { it.consume() }
                }
            } else {
                if (zoomChange != 1f || panChange != Offset.Zero) {
                    onTransform(zoomChange, panChange, centroid)
                }
                event.changes.forEach { it.consume() }
            }
            lastPointerCount = activePointers
        }
    }
}

@Composable
private fun SelectedRowFloatingBar(
    rowIndex: Int,
    rowCount: Int,
    onEdit: () -> Unit,
    onDuplicate: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onDelete: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography

    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
        Surface(
            modifier = modifier,
            shape = MmpRadius.shapeFull,
            color = colors.card.copy(alpha = 0.96f),
            border = BorderStroke(1.dp, colors.border),
            shadowElevation = 4.dp,
        ) {
            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "সারি ${BontokAreaCalculator.formatBengaliDigits(rowIndex + 1)}",
                    style = typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.primary,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 8.dp),
                )
                FloatingBarAction(
                    label = "এডিট",
                    icon = Icons.Outlined.Edit,
                    onClick = onEdit,
                    tint = colors.foreground,
                )
                FloatingBarAction(
                    label = "কপি",
                    icon = Icons.Outlined.ContentCopy,
                    onClick = onDuplicate,
                    tint = colors.foreground,
                )
                FloatingBarAction(
                    icon = Icons.Outlined.KeyboardArrowUp,
                    contentDescription = "সারি উপরে তুলুন",
                    enabled = rowIndex > 0,
                    onClick = onMoveUp,
                    tint = colors.foreground,
                )
                FloatingBarAction(
                    icon = Icons.Outlined.KeyboardArrowDown,
                    contentDescription = "সারি নিচে নামান",
                    enabled = rowIndex < rowCount - 1,
                    onClick = onMoveDown,
                    tint = colors.foreground,
                )
                FloatingBarAction(
                    icon = Icons.Outlined.DeleteOutline,
                    contentDescription = "সারি মুছুন",
                    onClick = onDelete,
                    tint = colors.destructive,
                )
                FloatingBarAction(
                    icon = Icons.Outlined.Close,
                    contentDescription = "সিলেকশন বাতিল",
                    onClick = onClose,
                    tint = colors.mutedForeground,
                )
            }
        }
    }
}

@Composable
private fun FloatingBarAction(
    icon: ImageVector,
    onClick: () -> Unit,
    tint: Color,
    label: String? = null,
    contentDescription: String? = label,
    enabled: Boolean = true,
) {
    val colors = MmpTheme.colors
    val typography = MmpTheme.typography
    val effectiveTint = if (enabled) tint else colors.mutedForeground.copy(alpha = 0.40f)

    Row(
        modifier = Modifier
            .clip(MmpRadius.shapeFull)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics {
                if (contentDescription != null) {
                    this.contentDescription = contentDescription
                }
            }
            .padding(horizontal = if (label != null) 10.dp else 8.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = effectiveTint,
            modifier = Modifier.size(19.dp),
        )
        if (label != null) {
            Text(
                text = label,
                style = typography.labelLarge,
                fontWeight = FontWeight.Medium,
                color = effectiveTint,
                maxLines = 1,
            )
        }
    }
}


