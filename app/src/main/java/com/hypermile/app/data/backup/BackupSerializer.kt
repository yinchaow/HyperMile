package com.hypermile.app.data.backup

import com.hypermile.app.data.local.ChargeType
import com.hypermile.app.data.local.ChargingLocationEntity
import com.hypermile.app.data.local.ChargingRecordEntity
import com.hypermile.app.data.local.VehicleEntity
import com.hypermile.app.data.preferences.AppSettings
import com.hypermile.app.data.repository.BackupSnapshot
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class BackupPayload(
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    val exportedAt: Long,
    val settings: AppSettings,
    val vehicles: List<VehicleBackupDto>,
    val locations: List<LocationBackupDto>,
    val records: List<RecordBackupDto>
) {
    companion object {
        const val CURRENT_SCHEMA_VERSION = 1
    }
}

@Serializable
data class VehicleBackupDto(
    val id: Long,
    val name: String,
    val model: String = "",
    val createdAt: Long = 0L
)

@Serializable
data class LocationBackupDto(
    val id: Long,
    val name: String,
    val usageCount: Int = 0,
    val lastUsedAt: Long = 0L
)

@Serializable
data class RecordBackupDto(
    val id: Long,
    val vehicleId: Long,
    val chargeDateEpochDay: Long,
    val chargeType: String,
    val energyKwh: Double? = null,
    val unitPrice: Double? = null,
    val chargingFee: Double,
    val parkingFee: Double = 0.0,
    val locationName: String? = null,
    val isFullCharge: Boolean = false,
    val rangeAfterChargeKm: Int? = null,
    val odometerKm: Int? = null,
    val note: String? = null,
    val createdAt: Long = 0L
)

object BackupSerializer {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun encode(snapshot: BackupSnapshot, exportedAt: Long = System.currentTimeMillis()): String {
        val payload = BackupPayload(
            schemaVersion = BackupPayload.CURRENT_SCHEMA_VERSION,
            exportedAt = exportedAt,
            settings = snapshot.settings,
            vehicles = snapshot.vehicles.map {
                VehicleBackupDto(
                    id = it.id,
                    name = it.name,
                    model = it.model,
                    createdAt = it.createdAt
                )
            },
            locations = snapshot.locations.map {
                LocationBackupDto(
                    id = it.id,
                    name = it.name,
                    usageCount = it.usageCount,
                    lastUsedAt = it.lastUsedAt
                )
            },
            records = snapshot.records.map {
                RecordBackupDto(
                    id = it.id,
                    vehicleId = it.vehicleId,
                    chargeDateEpochDay = it.chargeDateEpochDay,
                    chargeType = it.chargeType.name,
                    energyKwh = it.energyKwh,
                    unitPrice = it.unitPrice,
                    chargingFee = it.chargingFee,
                    parkingFee = it.parkingFee,
                    locationName = it.locationName,
                    isFullCharge = it.isFullCharge,
                    rangeAfterChargeKm = it.rangeAfterChargeKm,
                    odometerKm = it.odometerKm,
                    note = it.note,
                    createdAt = it.createdAt
                )
            }
        )
        return json.encodeToString(payload)
    }

    fun decode(rawJson: String): BackupSnapshot {
        val payload = json.decodeFromString<BackupPayload>(rawJson)
        require(payload.schemaVersion >= 1) { "不支持的备份文件版本: ${payload.schemaVersion}" }
        return BackupSnapshot(
            settings = payload.settings,
            vehicles = payload.vehicles.map {
                VehicleEntity(
                    id = it.id,
                    name = it.name,
                    model = it.model,
                    createdAt = it.createdAt
                )
            },
            locations = payload.locations.map {
                ChargingLocationEntity(
                    id = it.id,
                    name = it.name,
                    usageCount = it.usageCount,
                    lastUsedAt = it.lastUsedAt
                )
            },
            records = payload.records.map {
                ChargingRecordEntity(
                    id = it.id,
                    vehicleId = it.vehicleId,
                    chargeDateEpochDay = it.chargeDateEpochDay,
                    chargeType = runCatching { ChargeType.valueOf(it.chargeType) }
                        .getOrDefault(ChargeType.HOME),
                    energyKwh = it.energyKwh,
                    unitPrice = it.unitPrice,
                    chargingFee = it.chargingFee,
                    parkingFee = it.parkingFee,
                    locationName = it.locationName,
                    isFullCharge = it.isFullCharge,
                    rangeAfterChargeKm = it.rangeAfterChargeKm,
                    odometerKm = it.odometerKm,
                    note = it.note,
                    createdAt = it.createdAt
                )
            }
        )
    }
}
