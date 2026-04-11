package com.github.labpro22.a17.nimons360.ui.families

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.labpro22.a17.nimons360.data.auth.TokenManager
import com.github.labpro22.a17.nimons360.data.local.dao.FamilyDao
import com.github.labpro22.a17.nimons360.data.local.entity.PinnedFamilyEntity
import com.github.labpro22.a17.nimons360.data.remote.RetrofitClient
import com.github.labpro22.a17.nimons360.data.remote.model.Family
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch


data class FamilyUIModel(
    val id: Int,
    val name: String,
    val iconUrl: String
)

class FamiliesViewModel(
    private val familyDao: FamilyDao,
    private val tokenManager: TokenManager
): ViewModel() {
    init {
        loadFamilies()
    }

    private val _searchFamilyQuery = MutableStateFlow("")
    private val _filterMyFamilies = MutableStateFlow(false)
    private val _allFamilies = MutableStateFlow<List<Family>>(emptyList())
    private val _myFamiliesIds = MutableStateFlow<Set<Int>>(emptySet())
    private val _pinnedIds: StateFlow<Set<Int>> = familyDao.getPinnedIds()
        .map { it.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())
    private val filteredBase = combine(
        _allFamilies,
        _myFamiliesIds,
        _searchFamilyQuery,
        _filterMyFamilies
    ) { families, myIds, query, isMineOnly ->
        families.filter { family ->
            val matchesSearch = family.name.contains(query, ignoreCase = true)
            val matchesOwnership = !isMineOnly || family.id in myIds
            matchesSearch && matchesOwnership
        }
    }

    // STATE
    val searchFamilyQuery: StateFlow<String> = _searchFamilyQuery.asStateFlow()
    val filterMyFamilies: StateFlow<Boolean> = _filterMyFamilies.asStateFlow()
    val pinnedFamilies: StateFlow<List<FamilyUIModel>> = combine(filteredBase, _pinnedIds) { families, pinnedIds ->
        families
            .filter { it.id in pinnedIds }
            .map { it.toUIModel() }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val unpinnedFamilies: StateFlow<List<FamilyUIModel>> = combine(filteredBase, _pinnedIds) { families, pinnedIds ->
        families
            .filter { it.id !in pinnedIds }
            .map { it.toUIModel() }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // SETTER
    fun updateFamilyQuery(query: String) { _searchFamilyQuery.update { query } }
    fun updateFilterMyFamilies(filterMyFamilies: Boolean) {
        _filterMyFamilies.update { filterMyFamilies }
    }
    fun togglePin(id: Int) {
        viewModelScope.launch {
            val isPinned = _pinnedIds.value.contains(id)
            if (isPinned) {
                familyDao.deletePin(PinnedFamilyEntity(id))
            } else {
                familyDao.insertPin(PinnedFamilyEntity(id))
            }
        }
    }

    // FETCH
    fun loadFamilies() {
        viewModelScope.launch {
            val apiService = RetrofitClient.instance
            val token = tokenManager.tokenFlow.first()
            val bearer = "Bearer $token"

            val resultAsync = async { runCatching { apiService.getAllFamilies(bearer) } }
            val myFamilyResultAsync = async { runCatching { apiService.getMyFamilies(bearer) } }

            val result = resultAsync.await()
            val myFamilyResult = myFamilyResultAsync.await()

            result.onSuccess { familiesResult ->
                _allFamilies.update { familiesResult.data }
            }.onFailure { exception ->
                Log.e("FamiliesViewModel", "Failed to load families", exception)
            }

            myFamilyResult.onSuccess { myFamiliesResult ->
                _myFamiliesIds.update {
                    myFamiliesResult.data
                        .map { family -> family.id }
                        .toSet()
                }
            }.onFailure { exception ->
                Log.e("FamiliesViewModel", "Failed to load my families", exception)
            }
        }
    }

    // HELPER
    private fun Family.toUIModel() = FamilyUIModel(id, name, iconUrl)
}