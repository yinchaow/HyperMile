package com.hypermile.app.data.backup

import com.hypermile.app.data.local.ChargeType
import com.hypermile.app.data.local.ChargingRecordEntity
import com.hypermile.app.data.local.VehicleEntity
import java.time.LocalDate
import java.util.Locale

object CsvExporter {
    const val UTF8_BOM = "\uFEFF"

    private val HEADERS = listOf(
        "日期",
        "车辆",
        "充电类型",
        "充电地点",
        "电量(kWh)",
        "单价(元/kWh)",
        "充电费用(元)",
        "停车费(元)",
        "合计费用(元)",
        "是否充满",
        "满电续航(km)",
        "总里程(km)",
        "备注"
    )

    fun export(
        records: List<ChargingRecordEntity>,
        vehicles: List<VehicleEntity>
    ): String {
        val vehicleMap = vehicles.associateBy { it.id }
        val sb = StringBuilder()
        sb.append(UTF8_BOM)
        sb.append(HEADERS.joinToString(",") { escapeCsv(it) })
        sb.append("\r\n")

        val sorted = records.sortedWith(
            compareByDescending<ChargingRecordEntity> { it.chargeDateEpochDay }
                .thenByDescending { it.id }
        )

        for (r in sorted) {
            val dateStr = LocalDate.ofEpochDay(r.chargeDateEpochDay).toString()
            val vehicleName = vehicleMap[r.vehicleId]?.name ?: "默认车辆"
            val typeStr = when (r.chargeType) {
                ChargeType.HOME -> "家用桩"
                ChargeType.PUBLIC -> "公共桩"
            }
            val location = when (r.chargeType) {
                ChargeType.HOME -> "家充"
                ChargeType.PUBLIC -> r.locationName.orEmpty()
            }
            val energy = r.energyKwh?.let { formatNumber(it, 2) }.orEmpty()
            val unitPrice = r.unitPrice?.let { formatNumber(it, 4).trimEnd('0').trimEnd('.') }.orEmpty()
            val chargingFee = formatNumber(r.chargingFee, 2)
            val parkingFee = formatNumber(r.parkingFee, 2)
            val totalFee = formatNumber(r.totalFee, 2)
            val fullStr = if (r.isFullCharge) "是" else "否"
            val rangeStr = r.rangeAfterChargeKm?.toString().orEmpty()
            val odoStr = r.odometerKm?.toString().orEmpty()
            val noteStr = r.note.orEmpty()

            val row = listOf(
                dateStr,
                vehicleName,
                typeStr,
                location,
                energy,
                unitPrice,
                chargingFee,
                parkingFee,
                totalFee,
                fullStr,
                rangeStr,
                odoStr,
                noteStr
            )
            sb.append(row.joinToString(",") { escapeCsv(it) })
            sb.append("\r\n")
        }

        return sb.toString()
    }

    internal fun escapeCsv(value: String): String {
        val needsQuote = value.any { it == ',' || it == '"' || it == '\n' || it == '\r' }
        if (!needsQuote) return value
        return "\"" + value.replace("\"", "\"\"") + "\""
    }

    private fun formatNumber(value: Double, decimals: Int): String =
        String.format(Locale.US, "%.${decimals}f", value)
}
