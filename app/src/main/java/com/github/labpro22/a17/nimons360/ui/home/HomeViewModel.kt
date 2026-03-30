package com.github.labpro22.a17.nimons360.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.labpro22.a17.nimons360.data.remote.RetrofitClient
import com.github.labpro22.a17.nimons360.data.remote.model.Family
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// UI State for HomeScreen
data class HomeUiState(
    val myFamilies: List<Family> = emptyList(),
    val discoverFamilies: List<Family> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

// One-time events from ViewModel to UI
sealed class HomeEvent {
    data object SessionExpired : HomeEvent()
}

class HomeViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())

    // StateFlow
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    // Channel for one-time events
    private val _events = Channel<HomeEvent>()
    val events = _events.receiveAsFlow()

    // Fetch data from 2 endpoints
    fun loadData(token: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            val bearer = "Bearer $token"
            try {
                val myFamiliesResult = runCatching {
                    RetrofitClient.instance.getMyFamilies(bearer)
                }
                val discoverResult = runCatching {
                    RetrofitClient.instance.discoverFamilies(bearer)
                }

                // Check if there is any session expired (409)
                listOf(myFamiliesResult, discoverResult).forEach { result ->
                    result.exceptionOrNull()?.let { e ->
                        if (e is retrofit2.HttpException && e.code() == 409) {
                            _events.trySend(HomeEvent.SessionExpired)
                            return@launch
                        }
                    }
                }

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        myFamilies = myFamiliesResult.getOrNull()?.data ?: emptyList(),
                        discoverFamilies = discoverResult.getOrNull()?.data ?: emptyList()
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, error = "Gagal memuat data. Periksa koneksi.")
                }
            }
        }
    }
}
