package com.hypermile.app.ui.craft

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.LocalParking
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hypermile.app.data.local.ChargeType
import com.hypermile.app.data.local.ChargingRecordEntity
import com.hypermile.app.domain.FullChargeReminderStatus
import com.hypermile.app.domain.ReminderLevel
import com.hypermile.app.ui.HyperMileUiState
import com.hypermile.app.ui.RecordFilter
import com.hypermile.app.ui.common.Formatters
import com.hypermile.app.ui.theme.LocalAppDarkTheme
import com.hypermile.app.ui.theme.LocalAppPalette
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun CraftHomeScreen(
    uiState: HyperMileUiState,
    onSelectFilter: (RecordFilter) -> Unit,
    onSwitchVehicle: (Long) -> Unit,
    onAddNormal: () -> Unit,
    onQuickFullCharge: () -> Unit,
    onRecordClick: (ChargingRecordEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val dark = LocalAppDarkTheme.current
    val p = LocalAppPalette.current
    val records = uiState.filteredRecords
    val vehicleName = uiState.activeVehicle?.name ?: "Model Y"
    val today = remember { LocalDate.now() }
    val listState = rememberLazyListState()
    val showTopAddButton by remember {
        derivedStateOf { listState.firstVisibleItemIndex > 0 }
    }
    var showVehicleDialog by remember { mutableStateOf(false) }

    val groupedByMonth = remember(records) {
        records
            .groupBy { YearMonth.from(LocalDate.ofEpochDay(it.chargeDateEpochDay)) }
            .entries
            .sortedByDescending { it.key }
    }

    val monthKwh = remember(uiState.records, today) {
        val ym = YearMonth.from(today)
        uiState.records
            .filter { YearMonth.from(LocalDate.ofEpochDay(it.chargeDateEpochDay)) == ym }
            .sumOf { it.energyKwh ?: 0.0 }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(p.background)
    ) {
        CraftTopBar(
            title = "曜程",
            subtitle = "HyperMile",
            trailingContent = {
                CraftScrollAwareTopAction(
                    showAddButton = showTopAddButton,
                    vehicleName = uiState.latestOdometerKm?.let { odo ->
                        "$vehicleName  ${Formatters.formatInt(odo)} km"
                    } ?: vehicleName,
                    onVehicleClick = { showVehicleDialog = true },
                    onAddClick = onAddNormal
                )
            }
        )

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            // 1. Hero Statement & Telemetry
            item(key = "hero") {
                if (!dark) {
                    RampHomeHero(
                        status = uiState.reminderStatus,
                        latestFullRangeKm = uiState.latestFullRangeKm,
                        vehicleName = vehicleName,
                        monthTotalFee = uiState.currentMonthSummary.totalFee,
                        monthKwh = monthKwh,
                        costPerKm = uiState.statistics.totalCostPerKm,
                        onAddNormal = onAddNormal,
                        onQuickFullCharge = onQuickFullCharge
                    )
                } else {
                    LinearHomeHero(
                        status = uiState.reminderStatus,
                        latestFullRangeKm = uiState.latestFullRangeKm,
                        latestOdometerKm = uiState.latestOdometerKm,
                        monthTotalFee = uiState.currentMonthSummary.totalFee,
                        monthKwh = monthKwh,
                        costPerKm = uiState.statistics.totalCostPerKm,
                        avgPricePerKwh = uiState.statistics.avgPricePerKwh,
                        onAddNormal = onAddNormal,
                        onQuickFullCharge = onQuickFullCharge
                    )
                }
            }

            // 2. Filter Row
            item(key = "filters") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                ) {
                    items(RecordFilter.entries) { filter ->
                        CraftFilterTab(
                            label = filter.label,
                            selected = uiState.recordFilter == filter,
                            onClick = { onSelectFilter(filter) }
                        )
                    }
                }
            }

            // 3. Row-Level Virtualized Charging Ledger
            if (groupedByMonth.isEmpty()) {
                item(key = "empty") {
                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                        CraftPanel(padding = 24.dp) {
                            Text(
                                text = if (uiState.records.isNotEmpty()) "当前筛选下暂无记录" else "开始你的曜程账本",
                                fontSize = 15.sp,
                                fontWeight = if (dark) FontWeight.Medium else FontWeight.Normal,
                                color = p.textPrimary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (uiState.records.isNotEmpty()) {
                                    "切换上方标签即可查看全部充电记录"
                                } else {
                                    "点击上方「记录一次充电」，自动追踪电费、电耗与每周满充周期"
                                },
                                fontSize = 12.5.sp,
                                color = p.textSecondary
                            )
                        }
                    }
                }
            } else {
                groupedByMonth.forEach { (ym, monthRecords) ->
                    val monthTitle = if (ym.year == today.year) {
                        "${ym.monthValue} 月账本明细"
                    } else {
                        "${ym.year} 年 ${ym.monthValue} 月明细"
                    }
                    val monthSum = monthRecords.sumOf { it.totalFee }

                    item(key = "month_header_$ym") {
                        if (!dark) {
                            Column(modifier = Modifier.fillMaxWidth().padding(top = 6.dp)) {
                                HorizontalDivider(thickness = 1.dp, color = CraftPalette.rampBorder)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(CraftPalette.rampStone)
                                        .padding(horizontal = 16.dp, vertical = 9.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = monthTitle, fontSize = 12.sp, color = CraftPalette.rampMuted)
                                    Text(
                                        text = "${monthRecords.size} 笔  ${Formatters.formatMoney(monthSum)}",
                                        fontSize = 12.sp,
                                        color = CraftPalette.rampMuted,
                                        style = TextStyle(fontFeatureSettings = "tnum")
                                    )
                                }
                                HorizontalDivider(thickness = 1.dp, color = CraftPalette.rampBorder)
                            }
                        } else {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = monthTitle, fontSize = 12.5.sp, color = CraftPalette.linMuted)
                                Text(
                                    text = "${monthRecords.size} 条  ${Formatters.formatMoney(monthSum)}",
                                    fontSize = 12.5.sp,
                                    color = CraftPalette.linMuted,
                                    style = TextStyle(fontFeatureSettings = "tnum")
                                )
                            }
                        }
                    }

                    itemsIndexed(
                        items = monthRecords,
                        key = { _, rec -> rec.id }
                    ) { idx, rec ->
                        val isFirst = idx == 0
                        val isLast = idx == monthRecords.lastIndex
                        if (!dark) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                CraftLedgerRow(record = rec, dark = false, onClick = { onRecordClick(rec) })
                                HorizontalDivider(thickness = 1.dp, color = CraftPalette.rampBorder)
                            }
                        } else {
                            val topR = if (isFirst) 12.dp else 0.dp
                            val botR = if (isLast) 12.dp else 0.dp
                            val shape = RoundedCornerShape(
                                topStart = topR, topEnd = topR, bottomStart = botR, bottomEnd = botR
                            )
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                                    .clip(shape)
                                    .background(CraftPalette.linS1)
                                    .border(1.dp, CraftPalette.linBorder, shape)
                            ) {
                                CraftLedgerRow(record = rec, dark = true, onClick = { onRecordClick(rec) })
                            }
                        }
                    }
                }
            }
        }
    }

    if (showVehicleDialog) {
        AlertDialog(
            onDismissRequest = { showVehicleDialog = false },
            containerColor = if (dark) CraftPalette.linS1 else CraftPalette.rampWhite,
            title = { Text("切换当前车辆", fontWeight = FontWeight.SemiBold, color = p.textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    uiState.vehicles.forEach { vehicle ->
                        val active = uiState.activeVehicle?.id == vehicle.id
                        val shape = RoundedCornerShape(8.dp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(shape)
                                .background(
                                    if (active) {
                                        if (dark) Color(0x265E6AD2) else CraftPalette.rampStone
                                    } else Color.Transparent
                                )
                                .border(
                                    1.dp,
                                    if (active) (if (dark) CraftPalette.linAccent else CraftPalette.rampCharcoal) else p.hairline,
                                    shape
                                )
                                .clickable {
                                    onSwitchVehicle(vehicle.id)
                                    showVehicleDialog = false
                                }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = vehicle.name, fontSize = 14.5.sp, color = p.textPrimary)
                                if (vehicle.model.isNotBlank()) {
                                    Text(text = vehicle.model, fontSize = 12.sp, color = p.textSecondary)
                                }
                            }
                            if (active) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "当前车辆",
                                    tint = if (dark) CraftPalette.linAccentBright else CraftPalette.rampInk,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                    if (uiState.vehicles.size <= 1) {
                        Text(
                            text = "可在「设置」中添加更多车辆。",
                            fontSize = 12.sp,
                            color = p.textSecondary,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showVehicleDialog = false }) {
                    Text("关闭", color = p.accentText, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }
}

@Composable
private fun RampHomeHero(
    status: FullChargeReminderStatus,
    latestFullRangeKm: Int?,
    vehicleName: String,
    monthTotalFee: Double,
    monthKwh: Double,
    costPerKm: Double?,
    onAddNormal: () -> Unit,
    onQuickFullCharge: () -> Unit
) {
    val p = LocalAppPalette.current
    val leadPrimary = if (latestFullRangeKm != null) "$latestFullRangeKm km 满电续航" else "尚未录入满充"
    val leadMuted = when (status.level) {
        ReminderLevel.NO_RECORD -> "，记录首次充满后开启 ${status.cycleDays} 天周期提醒。"
        ReminderLevel.OK -> {
            val remaining = status.daysRemaining ?: 0
            if ((status.daysSinceLastFull ?: 0) == 0) "，今天已完成满充校准。"
            else "，距 ${status.cycleDays} 天校准还剩 $remaining 天。"
        }
        ReminderLevel.WARNING -> {
            val remaining = status.daysRemaining ?: 0
            "，距充满目标仅剩 $remaining 天，建议今明充满。"
        }
        ReminderLevel.OVERDUE -> {
            val overdue = ((status.daysSinceLastFull ?: status.cycleDays) - status.cycleDays).coerceAtLeast(0)
            if (overdue == 0) "，今日已满 ${status.cycleDays} 天，建议充满校准。"
            else "，已超期 $overdue 天未充满校准。"
        }
    }

    val statusTagText = when (status.level) {
        ReminderLevel.NO_RECORD -> "待首次校准"
        ReminderLevel.OK -> "校准第 ${status.daysSinceLastFull ?: 0}/${status.cycleDays} 天"
        ReminderLevel.WARNING -> "充满预告 第 ${status.daysSinceLastFull ?: status.warnStartDay} 天"
        ReminderLevel.OVERDUE -> "已超期未满充"
    }

    val (tagBg, tagFg) = when (status.level) {
        ReminderLevel.OK -> CraftPalette.rampLime to CraftPalette.rampInk
        ReminderLevel.WARNING -> p.warnSoft to p.warnAccent
        ReminderLevel.OVERDUE -> p.dangerSoft to p.dangerAccent
        ReminderLevel.NO_RECORD -> CraftPalette.rampStone to CraftPalette.rampMuted
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = CraftPalette.rampInk)) { append(leadPrimary) }
                withStyle(SpanStyle(color = CraftPalette.rampMuted)) { append(leadMuted) }
            },
            fontSize = 26.sp,
            fontWeight = FontWeight.Normal,
            lineHeight = 33.sp,
            letterSpacing = (-0.5).sp,
            style = TextStyle(fontFeatureSettings = "tnum")
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CraftPrimaryButton(
                text = "记录一次充电",
                onClick = onAddNormal,
                modifier = Modifier.weight(1.35f)
            )
            CraftSecondaryButton(
                text = "满充校准",
                onClick = onQuickFullCharge,
                modifier = Modifier.weight(1f)
            )
        }

        CraftPanel(featuredOutline = true, padding = 16.dp) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "本月概览  $vehicleName",
                    fontSize = 12.sp,
                    color = CraftPalette.rampMuted
                )
                CraftBadge(text = statusTagText, customBg = tagBg, customFg = tagFg)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                RampKpiCol("本月花费", Formatters.formatMoney(monthTotalFee), Modifier.weight(1f))
                RampKpiCol(
                    "每公里",
                    costPerKm?.let { "¥${Formatters.formatDecimal(it, 3)}" } ?: "--",
                    Modifier.weight(1f)
                )
                RampKpiCol(
                    "本月电量",
                    if (monthKwh > 0.0) "${Formatters.formatDecimal(monthKwh, 1)} 度" else "--",
                    Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun RampKpiCol(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(
            text = value,
            fontSize = 19.sp,
            fontWeight = FontWeight.Normal,
            color = CraftPalette.rampInk,
            letterSpacing = (-0.4).sp,
            style = TextStyle(fontFeatureSettings = "tnum"),
            maxLines = 1
        )
        Text(text = label, fontSize = 12.sp, color = CraftPalette.rampMuted)
    }
}

@Composable
private fun LinearHomeHero(
    status: FullChargeReminderStatus,
    latestFullRangeKm: Int?,
    latestOdometerKm: Int?,
    monthTotalFee: Double,
    monthKwh: Double,
    costPerKm: Double?,
    avgPricePerKwh: Double?,
    onAddNormal: () -> Unit,
    onQuickFullCharge: () -> Unit
) {
    val p = LocalAppPalette.current
    val elapsed = status.daysSinceLastFull ?: 0
    val cycle = status.cycleDays.coerceAtLeast(1)
    val badgeText = when (status.level) {
        ReminderLevel.NO_RECORD -> "待首次校准"
        ReminderLevel.OK -> "状态正常"
        ReminderLevel.WARNING -> "充满预告"
        ReminderLevel.OVERDUE -> "已超期"
    }
    val (badgeBg, badgeFg, barFill) = when (status.level) {
        ReminderLevel.OK -> Triple(Color(0x2A5E6AD2), CraftPalette.linAccentBright, CraftPalette.linAccent)
        ReminderLevel.WARNING -> Triple(p.warnSoft, p.warnAccent, p.warnAccent)
        ReminderLevel.OVERDUE -> Triple(p.dangerSoft, p.dangerAccent, p.dangerAccent)
        ReminderLevel.NO_RECORD -> Triple(CraftPalette.linS3, CraftPalette.linMuted, CraftPalette.linBorderStrong)
    }

    val segments = cycle.coerceIn(1, 14)
    val targetFilled = if (status.level == ReminderLevel.NO_RECORD) 0f else elapsed.coerceIn(0, segments).toFloat()
    val animatedFilled by animateFloatAsState(
        targetValue = targetFilled,
        animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
        label = "linear_cycle_progress"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        CraftPanel(padding = 16.dp) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (status.level == ReminderLevel.NO_RECORD) {
                        "满充校准  周期 $cycle 天"
                    } else {
                        "满充校准  第 $elapsed / $cycle 天"
                    },
                    fontSize = 12.sp,
                    color = CraftPalette.linMuted,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
                CraftBadge(text = badgeText, customBg = badgeBg, customFg = badgeFg)
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                if (latestFullRangeKm != null) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "$latestFullRangeKm",
                            fontSize = 36.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = CraftPalette.linInk,
                            letterSpacing = (-1.1).sp,
                            lineHeight = 38.sp,
                            style = TextStyle(fontFeatureSettings = "tnum")
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "km 满电续航",
                            fontSize = 13.sp,
                            color = CraftPalette.linMuted,
                            modifier = Modifier.padding(bottom = 5.dp)
                        )
                    }
                } else {
                    Text(
                        text = "尚未满充",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = CraftPalette.linInk,
                        letterSpacing = (-0.5).sp
                    )
                }

                latestOdometerKm?.let { odo ->
                    Text(
                        text = "总里程 ${Formatters.formatInt(odo)} km",
                        fontSize = 12.sp,
                        color = CraftPalette.linMuted,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                        modifier = Modifier.padding(bottom = 5.dp)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                for (i in 1..segments) {
                    val segAlpha = (animatedFilled - (i - 1)).coerceIn(0f, 1f)
                    val segColor = when {
                        segAlpha <= 0.05f -> CraftPalette.linBorder
                        i == elapsed && status.level == ReminderLevel.OK -> CraftPalette.linAccentBright.copy(alpha = segAlpha)
                        else -> barFill.copy(alpha = segAlpha)
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(segColor)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LinearMiniTile("本月花费", Formatters.formatMoney(monthTotalFee), Modifier.weight(1f))
                LinearMiniTile(
                    "每公里",
                    costPerKm?.let { "¥${Formatters.formatDecimal(it, 3)}" } ?: "--",
                    Modifier.weight(1f)
                )
                LinearMiniTile(
                    if (avgPricePerKwh != null) "度电均价" else "本月电量",
                    avgPricePerKwh?.let { "¥${Formatters.formatDecimal(it, 2)}" }
                        ?: if (monthKwh > 0.0) "${Formatters.formatDecimal(monthKwh, 1)} 度" else "--",
                    Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CraftPrimaryButton(
                    text = "记录一次充电",
                    onClick = onAddNormal,
                    modifier = Modifier.weight(1.35f)
                )
                CraftSecondaryButton(
                    text = "满充校准",
                    onClick = onQuickFullCharge,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun LinearMiniTile(label: String, value: String, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(8.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(CraftPalette.linS2)
            .border(1.dp, CraftPalette.linBorder, shape)
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(text = label, fontSize = 11.5.sp, color = CraftPalette.linSubtle)
        Text(
            text = value,
            fontSize = 14.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = CraftPalette.linInk,
            style = TextStyle(fontFeatureSettings = "tnum"),
            maxLines = 1
        )
    }
}

/**
 * Shared compact icon-based ledger metrics row (no middle dots, never wraps).
 * Order: 1) Charging energy (⚡)  2) Full-charge range (🔋)  3) Parking fee (🅿, public only).
 */
@Composable
fun LedgerMetricsRow(
    record: ChargingRecordEntity,
    textColor: Color,
    iconTint: Color = textColor,
    modifier: Modifier = Modifier
) {
    val isHome = record.chargeType == ChargeType.HOME
    val energy = record.energyKwh?.takeIf { it > 0.0 }
    val fullRange = if (record.isFullCharge) record.rangeAfterChargeKm else null
    val parking = if (!isHome && record.parkingFee > 0.0) record.parkingFee else null

    val hasAnyMetric = energy != null || fullRange != null || parking != null

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (!hasAnyMetric) {
            Text(
                text = when {
                    record.isFullCharge -> "已充满"
                    isHome -> "家充记录"
                    else -> "公充记录"
                },
                fontSize = 12.sp,
                color = textColor,
                maxLines = 1
            )
        } else {
            if (energy != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = "充电量",
                        tint = iconTint,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "${Formatters.formatDecimal(energy, 1)}kWh",
                        fontSize = 12.sp,
                        color = textColor,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                        maxLines = 1
                    )
                }
            }

            if (fullRange != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.BatteryChargingFull,
                        contentDescription = "续航",
                        tint = iconTint,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "${fullRange}km",
                        fontSize = 12.sp,
                        color = textColor,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                        maxLines = 1
                    )
                }
            }

            if (parking != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalParking,
                        contentDescription = "停车费",
                        tint = iconTint,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "¥${Formatters.formatDecimal(parking, 1)}",
                        fontSize = 12.sp,
                        color = textColor,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun CraftLedgerRow(
    record: ChargingRecordEntity,
    dark: Boolean,
    onClick: () -> Unit
) {
    val isHome = record.chargeType == ChargeType.HOME
    val title = if (isHome) "家用充电桩" else record.locationName?.takeIf { it.isNotBlank() } ?: "公共充电桩"
    val badgeText = when {
        record.isFullCharge -> "满充"
        isHome -> "家充"
        else -> "公充"
    }
    val subColor = if (dark) CraftPalette.linSubtle else CraftPalette.rampMuted
    val dateLabel = remember(record.chargeDateEpochDay) {
        Formatters.formatFriendlyDate(record.chargeDateEpochDay)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = if (dark) 14.dp else 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                CraftBadge(text = badgeText, highlighted = record.isFullCharge)
                Text(
                    text = title,
                    fontSize = 14.5.sp,
                    fontWeight = if (dark) FontWeight.Medium else FontWeight.Normal,
                    color = if (dark) CraftPalette.linInk else CraftPalette.rampInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(5.dp))
            LedgerMetricsRow(
                record = record,
                textColor = subColor
            )
            if (!record.note.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = record.note,
                    fontSize = 12.sp,
                    color = if (dark) CraftPalette.linMuted else CraftPalette.rampMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = Formatters.formatMoney(record.totalFee),
                fontSize = 16.sp,
                fontWeight = if (dark) FontWeight.Medium else FontWeight.Normal,
                color = if (dark) CraftPalette.linInk else CraftPalette.rampInk,
                style = TextStyle(fontFeatureSettings = "tnum"),
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = dateLabel,
                fontSize = 11.5.sp,
                color = subColor,
                style = TextStyle(fontFeatureSettings = "tnum"),
                maxLines = 1
            )
        }
    }
}
