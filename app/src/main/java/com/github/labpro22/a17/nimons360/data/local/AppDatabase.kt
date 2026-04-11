package com.github.labpro22.a17.nimons360.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.github.labpro22.a17.nimons360.data.local.dao.FamilyDao
import com.github.labpro22.a17.nimons360.data.local.entity.PinnedFamilyEntity

@Database(entities = [PinnedFamilyEntity::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun familyDao(): FamilyDao
}