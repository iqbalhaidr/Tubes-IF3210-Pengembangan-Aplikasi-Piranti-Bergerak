package com.github.labpro22.a17.nimons360.ui.families

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.github.labpro22.a17.nimons360.data.auth.TokenManager
import com.github.labpro22.a17.nimons360.data.local.dao.FamilyDao
import com.github.labpro22.a17.nimons360.data.remote.ApiService
import com.github.labpro22.a17.nimons360.data.remote.RetrofitClient

class FamiliesViewModelFactory(
    private val dao: FamilyDao,
    private val apiService: ApiService
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FamiliesViewModel::class.java)) {
            return FamiliesViewModel(dao, apiService) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}