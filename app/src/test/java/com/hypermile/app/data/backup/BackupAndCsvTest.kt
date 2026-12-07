package com.hypermile.app.data.backup

import com.hypermile.app.data.local.ChargeType
import com.hypermile.app.data.local.ChargingLocationEntity
import com.hypermile.app.data.local.ChargingRecordEntity
import com.hypermile.app.data.local.VehicleEntity
import com.hypermile.app.data.preferences.AppSettings
import com.hypermile.app.data.preferences.AppUiStyle
import com.hypermile.app.data.preferences.DefaultChargeDateMode
import com.hypermile.app.data.repository.BackupSnapshot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class BackupAndCsvTest {

    @Test
    fun jsonRoundTrip_preservesVehiclesLocationsRecordsAndSettings() {
        val original = BackupSnapshot(
            settings = AppSettings(
                activeVehicleId = 1L,
                defaultHomeUnitPrice = 0.288,
                defaultChargeDateMode = DefaultChargeDateMode.YESTERDAY,
                uiStyle = AppUiStyle.CLASSIC,
                reminderEnabled = true,
                fullChargeCycleDays = 7,
                reminderWarnDay = 5,
                reminderHour = 20,
                reminderMinute = 30
            ),
            vehicles = listOf(
                VehicleEntity(id = 1L, name = "Model Y", model = "2025 后驱", createdAt = 1000L)
            ),
            locations = listOf(
                ChargingLocationEntity(id = 1L, name = "万象城B2", usageCount = 5, lastUsedAt = 2000L)
            ),
            records = listOf(
                ChargingRecordEntity(
                    id = 10L,
                    vehicleId = 1L,
                    chargeDateEpochDay = LocalDate.of(2026, 12, 1).toEpochDay(),
                    chargeType = ChargeType.PUBLIC,
                    energyKwh = 35.5,
                    unitPrice = null,
                    chargingFee = 42.6,
                    parkingFee = 6.0,
                    locationName = "万象城B2",
                    isFullCharge = true,
                    rangeAfterChargeKm = 434,
                    odometerKm = 12345,
                    note = "快充, 含停车",
                    createdAt = 3000L
                )
            )
        )

        val encoded = BackupSerializer.encode(original, exportedAt = 9999L)
        val decoded = BackupSerializer.decode(encoded)

        assertEquals(original.settings, decoded.settings)
        assertEquals(original.vehicles, decoded.vehicles)
        assertEquals(original.locations, decoded.locations)
        assertEquals(original.records, decoded.records)
    }

    @Test
    fun csvExport_includesUtf8BomAndEscapesCommasAndQuotes() {
        val vehicles = listOf(VehicleEntity(id = 1L, name = "Model Y"))
        val records = listOf(
            ChargingRecordEntity(
                id = 1L,
                vehicleId = 1L,
                chargeDateEpochDay = LocalDate.of(2026, 12, 3).toEpochDay(),
                chargeType = ChargeType.PUBLIC,
                energyKwh = 20.0,
                chargingFee = 25.0,
                parkingFee = 5.0,
                locationName = "万象城,B2",
                isFullCharge = true,
                rangeAfterChargeKm = 433,
                odometerKm = 15000,
                note = "测试\"引号\""
            )
        )

        val csv = CsvExporter.export(records, vehicles)
        assertTrue(csv.startsWith(CsvExporter.UTF8_BOM))
        assertTrue(csv.contains("\"万象城,B2\""))
        assertTrue(csv.contains("\"测试\"\"引号\"\"\""))
        assertTrue(csv.contains("2026-12-03,Model Y,公共桩"))
        assertTrue(csv.contains(",30.00,是,433,15000,"))
    }

    @Test
    fun defaultChargeDateMode_resolvesTodayAndYesterday() {
        val today = LocalDate.of(2026, 12, 5)
        assertEquals(today.toEpochDay(), DefaultChargeDateMode.TODAY.resolveInitialEpochDay(today))
        assertEquals(today.minusDays(1).toEpochDay(), DefaultChargeDateMode.YESTERDAY.resolveInitialEpochDay(today))
    }
}
