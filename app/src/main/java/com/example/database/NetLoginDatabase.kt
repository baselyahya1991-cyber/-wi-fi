package com.example.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration

/**
 * Room database for NET LOGIN.
 *
 * Schema evolution policy:
 * - Increment [version] when adding columns or tables.
 * - Register explicit [Migration] implementations in [DatabaseMigrations.ALL_MIGRATIONS]
 *   so existing user-saved networks are never lost during app updates.
 */
@Database(
    entities = [SavedNetworkEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class NetLoginDatabase : RoomDatabase() {

    abstract fun savedNetworkDao(): SavedNetworkDao

    companion object {
        const val DATABASE_NAME = "net_login.db"

        fun create(context: Context): NetLoginDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                NetLoginDatabase::class.java,
                DATABASE_NAME,
            )
                .addMigrations(*DatabaseMigrations.ALL_MIGRATIONS)
                .build()
        }
    }
}

object DatabaseMigrations {
    // Future schema migrations (e.g., MIGRATION_1_2) should be added here
    // to preserve all saved user networks across APK upgrades.
    val ALL_MIGRATIONS: Array<Migration> = emptyArray()
}
