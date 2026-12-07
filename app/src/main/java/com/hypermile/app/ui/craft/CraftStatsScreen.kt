package com.hypermile.app.ui.craft

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hypermile.app.domain.ChargingStatistics
import com.hypermile.app.domain.LocationStat
import com.hypermile.app.domain.MonthlyCostPoint
import com.hypermile.app.domain.RangeTrendPoint
import com.hypermile.app.domain.StatsPeriod
import com.hypermile.app.domain.YearlyCostPoint
import com.hypermile.app.ui.common.Formatters
import com.hypermile.app.ui.theme.LocalAppDarkTheme
import com.hypermile.app.ui.theme.LocalAppPalette
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.abs
import kotlin.math.max

@Composable
fun CraftStatsScreen(
    stats: ChargingStatistics,
    selectedPeriod: StatsPeriod,
    onSelectPeriod: (StatsPeriod) -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dark = LocalAppDarkTheme.current
    val p = LocalAppPalette.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(p.background)
    ) {
        CraftTopBar(
            title = "费用与电耗统计",
            actionLabel = "+ 记一笔",
            onActionClick = onAddClick
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "periods") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatsPeriod.entries.forEach { period ->
                        CraftFilterTab(
                            label = period.label,
                            selected = selectedPeriod == period,
                            onClick = { onSelectPeriod(period) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            if (stats.totalSessions == 0) {
                item(key = "empty") {
                    CraftPanel(padding = 24.dp) {
                        Text(
                            text = "当前时间范围内暂无数据",
                            fontSize = 15.sp,
                            fontWeight = if (dark) FontWeight.Medium else FontWeight.Normal,
                            color = p.textPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "记录充电费用、满电续航与总里程后，这里将自动呈现成本、电耗与续航曲线。",
                            fontSize = 12.5.sp,
                            color = p.textSecondary
                        )
                    }
                }
                return@LazyColumn
            }

            item(key = "spending") {
                CraftSpendingSection(stats = stats, dark = dark)
            }

            item(key = "efficiency") {
                CraftEfficiencySection(stats = stats, dark = dark)
            }

            item(key = "range_trend") {
                CraftRangeTrendSection(stats = stats, dark = dark)
            }

            if (stats.monthlyCosts.isNotEmpty() || stats.yearlyCosts.isNotEmpty()) {
                item(key = "cost_trend") {
                    CraftCostTrendBarSection(
                        monthlySeries = stats.monthlyCosts,
                        yearlySeries = stats.yearlyCosts,
                        dark = dark
                    )
                }
            }

            if (stats.locationStats.isNotEmpty()) {
                item(key = "locations") {
                    CraftLocationRankingSection(locations = stats.locationStats, dark = dark)
                }
            }
        }
    }
}

@Composable
private fun CraftSpendingSection(stats: ChargingStatistics, dark: Boolean) {
    val p = LocalAppPalette.current
    val total = stats.totalFee.coerceAtLeast(0.01)
    val homeRatio = (stats.homeTotalFee / total).toFloat().coerceIn(0f, 1f)
    val pubChargeRatio = ((stats.publicTotalFee - stats.totalParkingFee).coerceAtLeast(0.0) / total).toFloat().coerceIn(0f, 1f)
    val parkRatio = (stats.totalParkingFee / total).toFloat().coerceIn(0f, 1f)

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (!dark) {
            val secondClause = stats.totalCostPerKm?.let {
                "，折合每公里 ¥${Formatters.formatDecimal(it, 3)}。"
            } ?: "，共记录 ${stats.totalSessions} 次充电。"

            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = CraftPalette.rampInk)) {
                        append("${Formatters.formatMoney(stats.totalFee)} 总支出")
                    }
                    withStyle(SpanStyle(color = CraftPalette.rampMuted)) {
                        append(secondClause)
                    }
                },
                fontSize = 23.sp,
                fontWeight = FontWeight.Normal,
                lineHeight = 30.sp,
                letterSpacing = (-0.5).sp,
                style = TextStyle(fontFeatureSettings = "tnum")
            )
        }

        CraftPanel(padding = 16.dp) {
            if (dark) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "总支出", fontSize = 12.sp, color = CraftPalette.linMuted)
                    CraftBadge(text = "${stats.totalSessions} 次  ${stats.fullChargeSessions} 次充满")
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = Formatters.formatMoney(stats.totalFee),
                    fontSize = 34.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CraftPalette.linInk,
                    letterSpacing = (-1.0).sp,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "充电费 ${Formatters.formatMoney(stats.totalChargingFee)}   停车费 ${Formatters.formatMoney(stats.totalParkingFee)}",
                    fontSize = 12.sp,
                    color = CraftPalette.linMuted,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
                Spacer(modifier = Modifier.height(12.dp))
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "支出结构", fontSize = 12.sp, color = CraftPalette.rampMuted)
                    Text(
                        text = "${stats.totalSessions} 次  充电量 ${Formatters.formatDecimal(stats.totalRecordedEnergyKwh, 1)} kWh",
                        fontSize = 12.sp,
                        color = CraftPalette.rampMuted,
                        style = TextStyle(fontFeatureSettings = "tnum")
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(if (dark) 3.dp else 2.dp))
                    .background(if (dark) CraftPalette.linS3 else CraftPalette.rampBorder),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                if (homeRatio > 0f) {
                    Box(modifier = Modifier.weight(homeRatio).height(8.dp).background(p.homeAccent))
                }
                if (pubChargeRatio > 0f) {
                    Box(modifier = Modifier.weight(pubChargeRatio).height(8.dp).background(p.publicAccent))
                }
                if (parkRatio > 0f) {
                    Box(modifier = Modifier.weight(parkRatio).height(8.dp).background(p.parkingAccent))
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                CraftLegendDot(p.homeAccent, "家充 ${Formatters.formatMoney(stats.homeTotalFee)}")
                CraftLegendDot(p.publicAccent, "公充 ${Formatters.formatMoney((stats.publicTotalFee - stats.totalParkingFee).coerceAtLeast(0.0))}")
                if (stats.totalParkingFee > 0.0) {
                    CraftLegendDot(p.parkingAccent, "停车费 ${Formatters.formatMoney(stats.totalParkingFee)}")
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(thickness = 1.dp, color = p.hairline)
            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                CraftSmallMetric("已记电量", "${Formatters.formatDecimal(stats.totalRecordedEnergyKwh, 1)} kWh", dark, Modifier.weight(1f))
                CraftSmallMetric("综合度电价", stats.avgPricePerKwh?.let { "¥${Formatters.formatDecimal(it, 2)}" } ?: "--", dark, Modifier.weight(1f))
                CraftSmallMetric(
                    "家充 / 公充",
                    "${stats.homeAvgPricePerKwh?.let { Formatters.formatDecimal(it, 2) } ?: "--"} / ${stats.publicAvgPricePerKwh?.let { Formatters.formatDecimal(it, 2) } ?: "--"}",
                    dark,
                    Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun CraftEfficiencySection(stats: ChargingStatistics, dark: Boolean) {
    val p = LocalAppPalette.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "里程与经济性",
                fontSize = 13.sp,
                fontWeight = if (dark) FontWeight.Medium else FontWeight.Normal,
                color = p.textPrimary
            )
            stats.trackedDistanceKm?.let { km ->
                Text(
                    text = "区间 ${Formatters.formatInt(km)} km",
                    fontSize = 12.sp,
                    color = if (dark) CraftPalette.linAccentBright else CraftPalette.rampMuted,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
            }
        }

        if (stats.trackedDistanceKm == null) {
            CraftPanel(padding = 16.dp) {
                Text(
                    text = if (stats.odometerCheckpointCount == 0) {
                        "在充电时填 2 次总里程，即可自动算出每公里费用、百公里电耗与日均里程。"
                    } else {
                        "已记录 1 次总里程（${Formatters.formatInt(stats.latestOdometerKm ?: 0)} km），再记录 1 次即可解锁全部里程指标。"
                    },
                    fontSize = 12.5.sp,
                    color = p.textSecondary
                )
            }
        } else if (!dark) {
            Column(modifier = Modifier.fillMaxWidth()) {
                HorizontalDivider(thickness = 1.dp, color = CraftPalette.rampBorderStrong)
                Row(modifier = Modifier.fillMaxWidth()) {
                    RampGridCell(
                        title = "仅充电费 / km",
                        value = stats.chargingCostPerKm?.let { "¥${Formatters.formatDecimal(it, 3)}" } ?: "--",
                        sub = stats.chargingCostPer100Km?.let { "百公里 ¥${Formatters.formatDecimal(it, 1)}" } ?: "",
                        modifier = Modifier.weight(1f)
                    )
                    Box(modifier = Modifier.width(1.dp).height(82.dp).background(CraftPalette.rampBorder))
                    RampGridCell(
                        title = "综合费用 / km",
                        value = stats.totalCostPerKm?.let { "¥${Formatters.formatDecimal(it, 3)}" } ?: "--",
                        sub = stats.totalCostPer100Km?.let { "百公里 ¥${Formatters.formatDecimal(it, 1)}" } ?: "",
                        modifier = Modifier.weight(1f),
                        padStart = true
                    )
                }
                HorizontalDivider(thickness = 1.dp, color = CraftPalette.rampBorder)
                Row(modifier = Modifier.fillMaxWidth()) {
                    RampGridCell(
                        title = "折算百公里电耗",
                        value = stats.kwhPer100Km?.let { "${Formatters.formatDecimal(it, 1)} kWh" } ?: "--",
                        sub = if (stats.energyConsumptionCoveredKm > 0) "完整 ${Formatters.formatInt(stats.energyConsumptionCoveredKm)} km" else "含未填电量",
                        modifier = Modifier.weight(1f)
                    )
                    Box(modifier = Modifier.width(1.dp).height(82.dp).background(CraftPalette.rampBorder))
                    RampGridCell(
                        title = "日均 / 月均里程",
                        value = stats.avgDailyKm?.let { "${Formatters.formatDecimal(it, 1)} km" } ?: "--",
                        sub = stats.avgMonthlyKm?.let { "约 ${Formatters.formatInt(it.toInt())} km/月" } ?: "",
                        modifier = Modifier.weight(1f),
                        padStart = true
                    )
                }
                HorizontalDivider(thickness = 1.dp, color = CraftPalette.rampBorder)
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "平均充电间隔", fontSize = 12.5.sp, color = CraftPalette.rampMuted)
                    Text(
                        text = stats.avgDaysBetweenCharges?.let { "约 ${Formatters.formatDecimal(it, 1)} 天 / 次" } ?: "--",
                        fontSize = 13.sp,
                        color = CraftPalette.rampInk,
                        style = TextStyle(fontFeatureSettings = "tnum")
                    )
                }
                HorizontalDivider(thickness = 1.dp, color = CraftPalette.rampBorderStrong)
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LinearMetricCard(
                        title = "仅充电费 / km",
                        value = stats.chargingCostPerKm?.let { "¥${Formatters.formatDecimal(it, 3)}" } ?: "--",
                        sub = stats.chargingCostPer100Km?.let { "百公里 ¥${Formatters.formatDecimal(it, 1)}" } ?: "",
                        modifier = Modifier.weight(1f)
                    )
                    LinearMetricCard(
                        title = "综合费用 / km",
                        value = stats.totalCostPerKm?.let { "¥${Formatters.formatDecimal(it, 3)}" } ?: "--",
                        sub = stats.totalCostPer100Km?.let { "百公里 ¥${Formatters.formatDecimal(it, 1)}" } ?: "",
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LinearMetricCard(
                        title = "折算百公里电耗",
                        value = stats.kwhPer100Km?.let { "${Formatters.formatDecimal(it, 1)} kWh" } ?: "--",
                        sub = if (stats.energyConsumptionCoveredKm > 0) "完整 ${Formatters.formatInt(stats.energyConsumptionCoveredKm)} km" else "含未填电量",
                        modifier = Modifier.weight(1f)
                    )
                    LinearMetricCard(
                        title = "日均里程",
                        value = stats.avgDailyKm?.let { "${Formatters.formatDecimal(it, 1)} km" } ?: "--",
                        sub = stats.avgDaysBetweenCharges?.let { "间隔 ${Formatters.formatDecimal(it, 1)} 天/次" } ?: "",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun RampGridCell(
    title: String,
    value: String,
    sub: String,
    modifier: Modifier = Modifier,
    padStart: Boolean = false
) {
    Column(
        modifier = modifier.padding(
            start = if (padStart) 14.dp else 0.dp,
            end = if (padStart) 0.dp else 10.dp,
            top = 12.dp,
            bottom = 12.dp
        ),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(text = title, fontSize = 12.sp, color = CraftPalette.rampMuted)
        Text(
            text = value,
            fontSize = 19.sp,
            fontWeight = FontWeight.Normal,
            color = CraftPalette.rampInk,
            style = TextStyle(fontFeatureSettings = "tnum")
        )
        if (sub.isNotEmpty()) {
            Text(
                text = sub,
                fontSize = 12.sp,
                color = CraftPalette.rampMuted,
                style = TextStyle(fontFeatureSettings = "tnum"),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun LinearMetricCard(
    title: String,
    value: String,
    sub: String,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(10.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(CraftPalette.linS1)
            .border(1.dp, CraftPalette.linBorder, shape)
            .padding(13.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(text = title, fontSize = 12.sp, color = CraftPalette.linSubtle)
        Text(
            text = value,
            fontSize = 19.sp,
            fontWeight = FontWeight.SemiBold,
            color = CraftPalette.linInk,
            style = TextStyle(fontFeatureSettings = "tnum")
        )
        if (sub.isNotEmpty()) {
            Text(
                text = sub,
                fontSize = 12.sp,
                color = CraftPalette.linMuted,
                style = TextStyle(fontFeatureSettings = "tnum"),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CraftRangeTrendSection(stats: ChargingStatistics, dark: Boolean) {
    val p = LocalAppPalette.current
    val haptic = LocalHapticFeedback.current
    var selectedIdx by remember(stats.rangeTrend) { mutableStateOf<Int?>(null) }

    CraftPanel(padding = 16.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(30.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "满电续航趋势",
                fontSize = 13.5.sp,
                fontWeight = if (dark) FontWeight.Medium else FontWeight.Normal,
                color = p.textPrimary
            )
            val selectedPoint = selectedIdx?.let { stats.rangeTrend.getOrNull(it) }
            if (selectedPoint != null) {
                CraftBadge(
                    text = "${Formatters.formatShortMonthDay(selectedPoint.epochDay)}  续航 ${selectedPoint.rangeKm} km",
                    highlighted = true
                )
            } else {
                stats.latestFullRangeKm?.let { latest ->
                    val delta = stats.rangeDeltaFromFirstKm?.let { d ->
                        when {
                            d > 0 -> " +${d}km"
                            d < 0 -> " ${d}km"
                            else -> " 持平"
                        }
                    }.orEmpty()
                    CraftBadge(text = "最新 ${latest}km$delta", highlighted = true)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (stats.rangeTrend.isEmpty()) {
            Text(
                text = "勾选“本次已充满”并填写续航后，这里将自动呈现满电续航变化曲线。",
                fontSize = 12.5.sp,
                color = p.textSecondary
            )
        } else {
            Row(modifier = Modifier.fillMaxWidth()) {
                CraftSmallMetric("均值", stats.avgFullRangeKm?.let { "${Formatters.formatDecimal(it, 1)} km" } ?: "--", dark, Modifier.weight(1f))
                CraftSmallMetric("最高", stats.maxFullRangeKm?.let { "$it km" } ?: "--", dark, Modifier.weight(1f))
                CraftSmallMetric("最低", stats.minFullRangeKm?.let { "$it km" } ?: "--", dark, Modifier.weight(1f))
                CraftSmallMetric("样本", "${stats.rangeTrend.size} 次", dark, Modifier.weight(0.75f))
            }

            Spacer(modifier = Modifier.height(12.dp))

            CraftRangeLineChart(
                points = stats.rangeTrend,
                selectedIndex = selectedIdx,
                onSelectIndex = { idx ->
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    selectedIdx = if (selectedIdx == idx) null else idx
                },
                dark = dark,
                modifier = Modifier.fillMaxWidth().height(156.dp)
            )

            val shortFmt = DateTimeFormatter.ofPattern("M/d")
            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    text = LocalDate.ofEpochDay(stats.rangeTrend.first().epochDay).format(shortFmt),
                    fontSize = 11.5.sp,
                    color = p.textSecondary,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
                Text(
                    text = if (selectedIdx != null) "再点一次取消选中" else "点按节点查看明细",
                    fontSize = 11.5.sp,
                    color = p.textSecondary
                )
                if (stats.rangeTrend.size > 1) {
                    Text(
                        text = LocalDate.ofEpochDay(stats.rangeTrend.last().epochDay).format(shortFmt),
                        fontSize = 11.5.sp,
                        color = p.textSecondary,
                        style = TextStyle(fontFeatureSettings = "tnum")
                    )
                }
            }
        }
    }
}

@Composable
private fun CraftRangeLineChart(
    points: List<RangeTrendPoint>,
    selectedIndex: Int?,
    onSelectIndex: (Int) -> Unit,
    dark: Boolean,
    modifier: Modifier = Modifier
) {
    val gridColor = if (dark) Color(0xFF1E2026) else CraftPalette.rampBorder
    val lineColor = if (dark) CraftPalette.linAccent else CraftPalette.rampCharcoal
    val dotFill = if (dark) CraftPalette.linAccentBright else CraftPalette.rampLime
    val dotStroke = if (dark) CraftPalette.linS1 else CraftPalette.rampInk
    val guideColor = if (dark) CraftPalette.linAccentBright.copy(alpha = 0.45f) else CraftPalette.rampMuted.copy(alpha = 0.45f)
    val labelColor = if (dark) CraftPalette.linSubtle else CraftPalette.rampMuted

    val minVal = points.minOf { it.rangeKm }
    val maxVal = points.maxOf { it.rangeKm }
    val pad = max(5, ((maxVal - minVal) * 0.2f).toInt())
    val yMin = (minVal - pad).coerceAtLeast(0)
    val yMax = maxVal + pad
    val ySpan = (yMax - yMin).coerceAtLeast(1)

    Box(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 36.dp, top = 8.dp, end = 10.dp, bottom = 8.dp)
                .pointerInput(points) {
                    detectTapGestures { offset ->
                        if (points.isEmpty()) return@detectTapGestures
                        val w = size.width.toFloat().coerceAtLeast(1f)
                        val nearest = points.indices.minByOrNull { idx ->
                            val x = if (points.size == 1) w / 2f else w * idx / (points.size - 1).toFloat()
                            abs(offset.x - x)
                        }
                        if (nearest != null) onSelectIndex(nearest)
                    }
                }
        ) {
            val w = size.width
            val h = size.height

            for (step in 0..2) {
                val y = h * step / 2f
                drawLine(color = gridColor, start = Offset(0f, y), end = Offset(w, y), strokeWidth = 1.dp.toPx())
            }

            val coords = points.mapIndexed { idx, pt ->
                val x = if (points.size == 1) w / 2f else w * idx / (points.size - 1).toFloat()
                val ny = (pt.rangeKm - yMin).toFloat() / ySpan.toFloat()
                Offset(x, h * (1f - ny))
            }

            if (selectedIndex != null && selectedIndex in coords.indices) {
                val sel = coords[selectedIndex]
                drawLine(
                    color = guideColor,
                    start = Offset(sel.x, 0f),
                    end = Offset(sel.x, h),
                    strokeWidth = 1.2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))
                )
            }

            if (coords.size >= 2) {
                val strokePath = Path().apply {
                    moveTo(coords.first().x, coords.first().y)
                    coords.drop(1).forEach { lineTo(it.x, it.y) }
                }
                drawPath(
                    path = strokePath,
                    color = lineColor,
                    style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }

            val showAllDots = coords.size <= 30
            coords.forEachIndexed { idx, pt ->
                val isSelected = idx == selectedIndex
                val isLast = idx == coords.lastIndex && selectedIndex == null
                val isFirst = idx == 0
                if (!showAllDots && !isSelected && !isLast && !isFirst) return@forEachIndexed
                val outerR = when {
                    isSelected -> 6.5.dp.toPx()
                    isLast -> 5.dp.toPx()
                    else -> 3.5.dp.toPx()
                }
                val innerR = when {
                    isSelected -> 4.dp.toPx()
                    isLast -> 3.2.dp.toPx()
                    else -> 2.dp.toPx()
                }
                drawCircle(color = dotStroke, radius = outerR, center = pt)
                drawCircle(color = dotFill, radius = innerR, center = pt)
            }
        }

        Column(
            modifier = Modifier.align(Alignment.CenterStart).height(156.dp).padding(vertical = 2.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = "$yMax", fontSize = 11.sp, color = labelColor, style = TextStyle(fontFeatureSettings = "tnum"))
            Text(text = "${(yMax + yMin) / 2}", fontSize = 11.sp, color = labelColor, style = TextStyle(fontFeatureSettings = "tnum"))
            Text(text = "$yMin", fontSize = 11.sp, color = labelColor, style = TextStyle(fontFeatureSettings = "tnum"))
        }
    }
}

private data class CraftCostBarItem(
    val label: String,
    val detailLabel: String,
    val homeChargingFee: Double,
    val publicChargingFee: Double,
    val parkingFee: Double,
    val totalFee: Double
)

@Composable
private fun CraftCostTrendBarSection(
    monthlySeries: List<MonthlyCostPoint>,
    yearlySeries: List<YearlyCostPoint>,
    dark: Boolean
) {
    val p = LocalAppPalette.current
    val haptic = LocalHapticFeedback.current
    var isYearly by remember { mutableStateOf(false) }

    val visible = remember(monthlySeries, yearlySeries, isYearly) {
        if (isYearly) {
            yearlySeries.takeLast(6).map {
                CraftCostBarItem(
                    label = it.label,
                    detailLabel = "${it.year}年",
                    homeChargingFee = it.homeChargingFee,
                    publicChargingFee = it.publicChargingFee,
                    parkingFee = it.parkingFee,
                    totalFee = it.totalFee
                )
            }
        } else {
            monthlySeries.takeLast(8).map {
                CraftCostBarItem(
                    label = it.label,
                    detailLabel = it.label,
                    homeChargingFee = it.homeChargingFee,
                    publicChargingFee = it.publicChargingFee,
                    parkingFee = it.parkingFee,
                    totalFee = it.totalFee
                )
            }
        }
    }

    val maxTotal = visible.maxOfOrNull { it.totalFee }?.coerceAtLeast(1.0) ?: 1.0
    val gridColor = if (dark) Color(0xFF1E2026) else CraftPalette.rampBorder
    var selectedIdx by remember(visible) { mutableStateOf<Int?>(null) }
    var animStarted by remember(visible) { mutableStateOf(false) }
    LaunchedEffect(visible) { animStarted = true }
    val animProgress by animateFloatAsState(
        targetValue = if (animStarted) 1f else 0f,
        animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
        label = "craft_bar_anim"
    )

    CraftPanel(padding = 16.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "费用趋势",
                fontSize = 13.5.sp,
                fontWeight = if (dark) FontWeight.Medium else FontWeight.Normal,
                color = p.textPrimary
            )

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (dark) CraftPalette.linS2 else CraftPalette.rampStone)
                    .border(1.dp, if (dark) CraftPalette.linBorder else CraftPalette.rampBorder, RoundedCornerShape(8.dp))
                    .padding(2.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                listOf(false to "月度", true to "年度").forEach { (yearlyOption, label) ->
                    val active = isYearly == yearlyOption
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(
                                when {
                                    active && dark -> CraftPalette.linS3
                                    active -> CraftPalette.rampWhite
                                    else -> Color.Transparent
                                }
                            )
                            .clickable {
                                if (isYearly != yearlyOption) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    isYearly = yearlyOption
                                    selectedIdx = null
                                }
                            }
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            fontSize = 11.5.sp,
                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (active) p.textPrimary else p.textSecondary
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(32.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            val selectedItem = selectedIdx?.let { visible.getOrNull(it) }
            if (selectedItem != null) {
                val detail = buildString {
                    append("${selectedItem.detailLabel}  家充 ${Formatters.formatMoney(selectedItem.homeChargingFee)}")
                    append("  公充 ${Formatters.formatMoney(selectedItem.publicChargingFee)}")
                    if (selectedItem.parkingFee > 0.0) {
                        append("  停车 ${Formatters.formatMoney(selectedItem.parkingFee)}")
                    }
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(if (dark) 6.dp else 4.dp))
                        .background(if (dark) Color(0x265E6AD2) else CraftPalette.rampLime)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = detail,
                        fontSize = 11.5.sp,
                        fontWeight = if (dark) FontWeight.Medium else FontWeight.Normal,
                        color = if (dark) CraftPalette.linAccentBright else CraftPalette.rampInk,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        CraftLegendDot(p.homeAccent, "家充")
                        CraftLegendDot(p.publicAccent, "公充")
                        CraftLegendDot(p.parkingAccent, "停车费")
                    }
                    Text(
                        text = "峰值 ${Formatters.formatMoney(maxTotal)}",
                        fontSize = 11.5.sp,
                        color = p.textSecondary,
                        style = TextStyle(fontFeatureSettings = "tnum")
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .pointerInput(visible) {
                    detectTapGestures { offset ->
                        if (visible.isEmpty()) return@detectTapGestures
                        val slotW = size.width.toFloat() / visible.size.toFloat()
                        val idx = (offset.x / slotW).toInt().coerceIn(0, visible.lastIndex)
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        selectedIdx = if (selectedIdx == idx) null else idx
                    }
                }
        ) {
            val w = size.width
            val h = size.height
            for (step in 0..2) {
                val y = h * step / 2f
                drawLine(color = gridColor, start = Offset(0f, y), end = Offset(w, y), strokeWidth = 1.dp.toPx())
            }
            if (visible.isEmpty()) return@Canvas
            val slotW = w / visible.size.toFloat()
            val barW = (slotW * 0.46f).coerceAtMost(26.dp.toPx())

            visible.forEachIndexed { idx, item ->
                val left = idx * slotW + (slotW - barW) / 2f
                val alphaFactor = if (selectedIdx == null || selectedIdx == idx) 1f else 0.34f
                var bottomY = h
                fun drawSeg(value: Double, color: Color) {
                    if (value <= 0.0) return
                    val segH = ((value / maxTotal) * h * animProgress).toFloat()
                    val topY = (bottomY - segH).coerceAtLeast(0f)
                    drawRoundRect(
                        color = color.copy(alpha = color.alpha * alphaFactor),
                        topLeft = Offset(left, topY),
                        size = Size(barW, bottomY - topY),
                        cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                    )
                    bottomY = topY
                }
                drawSeg(item.homeChargingFee, p.homeAccent)
                drawSeg(item.publicChargingFee, p.publicAccent)
                drawSeg(item.parkingFee, p.parkingAccent)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            visible.forEachIndexed { idx, item ->
                val isSelected = selectedIdx == idx
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(4.dp))
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedIdx = if (selectedIdx == idx) null else idx
                        }
                        .padding(vertical = 3.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = item.label,
                        fontSize = 11.sp,
                        color = if (isSelected) p.textPrimary else p.textSecondary,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        maxLines = 1
                    )
                    Text(
                        text = "¥${item.totalFee.toInt()}",
                        fontSize = 11.sp,
                        fontWeight = if (isSelected || dark) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (isSelected) (if (dark) CraftPalette.linAccentBright else CraftPalette.rampInk) else p.textPrimary,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun CraftLocationRankingSection(locations: List<LocationStat>, dark: Boolean) {
    val p = LocalAppPalette.current
    val maxFee = locations.maxOfOrNull { it.totalFee }?.coerceAtLeast(1.0) ?: 1.0

    CraftPanel(padding = 16.dp) {
        Text(
            text = "常去公共充电地点",
            fontSize = 13.5.sp,
            fontWeight = if (dark) FontWeight.Medium else FontWeight.Normal,
            color = p.textPrimary
        )
        Spacer(modifier = Modifier.height(12.dp))

        locations.forEachIndexed { idx, stat ->
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stat.locationName,
                        fontSize = 14.sp,
                        fontWeight = if (dark) FontWeight.Medium else FontWeight.Normal,
                        color = p.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = Formatters.formatMoney(stat.totalFee),
                        fontSize = 14.5.sp,
                        color = p.textPrimary,
                        style = TextStyle(fontFeatureSettings = "tnum")
                    )
                }
                val detail = buildString {
                    append("${stat.count} 次   充电 ${Formatters.formatMoney(stat.chargingFee)}")
                    if (stat.parkingFee > 0.0) append("   停车费 ${Formatters.formatMoney(stat.parkingFee)}")
                    stat.totalEnergyKwh?.let { append("   充电量 ${Formatters.formatDecimal(it, 1)} kWh") }
                }
                Text(
                    text = detail,
                    fontSize = 12.sp,
                    color = p.textSecondary,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
                LinearProgressIndicator(
                    progress = { (stat.totalFee / maxFee).toFloat().coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp)),
                    color = if (dark) CraftPalette.linAccent else CraftPalette.rampCharcoal,
                    trackColor = if (dark) CraftPalette.linS3 else CraftPalette.rampBorder
                )
            }
            if (idx < locations.lastIndex) {
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(thickness = 1.dp, color = p.hairline)
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun CraftLegendDot(color: Color, text: String) {
    val p = LocalAppPalette.current
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(color)
        )
        Text(
            text = text,
            fontSize = 12.sp,
            color = p.textSecondary,
            style = TextStyle(fontFeatureSettings = "tnum")
        )
    }
}

@Composable
private fun CraftSmallMetric(label: String, value: String, dark: Boolean, modifier: Modifier = Modifier) {
    val p = LocalAppPalette.current
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(text = label, fontSize = 11.5.sp, color = p.textSecondary)
        Text(
            text = value,
            fontSize = 13.5.sp,
            fontWeight = if (dark) FontWeight.Medium else FontWeight.Normal,
            color = p.textPrimary,
            style = TextStyle(fontFeatureSettings = "tnum"),
            maxLines = 1
        )
    }
}
