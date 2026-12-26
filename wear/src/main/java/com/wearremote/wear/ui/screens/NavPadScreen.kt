package com.wearremote.wear.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.rotary.onRotaryScrollEvent
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material.Icon
import androidx.wear.compose.material.Text
import com.wearremote.wear.model.NavAction
import com.wearremote.wear.ui.theme.WearPalette

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NavPadScreen(
    onNavAction: (NavAction) -> Unit,
    onRotaryScroll: (Float) -> Unit
) {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 2.dp)
            .focusRequester(focusRequester)
            .focusable()
            .onRotaryScrollEvent { event ->
                onRotaryScroll(event.verticalScrollPixels)
                true
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            DpadArrowButton(
                icon = Icons.Rounded.KeyboardArrowUp,
                description = "Up",
                onClick = { onNavAction(NavAction.UP) }
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 2.dp)
            ) {
                DpadArrowButton(
                    icon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                    description = "Left",
                    onClick = { onNavAction(NavAction.LEFT) }
                )

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(WearPalette.Primary)
                        .clickable { onNavAction(NavAction.OK) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "OK",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = WearPalette.OnPrimary
                    )
                }

                DpadArrowButton(
                    icon = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    description = "Right",
                    onClick = { onNavAction(NavAction.RIGHT) }
                )
            }

            DpadArrowButton(
                icon = Icons.Rounded.KeyboardArrowDown,
                description = "Down",
                onClick = { onNavAction(NavAction.DOWN) }
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp, start = 24.dp, end = 24.dp),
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
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(WearPalette.SurfaceElevated)
                    .combinedClickable(
                        onClick = { onNavAction(NavAction.RECENTS) },
                        onLongClick = { onNavAction(NavAction.QUICK_SWITCH_APP) }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.ViewCarousel,
                    contentDescription = "Recents (Hold to switch app)",
                    tint = WearPalette.TextPrimary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun DpadArrowButton(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(WearPalette.Surface)
            .border(1.dp, WearPalette.MutedBorder, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = WearPalette.TextPrimary,
            modifier = Modifier.size(20.dp)
        )
    }
}
