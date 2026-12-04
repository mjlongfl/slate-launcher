package com.braniik.slate.ui.drawer

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BorderInner
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DragIndicator
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalFloatingToolbar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.braniik.slate.data.LocalToolbarTextColor
import com.composables.icons.lucide.AlignHorizontalDistributeCenter
import com.composables.icons.lucide.Lucide
import kotlin.math.roundToInt
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch

@Composable
internal fun Toolbar(
    mode: HomeMode,
    showSettings: Boolean,
    position: String,
    title: String,
    onModeChange: (HomeMode) -> Unit,
    onSettingsToggle: () -> Unit,
) {
    val actions: @Composable (vertical: Boolean) -> Unit = { vertical ->
        ToolbarActions(
            vertical = vertical,
            mode = mode,
            showSettings = showSettings,
            onModeChange = onModeChange,
            onSettingsToggle = onSettingsToggle,
        )
    }

    if (position == "left" || position == "right") {
        VerticalToolbar(position, title) { actions(true) }
    } else {
        HorizontalToolbar(position, title) { actions(false) }
    }
}

@Composable
private fun HorizontalToolbar(
    position: String,
    title: String,
    actions: @Composable () -> Unit
) {
    val textColor = LocalToolbarTextColor.current
    val insets = if (position == "bottom") Modifier.navigationBarsPadding()
    else Modifier.statusBarsPadding()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(insets)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        ToolbarTitle(title, textColor)
        actions()
    }
}

@Composable
private fun RowScope.ToolbarTitle(title: String, textColor: Color) {
    if (title.isBlank()) {
        Spacer(Modifier)
        return
    }
    Text(
        title,
        fontSize = 18.sp,
        fontWeight = FontWeight.Light,
        color = textColor,
        letterSpacing = 4.sp,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(1f, fill = false)
    )
}

@Composable
private fun VerticalToolbar(
    position: String,
    title: String,
    actions: @Composable () -> Unit
) {
    val textColor = LocalToolbarTextColor.current

    Column(
        modifier = Modifier
            .fillMaxHeight()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 4.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        VerticalToolbarTitle(title, textColor, (position == "right"))
        actions()
    }
}

@Composable
private fun ColumnScope.VerticalToolbarTitle(title: String, textColor: Color, rotateClockwise : Boolean) {
    if (title.isBlank()) {
        Spacer(Modifier)
        return
    }

    Text(
        title,
        fontSize = 18.sp,
        fontWeight = FontWeight.Light,
        color = textColor,
        letterSpacing = 4.sp,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(1f, fill = false).rotateVertically(rotateClockwise)
    )
}

// Influenced by https://dev.to/vladleesi/vertical-text-in-jetpack-compose-without-rotation-width-problems-4n2m
private fun Modifier.rotateVertically(rotateClockwise: Boolean): Modifier {
    // Swap height and width (because it is rotated 90 degrees)
    val adjustBounds = layout { m, c ->
        val p = m.measure(
            // Keep within existing bounds
            c.copy(
                minWidth = c.minHeight,
                maxWidth = c.maxHeight,
                minHeight = c.minWidth,
                maxHeight = c.maxWidth
            )
        )
        // Swapped height and width (because it is rotated)
        val h = p.width
        val w = p.height
        layout(w, h) {
            // Reposition after rotation
            p.place(
                x = -h / 2 + w / 2,
                y = -w / 2 + h / 2
            )
        }
    }

    return this
        .then(Modifier.rotate(if (rotateClockwise) 90f else -90f))
        .then(adjustBounds)
}

@Composable
private fun ToolbarActions(
    vertical: Boolean,
    mode: HomeMode,
    showSettings: Boolean,
    onModeChange: (HomeMode) -> Unit,
    onSettingsToggle: () -> Unit,
) {
    val buttons: @Composable () -> Unit = {
        ToolbarIcon(Icons.Filled.Settings, "settings", showSettings) { onSettingsToggle() }
        ToolbarIcon(Icons.Filled.Add, "add", mode == HomeMode.ADDING) { onModeChange(HomeMode.ADDING) }
        ToolbarIcon(Icons.Filled.Edit, "edit", mode == HomeMode.EDITING) { onModeChange(HomeMode.EDITING) }
        ToolbarIcon(Icons.Filled.Delete, "remove", mode == HomeMode.DELETING) { onModeChange(HomeMode.DELETING) }
    }

    if (vertical) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) { buttons() }
    } else {
        Row { buttons() }
    }
}

private val OffsetSaver = listSaver<MutableState<Offset>, Float>(
    save = { listOf(it.value.x, it.value.y) },
    restore = { mutableStateOf(Offset(it[0], it[1])) }
)

