package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [BatteryPackEntity::class, ChargingSessionEntity::class],
    version = 1,
    exportSchema = false
)
abstract class MonolithDatabase : RoomDatabase() {
    abstract fun batteryDao(): BatteryDao

    companion object {
        @Volatile
        private var INSTANCE: MonolithDatabase? = null

        fun getInstance(context: Context): MonolithDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MonolithDatabase::class.java,
                    "monolith_battery.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
