package com.wearremote.wear.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CloseFullscreen
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.rotary.onRotaryScrollEvent
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material.Icon
import androidx.wear.compose.material.Text
import com.wearremote.wear.model.ConnectionState
import com.wearremote.wear.model.NavAction
import com.wearremote.wear.ui.theme.WearPalette
import kotlin.math.hypot

@Composable
fun TrackpadScreen(
    connectionState: ConnectionState,
    isDragLocked: Boolean,
    isSwipeMode: Boolean,
    isFullscreen: Boolean,
    sensitivityLabel: String,
    onToggleSwipeMode: () -> Unit,
    onToggleFullscreen: () -> Unit,
    onDragStart: () -> Unit,
    onDrag: (Float, Float) -> Unit,
    onDragEnd: () -> Unit,
    onTouchSwipeStart: (Float, Float) -> Unit,
    onTouchSwipeMove: (Float, Float) -> Unit,
    onTouchSwipeEnd: () -> Unit,
    onTap: () -> Unit,
    onLongPress: () -> Unit,
    onRotaryScroll: (Float) -> Unit,
    onNavAction: (NavAction) -> Unit
) {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(isFullscreen, isSwipeMode) {
        focusRequester.requestFocus()
    }

    val ringColor = when {
        isDragLocked || isSwipeMode -> WearPalette.Amber
        connectionState is ConnectionState.Connected -> WearPalette.Primary
        connectionState is ConnectionState.Connecting -> WearPalette.Amber
        else -> WearPalette.MutedBorder
    }

    val padShape = if (isFullscreen) CircleShape else RoundedCornerShape(28.dp)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .then(
                if (isFullscreen) {
                    Modifier.padding(2.dp)
                } else {
                    Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                }
            )
            .onRotaryScrollEvent { event ->
                onRotaryScroll(event.verticalScrollPixels)
                true
            }
            .focusRequester(focusRequester)
            .focusable(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .then(
                    if (isFullscreen) {
                        Modifier
                    } else {
                        Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    }
                )
                .clip(padShape)
                .background(WearPalette.Surface)
                .border(1.5.dp, ringColor, padShape)
                .pointerInput(isSwipeMode) {
                    val touchSlopPx = 8.dp.toPx()
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val padWidth = size.width.toFloat().coerceAtLeast(1f)
                        val padHeight = size.height.toFloat().coerceAtLeast(1f)
                        val startPos = down.position
                        var movedPastSlop = false
                        var longPressTriggered = false
                        var lastEventTime = down.uptimeMillis
                        val longPressMs = 450L

                        if (!isSwipeMode) {
                            onDragStart()
                        }

                        while (true) {
                            val remainingMs = (longPressMs - (lastEventTime - down.uptimeMillis)).coerceAtLeast(1L)
                            val event = if (!movedPastSlop && !longPressTriggered && !isSwipeMode) {
                                withTimeoutOrNull(remainingMs) {
                                    awaitPointerEvent()
                                }
                            } else {
                                awaitPointerEvent()
                            }

                            if (event == null) {
                                longPressTriggered = true
                                onLongPress()
                                continue
                            }

                            val change = event.changes.firstOrNull { it.id == down.id }
                                ?: event.changes.firstOrNull()
                            if (change == null || !change.pressed || event.type == PointerEventType.Release) {
                                if (movedPastSlop) {
                                    if (isSwipeMode) onTouchSwipeEnd() else onDragEnd()
                                } else if (!longPressTriggered && !isSwipeMode) {
                                    onTap()
                                }
                                break
                            }

                            lastEventTime = change.uptimeMillis
                            val delta = change.positionChange()
                            if (!movedPastSlop) {
                                val dist = hypot(
                                    change.position.x - startPos.x,
                                    change.position.y - startPos.y
                                )
                                if (dist >= touchSlopPx) {
                                    movedPastSlop = true
                                    change.consume()
                                    if (isSwipeMode) {
                                        onTouchSwipeStart(
                                            startPos.x / padWidth,
                                            startPos.y / padHeight
                                        )
                                        onTouchSwipeMove(
                                            (change.position.x - startPos.x) / padWidth,
                                            (change.position.y - startPos.y) / padHeight
                                        )
                                    } else {
                                        onDrag(
                                            change.position.x - startPos.x,
                                            change.position.y - startPos.y
                                        )
                                    }
                                }
                            } else if (delta != Offset.Zero) {
                                change.consume()
                                if (isSwipeMode) {
                                    onTouchSwipeMove(delta.x / padWidth, delta.y / padHeight)
                                } else {
                                    onDrag(delta.x, delta.y)
                                }
                            }
                        }
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            DotGridBackground()

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = when {
                        isDragLocked -> "DRAG HOLD"
                        isSwipeMode -> "TOUCH SWIPE"
                        connectionState is ConnectionState.Connected -> "Slide · Tap · Hold"
                        connectionState is ConnectionState.Connecting -> "Connecting…"
                        else -> "Not Connected"
                    },
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (isDragLocked || isSwipeMode) WearPalette.Amber else WearPalette.TextSecondary
                )
                Text(
                    text = if (isSwipeMode) {
                        "Swipe & scroll phone screen"
                    } else {
                        "Speed $sensitivityLabel · Bezel Scroll"
                    },
                    fontSize = 9.sp,
                    color = WearPalette.TextSecondary.copy(alpha = 0.7f)
                )
            }

            // Subtle fullscreen toggle
            Box(
                modifier = Modifier
                    .align(if (isFullscreen) Alignment.TopCenter else Alignment.TopEnd)
                    .padding(
                        top = if (isFullscreen) 12.dp else 6.dp,
                        end = if (isFullscreen) 0.dp else 8.dp
                    )
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(WearPalette.SurfaceElevated.copy(alpha = 0.85f))
                    .clickable {
                        onToggleFullscreen()
                        focusRequester.requestFocus()
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isFullscreen) Icons.Rounded.CloseFullscreen else Icons.Rounded.OpenInFull,
                    contentDescription = if (isFullscreen) "Exit Fullscreen" else "Fullscreen Trackpad",
                    tint = WearPalette.TextSecondary,
                    modifier = Modifier.size(13.dp)
                )
            }

            // Compact bottom-inside toggle between Cursor and Touch Swipe/Scroll
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = if (isFullscreen) 14.dp else 7.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (isSwipeMode) WearPalette.Amber else WearPalette.SurfaceElevated.copy(alpha = 0.9f)
                    )
                    .clickable {
                        onToggleSwipeMode()
                        focusRequester.requestFocus()
                    }
                    .padding(horizontal = 10.dp, vertical = 3.dp)
            ) {
                Text(
                    text = if (isSwipeMode) "Touch: ON" else "Cursor",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isSwipeMode) WearPalette.Background else WearPalette.TextPrimary
                )
            }
        }

        if (!isFullscreen) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 10.dp, start = 22.dp, end = 22.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BottomNavIcon(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    onClick = { onNavAction(NavAction.BACK) }
                )
                BottomNavIcon(
                    icon = Icons.Rounded.Home,
                    contentDescription = "Home",
                    onClick = { onNavAction(NavAction.HOME) }
                )
                BottomNavIcon(
                    icon = Icons.Rounded.ViewCarousel,
                    contentDescription = "Recents",
                    onClick = { onNavAction(NavAction.RECENTS) }
                )
            }
        }
    }
}

@Composable
private fun DotGridBackground() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val step = 18.dp.toPx()
        val dotColor = Color(0xFF2B343B)
        var x = step
        while (x < size.width - step * 0.5f) {
            var y = step
            while (y < size.height - step * 0.5f) {
                drawCircle(
                    color = dotColor,
                    radius = 1.3.dp.toPx(),
                    center = Offset(x, y)
                )
                y += step
            }
            x += step
        }
    }
}

@Composable
fun BottomNavIcon(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(CircleShape)
            .background(WearPalette.SurfaceElevated)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = WearPalette.TextPrimary,
            modifier = Modifier.size(16.dp)
        )
    }
}
