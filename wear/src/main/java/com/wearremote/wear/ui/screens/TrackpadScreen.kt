package com.wearremote.wear.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.material.icons.rounded.Home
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.rotary.onRotaryScrollEvent
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material.Icon
import androidx.wear.compose.material.Text
import com.wearremote.wear.model.ConnectionState
import com.wearremote.wear.model.NavAction
import com.wearremote.wear.ui.theme.WearPalette

@Composable
fun TrackpadScreen(
    connectionState: ConnectionState,
    isDragLocked: Boolean,
    isSwipeMode: Boolean,
    sensitivityLabel: String,
    onToggleSwipeMode: () -> Unit,
    onDragStart: () -> Unit,
    onDrag: (Float, Float) -> Unit,
    onDragEnd: () -> Unit,
    onTap: () -> Unit,
    onLongPress: () -> Unit,
    onRotaryScroll: (Float) -> Unit,
    onNavAction: (NavAction) -> Unit
) {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    val ringColor = when {
        isDragLocked || isSwipeMode -> WearPalette.Amber
        connectionState is ConnectionState.Connected -> WearPalette.Primary
        connectionState is ConnectionState.Connecting -> WearPalette.Amber
        else -> WearPalette.MutedBorder
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 4.dp)
            .focusRequester(focusRequester)
            .focusable()
            .onRotaryScrollEvent { event ->
                onRotaryScroll(event.verticalScrollPixels)
                true
            },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 2.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(WearPalette.Surface)
                .border(1.5.dp, ringColor, RoundedCornerShape(28.dp))
                .pointerInput(Unit) {
                    detectTapGestures(
                        onTap = { onTap() },
                        onLongPress = { onLongPress() }
                    )
                }
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { onDragStart() },
                        onDragEnd = { onDragEnd() },
                        onDragCancel = { onDragEnd() },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            onDrag(dragAmount.x, dragAmount.y)
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            DotGridBackground()

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = when {
                        isDragLocked -> "DRAG HOLD"
                        isSwipeMode -> "SWIPE / SCROLL"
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
                        "Drag any direction on phone"
                    } else {
                        "Speed $sensitivityLabel · Bezel Scroll"
                    },
                    fontSize = 9.sp,
                    color = WearPalette.TextSecondary.copy(alpha = 0.7f)
                )
            }

            // Compact bottom-inside toggle between cursor move and touch swipe/scroll
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 8.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (isSwipeMode) WearPalette.Amber else WearPalette.SurfaceElevated
                    )
                    .clickable(onClick = onToggleSwipeMode)
                    .padding(horizontal = 10.dp, vertical = 3.dp)
            ) {
                Text(
                    text = if (isSwipeMode) "Swipe: ON" else "Swipe: OFF",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isSwipeMode) WearPalette.Background else WearPalette.TextPrimary
                )
            }
        }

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
