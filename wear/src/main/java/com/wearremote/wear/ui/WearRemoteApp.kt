package com.wearremote.wear.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material.Icon
import androidx.wear.compose.material.Text
import com.wearremote.wear.model.ConnectionState
import com.wearremote.wear.model.RemoteMode
import com.wearremote.wear.ui.screens.ConnectScreen
import com.wearremote.wear.ui.screens.KeyboardScreen
import com.wearremote.wear.ui.screens.NavPadScreen
import com.wearremote.wear.ui.screens.TrackpadScreen
import com.wearremote.wear.ui.theme.WearPalette

@Composable
fun WearRemoteApp(
    viewModel: WearRemoteViewModel,
    onRequestPermissions: () -> Unit,
    onRequestDiscoverable: () -> Unit
) {
    val mode by viewModel.mode.collectAsState()
    val connectionState by viewModel.connectionState.collectAsState()
    val bondedHosts by viewModel.bondedHosts.collectAsState()
    val diagnostics by viewModel.diagnostics.collectAsState()
    val sensitivity by viewModel.sensitivity.collectAsState()
    val isDragLocked by viewModel.isDragLocked.collectAsState()
    val isSwipeMode by viewModel.isSwipeMode.collectAsState()
    val isFullscreenPad by viewModel.isFullscreenPad.collectAsState()
    val lastTyped by viewModel.lastTypedFeedback.collectAsState()

    val haptic = LocalHapticFeedback.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WearPalette.Background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            if (!(mode == RemoteMode.TRACKPAD && isFullscreenPad)) {
                TopModeBar(
                    currentMode = mode,
                    connectionState = connectionState,
                    onSelectMode = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        viewModel.selectMode(it)
                    }
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when (mode) {
                    RemoteMode.TRACKPAD -> TrackpadScreen(
                        connectionState = connectionState,
                        isDragLocked = isDragLocked,
                        isSwipeMode = isSwipeMode,
                        isFullscreen = isFullscreenPad,
                        sensitivityLabel = sensitivity.label,
                        onToggleSwipeMode = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewModel.toggleSwipeMode()
                        },
                        onToggleFullscreen = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewModel.toggleFullscreenPad()
                        },
                        onDragStart = viewModel::onTrackpadDragStart,
                        onDrag = viewModel::onTrackpadDrag,
                        onDragEnd = viewModel::resetTrackpadRemainder,
                        onTouchSwipeStart = viewModel::onTouchSwipeStart,
                        onTouchSwipeMove = viewModel::onTouchSwipeMove,
                        onTouchSwipeEnd = viewModel::onTouchSwipeEnd,
                        onTap = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewModel.onTrackpadTap()
                        },
                        onLongPress = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.onTrackpadLongPress()
                        },
                        onRotaryScroll = viewModel::onRotaryScroll,
                        onNavAction = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewModel.sendNavAction(it)
                        }
                    )

                    RemoteMode.NAV_PAD -> NavPadScreen(
                        onNavAction = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewModel.sendNavAction(it)
                        },
                        onRotaryScroll = viewModel::onRotaryScroll
                    )

                    RemoteMode.KEYBOARD -> KeyboardScreen(
                        lastTypedFeedback = lastTyped,
                        onSendText = viewModel::sendText,
                        onNavAction = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewModel.sendNavAction(it)
                        }
                    )

                    RemoteMode.CONNECT -> ConnectScreen(
                        connectionState = connectionState,
                        bondedHosts = bondedHosts,
                        diagnostics = diagnostics,
                        sensitivity = sensitivity,
                        onRequestPermissions = onRequestPermissions,
                        onRefresh = viewModel::refreshHosts,
                        onConnect = viewModel::connect,
                        onDisconnect = viewModel::disconnect,
                        onOpenTrackpad = { viewModel.selectMode(RemoteMode.TRACKPAD) },
                        onCycleSensitivity = viewModel::cycleSensitivity,
                        onRequestDiscoverable = onRequestDiscoverable
                    )
                }
            }
        }
    }
}

@Composable
private fun TopModeBar(
    currentMode: RemoteMode,
    connectionState: ConnectionState,
    onSelectMode: (RemoteMode) -> Unit
) {
    val statusColor = when (connectionState) {
        is ConnectionState.Connected -> WearPalette.Primary
        is ConnectionState.Connecting, is ConnectionState.Initializing -> WearPalette.Amber
        is ConnectionState.HidUnavailable,
        is ConnectionState.BluetoothDisabled,
        is ConnectionState.PermissionRequired -> WearPalette.Error
        is ConnectionState.Disconnected -> WearPalette.TextSecondary
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp, start = 26.dp, end = 26.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ModePill(
            label = "Pad",
            selected = currentMode == RemoteMode.TRACKPAD,
            onClick = { onSelectMode(RemoteMode.TRACKPAD) }
        )
        ModePill(
            label = "Nav",
            selected = currentMode == RemoteMode.NAV_PAD,
            onClick = { onSelectMode(RemoteMode.NAV_PAD) }
        )
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(
                    if (currentMode == RemoteMode.KEYBOARD) WearPalette.Primary else WearPalette.Surface
                )
                .clickable { onSelectMode(RemoteMode.KEYBOARD) }
                .padding(horizontal = 9.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Keyboard,
                contentDescription = "Keyboard",
                tint = if (currentMode == RemoteMode.KEYBOARD) WearPalette.OnPrimary else WearPalette.TextPrimary,
                modifier = Modifier.size(15.dp)
            )
        }
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(
                    if (currentMode == RemoteMode.CONNECT) WearPalette.SurfaceElevated else WearPalette.Surface
                )
                .border(
                    width = 1.dp,
                    color = if (currentMode == RemoteMode.CONNECT) statusColor else WearPalette.MutedBorder,
                    shape = CircleShape
                )
                .clickable { onSelectMode(RemoteMode.CONNECT) },
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(statusColor)
            )
        }
    }
}

@Composable
private fun ModePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) WearPalette.Primary else WearPalette.Surface)
            .clickable(onClick = onClick)
            .padding(horizontal = 9.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) WearPalette.OnPrimary else WearPalette.TextPrimary
        )
    }
}
