package com.github.labpro22.a17.nimons360.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.labpro22.a17.nimons360.data.remote.RetrofitClient
import com.github.labpro22.a17.nimons360.data.remote.model.UpdateNameRequest
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileUiState(
    val fullName: String = "",
    val email: String = "",
    val nim: String = "",
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val error: String? = null
)

sealed class ProfileEvent {
    data object LoggedOut : ProfileEvent()
    data object NameUpdated : ProfileEvent()
    data class Error(val message: String) : ProfileEvent()
}

class ProfileViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    private val _events = Channel<ProfileEvent>()
    val events = _events.receiveAsFlow()

    fun loadProfile(token: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val response = RetrofitClient.instance.getMe("Bearer $token")
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        fullName = response.data.fullName,
                        email = response.data.email,
                        nim = response.data.nim
                    )
                }
            } catch (e: retrofit2.HttpException) {
                _uiState.update { it.copy(isLoading = false, error = "Gagal memuat profil.") }
            } catch (_: Exception) {
                _uiState.update { it.copy(isLoading = false, error = "Periksa koneksi internet.") }
            }
        }
    }

    fun updateName(token: String, newName: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            try {
                val response = RetrofitClient.instance.updateName(
                    "Bearer $token",
                    UpdateNameRequest(newName)
                )
                _uiState.update {
                    it.copy(isSaving = false, fullName = response.data.fullName)
                }
                _events.trySend(ProfileEvent.NameUpdated)
            } catch (_: Exception) {
                _uiState.update { it.copy(isSaving = false) }
                _events.trySend(ProfileEvent.Error("Gagal menyimpan nama."))
            }
        }
    }
}
