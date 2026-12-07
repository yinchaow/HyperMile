package com.hypermile.app.ui.home

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hypermile.app.data.local.ChargeType
import com.hypermile.app.data.local.ChargingRecordEntity
import com.hypermile.app.domain.FullChargeReminderStatus
import com.hypermile.app.domain.ReminderLevel
import com.hypermile.app.ui.HyperMileUiState
import com.hypermile.app.ui.RecordFilter
import com.hypermile.app.ui.common.Formatters
import com.hypermile.app.ui.components.AiryCard
import com.hypermile.app.ui.components.InsetDivider
import com.hypermile.app.ui.components.MinimalPill
import com.hypermile.app.ui.craft.LedgerMetricsRow
import com.hypermile.app.ui.theme.LocalAppPalette
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun HomeScreen(
    uiState: HyperMileUiState,
    onSelectFilter: (RecordFilter) -> Unit,
    onSwitchVehicle: (Long) -> Unit,
    onQuickFullCharge: () -> Unit,
    onRecordClick: (ChargingRecordEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val p = LocalAppPalette.current
    val records = uiState.filteredRecords
    val vehicleName = uiState.activeVehicle?.name ?: "Model Y"
    val today = remember { LocalDate.now() }
    var showVehicleDialog by remember { mutableStateOf(false) }

    val groupedByMonth = remember(records) {
        records
            .groupBy { YearMonth.from(LocalDate.ofEpochDay(it.chargeDateEpochDay)) }
            .entries
            .sortedByDescending { it.key }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(p.background),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 112.dp)
    ) {
        // Brand Header with Quick Vehicle Switcher
        item(key = "header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "曜程",
                        style = MaterialTheme.typography.displaySmall,
                        color = p.textPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(p.accent)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "HyperMile",
                            style = MaterialTheme.typography.labelSmall,
                            color = p.textSecondary,
                            letterSpacing = 1.6.sp
                        )
                    }
                }

                val pillText = uiState.latestOdometerKm?.let { odo ->
                    "$vehicleName  ${Formatters.formatInt(odo)} km"
                } ?: vehicleName

                Row(
                    modifier = Modifier
                        .heightIn(min = 40.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(p.surface)
                        .semantics { role = Role.Button }
                        .clickable { showVehicleDialog = true }
                        .padding(horizontal = 13.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = pillText,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = p.textSecondary,
                        style = TextStyle(fontFeatureSettings = "tnum")
                    )
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "切换车辆",
                        tint = p.textSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        // Signature Airy Hero Card
        item(key = "hero") {
            Box(modifier = Modifier.padding(bottom = 16.dp)) {
                CalibrationHeroCard(
                    status = uiState.reminderStatus,
                    latestFullRangeKm = uiState.latestFullRangeKm,
                    monthTotalFee = uiState.currentMonthSummary.totalFee,
                    monthSessionCount = uiState.currentMonthSummary.sessionCount,
                    costPerKm = uiState.statistics.totalCostPerKm,
                    onQuickFullCharge = onQuickFullCharge
                )
            }
        }

        // Whisper-light Filter Pills
        item(key = "filters") {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 14.dp)
            ) {
                items(RecordFilter.entries) { filter ->
                    MinimalPill(
                        label = filter.label,
                        selected = uiState.recordFilter == filter,
                        onClick = { onSelectFilter(filter) }
                    )
                }
            }
        }

        // Row-level virtualized Month-Grouped Inset Sheets
        if (groupedByMonth.isEmpty()) {
            item(key = "empty") {
                EmptyStateCard(
                    hasAnyRecord = uiState.records.isNotEmpty(),
                    onQuickAdd = onQuickFullCharge
                )
            }
        } else {
            groupedByMonth.forEach { (ym, monthRecords) ->
                val monthTitle = if (ym.year == today.year) {
                    "${ym.monthValue} 月记录"
                } else {
                    "${ym.year} 年 ${ym.monthValue} 月"
                }
                val monthSum = monthRecords.sumOf { it.totalFee }

                item(key = "month_head_$ym") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 4.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = monthTitle,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = p.textPrimary
                        )
                        Text(
                            text = "${monthRecords.size} 次  ${Formatters.formatMoney(monthSum)}",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = p.textSecondary,
                            style = TextStyle(fontFeatureSettings = "tnum")
                        )
                    }
                }

                itemsIndexed(
                    items = monthRecords,
                    key = { _, rec -> rec.id }
                ) { idx, record ->
                    val isFirst = idx == 0
                    val isLast = idx == monthRecords.lastIndex
                    val topR = if (isFirst) 22.dp else 0.dp
                    val botR = if (isLast) 22.dp else 0.dp
                    val shape = RoundedCornerShape(
                        topStart = topR, topEnd = topR, bottomStart = botR, bottomEnd = botR
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = if (isLast) 10.dp else 0.dp)
                            .clip(shape)
                            .background(p.surface)
                    ) {
                        MinimalRecordRow(
                            record = record,
                            onClick = { onRecordClick(record) }
                        )
                        if (!isLast) {
                            InsetDivider(startIndent = 36.dp)
                        }
                    }
                }
            }
        }
    }

    if (showVehicleDialog) {
        AlertDialog(
            onDismissRequest = { showVehicleDialog = false },
            containerColor = p.surface,
            title = { Text("切换当前车辆", fontWeight = FontWeight.Bold, color = p.textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    uiState.vehicles.forEach { vehicle ->
                        val active = uiState.activeVehicle?.id == vehicle.id
                        val shape = RoundedCornerShape(14.dp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(shape)
                                .background(if (active) p.accentSoft else p.surfaceSoft)
                                .border(1.dp, if (active) p.accent else Color.Transparent, shape)
                                .clickable {
                                    onSwitchVehicle(vehicle.id)
                                    showVehicleDialog = false
                                }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = vehicle.name, fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold, color = p.textPrimary)
                                if (vehicle.model.isNotBlank()) {
                                    Text(text = vehicle.model, fontSize = 12.sp, color = p.textSecondary)
                                }
                            }
                            if (active) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "当前车辆",
                                    tint = p.accentText,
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
private fun CalibrationHeroCard(
    status: FullChargeReminderStatus,
    latestFullRangeKm: Int?,
    monthTotalFee: Double,
    monthSessionCount: Int,
    costPerKm: Double?,
    onQuickFullCharge: () -> Unit
) {
    val p = LocalAppPalette.current

    val (pillLabel, pillColor, pillBg, subText, arcProgress) = when (status.level) {
        ReminderLevel.NO_RECORD -> HeroVisual(
            label = "待首次满充校准",
            color = p.textSecondary,
            bg = p.surfaceSoft,
            sub = "录入首次充满电后，第 ${status.warnStartDay} 天起每日提醒",
            progress = 0f
        )

        ReminderLevel.OK -> {
            val elapsed = status.daysSinceLastFull ?: 0
            val remaining = status.daysRemaining ?: 0
            HeroVisual(
                label = if (elapsed == 0) "今天已完成充满" else "校准良好  第 $elapsed 天",
                color = p.okAccent,
                bg = p.okSoft,
                sub = "距 ${status.cycleDays} 天充满周期还剩 $remaining 天",
                progress = (elapsed.toFloat() / status.cycleDays.toFloat()).coerceIn(0.06f, 1f)
            )
        }

        ReminderLevel.WARNING -> {
            val elapsed = status.daysSinceLastFull ?: status.warnStartDay
            val remaining = status.daysRemaining ?: 0
            HeroVisual(
                label = "充满预告  第 $elapsed 天",
                color = p.warnAccent,
                bg = p.warnSoft,
                sub = "距 ${status.cycleDays} 天目标仅剩 $remaining 天，建议今明充满",
                progress = (elapsed.toFloat() / status.cycleDays.toFloat()).coerceIn(0f, 1f)
            )
        }

        ReminderLevel.OVERDUE -> {
            val elapsed = status.daysSinceLastFull ?: status.cycleDays
            val overdue = (elapsed - status.cycleDays).coerceAtLeast(0)
            HeroVisual(
                label = if (overdue == 0) "已满 ${status.cycleDays} 天  请充满" else "已超期 $overdue 天未充满",
                color = p.dangerAccent,
                bg = p.dangerSoft,
                sub = "建议尽快充满一次校准满电续航",
                progress = 1f
            )
        }
    }

    AiryCard(cornerRadius = 26.dp, padding = 20.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(pillBg)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(pillColor)
                    )
                    Text(
                        text = pillLabel,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = pillColor,
                        style = TextStyle(fontFeatureSettings = "tnum")
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (latestFullRangeKm != null) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "$latestFullRangeKm",
                            fontSize = 38.sp,
                            fontWeight = FontWeight.Bold,
                            color = p.textPrimary,
                            letterSpacing = (-1.2).sp,
                            lineHeight = 40.sp,
                            style = TextStyle(fontFeatureSettings = "tnum")
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "km 满电续航",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = p.textSecondary,
                            modifier = Modifier.padding(bottom = 5.dp)
                        )
                    }
                } else {
                    Text(
                        text = "尚未满充",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = p.textPrimary,
                        letterSpacing = (-0.5).sp
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = subText,
                    fontSize = 12.5.sp,
                    color = p.textSecondary
                )

                if (status.level != ReminderLevel.OK) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "去记录一次充满 →",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = p.accentText,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onQuickFullCharge)
                            .padding(vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            CalibrationArcRing(
                progress = arcProgress,
                ringColor = pillColor,
                elapsedDays = status.daysSinceLastFull,
                cycleDays = status.cycleDays
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
        HorizontalDivider(thickness = 0.6.dp, color = p.hairline)
        Spacer(modifier = Modifier.height(14.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "本月花费", fontSize = 12.sp, color = p.textSecondary)
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = Formatters.formatMoney(monthTotalFee),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = p.textPrimary,
                    letterSpacing = (-0.3).sp,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                if (costPerKm != null) {
                    Text(text = "综合每公里", fontSize = 12.sp, color = p.textSecondary)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "¥${Formatters.formatDecimal(costPerKm, 3)}",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = p.textPrimary,
                        letterSpacing = (-0.3).sp,
                        style = TextStyle(fontFeatureSettings = "tnum")
                    )
                } else {
                    Text(text = "本月充电", fontSize = 12.sp, color = p.textSecondary)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "$monthSessionCount 次",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = p.textPrimary,
                        letterSpacing = (-0.3).sp,
                        style = TextStyle(fontFeatureSettings = "tnum")
                    )
                }
            }
        }
    }
}

