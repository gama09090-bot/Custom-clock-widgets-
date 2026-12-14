package com.galaxyrio.gracelauncher.ui.clockdesigner

import androidx.annotation.FontRes
import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.galaxyrio.gracelauncher.R
import com.galaxyrio.gracelauncher.data.AppFont
import com.galaxyrio.gracelauncher.data.ClockAlignment
import com.galaxyrio.gracelauncher.data.ClockColorPart
import com.galaxyrio.gracelauncher.data.ClockElement
import com.galaxyrio.gracelauncher.data.ClockFaceStyle
import com.galaxyrio.gracelauncher.data.ClockLayout
import com.galaxyrio.gracelauncher.data.ClockStyle
import com.galaxyrio.gracelauncher.data.IconColor
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Primary visual structure of a custom clock widget. */
enum class ClockWidgetStyleMode(@StringRes val labelRes: Int) {
    DigitalHorizontal(R.string.clock_studio_mode_horizontal),
    DigitalStacked(R.string.clock_studio_mode_stacked),
    EditorialSplit(R.string.clock_studio_mode_editorial),
    AnalogMinimal(R.string.clock_studio_mode_analog_minimal),
    AnalogChronometer(R.string.clock_studio_mode_analog_chrono);

    val isAnalog: Boolean
        get() = this == AnalogMinimal || this == AnalogChronometer
}

/** Bundled display & system font options usable inside custom clock widgets. */
enum class ClockWidgetFontOption(
    @StringRes val labelRes: Int,
    val appFontId: String?,
    @FontRes val fontRes: Int? = null,
) {
    CleanSans(R.string.clock_studio_font_sans, AppFont.System.id),
    EditorialSerif(R.string.clock_studio_font_serif, null),
    PrecisionMono(R.string.clock_studio_font_mono, null),
    Plaster(R.string.clock_studio_font_plaster, AppFont.Plaster.id, R.font.plaster),
    Monoton(R.string.clock_studio_font_monoton, AppFont.Monoton.id, R.font.monoton),
    Sacramento(R.string.clock_studio_font_sacramento, AppFont.Sacramento.id, R.font.sacramento),
    Bokor(R.string.clock_studio_font_bokor, AppFont.Bokor.id, R.font.bokor),
    LuckiestGuy(R.string.clock_studio_font_luckiest, AppFont.LuckiestGuy.id, R.font.luckiest_guy);

    fun toFontFamily(): FontFamily = when {
        fontRes != null -> FontFamily(Font(fontRes))
        this == EditorialSerif -> FontFamily.Serif
        this == PrecisionMono -> FontFamily.Monospace
        else -> FontFamily.SansSerif
    }

    companion object {
        fun fromAppFontId(fontId: String?): ClockWidgetFontOption = when (fontId) {
            AppFont.Plaster.id -> Plaster
            AppFont.Monoton.id -> Monoton
            AppFont.Sacramento.id -> Sacramento
            AppFont.Bokor.id -> Bokor
            AppFont.LuckiestGuy.id -> LuckiestGuy
            else -> CleanSans
        }
    }
}

/** Container framing style around the clock widget. */
enum class ClockWidgetFrameShape(@StringRes val labelRes: Int) {
    Floating(R.string.clock_studio_frame_floating),
    SoftPill(R.string.clock_studio_frame_pill),
    SquircleCard(R.string.clock_studio_frame_card),
    FrostedGlass(R.string.clock_studio_frame_glass),
}

/** Horizontal layout alignment inside the widget bounds. */
enum class ClockWidgetAlignment(@StringRes val labelRes: Int) {
    Start(R.string.clock_studio_align_start),
    Center(R.string.clock_studio_align_center),
    End(R.string.clock_studio_align_end);

    fun toClockAlignment(): ClockAlignment = when (this) {
        Start -> ClockAlignment.Left
        Center -> ClockAlignment.Center
        End -> ClockAlignment.Right
    }

    companion object {
        fun fromClockAlignment(alignment: ClockAlignment): ClockWidgetAlignment = when (alignment) {
            ClockAlignment.Left -> Start
            ClockAlignment.Center -> Center
            ClockAlignment.Right -> End
        }
    }
}

/** Optional complication modules shown alongside the clock face. */
enum class ClockWidgetComplication(@StringRes val labelRes: Int) {
    Date(R.string.clock_studio_comp_date),
    Weather(R.string.clock_studio_comp_weather),
    Battery(R.string.clock_studio_comp_battery),
    NextEvent(R.string.clock_studio_comp_event),
    Seconds(R.string.clock_studio_comp_seconds),
}

