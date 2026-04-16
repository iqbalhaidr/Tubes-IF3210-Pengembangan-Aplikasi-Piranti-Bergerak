package com.github.labpro22.a17.nimons360.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.github.labpro22.a17.nimons360.data.local.entity.PinnedFamilyEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FamilyDao {
    @Query("SELECT familyId FROM pinned_families")
    fun getPinnedIds(): Flow<List<Int>>

    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun insertPin(pin: PinnedFamilyEntity)

    @Delete
    suspend fun deletePin(pin: PinnedFamilyEntity)
}