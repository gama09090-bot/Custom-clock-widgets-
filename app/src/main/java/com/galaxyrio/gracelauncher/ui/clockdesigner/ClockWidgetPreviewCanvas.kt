package com.galaxyrio.gracelauncher.ui.clockdesigner

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.galaxyrio.gracelauncher.R
import com.galaxyrio.gracelauncher.ui.components.LauncherIcon
import com.galaxyrio.gracelauncher.ui.components.LauncherSymbol
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Interactive preview stage that renders [CustomClockWidget] over atmospheric Canvas backdrops,
 * supports switching home-screen widget footprints (2x1, 4x2, 4x3), and lets users toggle
 * between live ticking time and an interactive time scrubber.
 */
@Composable
fun ClockWidgetPreviewStage(
    design: CustomClockWidgetDesign,
    previewTime: ClockWidgetPreviewTime,
    isLiveTime: Boolean,
    onToggleLiveTime: (Boolean) -> Unit,
    onScrubMinuteOfDay: (Int) -> Unit,
    backdrop: ClockWidgetBackdrop,
    onBackdropChange: (ClockWidgetBackdrop) -> Unit,
    sizePreset: ClockWidgetSizePreset,
    onSizePresetChange: (ClockWidgetSizePreset) -> Unit,
    modifier: Modifier = Modifier,
) {
    val stageCorner = 28.dp
    val liveBadgeBg by animateColorAsState(
        targetValue = if (isLiveTime) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "liveBadgeBg",
    )
    val liveBadgeFg by animateColorAsState(
        targetValue = if (isLiveTime) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSecondaryContainer,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "liveBadgeFg",
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("clock_widget_preview_stage"),
        shape = RoundedCornerShape(stageCorner),
        tonalElevation = 2.dp,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(Modifier.fillMaxWidth()) {
            // Atmospheric wallpaper stage with subtle launcher grid dots
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(252.dp)
                    .clip(RoundedCornerShape(topStart = stageCorner, topEnd = stageCorner))
                    .drawBehind {
                        drawAtmosphericBackdrop(backdrop)
                        drawLauncherGridHints(backdrop)
                    }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            ) {
                val maxStageWidth = maxWidth
                val targetWidgetWidth = maxStageWidth * sizePreset.widthFraction
                val animatedWidth by animateDpAsState(
                    targetValue = targetWidgetWidth,
                    animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow),
                    label = "widgetWidth",
                )

                // Top status strip inside wallpaper preview
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val chipText = if (backdrop.isLightBackdrop) Color(0xFF1C1917) else Color(0xFFF8FAFC)
                    val chipSurface = if (backdrop.isLightBackdrop) {
                        Color.White.copy(alpha = 0.56f)
                    } else {
                        Color.Black.copy(alpha = 0.34f)
                    }

                    // Live / Scrub toggle pill
                    Surface(
                        onClick = { onToggleLiveTime(!isLiveTime) },
                        shape = CircleShape,
                        color = liveBadgeBg.copy(alpha = 0.92f),
                        contentColor = liveBadgeFg,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("clock_preview_live_toggle"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(
                                Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(liveBadgeFg),
                            )
                            Text(
                                text = stringResource(
                                    if (isLiveTime) R.string.clock_studio_live else R.string.clock_studio_scrub,
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }

                    // Active footprint badge
                    Surface(
                        shape = CircleShape,
                        color = chipSurface,
                        contentColor = chipText,
                    ) {
                        Text(
                            text = stringResource(sizePreset.labelRes),
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                }

                // Centered custom clock widget inside footprint bounding outline
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(top = 26.dp)
                        .width(animatedWidth)
                        .border(
                            width = 1.dp,
                            color = (if (backdrop.isLightBackdrop) Color.Black else Color.White).copy(alpha = 0.14f),
                            shape = RoundedCornerShape(
                                if (design.frameShape == ClockWidgetFrameShape.SoftPill) 40.dp
                                else (design.cornerRadiusDp.coerceAtLeast(16)).dp,
                            ),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    CustomClockWidget(
                        design = design,
                        time = previewTime,
                        scaleFactor = sizePreset.scaleFactor,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            // Stage utility bar: time scrubber (when not live), backdrop pills, footprint selector
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (!isLiveTime) {
                    val scrubLabel = stringResource(
                        R.string.clock_studio_scrub_time_format,
                        previewTime.hour24.toString().padStart(2, '0'),
                        previewTime.minute.toString().padStart(2, '0'),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = scrubLabel,
                            style = MaterialTheme.typography.labelLarge,
                            fontFamily = FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Slider(
                            value = previewTime.minuteOfDay.toFloat(),
                            onValueChange = { onScrubMinuteOfDay(it.roundToInt().coerceIn(0, 1439)) },
                            valueRange = 0f..1439f,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("clock_preview_time_slider"),
                            colors = SliderDefaults.colors(
                                thumbColor = MaterialTheme.colorScheme.primary,
                                activeTrackColor = MaterialTheme.colorScheme.primary,
                            ),
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // Backdrop mood dots
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ClockWidgetBackdrop.entries.forEach { option ->
                            val selected = option == backdrop
                            val cd = stringResource(option.labelRes)
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(listOf(option.primaryColor, option.accentGlow)),
                                    )
                                    .border(
                                        width = if (selected) 2.5.dp else 1.dp,
                                        color = if (selected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.outlineVariant
                                        },
                                        shape = CircleShape,
                                    )
                                    .clickable(role = Role.RadioButton) { onBackdropChange(option) }
                                    .semantics { contentDescription = cd }
                                    .testTag("backdrop_${option.name.lowercase()}"),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (selected) {
                                    Box(
                                        Modifier
                                            .size(9.dp)
                                            .clip(CircleShape)
                                            .background(if (option.isLightBackdrop) Color(0xFF1C1917) else Color.White),
                                    )
                                }
                            }
                        }
                    }

                    // Footprint selector chips
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        items(ClockWidgetSizePreset.entries, key = { it.name }) { preset ->
                            val selected = preset == sizePreset
                            FilterChip(
                                selected = selected,
                                onClick = { onSizePresetChange(preset) },
                                label = {
                                    Text(
                                        text = stringResource(preset.labelRes),
                                        style = MaterialTheme.typography.labelSmall,
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                ),
                                modifier = Modifier.testTag("size_preset_${preset.name.lowercase()}"),
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Core composable rendering a customizable clock widget (digital or analog) with optional
 * glass/card framing and live complication badges. Reusable both in live preview and preset cards.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomClockWidget(
    design: CustomClockWidgetDesign,
    time: ClockWidgetPreviewTime,
    modifier: Modifier = Modifier,
    scaleFactor: Float = 1f,
) {
    val fontFamily = remember(design.fontOption) { design.fontOption.toFontFamily() }
    val shape = when (design.frameShape) {
        ClockWidgetFrameShape.Floating -> RoundedCornerShape(0.dp)
        ClockWidgetFrameShape.SoftPill -> RoundedCornerShape(percent = 50)
        ClockWidgetFrameShape.SquircleCard,
        ClockWidgetFrameShape.FrostedGlass -> RoundedCornerShape((design.cornerRadiusDp * scaleFactor).dp)
    }

    val containerAlpha = when (design.frameShape) {
        ClockWidgetFrameShape.Floating -> 0f
        ClockWidgetFrameShape.FrostedGlass -> (design.frameOpacity * 0.72f).coerceIn(0.12f, 0.85f)
        ClockWidgetFrameShape.SoftPill,
        ClockWidgetFrameShape.SquircleCard -> design.frameOpacity.coerceIn(0.15f, 0.95f)
    }

    val containerBorderColor = when (design.frameShape) {
        ClockWidgetFrameShape.Floating -> Color.Transparent
        ClockWidgetFrameShape.FrostedGlass -> {
            if (design.frameTint.luminance() > 0.5f) Color.White.copy(alpha = 0.65f)
            else Color.White.copy(alpha = 0.22f)
        }
        ClockWidgetFrameShape.SoftPill,
        ClockWidgetFrameShape.SquircleCard -> design.accentColor.copy(alpha = 0.28f)
    }

    val horizontalAlignment = when (design.alignment) {
        ClockWidgetAlignment.Start -> Alignment.Start
        ClockWidgetAlignment.Center -> Alignment.CenterHorizontally
        ClockWidgetAlignment.End -> Alignment.End
    }

    val flowArrangement = when (design.alignment) {
        ClockWidgetAlignment.Start -> Arrangement.Start
        ClockWidgetAlignment.Center -> Arrangement.Center
        ClockWidgetAlignment.End -> Arrangement.End
    }

    val shadow = if (design.showDropShadow) {
        Shadow(
            color = Color.Black.copy(alpha = 0.36f),
            offset = Offset(0f, 4f * scaleFactor),
            blurRadius = 10f * scaleFactor,
        )
    } else {
        Shadow.None
    }

    val innerPaddingHorizontal = (if (design.frameShape == ClockWidgetFrameShape.Floating) 8f else 20f) * scaleFactor
    val innerPaddingVertical = (if (design.frameShape == ClockWidgetFrameShape.Floating) 6f else 16f) * scaleFactor

    Box(
        modifier = modifier
            .clip(shape)
            .background(design.frameTint.copy(alpha = containerAlpha))
            .then(
                if (containerBorderColor != Color.Transparent) {
                    Modifier.border(
                        width = 1.dp,
                        brush = Brush.linearGradient(
                            listOf(containerBorderColor, containerBorderColor.copy(alpha = 0.08f)),
                        ),
                        shape = shape,
                    )
                } else {
                    Modifier
                },
            )
            .padding(horizontal = innerPaddingHorizontal.dp, vertical = innerPaddingVertical.dp),
        contentAlignment = when (design.alignment) {
            ClockWidgetAlignment.Start -> Alignment.CenterStart
            ClockWidgetAlignment.Center -> Alignment.Center
            ClockWidgetAlignment.End -> Alignment.CenterEnd
        },
    ) {
        Column(
            horizontalAlignment = horizontalAlignment,
            verticalArrangement = Arrangement.spacedBy((8f * scaleFactor).dp),
        ) {
            when (design.styleMode) {
                ClockWidgetStyleMode.DigitalHorizontal -> DigitalHorizontalClockFace(
                    design = design,
                    time = time,
                    fontFamily = fontFamily,
                    shadow = shadow,
                    scaleFactor = scaleFactor,
                )
                ClockWidgetStyleMode.DigitalStacked -> DigitalStackedClockFace(
                    design = design,
                    time = time,
                    fontFamily = fontFamily,
                    shadow = shadow,
                    scaleFactor = scaleFactor,
                )
                ClockWidgetStyleMode.EditorialSplit -> EditorialSplitClockFace(
                    design = design,
                    time = time,
                    fontFamily = fontFamily,
                    shadow = shadow,
                    scaleFactor = scaleFactor,
                )
                ClockWidgetStyleMode.AnalogMinimal -> AnalogClockFace(
                    design = design,
                    time = time,
                    chronometer = false,
                    dialSize = (118f * scaleFactor).dp,
                )
                ClockWidgetStyleMode.AnalogChronometer -> AnalogClockFace(
                    design = design,
                    time = time,
                    chronometer = true,
                    dialSize = (122f * scaleFactor).dp,
                )
            }

            // Complication badges strip (Date, Weather, Battery, Next Event)
            val badgeComplications = design.complications.filter { it != ClockWidgetComplication.Seconds }
            if (badgeComplications.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy((8f * scaleFactor).dp, flowArrangement.alignmentOrCenter()),
                    verticalArrangement = Arrangement.spacedBy((4f * scaleFactor).dp),
                ) {
                    if (ClockWidgetComplication.Date in design.complications) {
                        ComplicationPill(
                            text = "${time.weekdayLabel}, ${time.dateLabel}",
                            textColor = design.hourColor,
                            accentColor = design.accentColor,
                            scaleFactor = scaleFactor,
                            leadingDot = false,
                        )
                    }
                    if (ClockWidgetComplication.Weather in design.complications) {
                        ComplicationPill(
                            text = "${time.weatherTemp} ${time.weatherSummary}",
                            textColor = design.minuteColor,
                            accentColor = design.accentColor,
                            scaleFactor = scaleFactor,
                            leadingDot = true,
                        )
                    }
                    if (ClockWidgetComplication.Battery in design.complications) {
                        ComplicationPill(
                            text = "${time.batteryPercent}%",
                            textColor = design.minuteColor,
                            accentColor = design.accentColor,
                            scaleFactor = scaleFactor,
                            leadingDot = true,
                        )
                    }
                    if (ClockWidgetComplication.NextEvent in design.complications) {
                        ComplicationPill(
                            text = "${time.nextEventTime} ${time.nextEventTitle}",
                            textColor = design.hourColor.copy(alpha = 0.9f),
                            accentColor = design.accentColor,
                            scaleFactor = scaleFactor,
                            leadingDot = true,
                        )
                    }
                }
            }
        }
    }
}

private fun Arrangement.Horizontal.alignmentOrCenter(): Alignment.Horizontal = when (this) {
    Arrangement.Start -> Alignment.Start
    Arrangement.End -> Alignment.End
    else -> Alignment.CenterHorizontally
}

@Composable
private fun DigitalHorizontalClockFace(
    design: CustomClockWidgetDesign,
    time: ClockWidgetPreviewTime,
    fontFamily: FontFamily,
    shadow: Shadow,
    scaleFactor: Float,
) {
    val sizeSp = (design.fontSizeSp * 0.84f * scaleFactor).coerceIn(22f, 84f).sp
    val baseStyle = TextStyle(
        fontFamily = fontFamily,
        fontSize = sizeSp,
        fontWeight = design.composeFontWeight,
        letterSpacing = (design.letterSpacing * scaleFactor).sp,
        shadow = shadow,
        lineHeight = sizeSp * 1.02f,
    )
    val showSeconds = ClockWidgetComplication.Seconds in design.complications

    Row(
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy((2f * scaleFactor).dp),
    ) {
        Text(
            text = time.formattedHour(design.use24Hour, design.showLeadingZero),
            style = baseStyle.copy(color = design.hourColor),
            maxLines = 1,
            softWrap = false,
        )
        if (design.showColon) {
            Text(
                text = ":",
                style = baseStyle.copy(color = design.accentColor),
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.padding(bottom = (2f * scaleFactor).dp),
            )
        } else {
            Spacer(Modifier.width((6f * scaleFactor).dp))
        }
        Text(
            text = time.formattedMinute(),
            style = baseStyle.copy(color = design.minuteColor),
            maxLines = 1,
            softWrap = false,
        )
        if (showSeconds || !design.use24Hour) {
            Column(
                modifier = Modifier.padding(start = (5f * scaleFactor).dp, bottom = (8f * scaleFactor).dp),
                verticalArrangement = Arrangement.spacedBy((2f * scaleFactor).dp),
            ) {
                if (!design.use24Hour) {
                    Text(
                        text = time.amPmLabel(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = (11f * scaleFactor).coerceAtLeast(8f).sp,
                            fontWeight = FontWeight.Bold,
                            color = design.accentColor,
                            shadow = shadow,
                        ),
                        maxLines = 1,
                    )
                }
                if (showSeconds) {
                    Text(
                        text = time.formattedSecond(),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = FontFamily.Monospace,
                            fontSize = (13f * scaleFactor).coerceAtLeast(9f).sp,
                            fontWeight = FontWeight.SemiBold,
                            color = design.minuteColor.copy(alpha = 0.85f),
                            shadow = shadow,
                        ),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun DigitalStackedClockFace(
    design: CustomClockWidgetDesign,
    time: ClockWidgetPreviewTime,
    fontFamily: FontFamily,
    shadow: Shadow,
    scaleFactor: Float,
) {
    val sizeSp = (design.fontSizeSp * 0.72f * scaleFactor).coerceIn(22f, 66f).sp
    val style = TextStyle(
        fontFamily = fontFamily,
        fontSize = sizeSp,
        fontWeight = design.composeFontWeight,
        letterSpacing = (design.letterSpacing * scaleFactor).sp,
        lineHeight = sizeSp * 0.92f,
        shadow = shadow,
    )
    val showSeconds = ClockWidgetComplication.Seconds in design.complications

    Column(
        horizontalAlignment = when (design.alignment) {
            ClockWidgetAlignment.Start -> Alignment.Start
            ClockWidgetAlignment.Center -> Alignment.CenterHorizontally
            ClockWidgetAlignment.End -> Alignment.End
        },
        verticalArrangement = Arrangement.spacedBy((-6f * scaleFactor).dp),
    ) {
        Text(
            text = time.formattedHour(design.use24Hour, design.showLeadingZero),
            style = style.copy(color = design.hourColor),
            maxLines = 1,
            softWrap = false,
        )
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy((6f * scaleFactor).dp),
        ) {
            Text(
                text = time.formattedMinute(),
                style = style.copy(color = design.minuteColor),
                maxLines = 1,
                softWrap = false,
            )
            if (showSeconds) {
                Text(
                    text = ":${time.formattedSecond()}",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = FontFamily.Monospace,
                        fontSize = (14f * scaleFactor).coerceAtLeast(9f).sp,
                        color = design.accentColor,
                        fontWeight = FontWeight.Bold,
                        shadow = shadow,
                    ),
                    modifier = Modifier.padding(bottom = (8f * scaleFactor).dp),
                )
            }
        }
    }
}

@Composable
private fun EditorialSplitClockFace(
    design: CustomClockWidgetDesign,
    time: ClockWidgetPreviewTime,
    fontFamily: FontFamily,
    shadow: Shadow,
    scaleFactor: Float,
) {
    val hourSizeSp = (design.fontSizeSp * 0.92f * scaleFactor).coerceIn(24f, 82f).sp
    val minuteSizeSp = (design.fontSizeSp * 0.56f * scaleFactor).coerceIn(18f, 52f).sp
    val showSeconds = ClockWidgetComplication.Seconds in design.complications

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy((12f * scaleFactor).dp),
    ) {
        Text(
            text = time.formattedHour(design.use24Hour, design.showLeadingZero),
            style = TextStyle(
                fontFamily = fontFamily,
                fontSize = hourSizeSp,
                fontWeight = design.composeFontWeight,
                letterSpacing = (design.letterSpacing * scaleFactor).sp,
                color = design.hourColor,
                shadow = shadow,
            ),
            maxLines = 1,
            softWrap = false,
        )

        // Accent vertical hairline rule
        Box(
            modifier = Modifier
                .width((2.5f * scaleFactor).coerceAtLeast(1.5f).dp)
                .height((48f * scaleFactor).dp)
                .clip(CircleShape)
                .background(design.accentColor),
        )

        Column(
            verticalArrangement = Arrangement.spacedBy((2f * scaleFactor).dp),
        ) {
            Text(
                text = time.formattedMinute(),
                style = TextStyle(
                    fontFamily = fontFamily,
                    fontSize = minuteSizeSp,
                    fontWeight = FontWeight.Medium,
                    color = design.minuteColor,
                    shadow = shadow,
                ),
                maxLines = 1,
                softWrap = false,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy((6f * scaleFactor).dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (!design.use24Hour) {
                    Text(
                        text = time.amPmLabel(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = (11f * scaleFactor).coerceAtLeast(8f).sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            color = design.accentColor,
                        ),
                    )
                }
                if (showSeconds) {
                    Text(
                        text = "${time.formattedSecond()}s",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = FontFamily.Monospace,
                            fontSize = (11f * scaleFactor).coerceAtLeast(8f).sp,
                            color = design.hourColor.copy(alpha = 0.72f),
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun AnalogClockFace(
    design: CustomClockWidgetDesign,
    time: ClockWidgetPreviewTime,
    chronometer: Boolean,
    dialSize: Dp,
) {
    val showSeconds = ClockWidgetComplication.Seconds in design.complications
    val hourColor = design.hourColor
    val minuteColor = design.minuteColor
    val accentColor = design.accentColor

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Canvas(
            modifier = Modifier
                .size(dialSize)
                .semantics {
                    contentDescription = "Analog clock ${time.formattedHour(true, true)}:${time.formattedMinute()}"
                },
        ) {
            val radius = size.minDimension / 2f
            val center = Offset(size.width / 2f, size.height / 2f)

            // Subtle dial face and rim
            drawCircle(
                color = hourColor.copy(alpha = 0.08f),
                radius = radius,
                center = center,
            )
            drawCircle(
                color = hourColor.copy(alpha = if (chronometer) 0.34f else 0.22f),
                radius = radius - 2.dp.toPx(),
                center = center,
                style = Stroke(width = if (chronometer) 2.dp.toPx() else 1.5.dp.toPx()),
            )

            // Hour and minute tick marks
            val tickCount = if (chronometer) 60 else 12
            for (i in 0 until tickCount) {
                val angleRad = (i * (360f / tickCount) - 90f) * (PI / 180.0)
                val isCardinal = if (chronometer) i % 15 == 0 else i % 3 == 0
                val isHourMark = if (chronometer) i % 5 == 0 else true
                val outerR = radius - 6.dp.toPx()
                val tickLen = when {
                    isCardinal -> 10.dp.toPx()
                    isHourMark -> 6.dp.toPx()
                    else -> 3.dp.toPx()
                }
                val start = Offset(
                    x = center.x + (outerR - tickLen) * cos(angleRad).toFloat(),
                    y = center.y + (outerR - tickLen) * sin(angleRad).toFloat(),
                )
                val end = Offset(
                    x = center.x + outerR * cos(angleRad).toFloat(),
                    y = center.y + outerR * sin(angleRad).toFloat(),
                )
                drawLine(
                    color = when {
                        isCardinal -> accentColor
                        isHourMark -> hourColor.copy(alpha = 0.78f)
                        else -> minuteColor.copy(alpha = 0.38f)
                    },
                    start = start,
                    end = end,
                    strokeWidth = when {
                        isCardinal -> 2.4.dp.toPx()
                        isHourMark -> 1.5.dp.toPx()
                        else -> 0.9.dp.toPx()
                    },
                    cap = StrokeCap.Round,
                )
            }

            if (chronometer) {
                // Inner chapter track ring
                drawCircle(
                    color = minuteColor.copy(alpha = 0.16f),
                    radius = radius * 0.62f,
                    center = center,
                    style = Stroke(width = 1.dp.toPx()),
                )
            }

            // Hour hand
            val hourAngle = (((time.hour24 % 12) + time.minute / 60f) * 30f - 90f) * (PI / 180.0)
            val hourLen = radius * 0.50f
            drawLine(
                color = hourColor,
                start = center,
                end = Offset(
                    x = center.x + hourLen * cos(hourAngle).toFloat(),
                    y = center.y + hourLen * sin(hourAngle).toFloat(),
                ),
                strokeWidth = 3.8.dp.toPx(),
                cap = StrokeCap.Round,
            )

            // Minute hand
            val minuteAngle = ((time.minute + time.second / 60f) * 6f - 90f) * (PI / 180.0)
            val minuteLen = radius * 0.72f
            drawLine(
                color = minuteColor,
                start = center,
                end = Offset(
                    x = center.x + minuteLen * cos(minuteAngle).toFloat(),
                    y = center.y + minuteLen * sin(minuteAngle).toFloat(),
                ),
                strokeWidth = 2.6.dp.toPx(),
                cap = StrokeCap.Round,
            )

            // Second hand with chronometer counterweight
            if (showSeconds) {
                val secAngle = (time.second * 6f - 90f) * (PI / 180.0)
                val secLen = radius * 0.78f
                val tailLen = radius * 0.18f
                drawLine(
                    color = accentColor,
                    start = Offset(
                        x = center.x - tailLen * cos(secAngle).toFloat(),
                        y = center.y - tailLen * sin(secAngle).toFloat(),
                    ),
                    end = Offset(
                        x = center.x + secLen * cos(secAngle).toFloat(),
                        y = center.y + secLen * sin(secAngle).toFloat(),
                    ),
                    strokeWidth = 1.4.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }

            // Center jewel cap
            drawCircle(color = accentColor, radius = 4.dp.toPx(), center = center)
            drawCircle(color = hourColor, radius = 1.8.dp.toPx(), center = center)
        }

        if (chronometer) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "${time.formattedHour(design.use24Hour, design.showLeadingZero)}:${time.formattedMinute()}",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.SemiBold,
                        color = design.hourColor,
                    ),
                    maxLines = 1,
                )
                Text(
                    text = if (design.use24Hour) "24H CHRONO" else time.amPmLabel(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = design.accentColor,
                        letterSpacing = 1.2.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                )
            }
        }
    }
}

@Composable
private fun ComplicationPill(
    text: String,
    textColor: Color,
    accentColor: Color,
    scaleFactor: Float,
    leadingDot: Boolean,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy((4f * scaleFactor).dp),
    ) {
        if (leadingDot) {
            Box(
                modifier = Modifier
                    .size((4.5f * scaleFactor).coerceAtLeast(3f).dp)
                    .clip(CircleShape)
                    .background(accentColor),
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = (12f * scaleFactor).coerceIn(8.5f, 14f).sp,
                fontWeight = FontWeight.Medium,
                color = textColor.copy(alpha = 0.92f),
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Interactive miniature card showing a live-rendered preview of a curated [ClockWidgetPreset].
 */
@Composable
fun ClockPresetThumbnailCard(
    preset: ClockWidgetPreset,
    selected: Boolean,
    previewTime: ClockWidgetPreviewTime,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val borderColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "presetBorder",
    )

    Surface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .testTag("clock_preset_card_${preset.id}"),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(if (selected) 2.5.dp else 1.dp, borderColor),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        tonalElevation = if (selected) 4.dp else 1.dp,
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.48f)
                    .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                    .drawBehind { drawAtmosphericBackdrop(preset.backdrop) }
                    .padding(10.dp),
                contentAlignment = Alignment.Center,
            ) {
                CustomClockWidget(
                    design = preset.design,
                    time = previewTime,
                    scaleFactor = 0.56f,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (selected) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(26.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            LauncherIcon(LauncherSymbol.Check, Modifier.size(16.dp))
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = stringResource(preset.nameRes),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(preset.taglineRes),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

private fun DrawScope.drawAtmosphericBackdrop(backdrop: ClockWidgetBackdrop) {
    drawRect(
        brush = Brush.linearGradient(
            colors = listOf(backdrop.primaryColor, backdrop.secondaryColor),
            start = Offset.Zero,
            end = Offset(size.width, size.height),
        ),
    )
    // Ambient top-right radial glow
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(backdrop.accentGlow.copy(alpha = 0.34f), Color.Transparent),
            center = Offset(size.width * 0.82f, size.height * 0.2f),
            radius = size.maxDimension * 0.65f,
        ),
        radius = size.maxDimension * 0.65f,
        center = Offset(size.width * 0.82f, size.height * 0.2f),
    )
    // Soft bottom-left depth bloom
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(backdrop.accentGlow.copy(alpha = 0.16f), Color.Transparent),
            center = Offset(size.width * 0.14f, size.height * 0.88f),
            radius = size.maxDimension * 0.5f,
        ),
        radius = size.maxDimension * 0.5f,
        center = Offset(size.width * 0.14f, size.height * 0.88f),
    )
}

private fun DrawScope.drawLauncherGridHints(backdrop: ClockWidgetBackdrop) {
    val dotColor = (if (backdrop.isLightBackdrop) Color.Black else Color.White).copy(alpha = 0.12f)
    val cols = 6
    val rows = 4
    val stepX = size.width / (cols + 1)
    val stepY = size.height / (rows + 1)
    for (r in 1..rows) {
        for (c in 1..cols) {
            drawCircle(
                color = dotColor,
                radius = 1.4.dp.toPx(),
                center = Offset(stepX * c, stepY * r),
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 380)
@Composable
private fun PreviewClockWidgetStageEditorial() {
    MaterialTheme {
        ClockWidgetPreviewStage(
            design = ClockWidgetPresets.first().design,
            previewTime = ClockWidgetPreviewTime(),
            isLiveTime = false,
            onToggleLiveTime = {},
            onScrubMinuteOfDay = {},
            backdrop = ClockWidgetBackdrop.MidnightDusk,
            onBackdropChange = {},
            sizePreset = ClockWidgetSizePreset.Standard4x2,
            onSizePresetChange = {},
            modifier = Modifier.padding(16.dp),
        )
    }
}

@Preview(showBackground = true, widthDp = 380)
@Composable
private fun PreviewClockWidgetAnalogChrono() {
    MaterialTheme {
        Box(
            Modifier
                .background(Color(0xFF0B0E14))
                .padding(20.dp),
        ) {
            CustomClockWidget(
                design = ClockWidgetPresets[1].design,
                time = ClockWidgetPreviewTime(hour24 = 10, minute = 10, second = 32),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
