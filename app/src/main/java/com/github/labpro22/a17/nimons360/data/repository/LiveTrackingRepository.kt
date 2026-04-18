package com.github.labpro22.a17.nimons360.data.repository

import android.util.Log
import com.github.labpro22.a17.nimons360.data.remote.HttpProvider
import com.github.labpro22.a17.nimons360.data.state.DeviceStateManager
import com.github.labpro22.a17.nimons360.data.websocket.LiveWebSocket
import com.github.labpro22.a17.nimons360.data.websocket.model.Presence
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.buildJsonObject
import com.github.labpro22.a17.nimons360.data.auth.TokenManager
import kotlinx.coroutines.flow.first

class LiveTrackingRepository(
    private val deviceStateManager: DeviceStateManager,
    private val webSocket: LiveWebSocket
) {
    private val UPDATE_INTERVAL = 2500L
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var lastUpdateJob: Job? = null

    private val _ownPresence = MutableStateFlow<Presence?>(null)
    val ownPresence = _ownPresence.asStateFlow()

    private val locationCallback = object : LocationCallback() {
        override fun onLocationResult(locationResult: LocationResult) {
            Log.d("LiveTrackingRepository", "Live update callback triggered")
            val lastLocation = locationResult.lastLocation ?: return

            lastUpdateJob?.cancel()

            lastUpdateJob = scope.launch {
                val (battery, charging) = deviceStateManager.getBatteryInfo()

                val finalRotation = if (lastLocation.hasBearing() && lastLocation.speed > 0.5) {
                    lastLocation.bearing.toDouble()
                } else {
                    deviceStateManager.currentHeading.value
                }

                var myName = "Me"
                try {
                    val token = TokenManager.tokenFlow.first()
                    if (token.isNotBlank()) {
                        val parts = token.split(".")
                        if (parts.size >= 2) {
                            val payload = String(android.util.Base64.decode(parts[1], android.util.Base64.DEFAULT))
                            val extractedName = org.json.JSONObject(payload).optString("fullName", "")
                            if (extractedName.isNotBlank()) {
                                myName = extractedName
                            }
                        }
                    }
                } catch (_: Exception) {}

                val presence = Presence(
                    name = myName,
                    latitude = lastLocation.latitude,
                    longitude = lastLocation.longitude,
                    rotation = finalRotation,
                    batteryLevel = battery,
                    isCharging = charging,
                    internetStatus = deviceStateManager.getInternetStatus(),
                    metadata = buildJsonObject { }
                )
                _ownPresence.value = presence

                try {
                    webSocket.updatePresence(presence)
                    Log.d("LiveTrackingRepository", "Sent Update: ${HttpProvider.json.encodeToString(presence)}")
                } catch (e: Exception) {
                    Log.d("LiveTrackingRepository", "Websocket update failed", e)
                }
            }
        }
    }

    fun startLiveTracking() {
        Log.d("LiveTrackingRepository", "Start live tracking")
        deviceStateManager.startOrientationUpdates()
        deviceStateManager.startLocationUpdates(UPDATE_INTERVAL, locationCallback)
    }

    fun stopLiveTracking() {
        Log.d("LiveTrackingRepository", "Stopped live tracking")
        deviceStateManager.stopLocationUpdates(locationCallback)
        deviceStateManager.stopOrientationUpdates()
    }
}