/** Home screen grid footprint options for previewing widget proportions. */
enum class ClockWidgetSizePreset(
    @StringRes val labelRes: Int,
    val aspectRatio: Float,
    val widthFraction: Float,
    val scaleFactor: Float,
) {
    Compact2x1(R.string.clock_studio_size_compact, 2.35f, 0.78f, 0.78f),
    Standard4x2(R.string.clock_studio_size_standard, 1.85f, 0.94f, 0.94f),
    Hero4x3(R.string.clock_studio_size_hero, 1.38f, 0.96f, 1.0f),
}

/** Atmospheric wallpaper backdrops for testing widget legibility in light & dark scenes. */
enum class ClockWidgetBackdrop(
    @StringRes val labelRes: Int,
    val primaryColor: Color,
    val secondaryColor: Color,
    val accentGlow: Color,
    val isLightBackdrop: Boolean,
) {
    MidnightDusk(
        R.string.clock_studio_backdrop_midnight,
        Color(0xFF0E1324),
        Color(0xFF1F2A48),
        Color(0xFF6378FF),
        isLightBackdrop = false,
    ),
    SolarAmber(
        R.string.clock_studio_backdrop_solar,
        Color(0xFF2B1810),
        Color(0xFF6B3219),
        Color(0xFFFF9F43),
        isLightBackdrop = false,
    ),
    ForestCanopy(
        R.string.clock_studio_backdrop_forest,
        Color(0xFF0D211B),
        Color(0xFF1D4438),
        Color(0xFF56C596),
        isLightBackdrop = false,
    ),
    WarmLinen(
        R.string.clock_studio_backdrop_linen,
        Color(0xFFF3ECE1),
        Color(0xFFE3D5C3),
        Color(0xFFD68C59),
        isLightBackdrop = true,
    ),
    DeepObsidian(
        R.string.clock_studio_backdrop_obsidian,
        Color(0xFF08090C),
        Color(0xFF171A21),
        Color(0xFF94A3B8),
        isLightBackdrop = false,
    ),
}

/** Which color role is currently targeted in the color palette picker. */
enum class ClockColorTarget(@StringRes val labelRes: Int) {
    Hours(R.string.clock_studio_color_hours),
    Minutes(R.string.clock_studio_color_minutes),
    Accent(R.string.clock_studio_color_accent),
    Surface(R.string.clock_studio_color_surface),
}

/** Snapshot of time and complication values rendered inside the live preview. */
data class ClockWidgetPreviewTime(
    val hour24: Int = 9,
    val minute: Int = 41,
    val second: Int = 24,
    val weekdayLabel: String = "SUN",
    val dateLabel: String = "DEC 13",
    val weatherTemp: String = "22°",
    val weatherSummary: String = "Clear",
    val batteryPercent: Int = 84,
    val nextEventTitle: String = "Design Review",
    val nextEventTime: String = "10:30",
) {
    val minuteOfDay: Int get() = hour24 * 60 + minute

    fun formattedHour(use24Hour: Boolean, showLeadingZero: Boolean): String {
        val value = if (use24Hour) hour24 else {
            val h = hour24 % 12
            if (h == 0) 12 else h
        }
        return if (showLeadingZero) value.toString().padStart(2, '0') else value.toString()
    }

    fun formattedMinute(): String = minute.toString().padStart(2, '0')
    fun formattedSecond(): String = second.toString().padStart(2, '0')
    fun amPmLabel(): String = if (hour24 < 12) "AM" else "PM"

    companion object {
        private val weekdayFormatter = DateTimeFormatter.ofPattern("EEE", Locale.getDefault())
        private val dateFormatter = DateTimeFormatter.ofPattern("MMM d", Locale.getDefault())

        fun fromLocalDateTime(
            dateTime: LocalDateTime,
            weatherTemp: String = "22°",
            weatherSummary: String = "Clear",
            batteryPercent: Int = 84,
            nextEventTitle: String = "Design Review",
            nextEventTime: String = "10:30",
        ): ClockWidgetPreviewTime = ClockWidgetPreviewTime(
            hour24 = dateTime.hour,
            minute = dateTime.minute,
            second = dateTime.second,
            weekdayLabel = dateTime.format(weekdayFormatter).uppercase(Locale.getDefault()),
            dateLabel = dateTime.format(dateFormatter).uppercase(Locale.getDefault()),
            weatherTemp = weatherTemp,
            weatherSummary = weatherSummary,
            batteryPercent = batteryPercent,
            nextEventTitle = nextEventTitle,
            nextEventTime = nextEventTime,
        )
    }
}

