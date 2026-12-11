package com.clay.homecinema.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.clay.homecinema.data.trakt.TraktClient
import com.clay.homecinema.data.simkl.SimklClient
import com.clay.homecinema.model.DeviceCodeResponse
import com.clay.homecinema.model.EpisodeSource
import com.clay.homecinema.ui.theme.HomeCinemaTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun AuthScreen(
    source: EpisodeSource,
    onAuthorized: () -> Unit,
    onCancel: () -> Unit
) {
    var deviceCodeResponse by remember { mutableStateOf<DeviceCodeResponse?>(null) }
    var polling by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var success by remember { mutableStateOf(false) }

    // Request device code on first composition
    androidx.compose.runtime.LaunchedEffect(Unit) {
        requestDeviceCode()
    }

    // Poll for token
    androidx.compose.runtime.LaunchedEffect(polling, deviceCodeResponse) {
        if (!polling || deviceCodeResponse == null) return@LaunchedEffect
        val startTime = System.currentTimeMillis()
        val expiresAt = startTime + (deviceCodeResponse.expires_in * 1000L)
        val interval = (deviceCodeResponse.interval * 1000L).coerceAtLeast(5000)

        while (polling && System.currentTimeMillis() < expiresAt) {
            delay(interval)
            if (!polling) break
            val token = when (source) {
                EpisodeSource.TRAKT -> TraktClient.pollForToken(deviceCodeResponse.device_code)
                EpisodeSource.SIMKL -> SimklClient.pollForToken(deviceCodeResponse.device_code)
            }
            if (token != null) {
                success = true
                polling = false
                onAuthorized()
                break
            }
        }
        if (polling) {
            error = "Authorization timed out. Please try again."
            polling = false
        }
    }

    fun requestDeviceCode() {
        polling = true
        error = null
        androidx.compose.runtime.LaunchedEffect(Unit) {
            val response = when (source) {
                EpisodeSource.TRAKT -> TraktClient.requestDeviceCode()
                EpisodeSource.SIMKL -> SimklClient.requestDeviceCode()
            }
            if (response != null) {
                deviceCodeResponse = response
            } else {
                error = "Failed to start authorization. Check API credentials."
                polling = false
            }
        }
    }

    val title = when (source) {
        EpisodeSource.TRAKT -> "Connect Trakt"
        EpisodeSource.SIMKL -> "Connect Simkl"
    }

    HomeCinemaTheme {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Card(
                modifier = Modifier.padding(PaddingValues(48.dp)),
                elevation = 8.dp
            ) {
                Column(
                    modifier = Modifier.padding(PaddingValues(48.dp)),
                    verticalArrangement = Arrangement.spacedBy(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (success) "Authorized!" else title,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    if (success) {
                        Text(
                            text = "You can now close this screen and return to the home screen.",
                            fontSize = 18.sp,
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = onCancel,
                            modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
                        ) {
                            Text("Close", fontSize = 18.sp)
                        }
                    } else if (deviceCodeResponse != null) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "On your phone or computer, go to:",
                                fontSize = 18.sp,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = deviceCodeResponse!!.verification_url,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "Enter code:",
                                fontSize = 18.sp,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = deviceCodeResponse!!.user_code,
                                fontSize = 48.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            if (polling) {
                                CircularProgressIndicator(
                                    modifier = Modifier.padding(top = 16.dp)
                                )
                                Text(
                                    text = "Waiting for authorization…",
                                    fontSize = 16.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                            error?.let { err ->
                                Text(
                                    text = err,
                                    fontSize = 16.sp,
                                    color = androidx.compose.material3.MaterialTheme.colorScheme.error,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    } else {
                        CircularProgressIndicator()
                        Text("Starting authorization…", fontSize = 18.sp)
                    }

                    if (!success && deviceCodeResponse != null) {
                        Button(
                            onClick = { polling = false; onCancel() },
                            modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
                        ) {
                            Text("Cancel", fontSize = 18.sp)
                        }
                    }
                }
            }
        }
    }
}