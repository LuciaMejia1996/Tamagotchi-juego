package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        PetEntity::class,
        MemorialEntity::class,
        CareLogEntity::class,
        DiscoveredSpeciesEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class PixoPetDatabase : RoomDatabase() {
    abstract fun petDao(): PetDao

    companion object {
        @Volatile
        private var INSTANCE: PixoPetDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE active_pet ADD COLUMN coins INTEGER NOT NULL DEFAULT 60")
                db.execSQL("ALTER TABLE active_pet ADD COLUMN activeRoomThemeId TEXT NOT NULL DEFAULT 'meadow'")
                db.execSQL("ALTER TABLE active_pet ADD COLUMN ownedRoomThemesCsv TEXT NOT NULL DEFAULT 'meadow'")
                db.execSQL("ALTER TABLE active_pet ADD COLUMN ownedFurnitureCsv TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE active_pet ADD COLUMN equippedFurnitureCsv TEXT NOT NULL DEFAULT ''")
            }
        }

        fun getInstance(context: Context): PixoPetDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PixoPetDatabase::class.java,
                    "pixopet.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
