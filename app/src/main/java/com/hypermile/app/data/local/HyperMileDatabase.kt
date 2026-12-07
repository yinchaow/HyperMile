package com.hypermile.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [
        VehicleEntity::class,
        ChargingLocationEntity::class,
        ChargingRecordEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(HyperMileTypeConverters::class)
abstract class HyperMileDatabase : RoomDatabase() {
    abstract fun vehicleDao(): VehicleDao
    abstract fun locationDao(): ChargingLocationDao
    abstract fun recordDao(): ChargingRecordDao

    companion object {
        @Volatile
        private var INSTANCE: HyperMileDatabase? = null

        fun getInstance(context: Context): HyperMileDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    HyperMileDatabase::class.java,
                    "hypermile.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