/** Complete, immutable configuration for a custom clock widget design. */
data class CustomClockWidgetDesign(
    val styleMode: ClockWidgetStyleMode = ClockWidgetStyleMode.EditorialSplit,
    val fontOption: ClockWidgetFontOption = ClockWidgetFontOption.CleanSans,
    val fontSizeSp: Int = 68,
    val fontWeightValue: Int = 600,
    val letterSpacing: Float = -1.5f,
    val use24Hour: Boolean = false,
    val showLeadingZero: Boolean = true,
    val showColon: Boolean = true,
    val showDropShadow: Boolean = true,
    val hourColorArgb: Int = 0xFFF8FAFC.toInt(),
    val minuteColorArgb: Int = 0xFFCBD5E1.toInt(),
    val accentColorArgb: Int = 0xFFF59E0B.toInt(),
    val frameTintArgb: Int = 0xFF111827.toInt(),
    val frameShape: ClockWidgetFrameShape = ClockWidgetFrameShape.FrostedGlass,
    val cornerRadiusDp: Int = 28,
    val frameOpacity: Float = 0.42f,
    val alignment: ClockWidgetAlignment = ClockWidgetAlignment.Center,
    val complications: Set<ClockWidgetComplication> = setOf(
        ClockWidgetComplication.Date,
        ClockWidgetComplication.Weather,
        ClockWidgetComplication.Battery,
    ),
) {
    val hourColor: Color get() = Color(hourColorArgb)
    val minuteColor: Color get() = Color(minuteColorArgb)
    val accentColor: Color get() = Color(accentColorArgb)
    val frameTint: Color get() = Color(frameTintArgb)

    val composeFontWeight: FontWeight
        get() = when {
            fontWeightValue <= 250 -> FontWeight.ExtraLight
            fontWeightValue <= 350 -> FontWeight.Light
            fontWeightValue <= 450 -> FontWeight.Normal
            fontWeightValue <= 550 -> FontWeight.Medium
            fontWeightValue <= 650 -> FontWeight.SemiBold
            fontWeightValue <= 750 -> FontWeight.Bold
            else -> FontWeight.ExtraBold
        }

    fun colorFor(target: ClockColorTarget): Int = when (target) {
        ClockColorTarget.Hours -> hourColorArgb
        ClockColorTarget.Minutes -> minuteColorArgb
        ClockColorTarget.Accent -> accentColorArgb
        ClockColorTarget.Surface -> frameTintArgb
    }

    fun withColor(target: ClockColorTarget, argb: Int): CustomClockWidgetDesign = when (target) {
        ClockColorTarget.Hours -> copy(hourColorArgb = argb)
        ClockColorTarget.Minutes -> copy(minuteColorArgb = argb)
        ClockColorTarget.Accent -> copy(accentColorArgb = argb)
        ClockColorTarget.Surface -> copy(frameTintArgb = argb)
    }

    fun toggleComplication(item: ClockWidgetComplication): CustomClockWidgetDesign =
        copy(complications = if (item in complications) complications - item else complications + item)

    /** Maps this designer configuration back onto Grace Launcher's persisted [ClockStyle]. */
    fun toClockStyle(base: ClockStyle): ClockStyle {
        val stacked = styleMode == ClockWidgetStyleMode.DigitalStacked
        val layout = if (stacked) ClockLayout.TwoLines else ClockLayout.SingleLine
        val currentRegions = base.resolvedRegions()
        val currentPrimaryFace = currentRegions.face(ClockElement.Clock)
        val updatedFace = currentPrimaryFace.copy(
            fontId = fontOption.appFontId,
            weight = fontWeightValue.coerceIn(100, 900),
            size = fontSizeSp.coerceIn(36, 136),
            letterSpacing = letterSpacing.toInt().coerceIn(-12, 16),
            showColon = showColon,
            showLeadingZero = showLeadingZero,
            showSeconds = ClockWidgetComplication.Seconds in complications,
            fontShadow = if (showDropShadow) 8 else 0,
        ).normalized(layout)

        val secondarySelected = buildSet {
            if (ClockWidgetComplication.Date in complications) {
                add(ClockElement.Weekday)
                add(ClockElement.Date)
            }
            if (ClockWidgetComplication.Weather in complications) add(ClockElement.Weather)
            if (ClockWidgetComplication.Battery in complications) add(ClockElement.Battery)
        }

        val updatedRegions = currentRegions.copy(
            primary = ClockElement.Clock,
            primaryAlignment = alignment.toClockAlignment(),
            stackedClock = stacked,
            primaryFaces = currentRegions.primaryFaces + (ClockElement.Clock to updatedFace),
            secondary = currentRegions.secondary.copy(selected = secondarySelected),
            agenda = currentRegions.agenda.copy(
                eventCount = if (ClockWidgetComplication.NextEvent in complications) {
                    currentRegions.agenda.eventCount.coerceAtLeast(1)
                } else {
                    0
                },
            ),
        )

        val hourIconColor = IconColor(argb = hourColorArgb)
        val minuteIconColor = IconColor(argb = minuteColorArgb)
        val accentIconColor = IconColor(argb = accentColorArgb)
        val updatedColors = base.colors + mapOf(
            ClockColorPart.HourTens to hourIconColor,
            ClockColorPart.HourOnes to hourIconColor,
            ClockColorPart.MinuteTens to minuteIconColor,
            ClockColorPart.MinuteOnes to minuteIconColor,
            ClockColorPart.SecondTens to accentIconColor,
            ClockColorPart.SecondOnes to accentIconColor,
            ClockColorPart.WeatherIcon to accentIconColor,
            ClockColorPart.BatteryIcon to accentIconColor,
        )

        return base.copy(
            layout = layout,
            colors = updatedColors,
        ).withFace(updatedFace).withRegions(updatedRegions)
    }

    companion object {
        fun fromClockStyle(clockStyle: ClockStyle): CustomClockWidgetDesign {
            val regions = clockStyle.resolvedRegions()
            val face: ClockFaceStyle = regions.face(ClockElement.Clock)
            val secondary = regions.secondary.selected
            val complications = buildSet {
                if (ClockElement.Date in secondary || ClockElement.Weekday in secondary) add(ClockWidgetComplication.Date)
                if (ClockElement.Weather in secondary) add(ClockWidgetComplication.Weather)
                if (ClockElement.Battery in secondary) add(ClockWidgetComplication.Battery)
                if (regions.agenda.eventCount > 0) add(ClockWidgetComplication.NextEvent)
                if (face.showSeconds) add(ClockWidgetComplication.Seconds)
            }.ifEmpty { setOf(ClockWidgetComplication.Date, ClockWidgetComplication.Weather) }

            val hourArgb = clockStyle.colors[ClockColorPart.HourTens]
                ?.takeIf { !it.theme && !it.fromApp && it.argb != 0 }?.argb ?: 0xFFF8FAFC.toInt()
            val minuteArgb = clockStyle.colors[ClockColorPart.MinuteTens]
                ?.takeIf { !it.theme && !it.fromApp && it.argb != 0 }?.argb ?: 0xFFCBD5E1.toInt()
            val accentArgb = clockStyle.colors[ClockColorPart.WeatherIcon]
                ?.takeIf { !it.theme && !it.fromApp && it.argb != 0 }?.argb ?: 0xFFF59E0B.toInt()

            return CustomClockWidgetDesign(
                styleMode = if (regions.stackedClock || clockStyle.layout.stacked) {
                    ClockWidgetStyleMode.DigitalStacked
                } else {
                    ClockWidgetStyleMode.DigitalHorizontal
                },
                fontOption = ClockWidgetFontOption.fromAppFontId(face.fontId),
                fontSizeSp = face.size.coerceIn(40, 108),
                fontWeightValue = face.weight.coerceIn(200, 800),
                letterSpacing = face.letterSpacing.toFloat().coerceIn(-8f, 12f),
                showLeadingZero = face.showLeadingZero,
                showColon = face.showColon,
                showDropShadow = face.fontShadow > 0,
                hourColorArgb = hourArgb,
                minuteColorArgb = minuteArgb,
                accentColorArgb = accentArgb,
                alignment = ClockWidgetAlignment.fromClockAlignment(regions.primaryAlignment),
                complications = complications,
            )
        }
    }
}

