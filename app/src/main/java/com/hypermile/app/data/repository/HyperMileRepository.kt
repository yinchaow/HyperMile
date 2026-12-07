package com.hypermile.app.data.repository

import androidx.room.withTransaction
import com.hypermile.app.data.local.ChargeType
import com.hypermile.app.data.local.ChargingLocationEntity
import com.hypermile.app.data.local.ChargingRecordEntity
import com.hypermile.app.data.local.HyperMileDatabase
import com.hypermile.app.data.local.VehicleEntity
import com.hypermile.app.data.preferences.AppSettings
import com.hypermile.app.data.preferences.SettingsStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlin.math.roundToLong

class HyperMileRepository(
    private val database: HyperMileDatabase,
    private val settingsStore: SettingsStore
) {
    private val vehicleDao = database.vehicleDao()
    private val locationDao = database.locationDao()
    private val recordDao = database.recordDao()

    val settingsFlow: StateFlow<AppSettings> = settingsStore.settings
    val vehiclesFlow: Flow<List<VehicleEntity>> = vehicleDao.observeAll()
    val locationsFlow: Flow<List<ChargingLocationEntity>> = locationDao.observeAll()

    fun observeRecords(vehicleId: Long): Flow<List<ChargingRecordEntity>> =
        recordDao.observeByVehicle(vehicleId)

    fun currentSettings(): AppSettings = settingsStore.current

    fun updateSettings(transform: (AppSettings) -> AppSettings): AppSettings =
        settingsStore.update(transform)

    suspend fun ensureDefaultVehicle(): VehicleEntity {
        val existing = vehicleDao.getAll()
        if (existing.isEmpty()) {
            val defaultId = vehicleDao.insert(
                VehicleEntity(
                    name = "Model Y",
                    model = "Tesla Model Y"
                )
            )
            settingsStore.update { it.copy(activeVehicleId = defaultId) }
            return VehicleEntity(id = defaultId, name = "Model Y", model = "Tesla Model Y")
        }
        val activeId = settingsStore.current.activeVehicleId
        val active = existing.firstOrNull { it.id == activeId } ?: existing.first().also { first ->
            settingsStore.update { it.copy(activeVehicleId = first.id) }
        }
        return active
    }

    suspend fun getRecordById(id: Long): ChargingRecordEntity? = recordDao.getById(id)

    suspend fun getLatestFullChargeEpochDay(vehicleId: Long): Long? =
        recordDao.getLatestFullChargeEpochDay(vehicleId)

    suspend fun saveChargingRecord(record: ChargingRecordEntity): Long {
        return database.withTransaction {
            val normalizedRecord = normalizeRecord(record)
            if (normalizedRecord.id == 0L) {
                recordDao.insert(normalizedRecord)
            } else {
                recordDao.update(normalizedRecord)
                normalizedRecord.id
            }
        }
    }

    suspend fun deleteChargingRecord(record: ChargingRecordEntity) {
        recordDao.delete(record)
    }

    private suspend fun normalizeRecord(record: ChargingRecordEntity): ChargingRecordEntity {
        val cleanNote = record.note?.trim()?.ifBlank { null }
        val cleanRange = if (record.isFullCharge) record.rangeAfterChargeKm else null
        return when (record.chargeType) {
            ChargeType.HOME -> {
                val energy = record.energyKwh ?: 0.0
                val unitPrice = record.unitPrice ?: settingsStore.current.defaultHomeUnitPrice
                val fee = roundCurrency(energy * unitPrice)
                record.copy(
                    energyKwh = energy,
                    unitPrice = unitPrice,
                    chargingFee = fee,
                    parkingFee = 0.0,
                    locationName = null,
                    rangeAfterChargeKm = cleanRange,
                    note = cleanNote
                )
            }

            ChargeType.PUBLIC -> {
                val rawLocation = record.locationName?.trim().orEmpty()
                val canonicalLocation = if (rawLocation.isNotEmpty()) {
                    resolveAndTouchLocation(rawLocation)
                } else {
                    null
                }
                record.copy(
                    unitPrice = null,
                    chargingFee = roundCurrency(record.chargingFee),
                    parkingFee = roundCurrency(record.parkingFee.coerceAtLeast(0.0)),
                    locationName = canonicalLocation,
                    rangeAfterChargeKm = cleanRange,
                    note = cleanNote
                )
            }
        }
    }

    private suspend fun resolveAndTouchLocation(rawName: String): String {
        val now = System.currentTimeMillis()
        val existing = locationDao.findByNameIgnoreCase(rawName)
        return if (existing != null) {
            locationDao.update(
                existing.copy(
                    usageCount = existing.usageCount + 1,
                    lastUsedAt = now
                )
            )
            existing.name
        } else {
            locationDao.insert(
                ChargingLocationEntity(
                    name = rawName,
                    usageCount = 1,
                    lastUsedAt = now
                )
            )
            rawName
        }
    }

    suspend fun addLocationPreset(rawName: String): Boolean {
        val trimmed = rawName.trim()
        if (trimmed.isEmpty()) return false
        val existing = locationDao.findByNameIgnoreCase(trimmed)
        if (existing != null) return false
        locationDao.insert(
            ChargingLocationEntity(
                name = trimmed,
                usageCount = 0,
                lastUsedAt = System.currentTimeMillis()
            )
        )
        return true
    }

    /**
     * Renames a location preset and atomically updates all historical charging records.
     * If another location with the target name already exists, merges them cleanly.
     */
    suspend fun renameOrMergeLocation(locationId: Long, newRawName: String): Boolean {
        val newName = newRawName.trim()
        if (newName.isEmpty()) return false
        return database.withTransaction {
            val source = locationDao.getById(locationId) ?: return@withTransaction false
            if (source.name == newName) return@withTransaction true

            val existingTarget = locationDao.findByNameIgnoreCase(newName)
            if (existingTarget != null && existingTarget.id != source.id) {
                recordDao.renameLocationReferences(source.name, existingTarget.name)
                locationDao.update(
                    existingTarget.copy(
                        usageCount = existingTarget.usageCount + source.usageCount,
                        lastUsedAt = maxOf(existingTarget.lastUsedAt, source.lastUsedAt)
                    )
                )
                locationDao.delete(source)
            } else {
                recordDao.renameLocationReferences(source.name, newName)
                locationDao.update(source.copy(name = newName))
            }
            true
        }
    }

    suspend fun deleteLocationPreset(location: ChargingLocationEntity) {
        locationDao.delete(location)
    }

    suspend fun addVehicle(name: String, model: String = ""): Long? {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return null
        return vehicleDao.insert(
            VehicleEntity(
                name = trimmed,
                model = model.trim()
            )
        )
    }

    suspend fun renameVehicle(vehicle: VehicleEntity, newName: String, newModel: String = vehicle.model): Boolean {
        val trimmed = newName.trim()
        if (trimmed.isEmpty()) return false
        vehicleDao.update(vehicle.copy(name = trimmed, model = newModel.trim()))
        return true
    }

    suspend fun switchActiveVehicle(vehicleId: Long) {
        if (vehicleDao.getById(vehicleId) != null) {
            settingsStore.update { it.copy(activeVehicleId = vehicleId) }
        }
    }

    suspend fun deleteVehicle(vehicle: VehicleEntity): Boolean {
        val all = vehicleDao.getAll()
        if (all.size <= 1) return false
        vehicleDao.delete(vehicle)
        if (settingsStore.current.activeVehicleId == vehicle.id) {
            val next = all.first { it.id != vehicle.id }
            settingsStore.update { it.copy(activeVehicleId = next.id) }
        }
        return true
    }

    suspend fun getSnapshotForBackup(): BackupSnapshot {
        val vehicles = vehicleDao.getAll()
        val locations = locationDao.getAll()
        val records = recordDao.getAll()
        return BackupSnapshot(
            settings = settingsStore.current,
            vehicles = vehicles,
            locations = locations,
            records = records
        )
    }

    suspend fun restoreFromSnapshot(snapshot: BackupSnapshot) {
        database.withTransaction {
            recordDao.deleteAll()
            locationDao.deleteAll()
            vehicleDao.deleteAll()

            val vehiclesToInsert = snapshot.vehicles.ifEmpty {
                listOf(VehicleEntity(id = 1L, name = "Model Y", model = "Tesla Model Y"))
            }
            vehicleDao.insertAll(vehiclesToInsert)
            if (snapshot.locations.isNotEmpty()) {
                locationDao.insertAll(snapshot.locations)
            }
            if (snapshot.records.isNotEmpty()) {
                val validVehicleIds = vehiclesToInsert.map { it.id }.toSet()
                val fallbackVehicleId = vehiclesToInsert.first().id
                val sanitizedRecords = snapshot.records.map { r ->
                    if (r.vehicleId in validVehicleIds) r else r.copy(vehicleId = fallbackVehicleId)
                }
                recordDao.insertAll(sanitizedRecords)
            }

            val restoredActiveId = vehiclesToInsert
                .firstOrNull { it.id == snapshot.settings.activeVehicleId }?.id
                ?: vehiclesToInsert.first().id

            settingsStore.save(
                snapshot.settings.copy(
                    activeVehicleId = restoredActiveId,
                    fullChargeCycleDays = snapshot.settings.fullChargeCycleDays.coerceIn(1, 30),
                    reminderWarnDay = snapshot.settings.reminderWarnDay.coerceIn(1, 30),
                    reminderHour = snapshot.settings.reminderHour.coerceIn(0, 23),
                    reminderMinute = snapshot.settings.reminderMinute.coerceIn(0, 59)
                )
            )
        }
    }

    companion object {
        fun roundCurrency(value: Double): Double = (value * 100.0).roundToLong() / 100.0
    }
}

data class BackupSnapshot(
    val settings: AppSettings,
    val vehicles: List<VehicleEntity>,
    val locations: List<ChargingLocationEntity>,
    val records: List<ChargingRecordEntity>
)
