package com.github.labpro22.a17.nimons360.data.local

import android.content.Context
import androidx.room.Room

object DatabaseModule {
    private var INSTANCE: AppDatabase? = null

    fun getDatabase(context: Context): AppDatabase {
        return INSTANCE ?: synchronized(this) {
            val instance = Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "families_database"
            ).build()
            INSTANCE = instance
            instance
        }
    }
}