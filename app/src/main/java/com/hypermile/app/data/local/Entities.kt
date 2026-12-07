package com.hypermile.app.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.TypeConverter

enum class ChargeType {
    HOME,
    PUBLIC
}

class HyperMileTypeConverters {
    @TypeConverter
    fun fromChargeType(value: ChargeType): String = value.name

    @TypeConverter
    fun toChargeType(value: String): ChargeType =
        runCatching { ChargeType.valueOf(value) }.getOrDefault(ChargeType.HOME)
}

@Entity(tableName = "vehicles")
data class VehicleEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val model: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "charging_locations",
    indices = [Index(value = ["name"], unique = true)]
)
data class ChargingLocationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val usageCount: Int = 0,
    val lastUsedAt: Long = 0L
)

@Entity(
    tableName = "charging_records",
    foreignKeys = [
        ForeignKey(
            entity = VehicleEntity::class,
            parentColumns = ["id"],
            childColumns = ["vehicleId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["vehicleId", "chargeDateEpochDay"]),
        Index(value = ["locationName"])
    ]
)
data class ChargingRecordEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val vehicleId: Long,
    val chargeDateEpochDay: Long,
    val chargeType: ChargeType,
    val energyKwh: Double? = null,
    val unitPrice: Double? = null,
    val chargingFee: Double,
    val parkingFee: Double = 0.0,
    val locationName: String? = null,
    val isFullCharge: Boolean = false,
    val rangeAfterChargeKm: Int? = null,
    val odometerKm: Int? = null,
    val note: String? = null,
    val createdAt: Long = System.currentTimeMillis()
) {
    val totalFee: Double
        get() = chargingFee + parkingFee
}
