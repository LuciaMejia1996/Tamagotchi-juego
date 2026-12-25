package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        PetEntity::class,
        MemorialEntity::class,
        CareLogEntity::class,
        DiscoveredSpeciesEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class PixoPetDatabase : RoomDatabase() {
    abstract fun petDao(): PetDao

    companion object {
        @Volatile
        private var INSTANCE: PixoPetDatabase? = null

        fun getInstance(context: Context): PixoPetDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PixoPetDatabase::class.java,
                    "pixopet.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