/** Curated swatch entry for tactile color selection. */
data class ClockColorSwatch(
    val name: String,
    val argb: Int,
)

val ClockStudioSwatches: List<ClockColorSwatch> = listOf(
    ClockColorSwatch("Ivory", 0xFFF8FAFC.toInt()),
    ClockColorSwatch("Obsidian", 0xFF111827.toInt()),
    ClockColorSwatch("Warm Sand", 0xFFE7D8C9.toInt()),
    ClockColorSwatch("Amber", 0xFFF59E0B.toInt()),
    ClockColorSwatch("Terracotta", 0xFFE06D53.toInt()),
    ClockColorSwatch("Coral", 0xFFFB7185.toInt()),
    ClockColorSwatch("Sage", 0xFF6EE7B7.toInt()),
    ClockColorSwatch("Emerald", 0xFF10B981.toInt()),
    ClockColorSwatch("Glacier", 0xFF7DD3FC.toInt()),
    ClockColorSwatch("Cobalt", 0xFF6366F1.toInt()),
    ClockColorSwatch("Orchid", 0xFFC084FC.toInt()),
    ClockColorSwatch("Slate", 0xFF334155.toInt()),
)

/** Curated clock widget preset displayed in the preset gallery. */
data class ClockWidgetPreset(
    val id: String,
    @StringRes val nameRes: Int,
    @StringRes val taglineRes: Int,
    val backdrop: ClockWidgetBackdrop,
    val design: CustomClockWidgetDesign,
)

