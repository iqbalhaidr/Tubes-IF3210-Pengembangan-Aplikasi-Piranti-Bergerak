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
import kotlinx.coroutines.launch
import kotlinx.serialization.json.buildJsonObject

class LiveTrackingRepository(
    private val deviceStateManager: DeviceStateManager,
    private val webSocket: LiveWebSocket
) {
    private val UPDATE_INTERVAL = 2500L
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var lastUpdateJob: Job? = null

    private val locationCallback = object : LocationCallback() {
        override fun onLocationResult(locationResult: LocationResult) {
            Log.d("LiveTrackingRepository", "Live update callback triggered")
            val lastLocation = locationResult.lastLocation ?: return

            lastUpdateJob?.cancel()

            lastUpdateJob = scope.launch {
                val (battery, charging) = deviceStateManager.getBatteryInfo()

                val presence = Presence(
                    name = "User_XYZ",  // TODO: use actual name
                    latitude = lastLocation.latitude,
                    longitude = lastLocation.longitude,
                    rotation = lastLocation.bearing.toDouble(),
                    batteryLevel = battery,
                    isCharging = charging,
                    internetStatus = deviceStateManager.getInternetStatus(),
                    metadata = buildJsonObject { }
                )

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
        deviceStateManager.startLocationUpdates(UPDATE_INTERVAL, locationCallback)
    }

    fun stopLiveTracking() {
        Log.d("LiveTrackingRepository", "Stopped live tracking")
        deviceStateManager.stopLocationUpdates(locationCallback)
    }
}