package com.wearremote.wear

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.wearremote.wear.model.ConnectionState
import com.wearremote.wear.model.RemoteMode
import com.wearremote.wear.ui.WearRemoteApp
import com.wearremote.wear.ui.WearRemoteViewModel
import com.wearremote.wear.ui.theme.WearRemoteTheme

class MainActivity : ComponentActivity() {

    private val viewModel: WearRemoteViewModel by viewModels()

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        viewModel.startTransport()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        requestBluetoothPermissions()

        setContent {
            val connectionState by viewModel.connectionState.collectAsState()
            val mode by viewModel.mode.collectAsState()

            val keepScreenOn = connectionState is ConnectionState.Connected && mode != RemoteMode.CONNECT
            LaunchedEffect(keepScreenOn) {
                if (keepScreenOn) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
            }

            WearRemoteTheme {
                WearRemoteApp(
                    viewModel = viewModel,
                    onRequestPermissions = ::requestBluetoothPermissions,
                    onRequestDiscoverable = ::launchDiscoverable
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.startTransport()
    }

    private fun requestBluetoothPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.BLUETOOTH_CONNECT,
                    Manifest.permission.BLUETOOTH_ADVERTISE
                )
            )
        } else {
            viewModel.startTransport()
        }
    }

    private fun launchDiscoverable() {
        val intent = Intent(BluetoothAdapter.ACTION_REQUEST_DISCOVERABLE).apply {
            putExtra(BluetoothAdapter.EXTRA_DISCOVERABLE_DURATION, 120)
        }
        startActivity(intent)
    }
}
