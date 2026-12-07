package com.hypermile.app.ui.craft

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hypermile.app.data.local.ChargingLocationEntity
import com.hypermile.app.data.local.VehicleEntity
import com.hypermile.app.data.preferences.AppThemeMode
import com.hypermile.app.data.preferences.AppUiStyle
import com.hypermile.app.data.preferences.DefaultChargeDateMode
import com.hypermile.app.reminder.NotificationHelper
import com.hypermile.app.ui.HyperMileUiState
import com.hypermile.app.ui.common.Formatters
import com.hypermile.app.ui.components.DeveloperColophon
import com.hypermile.app.ui.components.SoftDialogField
import com.hypermile.app.ui.theme.LocalAppDarkTheme
import com.hypermile.app.ui.theme.LocalAppPalette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CraftSettingsScreen(
    uiState: HyperMileUiState,
    onUpdateUiStyle: (AppUiStyle) -> Unit,
    onUpdateThemeMode: (AppThemeMode) -> Unit,
    onUpdateHomeUnitPrice: (Double) -> Unit,
    onUpdateDefaultChargeDateMode: (DefaultChargeDateMode) -> Unit,
    onUpdateReminderEnabled: (Boolean) -> Unit,
    onUpdateReminderTime: (Int, Int) -> Unit,
    onUpdateReminderDays: (Int, Int) -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onSendTestNotification: () -> Unit,
    onAddLocation: (String) -> Unit,
    onRenameOrMergeLocation: (Long, String) -> Unit,
    onDeleteLocation: (ChargingLocationEntity) -> Unit,
    onAddVehicle: (String, String) -> Unit,
    onRenameVehicle: (VehicleEntity, String, String) -> Unit,
    onSwitchVehicle: (Long) -> Unit,
    onDeleteVehicle: (VehicleEntity) -> Unit,
    onBackupJsonSaf: () -> Unit,
    onUploadGoogleDrive: () -> Unit,
    onRestoreJsonSaf: () -> Unit,
    onExportCsvSaf: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val dark = LocalAppDarkTheme.current
    val p = LocalAppPalette.current
    val settings = uiState.settings
    val hasNotificationPermission = NotificationHelper.hasNotificationPermission(context)

    var showPriceDialog by remember { mutableStateOf(false) }
    var showReminderTimeDialog by remember { mutableStateOf(false) }
    var showReminderRuleDialog by remember { mutableStateOf(false) }
    var showAddLocationDialog by remember { mutableStateOf(false) }
    var editingLocation by remember { mutableStateOf<ChargingLocationEntity?>(null) }
    var showAddVehicleDialog by remember { mutableStateOf(false) }
    var editingVehicle by remember { mutableStateOf<VehicleEntity?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(p.background)
    ) {
        CraftTopBar(title = "设置", subtitle = "曜程")

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. UI Style & Dark/Light Mode
            item {
                CraftSettingsGroup(title = "界面风格与外观") {
                    CraftPanel(padding = 0.dp) {
                        AppUiStyle.entries.forEach { style ->
                            val selected = settings.uiStyle == style
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onUpdateUiStyle(style) }
                                    .padding(horizontal = 15.dp, vertical = 13.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = style.label,
                                            fontSize = 14.sp,
                                            fontWeight = if (selected && dark) FontWeight.Medium else FontWeight.Normal,
                                            color = p.textPrimary
                                        )
                                        if (selected) {
                                            CraftBadge(text = "当前使用", highlighted = true)
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = style.subtitle,
                                        fontSize = 12.sp,
                                        color = p.textSecondary
                                    )
                                }
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "已选",
                                        tint = if (dark) CraftPalette.linAccentBright else CraftPalette.rampInk,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            HorizontalDivider(thickness = 1.dp, color = p.hairline)
                        }

                        // Swatch identity strip for Craft mode
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 15.dp, vertical = 11.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "浅色极简账本  深色暗黑座舱",
                                fontSize = 12.sp,
                                color = p.textSecondary
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                listOf(
                                    CraftPalette.rampWhite,
                                    CraftPalette.rampLime,
                                    CraftPalette.linCanvas,
                                    CraftPalette.linAccent
                                ).forEach { swatch ->
                                    Box(
                                        modifier = Modifier
                                            .size(13.dp)
                                            .clip(RoundedCornerShape(3.dp))
                                            .background(swatch)
                                            .border(0.6.dp, p.hairline, RoundedCornerShape(3.dp))
                                    )
                                }
                            }
                        }
                        HorizontalDivider(thickness = 1.dp, color = p.hairline)

                        // Light / Dark / System mode
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 15.dp, vertical = 13.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(text = "深浅模式", fontSize = 12.5.sp, color = p.textSecondary)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AppThemeMode.entries.forEach { mode ->
                                    CraftFilterTab(
                                        label = mode.label,
                                        selected = settings.themeMode == mode,
                                        onClick = { onUpdateThemeMode(mode) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. Recording Defaults & Reminder
            item {
                CraftSettingsGroup(title = "记账与充满提醒") {
                    CraftPanel(padding = 0.dp) {
                        CraftSettingNavRow(
                            title = "默认谷电单价",
                            subtitle = "记家充时自动带入，可单次改价",
                            value = "¥${Formatters.formatUnitPrice(settings.defaultHomeUnitPrice)}/度",
                            onClick = { showPriceDialog = true }
                        )
                        HorizontalDivider(thickness = 1.dp, color = p.hairline)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 15.dp, vertical = 13.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Column {
                                Text(text = "新建记录默认日期", fontSize = 14.sp, color = p.textPrimary)
                                Text(text = "适合隔天补记前一晚谷电充电", fontSize = 12.sp, color = p.textSecondary)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                DefaultChargeDateMode.entries.forEach { mode ->
                                    CraftFilterTab(
                                        label = mode.label,
                                        selected = settings.defaultChargeDateMode == mode,
                                        onClick = { onUpdateDefaultChargeDateMode(mode) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                        HorizontalDivider(thickness = 1.dp, color = p.hairline)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 15.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = "每周充满本地通知", fontSize = 14.sp, color = p.textPrimary)
                                Text(
                                    text = "第 ${settings.reminderWarnDay} 天起每日提醒，满 ${settings.fullChargeCycleDays} 天强提醒",
                                    fontSize = 12.sp,
                                    color = p.textSecondary
                                )
                            }
                            Switch(
                                checked = settings.reminderEnabled,
                                onCheckedChange = { enabled ->
                                    if (enabled && !hasNotificationPermission) onRequestNotificationPermission()
                                    onUpdateReminderEnabled(enabled)
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = if (dark) CraftPalette.linAccent else CraftPalette.rampCharcoal
                                )
                            )
                        }
                        if (!hasNotificationPermission && settings.reminderEnabled) {
                            HorizontalDivider(thickness = 1.dp, color = p.hairline)
                            CraftSettingActionRow(
                                label = "尚未授予通知权限，点此开启",
                                onClick = onRequestNotificationPermission
                            )
                        }
                        HorizontalDivider(thickness = 1.dp, color = p.hairline)
                        CraftSettingNavRow(
                            title = "每日提醒时间",
                            subtitle = "建议设为晚上插枪前",
                            value = Formatters.formatTime(settings.reminderHour, settings.reminderMinute),
                            onClick = { showReminderTimeDialog = true }
                        )
                        HorizontalDivider(thickness = 1.dp, color = p.hairline)
                        CraftSettingNavRow(
                            title = "提醒周期天数",
                            subtitle = "预告起点 / 目标周期",
                            value = "第 ${settings.reminderWarnDay} 天 / ${settings.fullChargeCycleDays} 天",
                            onClick = { showReminderRuleDialog = true }
                        )
                        HorizontalDivider(thickness = 1.dp, color = p.hairline)
                        CraftSettingActionRow(
                            label = "发送一条测试通知",
                            onClick = {
                                if (!hasNotificationPermission) onRequestNotificationPermission()
                                else onSendTestNotification()
                            }
                        )
                    }
                }
            }

            // 3. Frequent Public Charging Locations
            item {
                CraftSettingsGroup(
                    title = "常去公共充电地点  ${uiState.locations.size}",
                    trailingAction = {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { showAddLocationDialog = true }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "新增地点", tint = p.textPrimary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(text = "新增", fontSize = 13.sp, color = p.textPrimary)
                        }
                    }
                ) {
                    CraftPanel(padding = 0.dp) {
                        if (uiState.locations.isEmpty()) {
                            Text(
                                text = "记录一次公共充电后会自动记住地点，也可点击右上角新增。",
                                fontSize = 12.5.sp,
                                color = p.textSecondary,
                                modifier = Modifier.padding(15.dp)
                            )
                        } else {
                            uiState.locations.forEachIndexed { idx, loc ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 15.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(text = loc.name, fontSize = 14.sp, color = p.textPrimary)
                                        Text(text = "已使用 ${loc.usageCount} 次", fontSize = 12.sp, color = p.textSecondary)
                                    }
                                    IconButton(onClick = { editingLocation = loc }) {
                                        Icon(Icons.Rounded.Edit, contentDescription = "重命名", tint = p.textSecondary, modifier = Modifier.size(17.dp))
                                    }
                                    IconButton(onClick = { onDeleteLocation(loc) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "移除", tint = p.textSecondary, modifier = Modifier.size(17.dp))
                                    }
                                }
                                if (idx < uiState.locations.lastIndex) {
                                    HorizontalDivider(thickness = 1.dp, color = p.hairline)
                                }
                            }
                        }
                    }
                }
            }

            // 4. Vehicle Management
            item {
                CraftSettingsGroup(
                    title = "车辆管理",
                    trailingAction = {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { showAddVehicleDialog = true }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "添加车辆", tint = p.textPrimary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(text = "添加", fontSize = 13.sp, color = p.textPrimary)
                        }
                    }
                ) {
                    CraftPanel(padding = 0.dp) {
                        uiState.vehicles.forEachIndexed { idx, vehicle ->
                            val isActive = uiState.activeVehicle?.id == vehicle.id
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { if (!isActive) onSwitchVehicle(vehicle.id) }
                                    .padding(start = 15.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(text = vehicle.name, fontSize = 14.sp, color = p.textPrimary)
                                        if (isActive) CraftBadge(text = "当前车辆", highlighted = true)
                                    }
                                    if (vehicle.model.isNotBlank()) {
                                        Text(text = vehicle.model, fontSize = 12.sp, color = p.textSecondary)
                                    }
                                }
                                IconButton(onClick = { editingVehicle = vehicle }) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "编辑", tint = p.textSecondary, modifier = Modifier.size(17.dp))
                                }
                                if (uiState.vehicles.size > 1) {
                                    IconButton(onClick = { onDeleteVehicle(vehicle) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "删除", tint = p.dangerAccent, modifier = Modifier.size(17.dp))
                                    }
                                }
                            }
                            if (idx < uiState.vehicles.lastIndex) {
                                HorizontalDivider(thickness = 1.dp, color = p.hairline)
                            }
                        }
                    }
                }
            }

            // 5. Data Backup & Export
            item {
                CraftSettingsGroup(title = "数据备份与导出") {
                    CraftPanel(padding = 14.dp) {
                        CraftPrimaryButton(
                            text = "备份到 Google Drive",
                            onClick = onUploadGoogleDrive,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CraftSecondaryButton(
                                text = "本地备份 JSON",
                                onClick = onBackupJsonSaf,
                                stoneSurface = true,
                                modifier = Modifier.weight(1f)
                            )
                            CraftSecondaryButton(
                                text = "恢复备份",
                                onClick = onRestoreJsonSaf,
                                stoneSurface = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        CraftSecondaryButton(
                            text = "导出 CSV 账单表格",
                            onClick = onExportCsvSaf,
                            stoneSurface = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // 6. Version & Developer Colophon (Preserved!)
            item {
                DeveloperColophon()
            }
        }
    }

    // Dialogs (reuse same clean logic as Classic)
    if (showPriceDialog) {
        var input by remember { mutableStateOf(Formatters.formatUnitPrice(settings.defaultHomeUnitPrice)) }
        AlertDialog(
            onDismissRequest = { showPriceDialog = false },
            title = { Text("修改默认谷电单价", fontWeight = FontWeight.SemiBold) },
            text = {
                SoftDialogField(
                    value = input,
                    onValueChange = { input = Formatters.sanitizeDecimalInput(it, 4) },
                    label = "谷电单价",
                    placeholder = "0.30",
                    suffixText = "元/度",
                    keyboardType = KeyboardType.Decimal
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        input.toDoubleOrNull()?.takeIf { it >= 0.0 }?.let {
                            onUpdateHomeUnitPrice(it)
                            showPriceDialog = false
                        }
                    }
                ) { Text("保存", color = p.accentText, fontWeight = FontWeight.SemiBold) }
            },
            dismissButton = {
                TextButton(onClick = { showPriceDialog = false }) { Text("取消", color = p.textSecondary) }
            }
        )
    }

    if (showReminderTimeDialog) {
        val timePickerState = rememberTimePickerState(
            initialHour = settings.reminderHour,
            initialMinute = settings.reminderMinute,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { showReminderTimeDialog = false },
            containerColor = p.surface,
            title = { Text("设置每日提醒时间", fontWeight = FontWeight.SemiBold, color = p.textPrimary) },
            text = {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    TimePicker(
                        state = timePickerState,
                        colors = TimePickerDefaults.colors(
                            clockDialColor = p.surfaceSoft,
                            selectorColor = p.accent,
                            containerColor = p.surface,
                            clockDialSelectedContentColor = p.accentOn,
                            clockDialUnselectedContentColor = p.textPrimary,
                            timeSelectorSelectedContainerColor = p.accentSoft,
                            timeSelectorUnselectedContainerColor = p.surfaceSoft,
                            timeSelectorSelectedContentColor = p.accentText,
                            timeSelectorUnselectedContentColor = p.textPrimary
                        )
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onUpdateReminderTime(timePickerState.hour, timePickerState.minute)
                        showReminderTimeDialog = false
                    }
                ) { Text("确定", color = p.accentText, fontWeight = FontWeight.SemiBold) }
            },
            dismissButton = {
                TextButton(onClick = { showReminderTimeDialog = false }) { Text("取消", color = p.textSecondary) }
            }
        )
    }

    if (showReminderRuleDialog) {
        var warnInput by remember { mutableStateOf(settings.reminderWarnDay.toString()) }
        var cycleInput by remember { mutableStateOf(settings.fullChargeCycleDays.toString()) }
        AlertDialog(
            onDismissRequest = { showReminderRuleDialog = false },
            title = { Text("设置充满提醒周期", fontWeight = FontWeight.SemiBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SoftDialogField(
                        value = warnInput,
                        onValueChange = { warnInput = it.filter { c -> c.isDigit() }.take(2) },
                        label = "开始每日预告天数",
                        placeholder = "默认 5",
                        suffixText = "天",
                        keyboardType = KeyboardType.Number
                    )
                    SoftDialogField(
                        value = cycleInput,
                        onValueChange = { cycleInput = it.filter { c -> c.isDigit() }.take(2) },
                        label = "充满目标周期天数",
                        placeholder = "默认 7",
                        suffixText = "天",
                        keyboardType = KeyboardType.Number
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val w = warnInput.toIntOrNull() ?: settings.reminderWarnDay
                        val c = cycleInput.toIntOrNull() ?: settings.fullChargeCycleDays
                        onUpdateReminderDays(w, c)
                        showReminderRuleDialog = false
                    }
                ) { Text("保存", color = p.accentText, fontWeight = FontWeight.SemiBold) }
            },
            dismissButton = {
                TextButton(onClick = { showReminderRuleDialog = false }) { Text("取消", color = p.textSecondary) }
            }
        )
    }

    if (showAddLocationDialog) {
        var input by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddLocationDialog = false },
            title = { Text("新增常去充电地点", fontWeight = FontWeight.SemiBold) },
            text = {
                SoftDialogField(
                    value = input,
                    onValueChange = { input = it },
                    label = "地点 / 停车场名称",
                    placeholder = "如 万象城B2、公司地库"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (input.isNotBlank()) {
                            onAddLocation(input)
                            showAddLocationDialog = false
                        }
                    }
                ) { Text("添加", color = p.accentText, fontWeight = FontWeight.SemiBold) }
            },
            dismissButton = {
                TextButton(onClick = { showAddLocationDialog = false }) { Text("取消", color = p.textSecondary) }
            }
        )
    }

    editingLocation?.let { loc ->
        var input by remember(loc.id) { mutableStateOf(loc.name) }
        AlertDialog(
            onDismissRequest = { editingLocation = null },
            title = { Text("重命名 / 合并地点", fontWeight = FontWeight.SemiBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("将同步更新所有历史记录；若改名为已有地点将自动合并统计。", fontSize = 12.sp, color = p.textSecondary)
                    SoftDialogField(
                        value = input,
                        onValueChange = { input = it },
                        label = "新地点名称",
                        placeholder = loc.name
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (input.isNotBlank()) {
                            onRenameOrMergeLocation(loc.id, input)
                            editingLocation = null
                        }
                    }
                ) { Text("确认", color = p.accentText, fontWeight = FontWeight.SemiBold) }
            },
            dismissButton = {
                TextButton(onClick = { editingLocation = null }) { Text("取消", color = p.textSecondary) }
            }
        )
    }

    if (showAddVehicleDialog) {
        var name by remember { mutableStateOf("") }
        var model by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddVehicleDialog = false },
            title = { Text("添加新车辆", fontWeight = FontWeight.SemiBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SoftDialogField(value = name, onValueChange = { name = it }, label = "车辆名称", required = true, placeholder = "如 Model 3")
                    SoftDialogField(value = model, onValueChange = { model = it }, label = "型号备注", placeholder = "如 2026 后驱版")
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (name.isNotBlank()) {
                            onAddVehicle(name, model)
                            showAddVehicleDialog = false
                        }
                    }
                ) { Text("添加", color = p.accentText, fontWeight = FontWeight.SemiBold) }
            },
            dismissButton = {
                TextButton(onClick = { showAddVehicleDialog = false }) { Text("取消", color = p.textSecondary) }
            }
        )
    }

    editingVehicle?.let { vehicle ->
        var name by remember(vehicle.id) { mutableStateOf(vehicle.name) }
        var model by remember(vehicle.id) { mutableStateOf(vehicle.model) }
        AlertDialog(
            onDismissRequest = { editingVehicle = null },
            title = { Text("编辑车辆信息", fontWeight = FontWeight.SemiBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SoftDialogField(value = name, onValueChange = { name = it }, label = "车辆名称", required = true, placeholder = vehicle.name)
                    SoftDialogField(value = model, onValueChange = { model = it }, label = "型号备注", placeholder = "如 Tesla Model Y")
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (name.isNotBlank()) {
                            onRenameVehicle(vehicle, name, model)
                            editingVehicle = null
                        }
                    }
                ) { Text("保存", color = p.accentText, fontWeight = FontWeight.SemiBold) }
            },
            dismissButton = {
                TextButton(onClick = { editingVehicle = null }) { Text("取消", color = p.textSecondary) }
            }
        )
    }
}

@Composable
private fun CraftSettingsGroup(
    title: String,
    trailingAction: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val p = LocalAppPalette.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = title, fontSize = 12.sp, color = p.textSecondary)
            trailingAction?.invoke()
        }
        content()
    }
}

@Composable
private fun CraftSettingNavRow(
    title: String,
    subtitle: String? = null,
    value: String? = null,
    onClick: () -> Unit
) {
    val p = LocalAppPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 15.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontSize = 14.sp, color = p.textPrimary)
            if (!subtitle.isNullOrBlank()) {
                Text(text = subtitle, fontSize = 12.sp, color = p.textSecondary)
            }
        }
        if (!value.isNullOrBlank()) {
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = value, fontSize = 13.sp, color = p.textPrimary)
        }
        Spacer(modifier = Modifier.width(4.dp))
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = p.textSecondary, modifier = Modifier.size(17.dp))
    }
}

@Composable
private fun CraftSettingActionRow(
    label: String,
    onClick: () -> Unit
) {
    val dark = LocalAppDarkTheme.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 15.dp, vertical = 13.dp)
    ) {
        Text(
            text = label,
            fontSize = 13.5.sp,
            color = if (dark) CraftPalette.linAccentBright else CraftPalette.rampInk
        )
    }
}
