package com.hypermile.app.ui.settings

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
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
import com.hypermile.app.data.preferences.AppColorPalette
import com.hypermile.app.data.preferences.AppThemeMode
import com.hypermile.app.data.preferences.AppUiStyle
import com.hypermile.app.data.preferences.DefaultChargeDateMode
import com.hypermile.app.reminder.NotificationHelper
import com.hypermile.app.ui.HyperMileUiState
import com.hypermile.app.ui.common.Formatters
import com.hypermile.app.ui.components.CapsuleToggleRow
import com.hypermile.app.ui.components.DeveloperColophon
import com.hypermile.app.ui.components.InsetDivider
import com.hypermile.app.ui.components.InsetSheet
import com.hypermile.app.ui.components.SoftDialogField
import com.hypermile.app.ui.theme.LocalAppPalette
import com.hypermile.app.ui.theme.resolvePaletteTokens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    uiState: HyperMileUiState,
    onUpdateUiStyle: (AppUiStyle) -> Unit,
    onUpdateColorPalette: (AppColorPalette) -> Unit,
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

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(p.background),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            Column {
                Text(
                    text = "设置",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = p.textPrimary,
                    letterSpacing = (-0.6).sp
                )
                Text(
                    text = "曜程  HYPERMILE",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = p.textSecondary,
                    letterSpacing = 1.6.sp
                )
            }
        }

        // 0. UI Style Switcher (Classic vs Craft)
        item {
            SettingsGroup(title = "界面风格") {
                InsetSheet(cornerRadius = 22.dp) {
                    AppUiStyle.entries.forEachIndexed { idx, style ->
                        val selected = settings.uiStyle == style
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onUpdateUiStyle(style) }
                                .padding(horizontal = 16.dp, vertical = 13.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = style.label,
                                        fontSize = 14.5.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) p.accentText else p.textPrimary
                                    )
                                    if (selected) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = "已选",
                                            tint = p.accentText,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = style.subtitle,
                                    fontSize = 12.sp,
                                    color = p.textSecondary
                                )
                            }
                        }
                        if (idx < AppUiStyle.entries.lastIndex) {
                            InsetDivider()
                        }
                    }
                }
            }
        }

        // 1. 6 Curated Palettes & Theme Mode
        item {
            SettingsGroup(title = "主题与外观") {
                InsetSheet(cornerRadius = 22.dp) {
                    AppColorPalette.entries.forEach { item ->
                        val selected = settings.colorPalette == item
                        val preview = resolvePaletteTokens(item, darkTheme = false)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onUpdateColorPalette(item) }
                                .padding(horizontal = 16.dp, vertical = 13.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = item.label,
                                        fontSize = 14.5.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) p.accentText else p.textPrimary
                                    )
                                    if (selected) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = "已选",
                                            tint = p.accentText,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = item.subtitle,
                                    fontSize = 11.5.sp,
                                    color = p.textSecondary
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                preview.previewSwatches.forEach { swatch ->
                                    Box(
                                        modifier = Modifier
                                            .size(15.dp)
                                            .clip(CircleShape)
                                            .background(swatch)
                                            .border(0.5.dp, Color(0x28000000), CircleShape)
                                    )
                                }
                            }
                        }
                        InsetDivider()
                    }

                    // Light / Dark / System mode
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "深浅模式",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = p.textSecondary
                        )
                        CapsuleToggleRow(
                            items = AppThemeMode.entries.toList(),
                            selectedItem = settings.themeMode,
                            labelProvider = { it.label },
                            onSelect = onUpdateThemeMode
                        )
                    }
                }
            }
        }

        // 2. Recording Defaults & Weekly Full-Charge Reminder
        item {
            SettingsGroup(title = "记账与充满提醒") {
                InsetSheet(cornerRadius = 22.dp) {
                    InsetNavigationRow(
                        title = "默认谷电单价",
                        subtitle = "记家充时自动带入，可单次改价",
                        value = "¥${Formatters.formatUnitPrice(settings.defaultHomeUnitPrice)}/度",
                        onClick = { showPriceDialog = true }
                    )
                    InsetDivider()
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 13.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "新建记录默认日期",
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = p.textPrimary
                            )
                            Text(
                                text = "适合隔天补记前一晚谷电充电",
                                fontSize = 11.5.sp,
                                color = p.textSecondary
                            )
                        }
                        CapsuleToggleRow(
                            items = DefaultChargeDateMode.entries.toList(),
                            selectedItem = settings.defaultChargeDateMode,
                            labelProvider = { it.label },
                            onSelect = onUpdateDefaultChargeDateMode
                        )
                    }
                    InsetDivider()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 11.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "每周充满本地通知",
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = p.textPrimary
                            )
                            Text(
                                text = "第 ${settings.reminderWarnDay} 天起每日提醒，满 ${settings.fullChargeCycleDays} 天强提醒",
                                fontSize = 11.5.sp,
                                color = p.textSecondary
                            )
                        }
                        Switch(
                            checked = settings.reminderEnabled,
                            onCheckedChange = { enabled ->
                                if (enabled && !hasNotificationPermission) {
                                    onRequestNotificationPermission()
                                }
                                onUpdateReminderEnabled(enabled)
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = p.accentOn,
                                checkedTrackColor = p.accent
                            )
                        )
                    }

                    if (!hasNotificationPermission && settings.reminderEnabled) {
                        InsetDivider()
                        InsetActionRow(
                            label = "尚未授予通知权限，点此开启",
                            accent = true,
                            onClick = onRequestNotificationPermission
                        )
                    }

                    InsetDivider()
                    InsetNavigationRow(
                        title = "每日提醒时间",
                        subtitle = "建议设为晚上插枪前",
                        value = Formatters.formatTime(settings.reminderHour, settings.reminderMinute),
                        onClick = { showReminderTimeDialog = true }
                    )
                    InsetDivider()
                    InsetNavigationRow(
                        title = "提醒周期天数",
                        subtitle = "预告起点 / 目标周期",
                        value = "第 ${settings.reminderWarnDay} 天 / ${settings.fullChargeCycleDays} 天",
                        onClick = { showReminderRuleDialog = true }
                    )
                    InsetDivider()
                    InsetActionRow(
                        label = "发送一条测试通知",
                        accent = true,
                        onClick = {
                            if (!hasNotificationPermission) {
                                onRequestNotificationPermission()
                            } else {
                                onSendTestNotification()
                            }
                        }
                    )
                }
            }
        }

        // 3. Frequent Public Charging Locations
        item {
            SettingsGroup(
                title = "常去公共充电地点  ${uiState.locations.size}",
                trailingAction = {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { showAddLocationDialog = true }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            tint = p.accentText,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "新增",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = p.accentText
                        )
                    }
                }
            ) {
                InsetSheet(cornerRadius = 22.dp) {
                    if (uiState.locations.isEmpty()) {
                        Text(
                            text = "暂无预设地点。记公共充电时输入的新地点会自动收录到这里，方便下次一键点选。",
                            fontSize = 13.sp,
                            color = p.textSecondary,
                            modifier = Modifier.padding(16.dp)
                        )
                    } else {
                        uiState.locations.forEachIndexed { idx, loc ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = loc.name,
                                        fontSize = 14.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = p.textPrimary
                                    )
                                    Text(
                                        text = "已使用 ${loc.usageCount} 次，重命名将同步历史记录",
                                        fontSize = 12.sp,
                                        color = p.textSecondary
                                    )
                                }
                                IconButton(onClick = { editingLocation = loc }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = "重命名或合并",
                                        tint = p.textSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(onClick = { onDeleteLocation(loc) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "移除预设",
                                        tint = p.textSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            if (idx < uiState.locations.lastIndex) {
                                InsetDivider()
                            }
                        }
                    }
                }
            }
        }

        // 4. Vehicle Management
        item {
            SettingsGroup(
                title = "车辆管理",
                trailingAction = {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { showAddVehicleDialog = true }
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            tint = p.accentText,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "添加新车",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = p.accentText
                        )
                    }
                }
            ) {
                InsetSheet(cornerRadius = 22.dp) {
                    uiState.vehicles.forEachIndexed { idx, vehicle ->
                        val isActive = vehicle.id == uiState.activeVehicle?.id
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSwitchVehicle(vehicle.id) }
                                .padding(start = 16.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(if (isActive) p.accent else p.surfaceSoft)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = vehicle.name,
                                    fontSize = 14.5.sp,
                                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                                    color = p.textPrimary
                                )
                                if (vehicle.model.isNotBlank()) {
                                    Text(
                                        text = vehicle.model,
                                        fontSize = 11.5.sp,
                                        color = p.textSecondary
                                    )
                                }
                            }
                            IconButton(onClick = { editingVehicle = vehicle }) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = "编辑车辆",
                                    tint = p.textSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            if (uiState.vehicles.size > 1) {
                                IconButton(onClick = { onDeleteVehicle(vehicle) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "删除车辆",
                                        tint = p.dangerAccent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                        if (idx < uiState.vehicles.lastIndex) {
                            InsetDivider()
                        }
                    }
                }
            }
        }

        // 5. Data Backup & Google Drive
        item {
            SettingsGroup(title = "数据备份与 Google Drive") {
                InsetSheet(cornerRadius = 22.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onUploadGoogleDrive)
                            .padding(horizontal = 16.dp, vertical = 15.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CloudUpload,
                                contentDescription = null,
                                tint = p.accentText,
                                modifier = Modifier.size(19.dp)
                            )
                            Column {
                                Text(
                                    text = "一键上传备份至 Google Drive",
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = p.accentText
                                )
                                Text(
                                    text = "免配置直拉云端硬盘保存 JSON 完整数据",
                                    fontSize = 11.5.sp,
                                    color = p.textSecondary
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = p.textSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    InsetDivider()
                    InsetNavigationRow(
                        title = "保存 JSON 备份文件",
                        subtitle = "可选本地目录或 Google Drive",
                        value = "",
                        onClick = onBackupJsonSaf
                    )
                    InsetDivider()
                    InsetNavigationRow(
                        title = "从 JSON 备份恢复",
                        subtitle = "换机无损还原全部记录与设置",
                        value = "",
                        onClick = onRestoreJsonSaf
                    )
                    InsetDivider()
                    InsetNavigationRow(
                        title = "导出 CSV 账单",
                        subtitle = "UTF-8 编码，Excel 可直接打开无乱码",
                        value = "",
                        onClick = onExportCsvSaf
                    )
                }
            }
        }

        // 6. Waypost-style Version & Developer Colophon
        item {
            DeveloperColophon()
        }
    }

    // Dialogs
    if (showPriceDialog) {
        var input by remember { mutableStateOf(Formatters.formatUnitPrice(settings.defaultHomeUnitPrice)) }
        AlertDialog(
            onDismissRequest = { showPriceDialog = false },
            title = { Text("修改默认谷电单价", fontWeight = FontWeight.Bold) },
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
            title = { Text("设置每日提醒时间", fontWeight = FontWeight.Bold, color = p.textPrimary) },
            text = {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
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
            title = { Text("设置充满提醒周期", fontWeight = FontWeight.Bold) },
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
            title = { Text("新增常去充电地点", fontWeight = FontWeight.Bold) },
            text = {
                SoftDialogField(
                    value = input,
                    onValueChange = { input = it },
                    label = "地点 / 停车场名称",
                    placeholder = "如：万象城B2、公司地库"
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
            title = { Text("重命名或合并地点", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "修改后将同步更新所有历史记录；改名为另一个已存在地点名将自动合并统计。",
                        fontSize = 12.5.sp,
                        color = p.textSecondary
                    )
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
            title = { Text("添加新车辆", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SoftDialogField(
                        value = name,
                        onValueChange = { name = it },
                        label = "车辆名称",
                        required = true,
                        placeholder = "如 Model 3"
                    )
                    SoftDialogField(
                        value = model,
                        onValueChange = { model = it },
                        label = "型号备注",
                        placeholder = "如 2026 后驱版"
                    )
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
            title = { Text("编辑车辆信息", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SoftDialogField(
                        value = name,
                        onValueChange = { name = it },
                        label = "车辆名称",
                        required = true,
                        placeholder = vehicle.name
                    )
                    SoftDialogField(
                        value = model,
                        onValueChange = { model = it },
                        label = "型号备注",
                        placeholder = "如 Tesla Model Y"
                    )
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
private fun SettingsGroup(
    title: String,
    trailingAction: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val p = LocalAppPalette.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = p.textSecondary
            )
            trailingAction?.invoke()
        }
        content()
    }
}

@Composable
private fun InsetNavigationRow(
    title: String,
    subtitle: String,
    value: String,
    onClick: () -> Unit
) {
    val p = LocalAppPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.Medium,
                color = p.textPrimary
            )
            if (subtitle.isNotEmpty()) {
                Text(
                    text = subtitle,
                    fontSize = 11.5.sp,
                    color = p.textSecondary
                )
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (value.isNotEmpty()) {
                Text(
                    text = value,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = p.accentText
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = p.textSecondary.copy(alpha = 0.65f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun InsetActionRow(
    label: String,
    accent: Boolean,
    onClick: () -> Unit
) {
    val p = LocalAppPalette.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (accent) p.accentText else p.textPrimary
        )
    }
}
