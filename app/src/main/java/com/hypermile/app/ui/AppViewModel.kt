package com.hypermile.app.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.hypermile.app.data.backup.BackupManager
import com.hypermile.app.data.local.ChargeType
import com.hypermile.app.data.local.ChargingLocationEntity
import com.hypermile.app.data.local.ChargingRecordEntity
import com.hypermile.app.data.local.VehicleEntity
import com.hypermile.app.data.preferences.AppColorPalette
import com.hypermile.app.data.preferences.AppSettings
import com.hypermile.app.data.preferences.AppThemeMode
import com.hypermile.app.data.preferences.AppUiStyle
import com.hypermile.app.data.preferences.DefaultChargeDateMode
import com.hypermile.app.data.repository.BackupSnapshot
import com.hypermile.app.data.repository.HyperMileRepository
import com.hypermile.app.domain.ChargingStatistics
import com.hypermile.app.domain.FullChargeReminderCalculator
import com.hypermile.app.domain.FullChargeReminderStatus
import com.hypermile.app.domain.ReminderLevel
import com.hypermile.app.domain.StatisticsCalculator
import com.hypermile.app.domain.StatsPeriod
import com.hypermile.app.reminder.NotificationHelper
import com.hypermile.app.reminder.ReminderScheduler
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

enum class RecordFilter(val label: String) {
    ALL("全部"),
    HOME("家充"),
    PUBLIC("公共桩"),
    FULL_ONLY("仅充满")
}

data class MonthSummary(
    val totalFee: Double = 0.0,
    val sessionCount: Int = 0,
    val homeFee: Double = 0.0,
    val publicFee: Double = 0.0
)

data class HyperMileUiState(
    val isReady: Boolean = false,
    val settings: AppSettings = AppSettings(),
    val vehicles: List<VehicleEntity> = emptyList(),
    val activeVehicle: VehicleEntity? = null,
    val records: List<ChargingRecordEntity> = emptyList(),
    val locations: List<ChargingLocationEntity> = emptyList(),
    val recordFilter: RecordFilter = RecordFilter.ALL,
    val statsPeriod: StatsPeriod = StatsPeriod.ALL,
    val reminderStatus: FullChargeReminderStatus = FullChargeReminderCalculator.evaluate(null),
    val latestFullRangeKm: Int? = null,
    val latestOdometerKm: Int? = null,
    val currentMonthSummary: MonthSummary = MonthSummary(),
    val statistics: ChargingStatistics = StatisticsCalculator.calculate(emptyList(), StatsPeriod.ALL)
) {
    val filteredRecords: List<ChargingRecordEntity>
        get() = when (recordFilter) {
            RecordFilter.ALL -> records
            RecordFilter.HOME -> records.filter { it.chargeType == ChargeType.HOME }
            RecordFilter.PUBLIC -> records.filter { it.chargeType == ChargeType.PUBLIC }
            RecordFilter.FULL_ONLY -> records.filter { it.isFullCharge }
        }
}

sealed interface UiEvent {
    data class Message(val text: String) : UiEvent
    data class LaunchShareIntent(val intent: Intent) : UiEvent
}