private data class HeroVisual(
    val label: String,
    val color: Color,
    val bg: Color,
    val sub: String,
    val progress: Float
)

@Composable
private fun CalibrationArcRing(
    progress: Float,
    ringColor: Color,
    elapsedDays: Int?,
    cycleDays: Int
) {
    val p = LocalAppPalette.current
    val trackColor = p.surfaceSoft
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
        label = "arc_progress"
    )

    Box(
        modifier = Modifier.size(86.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = 7.dp.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(size.width - strokePx, size.height - strokePx)
            val topLeft = Offset(inset, inset)

            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx)
            )
            if (animatedProgress > 0f) {
                drawArc(
                    color = ringColor,
                    startAngle = -90f,
                    sweepAngle = 360f * animatedProgress,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (elapsedDays != null) {
                Text(
                    text = "$elapsedDays",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = p.textPrimary,
                    lineHeight = 24.sp,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
                Text(
                    text = "/ ${cycleDays}天",
                    fontSize = 11.5.sp,
                    color = p.textSecondary,
                    lineHeight = 13.sp,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = null,
                    tint = p.textSecondary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
private fun MinimalRecordRow(
    record: ChargingRecordEntity,
    onClick: () -> Unit
) {
    val p = LocalAppPalette.current
    val isHome = record.chargeType == ChargeType.HOME
    val dotColor = if (isHome) p.homeAccent else p.publicAccent
    val title = if (isHome) {
        "家用充电桩"
    } else {
        record.locationName?.takeIf { it.isNotBlank() } ?: "公共充电桩"
    }
    val dateLabel = remember(record.chargeDateEpochDay) {
        Formatters.formatFriendlyDate(record.chargeDateEpochDay)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = p.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            LedgerMetricsRow(
                record = record,
                textColor = p.textSecondary
            )
            if (!record.note.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = record.note,
                    fontSize = 12.sp,
                    color = p.textSecondary.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = Formatters.formatMoney(record.totalFee),
                fontSize = 15.5.sp,
                fontWeight = FontWeight.Bold,
                color = p.textPrimary,
                style = TextStyle(fontFeatureSettings = "tnum"),
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = dateLabel,
                fontSize = 11.5.sp,
                color = p.textSecondary,
                style = TextStyle(fontFeatureSettings = "tnum"),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun EmptyStateCard(
    hasAnyRecord: Boolean,
    onQuickAdd: () -> Unit
) {
    val p = LocalAppPalette.current
    AiryCard(cornerRadius = 24.dp, padding = 28.dp) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = if (hasAnyRecord) "当前筛选下暂无记录" else "开始你的曜程账本",
                fontSize = 15.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = p.textPrimary
            )
            Text(
                text = if (hasAnyRecord) {
                    "切换上方筛选标签即可查看全部充电记录"
                } else {
                    "点击右下角“+”记录第一次充电，自动追踪电费、续航与每周充满周期"
                },
                fontSize = 12.5.sp,
                color = p.textSecondary
            )
            if (!hasAnyRecord) {
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(p.accent)
                        .semantics { role = Role.Button }
                        .clickable(onClick = onQuickAdd)
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "记录第一次充满",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = p.accentOn
                    )
                }
            }
        }
    }
}
