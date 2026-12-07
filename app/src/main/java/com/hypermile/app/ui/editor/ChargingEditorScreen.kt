package com.hypermile.app.ui.editor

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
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
import com.hypermile.app.ui.components.CapsuleToggleRow
import com.hypermile.app.ui.components.InlineInsetInputRow
import com.hypermile.app.ui.components.InsetDivider
import com.hypermile.app.ui.components.InsetSheet
import com.hypermile.app.ui.components.MinimalPill
import com.hypermile.app.ui.theme.LocalAppPalette
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChargingEditorScreen(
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
                    homeUnitPriceInput = Formatters.formatUnitPrice(
                        existing.unitPrice ?: defaultHomeUnitPrice
                    )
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
            maxEarlier != null && odo < maxEarlier ->
                "更早日期已有 ${Formatters.formatInt(maxEarlier)} km，请核对是否输错"
            minLater != null && odo > minLater ->
                "更晚日期记录为 ${Formatters.formatInt(minLater)} km，请核对是否输错"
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
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Minimal Modal Top Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .semantics { role = Role.Button }
                    .clickable(onClick = onBack)
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "取消",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = p.textSecondary
                )
            }
            Text(
                text = if (isEdit) "编辑记录" else "记充电",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = p.textPrimary
            )
            Box(
                modifier = Modifier
                    .heightIn(min = 42.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(p.accent)
                    .semantics { role = Role.Button }
                    .clickable { validateAndSubmit() }
                    .padding(horizontal = 18.dp, vertical = 9.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "完成",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = p.accentOn
                )
            }
        }

        // Centered Live Cost Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp, bottom = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CapsuleToggleRow(
                items = listOf(ChargeType.HOME, ChargeType.PUBLIC),
                selectedItem = chargeType,
                labelProvider = { if (it == ChargeType.HOME) "家用桩" else "公共桩" },
                onSelect = {
                    chargeType = it
                    clearAllErrors()
                },
                modifier = Modifier.width(220.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = Formatters.formatMoney(computedTotalFee),
                fontSize = 44.sp,
                fontWeight = FontWeight.Bold,
                color = p.textPrimary,
                letterSpacing = (-1.5).sp,
                style = TextStyle(fontFeatureSettings = "tnum")
            )

            Spacer(modifier = Modifier.height(4.dp))

            val formulaHint = if (chargeType == ChargeType.HOME) {
                val e = homeEnergyInput.ifBlank { "0" }
                "$e kWh × ¥$homeUnitPriceInput/度"
            } else {
                "充电费与停车费合计"
            }
            Text(
                text = formulaHint,
                fontSize = 12.5.sp,
                color = p.textSecondary,
                fontWeight = FontWeight.Medium,
                style = TextStyle(fontFeatureSettings = "tnum")
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Expanded 42dp Touch-Target Date Stepper Pill
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(p.surfaceSoft)
                    .padding(horizontal = 4.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .semantics { role = Role.Button }
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            chargeDateEpochDay -= 1L
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ChevronLeft,
                        contentDescription = "前一天",
                        tint = p.textPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Row(
                    modifier = Modifier
                        .heightIn(min = 40.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .semantics { role = Role.Button }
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
                        color = p.textPrimary,
                        fontWeight = FontWeight.SemiBold,
                        style = TextStyle(fontFeatureSettings = "tnum")
                    )
                }

                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .semantics { role = Role.Button }
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            chargeDateEpochDay += 1L
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = "后一天",
                        tint = p.textPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Frequent public charging locations strip
        if (chargeType == ChargeType.PUBLIC && locations.isNotEmpty()) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(locations.take(10), key = { it.id }) { loc ->
                    val selected = publicLocationInput.trim().equals(loc.name, ignoreCase = true)
                    MinimalPill(
                        label = loc.name,
                        selected = selected,
                        onClick = {
                            publicLocationInput = loc.name
                            publicLocationError = null
                        }
                    )
                }
            }
        }

        // Primary Grouped Inset Sheet with smooth Home/Public AnimatedContent
        InsetSheet(cornerRadius = 22.dp) {
            AnimatedContent(
                targetState = chargeType,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "classic_charge_type_fields"
            ) { type ->
                Column {
                    if (type == ChargeType.HOME) {
                        InlineInsetInputRow(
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
                        InsetDivider()
                        InlineInsetInputRow(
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
                        InlineInsetInputRow(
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
                            InsetDivider()
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(p.surfaceSoft.copy(alpha = 0.55f))
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = "匹配：", fontSize = 12.sp, color = p.textSecondary)
                                matchingLocationSuggestions.forEach { loc ->
                                    Text(
                                        text = loc.name,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = p.accentText,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(p.accentSoft)
                                            .clickable {
                                                publicLocationInput = loc.name
                                                publicLocationError = null
                                            }
                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                        InsetDivider()
                        InlineInsetInputRow(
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
                        InsetDivider()
                        InlineInsetInputRow(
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
                        InsetDivider()
                        InlineInsetInputRow(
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

            InsetDivider()

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "本次已充满",
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = p.textPrimary
                    )
                    Text(
                        text = if (isFullCharge) "重置 7 天充满倒计时" else "未充满可不填续航",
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
                        checkedThumbColor = p.accentOn,
                        checkedTrackColor = p.accent
                    )
                )
            }

            AnimatedVisibility(visible = isFullCharge) {
                Column {
                    InsetDivider()
                    InlineInsetInputRow(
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
                        accentValue = true,
                        keyboardType = KeyboardType.Number
                    )
                }
            }
        }

        // Secondary Optional Sheet
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "补充信息",
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = p.textSecondary,
                modifier = Modifier.padding(horizontal = 6.dp)
            )
            InsetSheet(cornerRadius = 22.dp) {
                val odoPlaceholder = latestOdometerKm?.let { "上次 ${Formatters.formatInt(it)}" } ?: "如 14280"
                InlineInsetInputRow(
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
                InsetDivider()
                InlineInsetInputRow(
                    label = "备注",
                    value = noteInput,
                    onValueChange = { noteInput = it },
                    placeholder = "如降温、高速补能",
                    imeAction = ImeAction.Done,
                    onImeAction = { validateAndSubmit() }
                )
            }
        }

        if (odometerWarning != null) {
            Row(
                modifier = Modifier.padding(horizontal = 6.dp),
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

        if (isEdit && loadedRecord != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "删除该条充电记录",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = p.dangerAccent,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { showDeleteConfirm = true }
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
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
                            val picked = Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                            chargeDateEpochDay = picked.toEpochDay()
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
            title = { Text("删除该条充电记录？", fontWeight = FontWeight.Bold) },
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