val ClockWidgetPresets: List<ClockWidgetPreset> = listOf(
    ClockWidgetPreset(
        id = "swiss_editorial",
        nameRes = R.string.clock_studio_preset_editorial,
        taglineRes = R.string.clock_studio_preset_editorial_sub,
        backdrop = ClockWidgetBackdrop.MidnightDusk,
        design = CustomClockWidgetDesign(
            styleMode = ClockWidgetStyleMode.EditorialSplit,
            fontOption = ClockWidgetFontOption.CleanSans,
            fontSizeSp = 74,
            fontWeightValue = 700,
            letterSpacing = -2f,
            use24Hour = false,
            showLeadingZero = true,
            showColon = false,
            showDropShadow = true,
            hourColorArgb = 0xFFF8FAFC.toInt(),
            minuteColorArgb = 0xFF93C5FD.toInt(),
            accentColorArgb = 0xFFF59E0B.toInt(),
            frameTintArgb = 0xFF0F172A.toInt(),
            frameShape = ClockWidgetFrameShape.FrostedGlass,
            cornerRadiusDp = 28,
            frameOpacity = 0.44f,
            alignment = ClockWidgetAlignment.Center,
            complications = setOf(
                ClockWidgetComplication.Date,
                ClockWidgetComplication.Weather,
                ClockWidgetComplication.Battery,
            ),
        ),
    ),
    ClockWidgetPreset(
        id = "nocturne_chrono",
        nameRes = R.string.clock_studio_preset_chrono,
        taglineRes = R.string.clock_studio_preset_chrono_sub,
        backdrop = ClockWidgetBackdrop.DeepObsidian,
        design = CustomClockWidgetDesign(
            styleMode = ClockWidgetStyleMode.AnalogChronometer,
            fontOption = ClockWidgetFontOption.PrecisionMono,
            fontSizeSp = 64,
            fontWeightValue = 500,
            letterSpacing = 1f,
            use24Hour = true,
            showLeadingZero = true,
            showColon = true,
            showDropShadow = true,
            hourColorArgb = 0xFFF8FAFC.toInt(),
            minuteColorArgb = 0xFFCBD5E1.toInt(),
            accentColorArgb = 0xFFE06D53.toInt(),
            frameTintArgb = 0xFF171A21.toInt(),
            frameShape = ClockWidgetFrameShape.SquircleCard,
            cornerRadiusDp = 32,
            frameOpacity = 0.72f,
            alignment = ClockWidgetAlignment.Center,
            complications = setOf(
                ClockWidgetComplication.Date,
                ClockWidgetComplication.Seconds,
                ClockWidgetComplication.Battery,
            ),
        ),
    ),
    ClockWidgetPreset(
        id = "kinetic_stack",
        nameRes = R.string.clock_studio_preset_kinetic,
        taglineRes = R.string.clock_studio_preset_kinetic_sub,
        backdrop = ClockWidgetBackdrop.SolarAmber,
        design = CustomClockWidgetDesign(
            styleMode = ClockWidgetStyleMode.DigitalStacked,
            fontOption = ClockWidgetFontOption.Plaster,
            fontSizeSp = 78,
            fontWeightValue = 600,
            letterSpacing = 0f,
            use24Hour = true,
            showLeadingZero = true,
            showColon = false,
            showDropShadow = true,
            hourColorArgb = 0xFFFFF7ED.toInt(),
            minuteColorArgb = 0xFFFDBA74.toInt(),
            accentColorArgb = 0xFFF59E0B.toInt(),
            frameTintArgb = 0xFF431407.toInt(),
            frameShape = ClockWidgetFrameShape.Floating,
            cornerRadiusDp = 24,
            frameOpacity = 0.0f,
            alignment = ClockWidgetAlignment.Center,
            complications = setOf(
                ClockWidgetComplication.Date,
                ClockWidgetComplication.Weather,
            ),
        ),
    ),
    ClockWidgetPreset(
        id = "neon_monoton",
        nameRes = R.string.clock_studio_preset_monoton,
        taglineRes = R.string.clock_studio_preset_monoton_sub,
        backdrop = ClockWidgetBackdrop.MidnightDusk,
        design = CustomClockWidgetDesign(
            styleMode = ClockWidgetStyleMode.DigitalHorizontal,
            fontOption = ClockWidgetFontOption.Monoton,
            fontSizeSp = 66,
            fontWeightValue = 400,
            letterSpacing = 2f,
            use24Hour = true,
            showLeadingZero = true,
            showColon = true,
            showDropShadow = true,
            hourColorArgb = 0xFF7DD3FC.toInt(),
            minuteColorArgb = 0xFFC084FC.toInt(),
            accentColorArgb = 0xFFFB7185.toInt(),
            frameTintArgb = 0xFF1E1B4B.toInt(),
            frameShape = ClockWidgetFrameShape.SoftPill,
            cornerRadiusDp = 36,
            frameOpacity = 0.56f,
            alignment = ClockWidgetAlignment.Center,
            complications = setOf(
                ClockWidgetComplication.Date,
                ClockWidgetComplication.NextEvent,
            ),
        ),
    ),
    ClockWidgetPreset(
        id = "linen_minimal",
        nameRes = R.string.clock_studio_preset_linen,
        taglineRes = R.string.clock_studio_preset_linen_sub,
        backdrop = ClockWidgetBackdrop.WarmLinen,
        design = CustomClockWidgetDesign(
            styleMode = ClockWidgetStyleMode.AnalogMinimal,
            fontOption = ClockWidgetFontOption.EditorialSerif,
            fontSizeSp = 64,
            fontWeightValue = 400,
            letterSpacing = 0f,
            use24Hour = false,
            showLeadingZero = false,
            showColon = true,
            showDropShadow = false,
            hourColorArgb = 0xFF1C1917.toInt(),
            minuteColorArgb = 0xFF57534E.toInt(),
            accentColorArgb = 0xFFC2410C.toInt(),
            frameTintArgb = 0xFFFFFFFF.toInt(),
            frameShape = ClockWidgetFrameShape.FrostedGlass,
            cornerRadiusDp = 30,
            frameOpacity = 0.58f,
            alignment = ClockWidgetAlignment.Center,
            complications = setOf(
                ClockWidgetComplication.Date,
                ClockWidgetComplication.Weather,
                ClockWidgetComplication.NextEvent,
            ),
        ),
    ),
    ClockWidgetPreset(
        id = "botanical_script",
        nameRes = R.string.clock_studio_preset_botanical,
        taglineRes = R.string.clock_studio_preset_botanical_sub,
        backdrop = ClockWidgetBackdrop.ForestCanopy,
        design = CustomClockWidgetDesign(
            styleMode = ClockWidgetStyleMode.DigitalHorizontal,
            fontOption = ClockWidgetFontOption.Sacramento,
            fontSizeSp = 84,
            fontWeightValue = 400,
            letterSpacing = -2f,
            use24Hour = false,
            showLeadingZero = false,
            showColon = true,
            showDropShadow = true,
            hourColorArgb = 0xFFECFDF5.toInt(),
            minuteColorArgb = 0xFF6EE7B7.toInt(),
            accentColorArgb = 0xFFA7F3D0.toInt(),
            frameTintArgb = 0xFF064E3B.toInt(),
            frameShape = ClockWidgetFrameShape.Floating,
            cornerRadiusDp = 24,
            frameOpacity = 0.25f,
            alignment = ClockWidgetAlignment.Start,
            complications = setOf(
                ClockWidgetComplication.Date,
                ClockWidgetComplication.Weather,
                ClockWidgetComplication.Battery,
            ),
        ),
    ),
)
