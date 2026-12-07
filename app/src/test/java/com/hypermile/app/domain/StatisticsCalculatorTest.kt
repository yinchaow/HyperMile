package com.hypermile.app.domain

import com.hypermile.app.data.local.ChargeType
import com.hypermile.app.data.local.ChargingRecordEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class StatisticsCalculatorTest {

    private fun day(y: Int, m: Int, d: Int): Long = LocalDate.of(y, m, d).toEpochDay()

    @Test
    fun singleOdometerRecord_gracefullyOmitsDistanceDerivedMetrics() {
        val records = listOf(
            ChargingRecordEntity(
                id = 1,
                vehicleId = 1,
                chargeDateEpochDay = day(2026, 11, 1),
                chargeType = ChargeType.HOME,
                energyKwh = 40.0,
                unitPrice = 0.30,
                chargingFee = 12.0,
                isFullCharge = true,
                rangeAfterChargeKm = 435,
                odometerKm = 10000
            )
        )
        val stats = StatisticsCalculator.calculate(records, StatsPeriod.ALL, LocalDate.of(2026, 12, 1))
        assertEquals(1, stats.odometerCheckpointCount)
        assertEquals(10000, stats.latestOdometerKm)
        assertNull(stats.trackedDistanceKm)
        assertNull(stats.chargingCostPerKm)
        assertNull(stats.kwhPer100Km)
        assertEquals(435, stats.latestFullRangeKm)
    }

    @Test
    fun checkpointIntervals_computeDualCostAndCompleteEnergyConsumptionAccurately() {
        val records = listOf(
            // Checkpoint 1: 10,000 km (prior cost excluded from interval [10000 -> 10800])
            ChargingRecordEntity(
                id = 1,
                vehicleId = 1,
                chargeDateEpochDay = day(2026, 11, 1),
                chargeType = ChargeType.HOME,
                energyKwh = 50.0,
                unitPrice = 0.30,
                chargingFee = 15.0,
                isFullCharge = true,
                rangeAfterChargeKm = 435,
                odometerKm = 10000
            ),
            // Interval 1 (10000 -> 10400, 400km): ALL records have energyKwh -> 30 + 30 = 60 kWh -> 15.0 kWh/100km
            ChargingRecordEntity(
                id = 2,
                vehicleId = 1,
                chargeDateEpochDay = day(2026, 11, 5),
                chargeType = ChargeType.HOME,
                energyKwh = 30.0,
                unitPrice = 0.30,
                chargingFee = 9.0,
                isFullCharge = false
            ),
            ChargingRecordEntity(
                id = 3,
                vehicleId = 1,
                chargeDateEpochDay = day(2026, 11, 9),
                chargeType = ChargeType.PUBLIC,
                energyKwh = 30.0,
                chargingFee = 36.0,
                parkingFee = 5.0,
                locationName = "万象城B2",
                isFullCharge = true,
                rangeAfterChargeKm = 432,
                odometerKm = 10400
            ),
            // Interval 2 (10400 -> 10800, 400km): Public charge missing energyKwh -> excluded from kWh/100km!
            ChargingRecordEntity(
                id = 4,
                vehicleId = 1,
                chargeDateEpochDay = day(2026, 11, 17),
                chargeType = ChargeType.PUBLIC,
                energyKwh = null,
                chargingFee = 45.0,
                parkingFee = 10.0,
                locationName = "万象城B2",
                isFullCharge = true,
                rangeAfterChargeKm = 430,
                odometerKm = 10800
            )
        )

        val stats = StatisticsCalculator.calculate(records, StatsPeriod.ALL, LocalDate.of(2026, 12, 1))

        // Distance = 10800 - 10000 = 800 km over 16 days
        assertEquals(800, stats.trackedDistanceKm)
        // Interval (cp1, cp3] chargingFee = 9 + 36 + 45 = 90.0 -> 0.1125 / km
        assertEquals(0.1125, stats.chargingCostPerKm!!, 1e-6)
        assertEquals(11.25, stats.chargingCostPer100Km!!, 1e-6)
        // Interval (cp1, cp3] totalFee = 9 + 41 + 55 = 105.0 -> 0.13125 / km
        assertEquals(0.13125, stats.totalCostPerKm!!, 1e-6)
        assertEquals(13.125, stats.totalCostPer100Km!!, 1e-6)

        // Complete-energy interval covers only 400 km (interval 1): 60 kWh / 400 km * 100 = 15.0 kWh/100km
        assertEquals(400, stats.energyConsumptionCoveredKm)
        assertEquals(15.0, stats.kwhPer100Km!!, 1e-6)

        // Avg daily km = 800 / 16 = 50 km/day
        assertEquals(50.0, stats.avgDailyKm!!, 1e-6)
        assertEquals(1500.0, stats.avgMonthlyKm!!, 1e-6)

        // Range trend
        assertEquals(3, stats.rangeTrend.size)
        assertEquals(430, stats.latestFullRangeKm)
        assertEquals(-5, stats.rangeDeltaFromFirstKm)

        // Location ranking
        assertEquals(1, stats.locationStats.size)
        val loc = stats.locationStats.first()
        assertEquals("万象城B2", loc.locationName)
        assertEquals(2, loc.count)
        assertEquals(81.0, loc.chargingFee, 1e-6)
        assertEquals(15.0, loc.parkingFee, 1e-6)
        assertEquals(96.0, loc.totalFee, 1e-6)
    }

    @Test
    fun periodFiltering_filtersLast30DaysCorrectly() {
        val today = LocalDate.of(2026, 12, 3)
        val records = listOf(
            ChargingRecordEntity(
                id = 1,
                vehicleId = 1,
                chargeDateEpochDay = today.minusDays(45).toEpochDay(),
                chargeType = ChargeType.HOME,
                energyKwh = 40.0,
                unitPrice = 0.3,
                chargingFee = 12.0
            ),
            ChargingRecordEntity(
                id = 2,
                vehicleId = 1,
                chargeDateEpochDay = today.minusDays(5).toEpochDay(),
                chargeType = ChargeType.HOME,
                energyKwh = 30.0,
                unitPrice = 0.3,
                chargingFee = 9.0
            )
        )

        val stats30 = StatisticsCalculator.calculate(records, StatsPeriod.LAST_30_DAYS, today)
        assertEquals(1, stats30.totalSessions)
        assertEquals(9.0, stats30.totalFee, 1e-6)
    }

    @Test
    fun yearlyCosts_aggregatesAllHistoricalYearsRegardlessOfPeriod() {
        val today = LocalDate.of(2026, 12, 7)
        val records = listOf(
            ChargingRecordEntity(
                id = 1,
                vehicleId = 1,
                chargeDateEpochDay = LocalDate.of(2025, 8, 10).toEpochDay(),
                chargeType = ChargeType.HOME,
                chargingFee = 30.0
            ),
            ChargingRecordEntity(
                id = 2,
                vehicleId = 1,
                chargeDateEpochDay = LocalDate.of(2026, 12, 1).toEpochDay(),
                chargeType = ChargeType.PUBLIC,
                chargingFee = 40.0,
                parkingFee = 6.0
            )
        )

        val stats30 = StatisticsCalculator.calculate(records, StatsPeriod.LAST_30_DAYS, today)
        assertEquals(2, stats30.yearlyCosts.size)
        assertEquals("2025年", stats30.yearlyCosts[0].label)
        assertEquals(30.0, stats30.yearlyCosts[0].totalFee, 1e-6)
        assertEquals("2026年", stats30.yearlyCosts[1].label)
        assertEquals(46.0, stats30.yearlyCosts[1].totalFee, 1e-6)
    }
}