@OptIn(ExperimentalCoroutinesApi::class)
class AppViewModel(
    private val appContext: Context,
    private val repository: HyperMileRepository,
    val backupManager: BackupManager
) : ViewModel() {

    private val recordFilterFlow = MutableStateFlow(RecordFilter.ALL)
    private val statsPeriodFlow = MutableStateFlow(StatsPeriod.ALL)
    private val _events = MutableSharedFlow<UiEvent>()
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    private val _pendingRestoreSnapshot = MutableStateFlow<BackupSnapshot?>(null)
    val pendingRestoreSnapshot: StateFlow<BackupSnapshot?> = _pendingRestoreSnapshot

    private val activeRecordsFlow = repository.settingsFlow
        .flatMapLatest { settings ->
            repository.observeRecords(settings.activeVehicleId)
        }

    val uiState: StateFlow<HyperMileUiState> = combine(
        repository.settingsFlow,
        repository.vehiclesFlow,
        activeRecordsFlow,
        repository.locationsFlow,
        combine(recordFilterFlow, statsPeriodFlow) { filter, period -> filter to period }
    ) { settings, vehicles, records, locations, (filter, period) ->
        val activeVehicle = vehicles.firstOrNull { it.id == settings.activeVehicleId }
            ?: vehicles.firstOrNull()

        val today = LocalDate.now()
        val latestFullRecord = records.firstOrNull { it.isFullCharge }
        val reminderStatus = FullChargeReminderCalculator.evaluate(
            lastFullChargeEpochDay = latestFullRecord?.chargeDateEpochDay,
            todayEpochDay = today.toEpochDay(),
            warnStartDay = settings.reminderWarnDay,
            cycleDays = settings.fullChargeCycleDays
        )

        val currentYm = YearMonth.from(today)
        val monthRecords = records.filter {
            YearMonth.from(LocalDate.ofEpochDay(it.chargeDateEpochDay)) == currentYm
        }
        val monthSummary = MonthSummary(
            totalFee = monthRecords.sumOf { it.totalFee },
            sessionCount = monthRecords.size,
            homeFee = monthRecords.filter { it.chargeType == ChargeType.HOME }.sumOf { it.totalFee },
            publicFee = monthRecords.filter { it.chargeType == ChargeType.PUBLIC }.sumOf { it.totalFee }
        )

        val latestOdometerKm = records.firstOrNull { it.odometerKm != null }?.odometerKm
        val statistics = StatisticsCalculator.calculate(records, period, today)

        HyperMileUiState(
            isReady = vehicles.isNotEmpty(),
            settings = settings,
            vehicles = vehicles,
            activeVehicle = activeVehicle,
            records = records,
            locations = locations,
            recordFilter = filter,
            statsPeriod = period,
            reminderStatus = reminderStatus,
            latestFullRangeKm = latestFullRecord?.rangeAfterChargeKm,
            latestOdometerKm = latestOdometerKm,
            currentMonthSummary = monthSummary,
            statistics = statistics
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HyperMileUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureDefaultVehicle()
            ReminderScheduler.syncSchedule(appContext, repository.currentSettings())
        }
    }

    fun setRecordFilter(filter: RecordFilter) {
        recordFilterFlow.value = filter
    }

    fun setStatsPeriod(period: StatsPeriod) {
        statsPeriodFlow.value = period
    }

    suspend fun getRecordById(id: Long): ChargingRecordEntity? = repository.getRecordById(id)

    fun saveRecord(record: ChargingRecordEntity, onSaved: () -> Unit = {}) {
        viewModelScope.launch {
            val activeVehicle = uiState.value.activeVehicle ?: repository.ensureDefaultVehicle()
            val toSave = record.copy(vehicleId = activeVehicle.id)
            repository.saveChargingRecord(toSave)

            // If a fresh full charge clears the reminder state, dismiss active notification immediately
            val latestFull = repository.getLatestFullChargeEpochDay(activeVehicle.id)
            val settings = repository.currentSettings()
            val status = FullChargeReminderCalculator.evaluate(
                lastFullChargeEpochDay = latestFull,
                warnStartDay = settings.reminderWarnDay,
                cycleDays = settings.fullChargeCycleDays
            )
            if (status.level == ReminderLevel.OK) {
                NotificationHelper.cancelReminderNotification(appContext)
            }
            ReminderScheduler.syncSchedule(appContext, settings)

            _events.emit(UiEvent.Message(if (record.id == 0L) "充电记录已保存" else "充电记录已更新"))
            onSaved()
        }
    }

    fun deleteRecord(record: ChargingRecordEntity, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteChargingRecord(record)
            _events.emit(UiEvent.Message("已删除该充电记录"))
            onDeleted()
        }
    }

    fun updateDefaultHomeUnitPrice(price: Double) {
        if (price < 0.0) return
        repository.updateSettings { it.copy(defaultHomeUnitPrice = price) }
        emitMessage("默认谷电单价已更新为 ¥${com.hypermile.app.ui.common.Formatters.formatUnitPrice(price)}/度")
    }

    fun updateDefaultChargeDateMode(mode: DefaultChargeDateMode) {
        repository.updateSettings { it.copy(defaultChargeDateMode = mode) }
    }

    fun updateColorPalette(palette: AppColorPalette) {
        repository.updateSettings { it.copy(colorPalette = palette) }
    }

    fun updateThemeMode(mode: AppThemeMode) {
        repository.updateSettings { it.copy(themeMode = mode) }
    }

    fun updateUiStyle(style: AppUiStyle) {
        repository.updateSettings { it.copy(uiStyle = style) }
    }

    fun updateReminderEnabled(enabled: Boolean) {
        val updated = repository.updateSettings { it.copy(reminderEnabled = enabled) }
        ReminderScheduler.syncSchedule(appContext, updated)
        if (!enabled) {
            NotificationHelper.cancelReminderNotification(appContext)
        }
        emitMessage(if (enabled) "已开启每周充满提醒" else "已关闭每周充满提醒")
    }

    fun updateReminderTime(hour: Int, minute: Int) {
        val updated = repository.updateSettings {
            it.copy(reminderHour = hour, reminderMinute = minute)
        }
        ReminderScheduler.syncSchedule(appContext, updated)
        emitMessage("每日提醒时间已设为 ${com.hypermile.app.ui.common.Formatters.formatTime(hour, minute)}")
    }

    fun updateReminderDays(warnStartDay: Int, cycleDays: Int) {
        val safeCycle = cycleDays.coerceIn(1, 30)
        val safeWarn = warnStartDay.coerceIn(1, safeCycle)
        val updated = repository.updateSettings {
            it.copy(reminderWarnDay = safeWarn, fullChargeCycleDays = safeCycle)
        }
        ReminderScheduler.syncSchedule(appContext, updated)
        emitMessage("提醒周期已更新：第 $safeWarn 天预告，满 $safeCycle 天强提醒")
    }

    fun sendTestNotification() {
        val vehicleName = uiState.value.activeVehicle?.name ?: "Model Y"
        val sent = NotificationHelper.showTestNotification(appContext, vehicleName)
        emitMessage(if (sent) "测试通知已发送" else "未获得通知权限，请先允许通知")
    }

    fun addLocationPreset(name: String) {
        viewModelScope.launch {
            val ok = repository.addLocationPreset(name)
            emitMessage(if (ok) "已添加常用地点：$name" else "地点名称为空或已存在")
        }
    }

    fun renameOrMergeLocation(locationId: Long, newName: String) {
        viewModelScope.launch {
            val ok = repository.renameOrMergeLocation(locationId, newName)
            emitMessage(if (ok) "地点名称已更新并同步历史记录" else "更新地点失败，请检查名称")
        }
    }

    fun deleteLocationPreset(location: ChargingLocationEntity) {
        viewModelScope.launch {
            repository.deleteLocationPreset(location)
            emitMessage("已移除常用地点快捷标签（不影响历史记录）")
        }
    }

    fun addVehicle(name: String, model: String) {
        viewModelScope.launch {
            val id = repository.addVehicle(name, model)
            if (id != null) {
                emitMessage("已添加车辆：$name")
            } else {
                emitMessage("请输入车辆名称")
            }
        }
    }

    fun renameVehicle(vehicle: VehicleEntity, name: String, model: String) {
        viewModelScope.launch {
            val ok = repository.renameVehicle(vehicle, name, model)
            emitMessage(if (ok) "车辆信息已更新" else "车辆名称不能为空")
        }
    }

    fun switchActiveVehicle(vehicleId: Long) {
        viewModelScope.launch {
            repository.switchActiveVehicle(vehicleId)
            ReminderScheduler.syncSchedule(appContext, repository.currentSettings())
            val name = uiState.value.vehicles.firstOrNull { it.id == vehicleId }?.name ?: "车辆"
            emitMessage("已切换当前车辆为 $name")
        }
    }

    fun deleteVehicle(vehicle: VehicleEntity) {
        viewModelScope.launch {
            val ok = repository.deleteVehicle(vehicle)
            emitMessage(if (ok) "已删除车辆 ${vehicle.name}" else "至少需要保留一辆车")
        }
    }

    fun exportJsonToUri(uri: Uri) {
        viewModelScope.launch {
            runCatching { backupManager.writeJsonBackupToUri(uri) }
                .onSuccess { count -> emitMessage("备份成功，共导出 $count 条充电记录") }
                .onFailure { e -> emitMessage("备份失败：${e.message ?: "未知错误"}") }
        }
    }

    fun exportCsvToUri(uri: Uri) {
        viewModelScope.launch {
            runCatching { backupManager.writeCsvToUri(uri) }
                .onSuccess { count -> emitMessage("CSV 导出成功，共 $count 条记录") }
                .onFailure { e -> emitMessage("CSV 导出失败：${e.message ?: "未知错误"}") }
        }
    }

    fun uploadBackupToGoogleDrive() {
        viewModelScope.launch {
            runCatching { backupManager.createGoogleDriveUploadIntent() }
                .onSuccess { intent -> _events.emit(UiEvent.LaunchShareIntent(intent)) }
                .onFailure { e -> emitMessage("生成云端备份失败：${e.message ?: "未知错误"}") }
        }
    }

    fun prepareRestoreFromUri(uri: Uri) {
        viewModelScope.launch {
            runCatching { backupManager.parseJsonBackupFromUri(uri) }
                .onSuccess { snapshot -> _pendingRestoreSnapshot.value = snapshot }
                .onFailure { e -> emitMessage("备份文件解析失败：${e.message ?: "格式无效"}") }
        }
    }

    fun cancelRestore() {
        _pendingRestoreSnapshot.value = null
    }

    fun confirmRestore() {
        val snapshot = _pendingRestoreSnapshot.value ?: return
        viewModelScope.launch {
            runCatching {
                repository.restoreFromSnapshot(snapshot)
                ReminderScheduler.syncSchedule(appContext, repository.currentSettings())
            }.onSuccess {
                _pendingRestoreSnapshot.value = null
                emitMessage("恢复成功，共恢复 ${snapshot.records.size} 条充电记录")
            }.onFailure { e ->
                _pendingRestoreSnapshot.value = null
                emitMessage("恢复失败：${e.message ?: "未知错误"}")
            }
        }
    }

    private fun emitMessage(text: String) {
        viewModelScope.launch {
            _events.emit(UiEvent.Message(text))
        }
    }

    class Factory(
        private val appContext: Context,
        private val repository: HyperMileRepository,
        private val backupManager: BackupManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AppViewModel(appContext, repository, backupManager) as T
        }
    }
}
