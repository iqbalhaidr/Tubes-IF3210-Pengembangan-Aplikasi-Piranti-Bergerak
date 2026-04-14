package com.github.labpro22.a17.nimons360.ui.families

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.github.labpro22.a17.nimons360.data.auth.TokenManager
import com.github.labpro22.a17.nimons360.data.local.dao.FamilyDao

class FamiliesViewModelFactory(
    private val dao: FamilyDao,
    private val tokenManager: TokenManager
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FamiliesViewModel::class.java)) {
            return FamiliesViewModel(dao, tokenManager) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}