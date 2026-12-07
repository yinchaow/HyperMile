package com.hypermile.app.ui.stats

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hypermile.app.domain.ChargingStatistics
import com.hypermile.app.domain.LocationStat
import com.hypermile.app.domain.MonthlyCostPoint
import com.hypermile.app.domain.RangeTrendPoint
import com.hypermile.app.domain.StatsPeriod
import com.hypermile.app.domain.YearlyCostPoint
import com.hypermile.app.ui.common.Formatters
import com.hypermile.app.ui.components.AiryCard
import com.hypermile.app.ui.components.CapsuleToggleRow
import com.hypermile.app.ui.components.InsetDivider
import com.hypermile.app.ui.components.InsetSheet
import com.hypermile.app.ui.theme.LocalAppPalette
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.abs
import kotlin.math.max

@Composable
fun StatsScreen(
    stats: ChargingStatistics,
    selectedPeriod: StatsPeriod,
    onSelectPeriod: (StatsPeriod) -> Unit,
    modifier: Modifier = Modifier
) {
    val p = LocalAppPalette.current

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(p.background),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "header") {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "统计",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = p.textPrimary,
                    letterSpacing = (-0.6).sp
                )
                CapsuleToggleRow(
                    items = StatsPeriod.entries.toList(),
                    selectedItem = selectedPeriod,
                    labelProvider = { it.label },
                    onSelect = onSelectPeriod
                )
            }
        }

        if (stats.totalSessions == 0) {
            item(key = "empty") {
                AiryCard(padding = 32.dp) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "当前时间范围内暂无数据",
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = p.textPrimary
                        )
                        Text(
                            text = "记录充电费用、满电续航与总里程后，这里将自动呈现成本、电耗与续航曲线",
                            fontSize = 12.5.sp,
                            color = p.textSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            return@LazyColumn
        }

        item(key = "spending") {
            SpendingOverviewCard(stats = stats)
        }

        item(key = "efficiency") {
            OdometerEfficiencySection(stats = stats)
        }

        item(key = "range_trend") {
            FullRangeTrendCard(stats = stats)
        }

        if (stats.monthlyCosts.isNotEmpty() || stats.yearlyCosts.isNotEmpty()) {
            item(key = "cost_trend_bar") {
                CostTrendChartCard(
                    monthly = stats.monthlyCosts,
                    yearly = stats.yearlyCosts
                )
            }
        }

        if (stats.locationStats.isNotEmpty()) {
            item(key = "locations") {
                LocationRankingSection(locations = stats.locationStats)
            }
        }
    }
}

