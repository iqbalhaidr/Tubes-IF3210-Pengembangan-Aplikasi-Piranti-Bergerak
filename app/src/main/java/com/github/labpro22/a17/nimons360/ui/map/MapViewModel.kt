package com.github.labpro22.a17.nimons360.ui.map

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.github.labpro22.a17.nimons360.data.repository.LiveTrackingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class MapViewModel(private val repository: LiveTrackingRepository): ViewModel() {
    private val _isLive = MutableStateFlow(false)
    val isLive = _isLive.asStateFlow()

    fun startTracking() {
        if (_isLive.value) return
        _isLive.value = true
        repository.startLiveTracking()
    }

    fun stopTracking() {
        _isLive.value = false
        repository.stopLiveTracking()
    }

    override fun onCleared() {
        super.onCleared()
        repository.stopLiveTracking()
    }

    class Factory(private val repo: LiveTrackingRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MapViewModel(repo) as T
        }
    }
}