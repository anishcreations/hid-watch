package com.wearremote.wear.ui.screens

import android.app.RemoteInput
import android.os.Bundle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material.Button
import androidx.wear.compose.material.ButtonDefaults
import androidx.wear.compose.material.Icon
import androidx.wear.compose.material.Text
import androidx.wear.input.RemoteInputIntentHelper
import com.wearremote.wear.model.NavAction
import com.wearremote.wear.ui.theme.WearPalette

private const val KEY_REMOTE_TEXT = "remote_text_input"

@Composable
fun KeyboardScreen(
    lastTypedFeedback: String?,
    onSendText: (String) -> Unit,
    onNavAction: (NavAction) -> Unit
) {
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val data = result.data ?: return@rememberLauncherForActivityResult
        val bundle: Bundle = RemoteInput.getResultsFromIntent(data) ?: return@rememberLauncherForActivityResult
        val text = bundle.getCharSequence(KEY_REMOTE_TEXT)?.toString() ?: return@rememberLauncherForActivityResult
        onSendText(text)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Button(
            onClick = {
                val remoteInput = RemoteInput.Builder(KEY_REMOTE_TEXT)
                    .setLabel("Type or speak for phone")
                    .build()
                val intent = RemoteInputIntentHelper.createActionRemoteInputIntent()
                RemoteInputIntentHelper.putRemoteInputsExtra(intent, listOf(remoteInput))
                launcher.launch(intent)
            },
            colors = ButtonDefaults.buttonColors(
                backgroundColor = WearPalette.Primary,
                contentColor = WearPalette.OnPrimary
            ),
            modifier = Modifier
                .fillMaxWidth(0.84f)
                .height(44.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Keyboard,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Type / Speak",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (!lastTypedFeedback.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Sent: \"$lastTypedFeedback\"",
                fontSize = 10.sp,
                color = WearPalette.TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
        } else {
            Spacer(modifier = Modifier.height(8.dp))
        }

        Row(
            modifier = Modifier.fillMaxWidth(0.88f),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            KeyActionChip(
                label = "⌫",
                modifier = Modifier.weight(1f),
                onClick = { onNavAction(NavAction.BACKSPACE) }
            )
            KeyActionChip(
                label = "Space",
                modifier = Modifier.weight(1.4f),
                onClick = { onNavAction(NavAction.SPACE) }
            )
            KeyActionChip(
                label = "↵",
                modifier = Modifier.weight(1f),
                onClick = { onNavAction(NavAction.ENTER) }
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(0.84f),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            KeyActionChip(
                label = "Esc",
                modifier = Modifier.weight(1f),
                onClick = { onNavAction(NavAction.ESCAPE) }
            )
            KeyActionChip(
                label = "Tab",
                modifier = Modifier.weight(1f),
                onClick = { onNavAction(NavAction.TAB) }
            )
            KeyActionChip(
                label = "Wake",
                modifier = Modifier.weight(1f),
                onClick = { onNavAction(NavAction.WAKE_SCREEN) }
            )
        }
    }
}

@Composable
private fun KeyActionChip(
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(34.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(WearPalette.SurfaceElevated)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = WearPalette.TextPrimary
        )
    }
}
