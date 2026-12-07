package com.hypermile.app.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface VehicleDao {
    @Query("SELECT * FROM vehicles ORDER BY id ASC")
    fun observeAll(): Flow<List<VehicleEntity>>

    @Query("SELECT * FROM vehicles ORDER BY id ASC")
    suspend fun getAll(): List<VehicleEntity>

    @Query("SELECT * FROM vehicles WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): VehicleEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(vehicle: VehicleEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(vehicles: List<VehicleEntity>)

    @Update
    suspend fun update(vehicle: VehicleEntity)

    @Delete
    suspend fun delete(vehicle: VehicleEntity)

    @Query("DELETE FROM vehicles")
    suspend fun deleteAll()
}

@Dao
interface ChargingLocationDao {
    @Query("SELECT * FROM charging_locations ORDER BY usageCount DESC, lastUsedAt DESC, name ASC")
    fun observeAll(): Flow<List<ChargingLocationEntity>>

    @Query("SELECT * FROM charging_locations ORDER BY usageCount DESC, lastUsedAt DESC, name ASC")
    suspend fun getAll(): List<ChargingLocationEntity>

    @Query("SELECT * FROM charging_locations WHERE LOWER(name) = LOWER(:name) LIMIT 1")
    suspend fun findByNameIgnoreCase(name: String): ChargingLocationEntity?

    @Query("SELECT * FROM charging_locations WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): ChargingLocationEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(location: ChargingLocationEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(locations: List<ChargingLocationEntity>)

    @Update
    suspend fun update(location: ChargingLocationEntity)

    @Delete
    suspend fun delete(location: ChargingLocationEntity)

    @Query("DELETE FROM charging_locations")
    suspend fun deleteAll()
}

@Dao
interface ChargingRecordDao {
    @Query(
        "SELECT * FROM charging_records WHERE vehicleId = :vehicleId " +
            "ORDER BY chargeDateEpochDay DESC, id DESC"
    )
    fun observeByVehicle(vehicleId: Long): Flow<List<ChargingRecordEntity>>

    @Query("SELECT * FROM charging_records ORDER BY chargeDateEpochDay ASC, id ASC")
    suspend fun getAll(): List<ChargingRecordEntity>

    @Query("SELECT * FROM charging_records WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): ChargingRecordEntity?

    @Query(
        "SELECT MAX(chargeDateEpochDay) FROM charging_records " +
            "WHERE vehicleId = :vehicleId AND isFullCharge = 1"
    )
    suspend fun getLatestFullChargeEpochDay(vehicleId: Long): Long?

    @Query(
        "SELECT COUNT(*) FROM charging_records WHERE locationName = :locationName"
    )
    suspend fun countByLocationName(locationName: String): Int

    @Query(
        "UPDATE charging_records SET locationName = :newName WHERE locationName = :oldName"
    )
    suspend fun renameLocationReferences(oldName: String, newName: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: ChargingRecordEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(records: List<ChargingRecordEntity>)

    @Update
    suspend fun update(record: ChargingRecordEntity)

    @Delete
    suspend fun delete(record: ChargingRecordEntity)

    @Query("DELETE FROM charging_records")
    suspend fun deleteAll()
}
