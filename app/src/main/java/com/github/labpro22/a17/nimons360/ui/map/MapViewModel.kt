package com.github.labpro22.a17.nimons360.ui.map

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.github.labpro22.a17.nimons360.data.remote.ApiService
import com.github.labpro22.a17.nimons360.data.remote.model.Family
import com.github.labpro22.a17.nimons360.data.repository.LiveTrackingRepository
import com.github.labpro22.a17.nimons360.data.state.DeviceStateManager
import com.github.labpro22.a17.nimons360.data.websocket.LiveWebSocket
import com.github.labpro22.a17.nimons360.data.websocket.model.MemberPresence
import com.github.labpro22.a17.nimons360.data.websocket.model.Message
import com.github.labpro22.a17.nimons360.ui.components.INITIAL_ZOOM
import com.github.labpro22.a17.nimons360.ui.components.MapCameraState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.serialization.json.buildJsonObject
import org.osmdroid.util.GeoPoint
import kotlin.time.Clock
import kotlin.time.Instant

// Labtek V ITB
private val SPAWN_POINT = MapCameraState(
    center = GeoPoint(-6.890665, 107.609772),
    zoom = INITIAL_ZOOM
)

class MapViewModel(
    private val repository: LiveTrackingRepository,
    private val websocket: LiveWebSocket,
    private val deviceState: DeviceStateManager,
    private val apiService: ApiService
): ViewModel() {
    private val MY_USER_ID = 20 // TODO: update actual info
    private val TIMEOUT_MILLIS = 5000L

    private val _isLive = MutableStateFlow(false)

    // === Device state
    var cameraState: MapCameraState? = SPAWN_POINT
    private val _myRotation = MutableStateFlow(0.0)
    val myRotation = _myRotation.asStateFlow()

    // === Presence state
    private val _focusedMemberId = MutableStateFlow<Int?>(null)

    val focusedMemberId = _focusedMemberId.asStateFlow()

    private val presenceCache = mutableMapOf<Int, Message.MemberPresenceUpdated>()
    private val _members = MutableStateFlow<List<MemberPresence>>(emptyList())
    val members = _members.asStateFlow()

    // === Family State
    private val _families = MutableStateFlow<List<Family>>(emptyList())
    val families = _families.asStateFlow()

    private val _selectedFamilyId = MutableStateFlow<Int?>(null)
    val selectedFamilyId = _selectedFamilyId.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ownPresence
                .filterNotNull()
                .collect { presence ->
                    if (cameraState == null) {
                        cameraState = MapCameraState(
                            center = GeoPoint(presence.latitude, presence.longitude),
                            zoom = INITIAL_ZOOM
                        )
                    }

                    // TODO: update with personal info
                    val ownPresenceUpdated = Message.MemberPresenceUpdated(
                        timestamp = Clock.System.now().toString(),
                        payload = MemberPresence(
                            userId = MY_USER_ID,
                            fullName = "John MAD",
                            email = "13523063@std.stei.itb.ac.id",
                            latitude = presence.latitude,
                            longitude = presence.longitude,
                            rotation = presence.rotation,
                            batteryLevel = presence.batteryLevel,
                            isCharging = presence.isCharging,
                            internetStatus = presence.internetStatus,
                            metadata = buildJsonObject { }
                        )
                    )
                    updatePresence(ownPresenceUpdated)

                }
        }

        // Listen on websocket updates
        viewModelScope.launch {
            websocket.memberPresenceUpdated.collect { presenceUpdate ->
                updatePresence(presenceUpdate)
            }
        }

        // Inactivity detection
        viewModelScope.launch {
            while (isActive) {
                delay(1000)
                val now = System.currentTimeMillis()

                val changed = presenceCache.entries.removeIf { (id, update) ->
                    val lastUpdate = Instant.parse(update.timestamp).toEpochMilliseconds()
                    id != MY_USER_ID && (now - lastUpdate) > TIMEOUT_MILLIS
                }

                if (changed) syncMembersFlow()
            }
        }

        viewModelScope.launch {
            deviceState.getOrientationFlow().collect { rotation ->
                _myRotation.value = rotation
            }
        }
    }

    fun startTracking() {
        if (_isLive.value) return
        _isLive.value = true
        repository.startLiveTracking()
    }

    fun stopTracking() {
        _isLive.value = false
        repository.stopLiveTracking()
        deviceState.startOrientationUpdates()
    }

    // === Presence
    fun updateFocusedMember(userId: Int?) {
        _focusedMemberId.value = userId
        deviceState.stopOrientationUpdates()
    }

    private fun updatePresence(presence: Message.MemberPresenceUpdated) {
        presenceCache[presence.payload.userId] = presence
        syncMembersFlow()
    }

    private fun syncMembersFlow() {
        val now = System.currentTimeMillis()
        val selectedId = _selectedFamilyId.value

        val allowedUserIds = if (selectedId != null) {
            _families.value
                .find { it.id == selectedId }
                ?.members
                ?.mapNotNull { it.id }
                ?.toSet() ?: emptySet()
        } else {
            null
        }

        // Filter members with expired update
        _members.value = presenceCache.values
            .filter { update ->
                val userId = update.payload.userId
                val lastUpdate = Instant.parse(update.timestamp).toEpochMilliseconds()

                // Filter out inactive
                val isActive = (now - lastUpdate) < TIMEOUT_MILLIS || userId == MY_USER_ID

                // Filter out non family member if filter is active
                val isAllowedByFilter = when {
                    userId == MY_USER_ID -> true
                    allowedUserIds == null -> true
                    else -> userId in allowedUserIds
                }

                isActive && isAllowedByFilter
            }
            .map { it.payload }
    }

    // === Family filter
    fun loadFamilies() {
        viewModelScope.launch {
            try {
                val response = apiService.getMyFamilies().data
                _families.value = response
            } catch (e: Exception) {
                Log.e("MapViewModel", "Failed to load families", e)
            }
        }
    }

    fun selectFamily(familyId: Int?) {
        _selectedFamilyId.value = familyId
        syncMembersFlow()
    }

    // ===

    override fun onCleared() {
        stopTracking()
        super.onCleared()
    }

    class Factory(private val repo: LiveTrackingRepository, private val websocket: LiveWebSocket, private val deviceState: DeviceStateManager, private val apiService: ApiService) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(MapViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return MapViewModel(repo, websocket, deviceState, apiService) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}