@Composable
private fun SpendingOverviewCard(stats: ChargingStatistics) {
    val p = LocalAppPalette.current
    val homeRatio = if (stats.totalFee > 0.0) {
        (stats.homeTotalFee / stats.totalFee).toFloat().coerceIn(0f, 1f)
    } else 0f
    val publicRatio = 1f - homeRatio

    AiryCard(cornerRadius = 26.dp, padding = 20.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "总支出",
                fontSize = 12.5.sp,
                color = p.textSecondary,
                fontWeight = FontWeight.Medium
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(p.surfaceSoft)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "${stats.totalSessions} 次充电  ${stats.fullChargeSessions} 次充满",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = p.textSecondary,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = Formatters.formatMoney(stats.totalFee),
            fontSize = 36.sp,
            fontWeight = FontWeight.Bold,
            color = p.textPrimary,
            letterSpacing = (-1.0).sp,
            style = TextStyle(fontFeatureSettings = "tnum")
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "充电费 ${Formatters.formatMoney(stats.totalChargingFee)}   停车费 ${Formatters.formatMoney(stats.totalParkingFee)}",
            fontSize = 12.5.sp,
            color = p.textSecondary,
            style = TextStyle(fontFeatureSettings = "tnum")
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(p.surfaceSoft)
        ) {
            if (homeRatio > 0f) {
                Box(modifier = Modifier.weight(homeRatio).height(7.dp).background(p.homeAccent))
            }
            if (publicRatio > 0f) {
                Box(modifier = Modifier.weight(publicRatio).height(7.dp).background(p.publicAccent))
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            LegendDot(
                color = p.homeAccent,
                text = "家充 ${Formatters.formatMoney(stats.homeTotalFee)} (${(homeRatio * 100).toInt()}%)"
            )
            LegendDot(
                color = p.publicAccent,
                text = "公充 ${Formatters.formatMoney(stats.publicTotalFee)} (${(publicRatio * 100).toInt()}%)"
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
        HorizontalDivider(thickness = 0.6.dp, color = p.hairline)
        Spacer(modifier = Modifier.height(14.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            SmallMetric(
                label = "已记电量",
                value = "${Formatters.formatDecimal(stats.totalRecordedEnergyKwh, 1)} kWh",
                modifier = Modifier.weight(1f)
            )
            SmallMetric(
                label = "综合度电价",
                value = stats.avgPricePerKwh?.let { "¥${Formatters.formatDecimal(it, 2)}" } ?: "--",
                modifier = Modifier.weight(1f)
            )
            SmallMetric(
                label = "家充 / 公充",
                value = buildString {
                    append(stats.homeAvgPricePerKwh?.let { Formatters.formatDecimal(it, 2) } ?: "--")
                    append(" / ")
                    append(stats.publicAvgPricePerKwh?.let { Formatters.formatDecimal(it, 2) } ?: "--")
                },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun OdometerEfficiencySection(stats: ChargingStatistics) {
    val p = LocalAppPalette.current

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(30.dp)
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "里程与经济性",
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = p.textPrimary
            )
            stats.trackedDistanceKm?.let { km ->
                Text(
                    text = "区间 ${Formatters.formatInt(km)} km",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = p.accentText,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
            }
        }

        if (stats.trackedDistanceKm == null) {
            AiryCard(cornerRadius = 22.dp, padding = 18.dp) {
                Text(
                    text = if (stats.odometerCheckpointCount == 0) {
                        "在充电时填 2 次总里程，即可自动算出每公里费用、百公里电耗与日均里程。"
                    } else {
                        "已记录 1 次总里程（${Formatters.formatInt(stats.latestOdometerKm ?: 0)} km），再记录 1 次即可解锁全部里程指标。"
                    },
                    fontSize = 13.sp,
                    color = p.textSecondary
                )
                stats.avgDaysBetweenCharges?.let { avgDays ->
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(thickness = 0.6.dp, color = p.hairline)
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("平均充电间隔", fontSize = 13.sp, color = p.textSecondary)
                        Text(
                            text = "约 ${Formatters.formatDecimal(avgDays, 1)} 天 / 次",
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = p.textPrimary,
                            style = TextStyle(fontFeatureSettings = "tnum")
                        )
                    }
                }
            }
        } else {
            InsetSheet(cornerRadius = 22.dp) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    MatrixCell(
                        title = "仅充电费 / km",
                        value = stats.chargingCostPerKm?.let { "¥${Formatters.formatDecimal(it, 3)}" } ?: "--",
                        subtitle = stats.chargingCostPer100Km?.let { "百公里 ¥${Formatters.formatDecimal(it, 1)}" } ?: "",
                        modifier = Modifier.weight(1f)
                    )
                    Box(modifier = Modifier.width(0.6.dp).height(86.dp).background(p.hairline))
                    MatrixCell(
                        title = "综合费用 / km",
                        value = stats.totalCostPerKm?.let { "¥${Formatters.formatDecimal(it, 3)}" } ?: "--",
                        subtitle = stats.totalCostPer100Km?.let { "百公里 ¥${Formatters.formatDecimal(it, 1)}" } ?: "",
                        modifier = Modifier.weight(1f)
                    )
                }

                InsetDivider(startIndent = 0.dp)

                Row(modifier = Modifier.fillMaxWidth()) {
                    MatrixCell(
                        title = "折算百公里电耗",
                        value = stats.kwhPer100Km?.let { "${Formatters.formatDecimal(it, 1)} kWh" } ?: "--",
                        subtitle = if (stats.energyConsumptionCoveredKm > 0) {
                            "完整电量 ${Formatters.formatInt(stats.energyConsumptionCoveredKm)} km"
                        } else {
                            "含未填电量记录"
                        },
                        modifier = Modifier.weight(1f)
                    )
                    Box(modifier = Modifier.width(0.6.dp).height(86.dp).background(p.hairline))
                    MatrixCell(
                        title = "日均 / 月均里程",
                        value = stats.avgDailyKm?.let { "${Formatters.formatDecimal(it, 1)} km" } ?: "--",
                        subtitle = stats.avgMonthlyKm?.let { "约 ${Formatters.formatInt(it.toInt())} km/月" } ?: "",
                        modifier = Modifier.weight(1f)
                    )
                }

                InsetDivider(startIndent = 0.dp)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 13.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("平均充电间隔", fontSize = 13.sp, color = p.textSecondary)
                    Text(
                        text = stats.avgDaysBetweenCharges?.let { "约 ${Formatters.formatDecimal(it, 1)} 天 / 次" } ?: "--",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = p.textPrimary,
                        style = TextStyle(fontFeatureSettings = "tnum")
                    )
                }
            }
        }
    }
}

@Composable
private fun MatrixCell(
    title: String,
    value: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    val p = LocalAppPalette.current
    Column(
        modifier = modifier.padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(text = title, fontSize = 12.sp, color = p.textSecondary)
        Text(
            text = value,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = p.textPrimary,
            letterSpacing = (-0.3).sp,
            style = TextStyle(fontFeatureSettings = "tnum")
        )
        if (subtitle.isNotEmpty()) {
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = p.textSecondary,
                style = TextStyle(fontFeatureSettings = "tnum"),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun FullRangeTrendCard(stats: ChargingStatistics) {
    val p = LocalAppPalette.current
    val haptic = LocalHapticFeedback.current
    var selectedIdx by remember(stats.rangeTrend) { mutableStateOf<Int?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(30.dp)
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "满电续航趋势",
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = p.textPrimary
            )
            val selectedPoint = selectedIdx?.let { stats.rangeTrend.getOrNull(it) }
            if (selectedPoint != null) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(p.okSoft)
                        .padding(horizontal = 10.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "${Formatters.formatShortMonthDay(selectedPoint.epochDay)}  续航 ${selectedPoint.rangeKm} km",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = p.okAccent,
                        style = TextStyle(fontFeatureSettings = "tnum")
                    )
                }
            } else {
                stats.latestFullRangeKm?.let { latest ->
                    val delta = stats.rangeDeltaFromFirstKm?.let { d ->
                        when {
                            d > 0 -> " +${d}km"
                            d < 0 -> " ${d}km"
                            else -> " 持平"
                        }
                    }.orEmpty()
                    Text(
                        text = "最新 ${latest}km$delta",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = p.okAccent,
                        style = TextStyle(fontFeatureSettings = "tnum")
                    )
                }
            }
        }

        AiryCard(cornerRadius = 22.dp, padding = 18.dp) {
            if (stats.rangeTrend.isEmpty()) {
                Text(
                    text = "勾选“本次已充满”并填写续航后，这里将自动呈现满电续航变化曲线。",
                    fontSize = 13.sp,
                    color = p.textSecondary
                )
            } else {
                Row(modifier = Modifier.fillMaxWidth()) {
                    SmallMetric("均值", stats.avgFullRangeKm?.let { "${Formatters.formatDecimal(it, 1)} km" } ?: "--", Modifier.weight(1f))
                    SmallMetric("最高", stats.maxFullRangeKm?.let { "$it km" } ?: "--", Modifier.weight(1f))
                    SmallMetric("最低", stats.minFullRangeKm?.let { "$it km" } ?: "--", Modifier.weight(1f))
                    SmallMetric("样本", "${stats.rangeTrend.size} 次", Modifier.weight(0.8f))
                }

                Spacer(modifier = Modifier.height(14.dp))

                RangeLineChart(
                    points = stats.rangeTrend,
                    selectedIndex = selectedIdx,
                    onSelectIndex = { idx ->
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        selectedIdx = if (selectedIdx == idx) null else idx
                    },
                    modifier = Modifier.fillMaxWidth().height(165.dp)
                )

                val shortFmt = DateTimeFormatter.ofPattern("M/d")
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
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
}

@Composable
private fun RangeLineChart(
    points: List<RangeTrendPoint>,
    selectedIndex: Int?,
    onSelectIndex: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val p = LocalAppPalette.current
    val gridColor = p.hairline
    val surfaceColor = p.surface
    val lineColor = p.okAccent

    val minVal = points.minOf { it.rangeKm }
    val maxVal = points.maxOf { it.rangeKm }
    val padding = max(5, ((maxVal - minVal) * 0.2f).toInt())
    val yMin = (minVal - padding).coerceAtLeast(0)
    val yMax = maxVal + padding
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
                drawLine(color = gridColor, start = Offset(0f, y), end = Offset(w, y), strokeWidth = 0.7.dp.toPx())
            }

            val coords = points.mapIndexed { idx, pt ->
                val x = if (points.size == 1) w / 2f else w * idx / (points.size - 1).toFloat()
                val normalizedY = (pt.rangeKm - yMin).toFloat() / ySpan.toFloat()
                Offset(x, h * (1f - normalizedY))
            }

            if (selectedIndex != null && selectedIndex in coords.indices) {
                val sel = coords[selectedIndex]
                drawLine(
                    color = lineColor.copy(alpha = 0.45f),
                    start = Offset(sel.x, 0f),
                    end = Offset(sel.x, h),
                    strokeWidth = 1.2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))
                )
            }

            if (coords.size >= 2) {
                val areaPath = Path().apply {
                    moveTo(coords.first().x, h)
                    coords.forEach { lineTo(it.x, it.y) }
                    lineTo(coords.last().x, h)
                    close()
                }
                drawPath(
                    path = areaPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(lineColor.copy(alpha = 0.22f), Color.Transparent),
                        startY = 0f,
                        endY = h
                    )
                )

                val strokePath = Path().apply {
                    moveTo(coords.first().x, coords.first().y)
                    coords.drop(1).forEach { lineTo(it.x, it.y) }
                }
                drawPath(
                    path = strokePath,
                    color = lineColor,
                    style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }

            val showAllDots = coords.size <= 30
            coords.forEachIndexed { idx, pt ->
                val isSelected = idx == selectedIndex
                val isEndpoint = idx == 0 || idx == coords.lastIndex
                if (!showAllDots && !isSelected && !isEndpoint) return@forEachIndexed
                drawCircle(color = lineColor, radius = if (isSelected) 6.5.dp.toPx() else 4.dp.toPx(), center = pt)
                drawCircle(color = surfaceColor, radius = if (isSelected) 3.dp.toPx() else 1.8.dp.toPx(), center = pt)
            }
        }

        Column(
            modifier = Modifier.align(Alignment.CenterStart).height(165.dp).padding(vertical = 2.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = "$yMax", fontSize = 11.sp, color = p.textSecondary, style = TextStyle(fontFeatureSettings = "tnum"))
            Text(text = "${(yMax + yMin) / 2}", fontSize = 11.sp, color = p.textSecondary, style = TextStyle(fontFeatureSettings = "tnum"))
            Text(text = "$yMin", fontSize = 11.sp, color = p.textSecondary, style = TextStyle(fontFeatureSettings = "tnum"))
        }
    }
}

