package com.hypermile.app.domain

import com.hypermile.app.data.local.ChargeType
import com.hypermile.app.data.local.ChargingRecordEntity
import java.time.LocalDate
import java.time.YearMonth

enum class StatsPeriod(val label: String) {
    ALL("全部"),
    THIS_YEAR("今年"),
    LAST_30_DAYS("近30天")
}

data class RangeTrendPoint(
    val epochDay: Long,
    val rangeKm: Int
)

data class MonthlyCostPoint(
    val yearMonth: YearMonth,
    val label: String,
    val homeChargingFee: Double,
    val publicChargingFee: Double,
    val parkingFee: Double
) {
    val totalFee: Double
        get() = homeChargingFee + publicChargingFee + parkingFee
}

data class YearlyCostPoint(
    val year: Int,
    val label: String,
    val homeChargingFee: Double,
    val publicChargingFee: Double,
    val parkingFee: Double
) {
    val totalFee: Double
        get() = homeChargingFee + publicChargingFee + parkingFee
}

data class LocationStat(
    val locationName: String,
    val count: Int,
    val chargingFee: Double,
    val parkingFee: Double,
    val totalFee: Double,
    val totalEnergyKwh: Double?
)

data class ChargingStatistics(
    val period: StatsPeriod,
    val totalSessions: Int,
    val homeSessions: Int,
    val publicSessions: Int,
    val fullChargeSessions: Int,
    val totalChargingFee: Double,
    val totalParkingFee: Double,
    val totalFee: Double,
    val homeTotalFee: Double,
    val publicTotalFee: Double,
    val totalRecordedEnergyKwh: Double,
    val avgPricePerKwh: Double?,
    val homeAvgPricePerKwh: Double?,
    val publicAvgPricePerKwh: Double?,
    // Odometer checkpoint metrics
    val odometerCheckpointCount: Int,
    val latestOdometerKm: Int?,
    val trackedDistanceKm: Int?,
    val chargingCostPerKm: Double?,
    val totalCostPerKm: Double?,
    val chargingCostPer100Km: Double?,
    val totalCostPer100Km: Double?,
    val kwhPer100Km: Double?,
    val energyConsumptionCoveredKm: Int,
    val avgDailyKm: Double?,
    val avgMonthlyKm: Double?,
    val avgDaysBetweenCharges: Double?,
    // Visual series
    val rangeTrend: List<RangeTrendPoint>,
    val latestFullRangeKm: Int?,
    val avgFullRangeKm: Double?,
    val minFullRangeKm: Int?,
    val maxFullRangeKm: Int?,
    val rangeDeltaFromFirstKm: Int?,
    val monthlyCosts: List<MonthlyCostPoint>,
    val yearlyCosts: List<YearlyCostPoint> = emptyList(),
    val locationStats: List<LocationStat>
)

