package com.hypermile.app.data.preferences

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import java.time.LocalDate

@Serializable
enum class AppThemeMode(val label: String) {
    SYSTEM("跟随系统"),
    LIGHT("浅色模式"),
    DARK("深色模式");

    companion object {
        fun fromNameOrDefault(name: String?): AppThemeMode =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: SYSTEM
    }
}

object SafeAppColorPaletteSerializer : KSerializer<AppColorPalette> {
    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("AppColorPalette", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: AppColorPalette) {
        encoder.encodeString(value.name)
    }

    override fun deserialize(decoder: Decoder): AppColorPalette =
        AppColorPalette.fromNameOrDefault(decoder.decodeString())
}

@Serializable(with = SafeAppColorPaletteSerializer::class)
enum class AppColorPalette(
    val label: String,
    val subtitle: String
) {
    FLAME_EMBER("性能赤焰", "深绯红、信号红、熔金橙、暖象牙"),
    SANDS_HORIZON("曜夜地平线", "曜夜黑、晴空电蓝、暖琥珀橙、暖沙"),
    GRID_MINT("极光薄荷", "暗夜松黑、灰石绿、电光翡翠、冰薄荷"),
    MARBLE_SLATE("石板雪膏", "深靛石板、雾钢蓝、银灰蓝、雪花石膏"),
    CONTOURS_LAGOON("冰川电蓝", "深海钴蓝、天青蓝、冰川电青、极冰白"),
    DUSK_LEAK("暮光星紫", "深海靛蓝、电光星紫、烟熏玫瑰、暖香槟");

    companion object {
        fun fromNameOrDefault(name: String?): AppColorPalette =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: FLAME_EMBER
    }
}

object SafeDefaultChargeDateModeSerializer : KSerializer<DefaultChargeDateMode> {
    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("DefaultChargeDateMode", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: DefaultChargeDateMode) {
        encoder.encodeString(value.name)
    }

    override fun deserialize(decoder: Decoder): DefaultChargeDateMode =
        DefaultChargeDateMode.fromNameOrDefault(decoder.decodeString())
}

@Serializable(with = SafeDefaultChargeDateModeSerializer::class)
enum class DefaultChargeDateMode(val label: String) {
    TODAY("当天"),
    YESTERDAY("前一天");

    fun resolveInitialEpochDay(today: LocalDate = LocalDate.now()): Long = when (this) {
        TODAY -> today.toEpochDay()
        YESTERDAY -> today.minusDays(1).toEpochDay()
    }

    companion object {
        fun fromNameOrDefault(name: String?): DefaultChargeDateMode =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: TODAY
    }
}

object SafeAppUiStyleSerializer : KSerializer<AppUiStyle> {
    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("AppUiStyle", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: AppUiStyle) {
        encoder.encodeString(value.name)
    }

    override fun deserialize(decoder: Decoder): AppUiStyle =
        AppUiStyle.fromNameOrDefault(decoder.decodeString())
}

@Serializable(with = SafeAppUiStyleSerializer::class)
enum class AppUiStyle(
    val label: String,
    val subtitle: String
) {
    CRAFT("极简座舱", "浅色极简账本，深色暗黑座舱"),
    CLASSIC("轻盈卡片", "雾感悬浮卡片，支持 6 套配色主题");

    companion object {
        fun fromNameOrDefault(name: String?): AppUiStyle =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: CRAFT
    }
}

@Serializable
data class AppSettings(
    val activeVehicleId: Long = 1L,
    val defaultHomeUnitPrice: Double = 0.30,
    val defaultChargeDateMode: DefaultChargeDateMode = DefaultChargeDateMode.TODAY,
    val reminderEnabled: Boolean = true,
    val fullChargeCycleDays: Int = 7,
    val reminderWarnDay: Int = 5,
    val reminderHour: Int = 20,
    val reminderMinute: Int = 0,
    val lastNotifiedEpochDay: Long = -1L,
    val colorPalette: AppColorPalette = AppColorPalette.FLAME_EMBER,
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val uiStyle: AppUiStyle = AppUiStyle.CRAFT
)

class SettingsStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val _settings = MutableStateFlow(readFromPrefs())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    val current: AppSettings
        get() = _settings.value

    private fun readFromPrefs(): AppSettings {
        val defaultPriceStr = prefs.getString(KEY_HOME_UNIT_PRICE, null)
        val unitPrice = defaultPriceStr?.toDoubleOrNull() ?: 0.30
        return AppSettings(
            activeVehicleId = prefs.getLong(KEY_ACTIVE_VEHICLE_ID, 1L),
            defaultHomeUnitPrice = unitPrice,
            defaultChargeDateMode = DefaultChargeDateMode.fromNameOrDefault(
                prefs.getString(KEY_DEFAULT_CHARGE_DATE_MODE, DefaultChargeDateMode.TODAY.name)
            ),
            reminderEnabled = prefs.getBoolean(KEY_REMINDER_ENABLED, true),
            fullChargeCycleDays = prefs.getInt(KEY_FULL_CYCLE_DAYS, 7).coerceIn(1, 30),
            reminderWarnDay = prefs.getInt(KEY_REMINDER_WARN_DAY, 5).coerceIn(1, 30),
            reminderHour = prefs.getInt(KEY_REMINDER_HOUR, 20).coerceIn(0, 23),
            reminderMinute = prefs.getInt(KEY_REMINDER_MINUTE, 0).coerceIn(0, 59),
            lastNotifiedEpochDay = prefs.getLong(KEY_LAST_NOTIFIED_EPOCH_DAY, -1L),
            colorPalette = AppColorPalette.fromNameOrDefault(
                prefs.getString(KEY_COLOR_PALETTE, AppColorPalette.FLAME_EMBER.name)
            ),
            themeMode = AppThemeMode.fromNameOrDefault(
                prefs.getString(KEY_THEME_MODE, AppThemeMode.SYSTEM.name)
            ),
            uiStyle = AppUiStyle.fromNameOrDefault(
                prefs.getString(KEY_UI_STYLE, AppUiStyle.CRAFT.name)
            )
        )
    }

    fun update(transform: (AppSettings) -> AppSettings): AppSettings {
        val updated = transform(_settings.value)
        save(updated)
        return updated
    }

    fun save(value: AppSettings) {
        prefs.edit()
            .putLong(KEY_ACTIVE_VEHICLE_ID, value.activeVehicleId)
            .putString(KEY_HOME_UNIT_PRICE, value.defaultHomeUnitPrice.toString())
            .putString(KEY_DEFAULT_CHARGE_DATE_MODE, value.defaultChargeDateMode.name)
            .putBoolean(KEY_REMINDER_ENABLED, value.reminderEnabled)
            .putInt(KEY_FULL_CYCLE_DAYS, value.fullChargeCycleDays)
            .putInt(KEY_REMINDER_WARN_DAY, value.reminderWarnDay)
            .putInt(KEY_REMINDER_HOUR, value.reminderHour)
            .putInt(KEY_REMINDER_MINUTE, value.reminderMinute)
            .putLong(KEY_LAST_NOTIFIED_EPOCH_DAY, value.lastNotifiedEpochDay)
            .putString(KEY_COLOR_PALETTE, value.colorPalette.name)
            .putString(KEY_THEME_MODE, value.themeMode.name)
            .putString(KEY_UI_STYLE, value.uiStyle.name)
            .apply()
        _settings.value = value
    }

    companion object {
        private const val PREFS_NAME = "hypermile_settings"
        private const val KEY_ACTIVE_VEHICLE_ID = "active_vehicle_id"
        private const val KEY_HOME_UNIT_PRICE = "default_home_unit_price"
        private const val KEY_DEFAULT_CHARGE_DATE_MODE = "default_charge_date_mode"
        private const val KEY_REMINDER_ENABLED = "reminder_enabled"
        private const val KEY_FULL_CYCLE_DAYS = "full_charge_cycle_days"
        private const val KEY_REMINDER_WARN_DAY = "reminder_warn_day"
        private const val KEY_REMINDER_HOUR = "reminder_hour"
        private const val KEY_REMINDER_MINUTE = "reminder_minute"
        private const val KEY_LAST_NOTIFIED_EPOCH_DAY = "last_notified_epoch_day"
        private const val KEY_COLOR_PALETTE = "color_palette"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_UI_STYLE = "ui_style"
    }
}