@Composable
fun EditToolbar(
    initialFractionOffset: Offset = Offset(0.5f, 1f),
    initialIsVertical: Boolean = false,
    showPattern: Boolean,
    patternMode: Boolean,
    showDistribute: Boolean,
    selectionActive: Boolean,
    onStateChanged: (fractionOffset: Offset, isVertical: Boolean) -> Unit = { _, _ -> },
    onPatternToggle: () -> Unit,
    onDistribute: () -> Unit,
    onBlanketSet: () -> Unit
) {
    var toolbarSize by remember { mutableStateOf(IntSize.Zero) }
    var handleBoundsInBox by remember { mutableStateOf(Rect.Zero) }
    var boxPositionInRoot by remember { mutableStateOf(Offset.Zero) }
    var pendingAnchorCenter by remember { mutableStateOf<Offset?>(null) }

    var pivotFraction by remember { mutableStateOf(TransformOrigin.Center) }
    val toolbarSweepAngle = remember { Animatable(0f) }
    var isContentBlurred by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    var fractionOffset by rememberSaveable(initialFractionOffset, saver = OffsetSaver) {
        mutableStateOf(
            Offset(
                x = initialFractionOffset.x.coerceIn(0f, 1f),
                y = initialFractionOffset.y.coerceIn(0f, 1f)
            )
        )
    }
    var isVertical by rememberSaveable(initialIsVertical) {
        mutableStateOf(initialIsVertical)
    }
    var iconsAreVertical by rememberSaveable(initialIsVertical) {
        mutableStateOf(initialIsVertical)
    }
    val currentOnStateChanged by rememberUpdatedState(onStateChanged)

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { coordinates ->
                boxPositionInRoot = coordinates.positionInRoot()
            }
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    if (!handleBoundsInBox.contains(down.position)) {
                        return@awaitEachGesture
                    }

                    down.consume()
                    var totalMovement = Offset.Zero
                    var isDragging = false

                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break

                        if (!change.pressed) {
                            if (!isDragging) {
                                val nextIsVertical = !isVertical
                                val startAngle = if (nextIsVertical) -90f else 90f

                                coroutineScope.launch(start = CoroutineStart.UNDISPATCHED) {
                                    // 1. Immediately blur action icons & set initial sweep angle
                                    isContentBlurred = true
                                    toolbarSweepAngle.snapTo(startAngle)
                                    pendingAnchorCenter = handleBoundsInBox.center
                                    isVertical = nextIsVertical

                                    // 2. Rotate toolbar with animation
                                    toolbarSweepAngle.animateTo(
                                        targetValue = 0f,
                                        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing)
                                    )

                                    // 3. Snap action icons upright & immediately remove blur
                                    iconsAreVertical = nextIsVertical
                                    isContentBlurred = false
                                }
                            } else {
                                currentOnStateChanged(fractionOffset, isVertical)
                            }
                            break
                        }

                        val dragAmount = change.positionChange()
                        totalMovement += dragAmount

                        if (!isDragging && totalMovement.getDistance() > viewConfiguration.touchSlop) {
                            isDragging = true
                        }

                        if (isDragging) {
                            change.consume()

                            val parentWidthPx = size.width.toFloat()
                            val parentHeightPx = size.height.toFloat()
                            val maxX = (parentWidthPx - toolbarSize.width).coerceAtLeast(0f)
                            val maxY = (parentHeightPx - toolbarSize.height).coerceAtLeast(0f)

                            val currentX = (fractionOffset.x * maxX + dragAmount.x).coerceIn(0f, maxX)
                            val currentY = (fractionOffset.y * maxY + dragAmount.y).coerceIn(0f, maxY)

                            fractionOffset = Offset(
                                x = if (maxX > 0f) currentX / maxX else 0f,
                                y = if (maxY > 0f) currentY / maxY else 0f
                            )
                        }
                    }
                }
            }
    ) {
        val parentWidthPx = constraints.maxWidth.toFloat()
        val parentHeightPx = constraints.maxHeight.toFloat()

        val actionIconRotation = when {
            isVertical && !iconsAreVertical -> 90f
            !isVertical && iconsAreVertical -> -90f
            else -> 0f
        }

        val contentBlurModifier = if (isContentBlurred) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                Modifier.blur(6.dp)
            } else {
                Modifier.graphicsLayer { alpha = 0.5f }
            }
        } else {
            Modifier
        }

        val toolbarModifier = Modifier
            .layout { measurable, constraints ->
                val placeable = measurable.measure(constraints)
                val newSize = IntSize(placeable.width, placeable.height)
                val newMaxX = (parentWidthPx - newSize.width).coerceAtLeast(0f)
                val newMaxY = (parentHeightPx - newSize.height).coerceAtLeast(0f)

                val targetCenter = pendingAnchorCenter
                val placeX: Float
                val placeY: Float

                if (targetCenter != null) {
                    pendingAnchorCenter = null

                    val oldMaxX = (parentWidthPx - toolbarSize.width).coerceAtLeast(0f)
                    val oldMaxY = (parentHeightPx - toolbarSize.height).coerceAtLeast(0f)
                    val oldTopLeft = Offset(fractionOffset.x * oldMaxX, fractionOffset.y * oldMaxY)

                    val handleOffset = targetCenter - oldTopLeft
                    val rotatedHandleOffset = Offset(x = handleOffset.y, y = handleOffset.x)

                    placeX = (targetCenter.x - rotatedHandleOffset.x).coerceIn(0f, newMaxX)
                    placeY = (targetCenter.y - rotatedHandleOffset.y).coerceIn(0f, newMaxY)

                    pivotFraction = TransformOrigin(
                        pivotFractionX = if (newSize.width > 0) rotatedHandleOffset.x / newSize.width else 0.5f,
                        pivotFractionY = if (newSize.height > 0) rotatedHandleOffset.y / newSize.height else 0.5f
                    )

                    fractionOffset = Offset(
                        x = if (newMaxX > 0f) placeX / newMaxX else 0f,
                        y = if (newMaxY > 0f) placeY / newMaxY else 0f
                    )
                    currentOnStateChanged(fractionOffset, isVertical)
                } else {
                    placeX = fractionOffset.x * newMaxX
                    placeY = fractionOffset.y * newMaxY
                }

                toolbarSize = newSize

                layout(placeable.width, placeable.height) {
                    placeable.placeRelative(placeX.roundToInt(), placeY.roundToInt())
                }
            }
            .graphicsLayer {
                transformOrigin = pivotFraction
                rotationZ = toolbarSweepAngle.value
            }

        val dragHandle: @Composable () -> Unit = {
            Icon(
                imageVector = Icons.Default.DragIndicator,
                contentDescription = "Drag or tap to rotate toolbar",
                modifier = Modifier
                    .size(20.dp)
                    .padding(0.dp)
                    .rotate(if (isVertical) 90f else 0f)
                    .onGloballyPositioned { coordinates ->
                        val rootBounds = coordinates.boundsInRoot()
                        handleBoundsInBox = rootBounds.translate(-boxPositionInRoot)
                    }
            )
        }

        val toolbarActions: @Composable () -> Unit = {
            val iconModifier = Modifier
                .rotate(actionIconRotation)
                .then(contentBlurModifier)

            ToolbarIcon(Icons.Filled.BorderInner, "guide patterns", patternMode, enabled = showPattern, iconModifier = iconModifier) { onPatternToggle() }
            ToolbarIcon(Lucide.AlignHorizontalDistributeCenter, "distribute", active = showDistribute, enabled = showDistribute, iconModifier = iconModifier) { onDistribute() }
            ToolbarIcon(
                Icons.Filled.Tune,
                if (selectionActive) "edit selection" else "blanket set",
                selectionActive,
                iconModifier = iconModifier
            ) { onBlanketSet() }
        }
        if (isVertical) {
            VerticalFloatingToolbar(
                expanded = true,
                modifier = toolbarModifier,
                leadingContent = { dragHandle() }
            ) {
                toolbarActions()
            }
        } else {
            HorizontalFloatingToolbar(
                expanded = true,
                modifier = toolbarModifier,
                leadingContent = { dragHandle() }
            ) {
                toolbarActions()
            }
        }
    }
}

@Composable
private fun ToolbarIcon(
    icon: ImageVector,
    label: String,
    active: Boolean,
    enabled: Boolean = true,
    iconModifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val foreground = LocalToolbarTextColor.current
    val tint by animateColorAsState(
        if (active) foreground else foreground.copy(alpha = 0.55f),
        label = "toolbar_$label"
    )
    IconButton(onClick = onClick, enabled = enabled, modifier = Modifier.size(48.dp)) {
        Icon(
            icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(20.dp).then(iconModifier)
        )
    }
}

@Composable
private fun ToolbarIcon(
    icon: ImageVector,
    label: String,
    active: Boolean,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val foreground = LocalToolbarTextColor.current
    val tint by animateColorAsState(
        if (active) foreground else foreground.copy(alpha = 0.55f),
        label = "toolbar_$label"
    )
    IconButton(onClick = onClick, enabled = enabled, modifier = Modifier.size(48.dp)) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(20.dp))
    }
}