object StatisticsCalculator {
    fun calculate(
        allRecords: List<ChargingRecordEntity>,
        period: StatsPeriod,
        today: LocalDate = LocalDate.now()
    ): ChargingStatistics {
        val filtered = filterByPeriod(allRecords, period, today)
        val chronological = filtered.sortedWith(
            compareBy<ChargingRecordEntity> { it.chargeDateEpochDay }.thenBy { it.id }
        )

        val homeRecords = chronological.filter { it.chargeType == ChargeType.HOME }
        val publicRecords = chronological.filter { it.chargeType == ChargeType.PUBLIC }
        val fullRecords = chronological.filter { it.isFullCharge }

        val totalChargingFee = chronological.sumOf { it.chargingFee }
        val totalParkingFee = chronological.sumOf { it.parkingFee }
        val totalFee = totalChargingFee + totalParkingFee
        val homeTotalFee = homeRecords.sumOf { it.totalFee }
        val publicTotalFee = publicRecords.sumOf { it.totalFee }

        val recordsWithEnergy = chronological.filter { (it.energyKwh ?: 0.0) > 0.0 }
        val totalRecordedEnergyKwh = recordsWithEnergy.sumOf { it.energyKwh ?: 0.0 }
        val avgPricePerKwh = if (totalRecordedEnergyKwh > 0.0) {
            recordsWithEnergy.sumOf { it.chargingFee } / totalRecordedEnergyKwh
        } else null

        val homeWithEnergy = homeRecords.filter { (it.energyKwh ?: 0.0) > 0.0 }
        val homeEnergySum = homeWithEnergy.sumOf { it.energyKwh ?: 0.0 }
        val homeAvgPricePerKwh = if (homeEnergySum > 0.0) {
            homeWithEnergy.sumOf { it.chargingFee } / homeEnergySum
        } else null

        val publicWithEnergy = publicRecords.filter { (it.energyKwh ?: 0.0) > 0.0 }
        val publicEnergySum = publicWithEnergy.sumOf { it.energyKwh ?: 0.0 }
        val publicAvgPricePerKwh = if (publicEnergySum > 0.0) {
            publicWithEnergy.sumOf { it.chargingFee } / publicEnergySum
        } else null

        // Odometer checkpoint interval accounting
        val indexedCheckpoints = chronological
            .withIndex()
            .filter { it.value.odometerKm != null }

        val latestOdometerKm = indexedCheckpoints.lastOrNull()?.value?.odometerKm
        var trackedDistanceKm: Int? = null
        var chargingCostPerKm: Double? = null
        var totalCostPerKm: Double? = null
        var chargingCostPer100Km: Double? = null
        var totalCostPer100Km: Double? = null
        var kwhPer100Km: Double? = null
        var energyConsumptionCoveredKm = 0
        var avgDailyKm: Double? = null
        var avgMonthlyKm: Double? = null

        if (indexedCheckpoints.size >= 2) {
            val firstCp = indexedCheckpoints.first()
            val lastCp = indexedCheckpoints.last()
            val firstOdo = firstCp.value.odometerKm!!
            val lastOdo = lastCp.value.odometerKm!!
            val distance = lastOdo - firstOdo

            if (distance > 0) {
                trackedDistanceKm = distance
                // Interval (firstCp, lastCp]: records strictly after first checkpoint up to and including last checkpoint
                val intervalRecords = chronological.subList(firstCp.index + 1, lastCp.index + 1)
                val intervalChargingFee = intervalRecords.sumOf { it.chargingFee }
                val intervalTotalFee = intervalRecords.sumOf { it.totalFee }

                chargingCostPerKm = intervalChargingFee / distance
                totalCostPerKm = intervalTotalFee / distance
                chargingCostPer100Km = chargingCostPerKm * 100.0
                totalCostPer100Km = totalCostPerKm * 100.0

                val daysSpan = lastCp.value.chargeDateEpochDay - firstCp.value.chargeDateEpochDay
                if (daysSpan > 0) {
                    avgDailyKm = distance.toDouble() / daysSpan.toDouble()
                    avgMonthlyKm = avgDailyKm * 30.0
                }
            }

            // For kWh/100km, aggregate only adjacent checkpoint intervals where EVERY record has energyKwh > 0
            var completeDistance = 0
            var completeEnergy = 0.0
            for (i in 1 until indexedCheckpoints.size) {
                val prev = indexedCheckpoints[i - 1]
                val curr = indexedCheckpoints[i]
                val deltaKm = curr.value.odometerKm!! - prev.value.odometerKm!!
                if (deltaKm <= 0) continue

                val slice = chronological.subList(prev.index + 1, curr.index + 1)
                if (slice.isNotEmpty() && slice.all { (it.energyKwh ?: 0.0) > 0.0 }) {
                    completeDistance += deltaKm
                    completeEnergy += slice.sumOf { it.energyKwh!! }
                }
            }
            if (completeDistance > 0 && completeEnergy > 0.0) {
                energyConsumptionCoveredKm = completeDistance
                kwhPer100Km = (completeEnergy / completeDistance) * 100.0
            }
        }

        // Average charging interval (days)
        val avgDaysBetweenCharges = if (chronological.size >= 2) {
            val totalSpanDays = chronological.last().chargeDateEpochDay - chronological.first().chargeDateEpochDay
            if (totalSpanDays > 0) {
                totalSpanDays.toDouble() / (chronological.size - 1).toDouble()
            } else {
                0.0
            }
        } else null

        // Full-charge range trend
        val rangeTrend = fullRecords
            .mapNotNull { r ->
                r.rangeAfterChargeKm?.takeIf { it > 0 }?.let { km ->
                    RangeTrendPoint(epochDay = r.chargeDateEpochDay, rangeKm = km)
                }
            }
        val latestFullRangeKm = rangeTrend.lastOrNull()?.rangeKm
        val avgFullRangeKm = if (rangeTrend.isNotEmpty()) {
            rangeTrend.map { it.rangeKm }.average()
        } else null
        val minFullRangeKm = rangeTrend.minOfOrNull { it.rangeKm }
        val maxFullRangeKm = rangeTrend.maxOfOrNull { it.rangeKm }
        val rangeDeltaFromFirstKm = if (rangeTrend.size >= 2) {
            rangeTrend.last().rangeKm - rangeTrend.first().rangeKm
        } else null

        // Monthly stacked bar series
        val monthlyCosts = chronological
            .groupBy { YearMonth.from(LocalDate.ofEpochDay(it.chargeDateEpochDay)) }
            .toSortedMap()
            .map { (ym, list) ->
                val homeFee = list.filter { it.chargeType == ChargeType.HOME }.sumOf { it.chargingFee }
                val pubFee = list.filter { it.chargeType == ChargeType.PUBLIC }.sumOf { it.chargingFee }
                val parkFee = list.sumOf { it.parkingFee }
                val label = if (ym.year == today.year) {
                    "${ym.monthValue}月"
                } else {
                    "${ym.year % 100}/${ym.monthValue}"
                }
                MonthlyCostPoint(
                    yearMonth = ym,
                    label = label,
                    homeChargingFee = homeFee,
                    publicChargingFee = pubFee,
                    parkingFee = parkFee
                )
            }

        // Yearly stacked bar series across ALL historical records so multi-year comparison works in any period
        val yearlyCosts = allRecords
            .groupBy { LocalDate.ofEpochDay(it.chargeDateEpochDay).year }
            .toSortedMap()
            .map { (year, list) ->
                val homeFee = list.filter { it.chargeType == ChargeType.HOME }.sumOf { it.chargingFee }
                val pubFee = list.filter { it.chargeType == ChargeType.PUBLIC }.sumOf { it.chargingFee }
                val parkFee = list.sumOf { it.parkingFee }
                YearlyCostPoint(
                    year = year,
                    label = "${year}年",
                    homeChargingFee = homeFee,
                    publicChargingFee = pubFee,
                    parkingFee = parkFee
                )
            }

        // Public charging locations ranking
        val locationStats = publicRecords
            .groupBy { it.locationName?.takeIf { name -> name.isNotBlank() } ?: "未填写地点" }
            .map { (name, list) ->
                val cFee = list.sumOf { it.chargingFee }
                val pFee = list.sumOf { it.parkingFee }
                val energyList = list.mapNotNull { it.energyKwh?.takeIf { e -> e > 0.0 } }
                LocationStat(
                    locationName = name,
                    count = list.size,
                    chargingFee = cFee,
                    parkingFee = pFee,
                    totalFee = cFee + pFee,
                    totalEnergyKwh = if (energyList.isNotEmpty()) energyList.sum() else null
                )
            }
            .sortedWith(compareByDescending<LocationStat> { it.totalFee }.thenByDescending { it.count })

        return ChargingStatistics(
            period = period,
            totalSessions = chronological.size,
            homeSessions = homeRecords.size,
            publicSessions = publicRecords.size,
            fullChargeSessions = fullRecords.size,
            totalChargingFee = totalChargingFee,
            totalParkingFee = totalParkingFee,
            totalFee = totalFee,
            homeTotalFee = homeTotalFee,
            publicTotalFee = publicTotalFee,
            totalRecordedEnergyKwh = totalRecordedEnergyKwh,
            avgPricePerKwh = avgPricePerKwh,
            homeAvgPricePerKwh = homeAvgPricePerKwh,
            publicAvgPricePerKwh = publicAvgPricePerKwh,
            odometerCheckpointCount = indexedCheckpoints.size,
            latestOdometerKm = latestOdometerKm,
            trackedDistanceKm = trackedDistanceKm,
            chargingCostPerKm = chargingCostPerKm,
            totalCostPerKm = totalCostPerKm,
            chargingCostPer100Km = chargingCostPer100Km,
            totalCostPer100Km = totalCostPer100Km,
            kwhPer100Km = kwhPer100Km,
            energyConsumptionCoveredKm = energyConsumptionCoveredKm,
            avgDailyKm = avgDailyKm,
            avgMonthlyKm = avgMonthlyKm,
            avgDaysBetweenCharges = avgDaysBetweenCharges,
            rangeTrend = rangeTrend,
            latestFullRangeKm = latestFullRangeKm,
            avgFullRangeKm = avgFullRangeKm,
            minFullRangeKm = minFullRangeKm,
            maxFullRangeKm = maxFullRangeKm,
            rangeDeltaFromFirstKm = rangeDeltaFromFirstKm,
            monthlyCosts = monthlyCosts,
            yearlyCosts = yearlyCosts,
            locationStats = locationStats
        )
    }

    private fun filterByPeriod(
        records: List<ChargingRecordEntity>,
        period: StatsPeriod,
        today: LocalDate
    ): List<ChargingRecordEntity> {
        return when (period) {
            StatsPeriod.ALL -> records
            StatsPeriod.THIS_YEAR -> {
                val startOfYear = LocalDate.of(today.year, 1, 1).toEpochDay()
                records.filter { it.chargeDateEpochDay >= startOfYear }
            }

            StatsPeriod.LAST_30_DAYS -> {
                val cutoff = today.minusDays(29).toEpochDay()
                records.filter { it.chargeDateEpochDay >= cutoff }
            }
        }
    }
}