private data class ClassicCostBarItem(
    val label: String,
    val homeChargingFee: Double,
    val publicChargingFee: Double,
    val parkingFee: Double,
    val totalFee: Double
)

@Composable
private fun CostTrendChartCard(
    monthly: List<MonthlyCostPoint>,
    yearly: List<YearlyCostPoint>
) {
    val p = LocalAppPalette.current
    val haptic = LocalHapticFeedback.current
    var showYearly by remember { mutableStateOf(false) }

    val items = remember(monthly, yearly, showYearly) {
        if (showYearly) {
            yearly.takeLast(8).map {
                ClassicCostBarItem(it.label, it.homeChargingFee, it.publicChargingFee, it.parkingFee, it.totalFee)
            }
        } else {
            monthly.takeLast(8).map {
                ClassicCostBarItem(it.label, it.homeChargingFee, it.publicChargingFee, it.parkingFee, it.totalFee)
            }
        }
    }

    val maxTotal = items.maxOfOrNull { it.totalFee }?.coerceAtLeast(1.0) ?: 1.0
    val gridColor = p.hairline
    var selectedIdx by remember(showYearly, items) { mutableStateOf<Int?>(null) }
    var animStarted by remember(showYearly, items) { mutableStateOf(false) }
    LaunchedEffect(showYearly, items) { animStarted = true }
    val animProgress by animateFloatAsState(
        targetValue = if (animStarted) 1f else 0f,
        animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
        label = "classic_bar_anim"
    )

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "费用趋势",
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = p.textPrimary
            )
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(p.surfaceSoft)
                    .padding(2.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                listOf(false to "月度", true to "年度").forEach { (isYear, lbl) ->
                    val sel = showYearly == isYear
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (sel) p.surface else Color.Transparent)
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                showYearly = isYear
                            }
                            .padding(horizontal = 12.dp, vertical = 5.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = lbl,
                            fontSize = 12.sp,
                            fontWeight = if (sel) FontWeight.SemiBold else FontWeight.Medium,
                            color = if (sel) p.textPrimary else p.textSecondary
                        )
                    }
                }
            }
        }

        AiryCard(cornerRadius = 22.dp, padding = 18.dp) {
            // Fixed 32dp height strip — zero vertical jitter when tapping bars!
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(32.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                val selectedItem = selectedIdx?.let { items.getOrNull(it) }
                if (selectedItem != null) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(p.accentSoft)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        val detail = buildString {
                            append("${selectedItem.label}  家充 ${Formatters.formatMoney(selectedItem.homeChargingFee)}")
                            append("  公充 ${Formatters.formatMoney(selectedItem.publicChargingFee)}")
                            if (selectedItem.parkingFee > 0.0) {
                                append("  停车费 ${Formatters.formatMoney(selectedItem.parkingFee)}")
                            }
                        }
                        Text(
                            text = detail,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = p.accentText,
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
                            LegendDot(color = p.homeAccent, text = "家充")
                            LegendDot(color = p.publicAccent, text = "公充")
                            LegendDot(color = p.parkingAccent, text = "停车费")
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

            if (items.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxWidth().height(120.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "暂无费用记录", fontSize = 12.5.sp, color = p.textSecondary)
                }
            } else {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .pointerInput(items) {
                            detectTapGestures { offset ->
                                if (items.isEmpty()) return@detectTapGestures
                                val slotW = size.width.toFloat() / items.size.toFloat()
                                val idx = (offset.x / slotW).toInt().coerceIn(0, items.lastIndex)
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                selectedIdx = if (selectedIdx == idx) null else idx
                            }
                        }
                ) {
                    val w = size.width
                    val h = size.height

                    for (step in 0..2) {
                        val y = h * step / 2f
                        drawLine(color = gridColor, start = Offset(0f, y), end = Offset(w, y), strokeWidth = 0.7.dp.toPx())
                    }

                    val slotWidth = w / items.size.toFloat()
                    val barWidth = (slotWidth * 0.44f).coerceAtMost(32.dp.toPx())

                    items.forEachIndexed { idx, item ->
                        val left = idx * slotWidth + (slotWidth - barWidth) / 2f
                        val alphaFactor = if (selectedIdx == null || selectedIdx == idx) 1f else 0.34f
                        var bottomY = h

                        fun drawSegment(value: Double, color: Color) {
                            if (value <= 0.0) return
                            val segHeight = ((value / maxTotal) * h * animProgress).toFloat()
                            val topY = (bottomY - segHeight).coerceAtLeast(0f)
                            drawRoundRect(
                                color = color.copy(alpha = color.alpha * alphaFactor),
                                topLeft = Offset(left, topY),
                                size = Size(barWidth, bottomY - topY),
                                cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
                            )
                            bottomY = topY
                        }

                        drawSegment(item.homeChargingFee, p.homeAccent)
                        drawSegment(item.publicChargingFee, p.publicAccent)
                        drawSegment(item.parkingFee, p.parkingAccent)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    items.forEachIndexed { idx, item ->
                        val isSelected = selectedIdx == idx
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(6.dp))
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
                                fontWeight = FontWeight.SemiBold,
                                color = if (isSelected) p.accentText else p.textPrimary,
                                style = TextStyle(fontFeatureSettings = "tnum"),
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LocationRankingSection(locations: List<LocationStat>) {
    val p = LocalAppPalette.current
    val maxFee = locations.maxOfOrNull { it.totalFee }?.coerceAtLeast(1.0) ?: 1.0

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "常去公共充电地点",
            fontSize = 13.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = p.textPrimary,
            modifier = Modifier.padding(horizontal = 4.dp)
        )

        InsetSheet(cornerRadius = 22.dp) {
            locations.forEachIndexed { idx, stat ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stat.locationName,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = p.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = Formatters.formatMoney(stat.totalFee),
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = p.textPrimary,
                            style = TextStyle(fontFeatureSettings = "tnum")
                        )
                    }

                    val detail = buildString {
                        append("${stat.count} 次   充电 ${Formatters.formatMoney(stat.chargingFee)}")
                        if (stat.parkingFee > 0.0) {
                            append("   停车费 ${Formatters.formatMoney(stat.parkingFee)}")
                        }
                        stat.totalEnergyKwh?.let { kwh ->
                            append("   充电量 ${Formatters.formatDecimal(kwh, 1)} kWh")
                        }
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
                            .height(5.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        color = p.publicAccent,
                        trackColor = p.surfaceSoft
                    )
                }
                if (idx < locations.lastIndex) {
                    InsetDivider(startIndent = 16.dp)
                }
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, text: String) {
    val p = LocalAppPalette.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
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
private fun SmallMetric(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val p = LocalAppPalette.current
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(text = label, fontSize = 12.sp, color = p.textSecondary)
        Text(
            text = value,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = p.textPrimary,
            style = TextStyle(fontFeatureSettings = "tnum")
        )
    }
}
