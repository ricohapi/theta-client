package com.ricoh360.thetaclient.thetaClientDemo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Button
import androidx.compose.material.Icon
import androidx.compose.material.Scaffold
import androidx.compose.material.Text
import androidx.compose.material.TopAppBar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.ricoh360.thetaclient.thetaClientDemo.ui.theme.ThetaSimpleAndroidAppTheme

/**
 * Main menu screen.
 * @param toPhotoList NavController.navigate() to PhotoLstScreen.
 * @param toPreview NavController.navigate() to PreviewScreen.
 */
@Composable
fun MainScreen(
    toPhotoList: () -> Unit,
    toPreview: () -> Unit,
    viewModel: ThetaViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
) {
    // true: connected, false: failed to connect, null: connecting
    val connected by viewModel.connectedState.collectAsState()
    // Connect again when the app is resumed (e.g. after connecting to THETA in the Android settings)
    var resumeCount by remember { mutableIntStateOf(0) }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) resumeCount++
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    LaunchedEffect(resumeCount) {
        // The first time is connected when the view model is created
        if (resumeCount <= 1) return@LaunchedEffect
        viewModel.connect()
    }

    ThetaSimpleAndroidAppTheme {
        Scaffold(
            topBar = {
                TopAppBar(title = {
                    Text(stringResource(id = R.string.app_name))
                })
            }
        ) {
            Column(
                Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    when (connected) {
                        true -> {
                            Icon(
                                Icons.Filled.Check,
                                contentDescription = null,
                                tint = Color(0xFF2E7D32)
                            )
                            Text("Connected to THETA", Modifier.padding(start = 8.dp))
                        }

                        false -> {
                            Icon(Icons.Filled.Close, contentDescription = null, tint = Color.Red)
                            Text("Not connected to THETA", Modifier.padding(start = 8.dp))
                        }

                        null -> Text("Connecting to THETA...")
                    }
                }
                // Enabled only after connecting to THETA
                Button(onClick = { toPreview() }, enabled = connected == true) {
                    Text("Take a photo")
                }
                Button(onClick = { toPhotoList() }, enabled = connected == true) {
                    Text("List photos")
                }
            }
        }
    }
}
