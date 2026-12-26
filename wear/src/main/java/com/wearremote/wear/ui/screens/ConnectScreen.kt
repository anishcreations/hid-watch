package com.wearremote.wear.ui.screens

import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.rotary.onRotaryScrollEvent
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material.Chip
import androidx.wear.compose.material.ChipDefaults
import androidx.wear.compose.material.Icon
import androidx.wear.compose.material.Text
import com.wearremote.wear.model.BondedHost
import com.wearremote.wear.model.ConnectionState
import com.wearremote.wear.model.HidDiagnostics
import com.wearremote.wear.model.SensitivityLevel
import com.wearremote.wear.ui.theme.WearPalette
import kotlinx.coroutines.launch

@Composable
fun ConnectScreen(
    connectionState: ConnectionState,
    bondedHosts: List<BondedHost>,
    diagnostics: HidDiagnostics,
    sensitivity: SensitivityLevel,
    onRequestPermissions: () -> Unit,
    onRefresh: () -> Unit,
    onConnect: (BondedHost) -> Unit,
    onDisconnect: () -> Unit,
    onOpenTrackpad: () -> Unit,
    onCycleSensitivity: () -> Unit,
    onRequestDiscoverable: () -> Unit
) {
    val listState = rememberScalingLazyListState()
    val focusRequester = remember { FocusRequester() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    ScalingLazyColumn(
        state = listState,
        autoCentering = null,
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 26.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
        modifier = Modifier
            .fillMaxSize()
            .onRotaryScrollEvent { event ->
                scope.launch {
                    listState.scrollBy(event.verticalScrollPixels)
                }
                true
            }
            .focusRequester(focusRequester)
            .focusable()
    ) {
        item {
            ConnectionBanner(connectionState)
        }

        when (connectionState) {
            is ConnectionState.PermissionRequired -> {
                item {
                    Chip(
                        onClick = onRequestPermissions,
                        label = { Text("Allow Bluetooth") },
                        icon = { Icon(Icons.Rounded.Bluetooth, contentDescription = null) },
                        colors = ChipDefaults.primaryChipColors(
                            backgroundColor = WearPalette.Primary,
                            contentColor = WearPalette.OnPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            is ConnectionState.Connecting -> {
                item {
                    Chip(
                        onClick = onDisconnect,
                        label = { Text("Disconnect / Cancel") },
                        icon = {
                            Icon(
                                Icons.Rounded.Close,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        colors = ChipDefaults.secondaryChipColors(
                            backgroundColor = WearPalette.SurfaceElevated,
                            contentColor = WearPalette.Error
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            is ConnectionState.Connected -> {
                item {
                    Chip(
                        onClick = onOpenTrackpad,
                        label = { Text("Open Trackpad") },
                        icon = { Icon(Icons.Rounded.TouchApp, contentDescription = null) },
                        colors = ChipDefaults.primaryChipColors(
                            backgroundColor = WearPalette.Primary,
                            contentColor = WearPalette.OnPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    Chip(
                        onClick = onDisconnect,
                        label = { Text("Disconnect") },
                        icon = {
                            Icon(
                                Icons.Rounded.Close,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        colors = ChipDefaults.secondaryChipColors(
                            backgroundColor = WearPalette.SurfaceElevated,
                            contentColor = WearPalette.Error
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            else -> Unit
        }

        item {
            Text(
                text = "Paired Devices",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = WearPalette.TextSecondary,
                modifier = Modifier.padding(top = 2.dp)
            )
        }

        if (bondedHosts.isEmpty()) {
            item {
                Text(
                    text = "No paired devices found. Pair watch & phone in Bluetooth settings.",
                    fontSize = 11.sp,
                    color = WearPalette.TextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        } else {
            items(bondedHosts, key = { it.address }) { host ->
                val isConnected = (connectionState as? ConnectionState.Connected)?.host?.address == host.address
                val isConnecting = (connectionState as? ConnectionState.Connecting)?.host?.address == host.address
                val subtitle = when {
                    isConnected -> "Connected · Tap to disconnect"
                    isConnecting -> "Connecting… · Tap to cancel"
                    host.isPhone -> "Phone · Tap to connect"
                    else -> "Tap to connect"
                }
                Chip(
                    onClick = {
                        if (isConnected || isConnecting) onDisconnect() else onConnect(host)
                    },
                    label = {
                        Text(
                            text = host.name,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    secondaryLabel = {
                        Text(
                            text = subtitle,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = when {
                                isConnected -> WearPalette.Primary
                                isConnecting -> WearPalette.Amber
                                else -> WearPalette.TextSecondary
                            }
                        )
                    },
                    icon = {
                        Icon(
                            imageVector = if (host.isPhone) Icons.Rounded.PhoneAndroid else Icons.Rounded.Bluetooth,
                            contentDescription = null,
                            tint = when {
                                isConnected || host.isPhone -> WearPalette.Primary
                                isConnecting -> WearPalette.Amber
                                else -> WearPalette.TextSecondary
                            },
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    colors = ChipDefaults.secondaryChipColors(
                        backgroundColor = if (isConnected || isConnecting) WearPalette.SurfaceElevated else WearPalette.Surface,
                        contentColor = WearPalette.TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        item {
            Chip(
                onClick = onRefresh,
                label = { Text("Refresh Devices") },
                icon = { Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp)) },
                colors = ChipDefaults.secondaryChipColors(
                    backgroundColor = WearPalette.Surface,
                    contentColor = WearPalette.TextPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Chip(
                onClick = onRequestDiscoverable,
                label = { Text("Make Watch Discoverable") },
                colors = ChipDefaults.secondaryChipColors(
                    backgroundColor = WearPalette.Surface,
                    contentColor = WearPalette.TextPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Chip(
                onClick = onCycleSensitivity,
                label = { Text("Trackpad Speed") },
                secondaryLabel = { Text(sensitivity.label) },
                icon = { Icon(Icons.Rounded.Speed, contentDescription = null, modifier = Modifier.size(18.dp)) },
                colors = ChipDefaults.secondaryChipColors(
                    backgroundColor = WearPalette.Surface,
                    contentColor = WearPalette.TextPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "HID Diagnostics",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = WearPalette.TextSecondary
                )
                Text(
                    text = "Proxy: ${diagnostics.profileProxyReady} · SDP: ${diagnostics.sdpRegistered}",
                    fontSize = 10.sp,
                    color = WearPalette.TextSecondary
                )
                Text(
                    text = diagnostics.lastCallbackEvent,
                    fontSize = 10.sp,
                    color = WearPalette.TextSecondary,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ConnectionBanner(state: ConnectionState) {
    val (title, color) = when (state) {
        is ConnectionState.PermissionRequired -> "Bluetooth Permission Needed" to WearPalette.Error
        is ConnectionState.BluetoothDisabled -> "Enable Watch Bluetooth" to WearPalette.Error
        is ConnectionState.Initializing -> "Starting HID Profile…" to WearPalette.Amber
        is ConnectionState.HidUnavailable -> state.reason to WearPalette.Error
        is ConnectionState.Disconnected -> (state.lastError ?: "Select your Galaxy A34 below") to WearPalette.TextSecondary
        is ConnectionState.Connecting -> "Connecting to ${state.host.name}…" to WearPalette.Amber
        is ConnectionState.Connected -> "Connected to ${state.host.name}" to WearPalette.Primary
    }

    Text(
        text = title,
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium,
        color = color,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 2.dp)
    )
}
