package com.hypermile.app.ui.craft

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hypermile.app.data.local.ChargeType
import com.hypermile.app.data.local.ChargingLocationEntity
import com.hypermile.app.data.local.ChargingRecordEntity
import com.hypermile.app.data.preferences.DefaultChargeDateMode
import com.hypermile.app.data.repository.HyperMileRepository
import com.hypermile.app.ui.common.Formatters
import com.hypermile.app.ui.theme.LocalAppDarkTheme
import com.hypermile.app.ui.theme.LocalAppPalette
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CraftEditorScreen(
    editingRecordId: Long?,
    presetFullCharge: Boolean,
    defaultHomeUnitPrice: Double,
    defaultChargeDateMode: DefaultChargeDateMode,
    existingRecords: List<ChargingRecordEntity>,
    locations: List<ChargingLocationEntity>,
    latestOdometerKm: Int?,
    loadRecord: suspend (Long) -> ChargingRecordEntity?,
    onSave: (ChargingRecordEntity) -> Unit,
    onDelete: (ChargingRecordEntity) -> Unit,
    onBack: () -> Unit
) {
    val dark = LocalAppDarkTheme.current
    val p = LocalAppPalette.current
    val haptic = LocalHapticFeedback.current
    val isEdit = editingRecordId != null && editingRecordId > 0L
    var loadedRecord by remember { mutableStateOf<ChargingRecordEntity?>(null) }
    var initialized by remember { mutableStateOf(false) }

    var chargeDateEpochDay by remember {
        mutableLongStateOf(
            if (isEdit) LocalDate.now().toEpochDay()
            else defaultChargeDateMode.resolveInitialEpochDay()
        )
    }
    var chargeType by remember { mutableStateOf(ChargeType.HOME) }

    var homeEnergyInput by remember { mutableStateOf("") }
    var homeUnitPriceInput by remember { mutableStateOf(Formatters.formatUnitPrice(defaultHomeUnitPrice)) }

    var publicLocationInput by remember { mutableStateOf("") }
    var publicChargingFeeInput by remember { mutableStateOf("") }
    var publicParkingFeeInput by remember { mutableStateOf("") }
    var publicEnergyInput by remember { mutableStateOf("") }

    var isFullCharge by remember { mutableStateOf(presetFullCharge) }
    var rangeAfterChargeInput by remember { mutableStateOf("") }
    var odometerInput by remember { mutableStateOf("") }
    var noteInput by remember { mutableStateOf("") }

    // Per-field inline errors
    var homeEnergyError by remember { mutableStateOf<String?>(null) }
    var homePriceError by remember { mutableStateOf<String?>(null) }
    var publicLocationError by remember { mutableStateOf<String?>(null) }
    var publicFeeError by remember { mutableStateOf<String?>(null) }
    var publicParkingError by remember { mutableStateOf<String?>(null) }
    var publicEnergyError by remember { mutableStateOf<String?>(null) }
    var rangeError by remember { mutableStateOf<String?>(null) }
    var odometerError by remember { mutableStateOf<String?>(null) }

    var showDatePicker by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    fun clearAllErrors() {
        homeEnergyError = null
        homePriceError = null
        publicLocationError = null
        publicFeeError = null
        publicParkingError = null
        publicEnergyError = null
        rangeError = null
        odometerError = null
    }

    LaunchedEffect(editingRecordId) {
        if (isEdit && !initialized) {
            val existing = loadRecord(editingRecordId!!)
            if (existing != null) {
                loadedRecord = existing
                chargeDateEpochDay = existing.chargeDateEpochDay
                chargeType = existing.chargeType
                if (existing.chargeType == ChargeType.HOME) {
                    homeEnergyInput = existing.energyKwh?.let { Formatters.formatDecimal(it, 2) }.orEmpty()
                    homeUnitPriceInput = Formatters.formatUnitPrice(existing.unitPrice ?: defaultHomeUnitPrice)
                } else {
                    publicLocationInput = existing.locationName.orEmpty()
                    publicChargingFeeInput = Formatters.formatDecimal(existing.chargingFee, 2)
                    publicParkingFeeInput = if (existing.parkingFee > 0.0) {
                        Formatters.formatDecimal(existing.parkingFee, 2)
                    } else ""
                    publicEnergyInput = existing.energyKwh?.let { Formatters.formatDecimal(it, 2) }.orEmpty()
                }
                isFullCharge = existing.isFullCharge
                rangeAfterChargeInput = existing.rangeAfterChargeKm?.toString().orEmpty()
                odometerInput = existing.odometerKm?.toString().orEmpty()
                noteInput = existing.note.orEmpty()
            }
            initialized = true
        }
    }

    val computedTotalFee = remember(
        chargeType, homeEnergyInput, homeUnitPriceInput, publicChargingFeeInput, publicParkingFeeInput
    ) {
        when (chargeType) {
            ChargeType.HOME -> {
                val energy = homeEnergyInput.toDoubleOrNull() ?: 0.0
                val price = homeUnitPriceInput.toDoubleOrNull() ?: 0.0
                HyperMileRepository.roundCurrency(energy * price)
            }
            ChargeType.PUBLIC -> {
                val fee = publicChargingFeeInput.toDoubleOrNull() ?: 0.0
                val park = publicParkingFeeInput.toDoubleOrNull() ?: 0.0
                HyperMileRepository.roundCurrency(fee + park)
            }
        }
    }

    val odometerWarning = remember(odometerInput, chargeDateEpochDay, existingRecords, editingRecordId) {
        val odo = odometerInput.toIntOrNull() ?: return@remember null
        val others = existingRecords.filter { it.id != editingRecordId && it.odometerKm != null }
        val maxEarlier = others.filter { it.chargeDateEpochDay < chargeDateEpochDay }.maxOfOrNull { it.odometerKm!! }
        val minLater = others.filter { it.chargeDateEpochDay > chargeDateEpochDay }.minOfOrNull { it.odometerKm!! }
        when {
            maxEarlier != null && odo < maxEarlier -> "更早日期已有 ${Formatters.formatInt(maxEarlier)} km，请核对是否输错"
            minLater != null && odo > minLater -> "更晚日期记录为 ${Formatters.formatInt(minLater)} km，请核对是否输错"
            else -> null
        }
    }

    val matchingLocationSuggestions = remember(publicLocationInput, locations) {
        val query = publicLocationInput.trim()
        if (query.isEmpty()) emptyList()
        else locations.filter {
            it.name.contains(query, ignoreCase = true) && !it.name.equals(query, ignoreCase = true)
        }.take(4)
    }

    fun validateAndSubmit() {
        clearAllErrors()
        var hasError = false

        var energyKwh: Double? = null
        var unitPrice: Double? = null
        var chargingFee = 0.0
        var parkingFee = 0.0
        var locationName: String? = null

        when (chargeType) {
            ChargeType.HOME -> {
                val energy = homeEnergyInput.toDoubleOrNull()
                if (energy == null || energy <= 0.0) {
                    homeEnergyError = "请填写大于 0 的充电量"
                    hasError = true
                }
                val price = homeUnitPriceInput.toDoubleOrNull()
                if (price == null || price < 0.0) {
                    homePriceError = "请填写有效的单价"
                    hasError = true
                }
                if (energy != null && energy > 0.0 && price != null && price >= 0.0) {
                    energyKwh = energy
                    unitPrice = price
                    chargingFee = HyperMileRepository.roundCurrency(energy * price)
                }
            }
            ChargeType.PUBLIC -> {
                val loc = publicLocationInput.trim()
                if (loc.isEmpty()) {
                    publicLocationError = "请填写或选择公共充电地点"
                    hasError = true
                }
                val fee = publicChargingFeeInput.toDoubleOrNull()
                if (fee == null || fee < 0.0) {
                    publicFeeError = "请填写有效的充电费用"
                    hasError = true
                }
                val park = if (publicParkingFeeInput.isBlank()) 0.0 else {
                    publicParkingFeeInput.toDoubleOrNull()?.takeIf { it >= 0.0 } ?: run {
                        publicParkingError = "请填写有效的停车费"
                        hasError = true
                        0.0
                    }
                }
                val optEnergy = if (publicEnergyInput.isBlank()) null else {
                    publicEnergyInput.toDoubleOrNull()?.takeIf { it > 0.0 } ?: run {
                        publicEnergyError = "若填写充电量，需大于 0"
                        hasError = true
                        null
                    }
                }
                if (!hasError && fee != null) {
                    energyKwh = optEnergy
                    chargingFee = HyperMileRepository.roundCurrency(fee)
                    parkingFee = HyperMileRepository.roundCurrency(park)
                    locationName = loc
                }
            }
        }

        val rangeKm = if (isFullCharge) {
            val parsed = rangeAfterChargeInput.toIntOrNull()
            if (parsed == null || parsed <= 0) {
                rangeError = "已勾选本次已充满，请填写满电续航"
                hasError = true
                null
            } else parsed
        } else null

        val odoKm = if (odometerInput.isBlank()) null else {
            odometerInput.toIntOrNull()?.takeIf { it > 0 } ?: run {
                odometerError = "总里程需为大于 0 的整数"
                hasError = true
                null
            }
        }

        if (hasError) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            return
        }

        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        onSave(
            ChargingRecordEntity(
                id = loadedRecord?.id ?: 0L,
                vehicleId = loadedRecord?.vehicleId ?: 0L,
                chargeDateEpochDay = chargeDateEpochDay,
                chargeType = chargeType,
                energyKwh = energyKwh,
                unitPrice = unitPrice,
                chargingFee = chargingFee,
                parkingFee = parkingFee,
                locationName = locationName,
                isFullCharge = isFullCharge,
                rangeAfterChargeKm = rangeKm,
                odometerKm = odoKm,
                note = noteInput.trim().ifBlank { null },
                createdAt = loadedRecord?.createdAt ?: System.currentTimeMillis()
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(p.background)
            .navigationBarsPadding()
            .imePadding()
    ) {
        CraftTopBar(
            title = if (isEdit) "编辑充电记录" else "记一笔充电",
            leadingActionLabel = "取消",
            onLeadingActionClick = onBack,
            actionLabel = "保存",
            onActionClick = { validateAndSubmit() }
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Live Cost & Date Stepper Panel
            CraftPanel(padding = 16.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (chargeType == ChargeType.HOME) {
                            "${homeEnergyInput.ifBlank { "0" }} kWh × ¥$homeUnitPriceInput/度"
                        } else {
                            "充电费与停车费合计"
                        },
                        fontSize = 12.sp,
                        color = p.textSecondary,
                        style = TextStyle(fontFeatureSettings = "tnum")
                    )
                    Text(text = "实时核算金额", fontSize = 12.sp, color = p.textSecondary)
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = Formatters.formatMoney(computedTotalFee),
                    fontSize = 40.sp,
                    fontWeight = if (dark) FontWeight.SemiBold else FontWeight.Normal,
                    color = p.textPrimary,
                    letterSpacing = (-1.2).sp,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(thickness = 1.dp, color = p.hairline)
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CraftFilterTab(
                        label = "‹ 前一天",
                        selected = false,
                        onClick = { chargeDateEpochDay -= 1L }
                    )
                    Row(
                        modifier = Modifier
                            .heightIn(min = 40.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { showDatePicker = true }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarToday,
                            contentDescription = "选择日期",
                            tint = p.textSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = Formatters.formatFriendlyDate(chargeDateEpochDay),
                            fontSize = 13.5.sp,
                            fontWeight = if (dark) FontWeight.Medium else FontWeight.Normal,
                            color = p.textPrimary,
                            style = TextStyle(fontFeatureSettings = "tnum")
                        )
                    }
                    CraftFilterTab(
                        label = "后一天 ›",
                        selected = false,
                        onClick = { chargeDateEpochDay += 1L }
                    )
                }
            }

            // Home / Public Switch
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CraftFilterTab(
                    label = "家用桩",
                    selected = chargeType == ChargeType.HOME,
                    onClick = {
                        chargeType = ChargeType.HOME
                        clearAllErrors()
                    },
                    modifier = Modifier.weight(1f)
                )
                CraftFilterTab(
                    label = "公共桩",
                    selected = chargeType == ChargeType.PUBLIC,
                    onClick = {
                        chargeType = ChargeType.PUBLIC
                        clearAllErrors()
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            // Primary Inputs with smooth AnimatedContent
            AnimatedContent(
                targetState = chargeType,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "craft_charge_type_fields"
            ) { type ->
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (type == ChargeType.HOME) {
                        CraftInputRow(
                            label = "充电量",
                            required = true,
                            errorText = homeEnergyError,
                            value = homeEnergyInput,
                            onValueChange = {
                                homeEnergyInput = Formatters.sanitizeDecimalInput(it, 2)
                                homeEnergyError = null
                            },
                            placeholder = "输入充电量",
                            suffix = "kWh",
                            keyboardType = KeyboardType.Decimal
                        )
                        CraftInputRow(
                            label = "本次电价",
                            errorText = homePriceError,
                            value = homeUnitPriceInput,
                            onValueChange = {
                                homeUnitPriceInput = Formatters.sanitizeDecimalInput(it, 4)
                                homePriceError = null
                            },
                            placeholder = "0.30",
                            prefix = "¥",
                            suffix = "/度",
                            keyboardType = KeyboardType.Decimal
                        )
                    } else {
                        if (locations.isNotEmpty()) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(locations.take(10), key = { it.id }) { loc ->
                                    CraftFilterTab(
                                        label = loc.name,
                                        selected = publicLocationInput.trim().equals(loc.name, ignoreCase = true),
                                        onClick = {
                                            publicLocationInput = loc.name
                                            publicLocationError = null
                                        }
                                    )
                                }
                            }
                        }
                        CraftInputRow(
                            label = "充电地点",
                            required = true,
                            errorText = publicLocationError,
                            value = publicLocationInput,
                            onValueChange = {
                                publicLocationInput = it
                                publicLocationError = null
                            },
                            placeholder = "如 万象城B2"
                        )
                        if (matchingLocationSuggestions.isNotEmpty()) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = "匹配：", fontSize = 12.sp, color = p.textSecondary)
                                matchingLocationSuggestions.forEach { loc ->
                                    CraftFilterTab(
                                        label = loc.name,
                                        selected = false,
                                        onClick = {
                                            publicLocationInput = loc.name
                                            publicLocationError = null
                                        }
                                    )
                                }
                            }
                        }
                        CraftInputRow(
                            label = "充电费用",
                            required = true,
                            errorText = publicFeeError,
                            value = publicChargingFeeInput,
                            onValueChange = {
                                publicChargingFeeInput = Formatters.sanitizeDecimalInput(it, 2)
                                publicFeeError = null
                            },
                            placeholder = "0.00",
                            prefix = "¥",
                            keyboardType = KeyboardType.Decimal
                        )
                        CraftInputRow(
                            label = "停车费",
                            errorText = publicParkingError,
                            value = publicParkingFeeInput,
                            onValueChange = {
                                publicParkingFeeInput = Formatters.sanitizeDecimalInput(it, 2)
                                publicParkingError = null
                            },
                            placeholder = "0",
                            prefix = "¥",
                            keyboardType = KeyboardType.Decimal
                        )
                        CraftInputRow(
                            label = "充电量",
                            errorText = publicEnergyError,
                            value = publicEnergyInput,
                            onValueChange = {
                                publicEnergyInput = Formatters.sanitizeDecimalInput(it, 2)
                                publicEnergyError = null
                            },
                            placeholder = "用于计算电耗",
                            suffix = "kWh",
                            keyboardType = KeyboardType.Decimal
                        )
                    }
                }
            }

            // Full Charge Calibration Block
            CraftPanel(featuredOutline = isFullCharge, padding = 14.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "本次已充满",
                            fontSize = 14.sp,
                            fontWeight = if (dark) FontWeight.Medium else FontWeight.Normal,
                            color = p.textPrimary
                        )
                        Text(
                            text = if (isFullCharge) "重置 7 天满充校准周期" else "未充满可不填续航",
                            fontSize = 12.sp,
                            color = p.textSecondary
                        )
                    }
                    Switch(
                        checked = isFullCharge,
                        onCheckedChange = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            isFullCharge = it
                            rangeError = null
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = if (dark) CraftPalette.linAccent else CraftPalette.rampCharcoal
                        )
                    )
                }
                AnimatedVisibility(visible = isFullCharge) {
                    Column {
                        Spacer(modifier = Modifier.height(10.dp))
                        CraftInputRow(
                            label = "满电续航",
                            required = true,
                            errorText = rangeError,
                            value = rangeAfterChargeInput,
                            onValueChange = {
                                rangeAfterChargeInput = Formatters.sanitizeIntegerInput(it)
                                rangeError = null
                            },
                            placeholder = "如 435",
                            suffix = "km",
                            keyboardType = KeyboardType.Number
                        )
                    }
                }
            }

            // Supplementary Optional Section
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = "补充信息", fontSize = 12.5.sp, color = p.textSecondary)
                val odoPlaceholder = latestOdometerKm?.let { "上次 ${Formatters.formatInt(it)}" } ?: "如 14280"
                CraftInputRow(
                    label = "当前总里程",
                    errorText = odometerError,
                    value = odometerInput,
                    onValueChange = {
                        odometerInput = Formatters.sanitizeIntegerInput(it)
                        odometerError = null
                    },
                    placeholder = odoPlaceholder,
                    suffix = "km",
                    keyboardType = KeyboardType.Number
                )
                CraftInputRow(
                    label = "备注",
                    value = noteInput,
                    onValueChange = { noteInput = it },
                    placeholder = "如降温、高速补能",
                    imeAction = ImeAction.Done,
                    onImeAction = { validateAndSubmit() }
                )
            }

            if (odometerWarning != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WarningAmber,
                        contentDescription = null,
                        tint = p.warnAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(text = odometerWarning, fontSize = 12.sp, color = p.warnAccent)
                }
            }

            CraftPrimaryButton(
                text = if (isEdit) "保存修改" else "保存充电记录",
                onClick = { validateAndSubmit() },
                modifier = Modifier.fillMaxWidth()
            )

            if (isEdit && loadedRecord != null) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "删除该条充电记录",
                        fontSize = 13.5.sp,
                        color = p.dangerAccent,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { showDeleteConfirm = true }
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (showDatePicker) {
        val initialMillis = LocalDate.ofEpochDay(chargeDateEpochDay)
            .atStartOfDay(ZoneOffset.UTC)
            .toInstant()
            .toEpochMilli()
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { millis ->
                            chargeDateEpochDay = Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                                .toEpochDay()
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("确定", color = p.accentText, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("取消", color = p.textSecondary)
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    if (showDeleteConfirm && loadedRecord != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("删除该条充电记录？", fontWeight = FontWeight.SemiBold) },
            text = { Text("删除后无法撤销，如有备份可通过 JSON 恢复。") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete(loadedRecord!!)
                    }
                ) {
                    Text("删除", color = p.dangerAccent, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("取消", color = p.textSecondary)
                }
            }
        )
    }
}
