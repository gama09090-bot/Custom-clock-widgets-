package com.galaxyrio.gracelauncher.ui.clockdesigner

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.galaxyrio.gracelauncher.R
import com.galaxyrio.gracelauncher.ui.components.LauncherIcon
import com.galaxyrio.gracelauncher.ui.components.LauncherSymbol
import kotlin.math.roundToInt

/**
 * Two-column curated preset gallery rendering miniature live clock previews.
 */
@Composable
fun ClockPresetGalleryPanel(
    presets: List<ClockWidgetPreset>,
    activePresetId: String?,
    previewTime: ClockWidgetPreviewTime,
    onSelectPreset: (ClockWidgetPreset) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("clock_preset_gallery"),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.clock_studio_presets_heading),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 4.dp),
        )
        presets.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                pair.forEach { preset ->
                    ClockPresetThumbnailCard(
                        preset = preset,
                        selected = preset.id == activePresetId,
                        previewTime = previewTime,
                        onClick = { onSelectPreset(preset) },
                        modifier = Modifier.weight(1f),
                    )
                }
                if (pair.size == 1) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

/**
 * Controls for clock face geometry (digital & analog), font family, sizing, weight, spacing,
 * and time format switches.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ClockFaceAndTypographyPanel(
    design: CustomClockWidgetDesign,
    onDesignChange: (CustomClockWidgetDesign) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("clock_face_controls"),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Style mode selector
        ControlCard(title = stringResource(R.string.clock_studio_section_face_mode)) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp),
            ) {
                items(ClockWidgetStyleMode.entries, key = { it.name }) { mode ->
                    val selected = design.styleMode == mode
                    FilterChip(
                        selected = selected,
                        onClick = { onDesignChange(design.copy(styleMode = mode)) },
                        label = { Text(stringResource(mode.labelRes)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ),
                        modifier = Modifier.testTag("style_mode_${mode.name.lowercase()}"),
                    )
                }
            }
        }

        // Bundled font family picker with live glyph previews
        if (!design.styleMode.isAnalog) {
            ControlCard(title = stringResource(R.string.clock_studio_section_typeface)) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(vertical = 2.dp),
                ) {
                    items(ClockWidgetFontOption.entries, key = { it.name }) { fontOption ->
                        val selected = design.fontOption == fontOption
                        val family = remember(fontOption) { fontOption.toFontFamily() }
                        val borderColor by animateColorAsState(
                            targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                            animationSpec = spring(stiffness = Spring.StiffnessMedium),
                            label = "fontBorder",
                        )
                        Surface(
                            onClick = { onDesignChange(design.copy(fontOption = fontOption)) },
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(if (selected) 2.dp else 1.dp, borderColor),
                            color = if (selected) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLowest
                            },
                            modifier = Modifier
                                .widthIn(min = 96.dp)
                                .testTag("font_option_${fontOption.name.lowercase()}"),
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = "09:41",
                                    fontFamily = family,
                                    fontSize = 22.sp,
                                    maxLines = 1,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = stringResource(fontOption.labelRes),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }

            // Size, weight & tracking sliders
            ControlCard(title = stringResource(R.string.clock_studio_section_typography_metrics)) {
                LabeledSliderRow(
                    label = stringResource(R.string.clock_studio_size),
                    valueText = "${design.fontSizeSp} sp",
                    value = design.fontSizeSp.toFloat(),
                    valueRange = 40f..104f,
                    onValueChange = { onDesignChange(design.copy(fontSizeSp = it.roundToInt())) },
                    testTag = "clock_size_slider",
                )

                val weights = listOf(
                    200 to R.string.clock_studio_weight_light,
                    400 to R.string.clock_studio_weight_regular,
                    600 to R.string.clock_studio_weight_semibold,
                    800 to R.string.clock_studio_weight_bold,
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = stringResource(R.string.clock_studio_weight),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        weights.forEach { (weightValue, labelRes) ->
                            val selected = kotlin.math.abs(design.fontWeightValue - weightValue) <= 100
                            FilterChip(
                                selected = selected,
                                onClick = { onDesignChange(design.copy(fontWeightValue = weightValue)) },
                                label = { Text(stringResource(labelRes)) },
                                modifier = Modifier.testTag("weight_$weightValue"),
                            )
                        }
                    }
                }

                LabeledSliderRow(
                    label = stringResource(R.string.clock_studio_letter_spacing),
                    valueText = "${"%.1f".format(design.letterSpacing)} sp",
                    value = design.letterSpacing,
                    valueRange = -6f..10f,
                    onValueChange = { onDesignChange(design.copy(letterSpacing = (it * 2f).roundToInt() / 2f)) },
                    testTag = "clock_spacing_slider",
                )
            }
        }

        // Time display switches
        ControlCard(title = stringResource(R.string.clock_studio_section_format)) {
            ToggleControlRow(
                label = stringResource(R.string.clock_studio_24h),
                checked = design.use24Hour,
                onCheckedChange = { onDesignChange(design.copy(use24Hour = it)) },
                testTag = "clock_toggle_24h",
            )
            if (!design.styleMode.isAnalog) {
                ToggleControlRow(
                    label = stringResource(R.string.clock_studio_leading_zero),
                    checked = design.showLeadingZero,
                    onCheckedChange = { onDesignChange(design.copy(showLeadingZero = it)) },
                    testTag = "clock_toggle_leading_zero",
                )
                if (design.styleMode == ClockWidgetStyleMode.DigitalHorizontal) {
                    ToggleControlRow(
                        label = stringResource(R.string.clock_studio_show_colon),
                        checked = design.showColon,
                        onCheckedChange = { onDesignChange(design.copy(showColon = it)) },
                        testTag = "clock_toggle_colon",
                    )
                }
                ToggleControlRow(
                    label = stringResource(R.string.clock_studio_drop_shadow),
                    checked = design.showDropShadow,
                    onCheckedChange = { onDesignChange(design.copy(showDropShadow = it)) },
                    testTag = "clock_toggle_shadow",
                )
            }
        }
    }
}

/**
 * Per-role color palette editor (Hours, Minutes, Accent, Surface) with tactile color swatches
 * and surface opacity slider.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ClockColorPalettePanel(
    design: CustomClockWidgetDesign,
    selectedTarget: ClockColorTarget,
    onTargetChange: (ClockColorTarget) -> Unit,
    onDesignChange: (CustomClockWidgetDesign) -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeArgb = design.colorFor(selectedTarget)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("clock_color_controls"),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        ControlCard(title = stringResource(R.string.clock_studio_section_color_target)) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ClockColorTarget.entries.forEach { target ->
                    val selected = target == selectedTarget
                    FilterChip(
                        selected = selected,
                        onClick = { onTargetChange(target) },
                        leadingIcon = {
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(Color(design.colorFor(target)))
                                    .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape),
                            )
                        },
                        label = { Text(stringResource(target.labelRes)) },
                        modifier = Modifier.testTag("color_target_${target.name.lowercase()}"),
                    )
                }
            }
        }

        ControlCard(title = stringResource(R.string.clock_studio_section_swatches)) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ClockStudioSwatches.forEach { swatch ->
                    val isSelected = swatch.argb == activeArgb
                    val color = Color(swatch.argb)
                    val checkTint = if (color.luminance() > 0.5f) Color(0xFF111827) else Color.White
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(
                                width = if (isSelected) 3.dp else 1.dp,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.outlineVariant
                                },
                                shape = CircleShape,
                            )
                            .clickable(role = Role.RadioButton) {
                                onDesignChange(design.withColor(selectedTarget, swatch.argb))
                            }
                            .semantics { contentDescription = swatch.name }
                            .testTag("swatch_${swatch.name.lowercase().replace(' ', '_')}"),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (isSelected) {
                            LauncherIcon(LauncherSymbol.Check, Modifier.size(20.dp), tint = checkTint)
                        }
                    }
                }
            }
        }

        if (design.frameShape != ClockWidgetFrameShape.Floating) {
            ControlCard(title = stringResource(R.string.clock_studio_section_surface_finish)) {
                LabeledSliderRow(
                    label = stringResource(R.string.clock_studio_surface_opacity),
                    valueText = "${(design.frameOpacity * 100).roundToInt()}%",
                    value = design.frameOpacity,
                    valueRange = 0.12f..0.95f,
                    onValueChange = { onDesignChange(design.copy(frameOpacity = it)) },
                    testTag = "clock_surface_opacity_slider",
                )
            }
        }
    }
}

/**
 * Controls for widget framing shape, corner radius, content alignment, and complication badges.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ClockFrameAndComplicationsPanel(
    design: CustomClockWidgetDesign,
    onDesignChange: (CustomClockWidgetDesign) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("clock_layout_controls"),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        ControlCard(title = stringResource(R.string.clock_studio_section_frame)) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ClockWidgetFrameShape.entries.forEach { shape ->
                    FilterChip(
                        selected = design.frameShape == shape,
                        onClick = {
                            val nextOpacity = if (shape != ClockWidgetFrameShape.Floating && design.frameOpacity < 0.2f) {
                                0.45f
                            } else {
                                design.frameOpacity
                            }
                            onDesignChange(design.copy(frameShape = shape, frameOpacity = nextOpacity))
                        },
                        label = { Text(stringResource(shape.labelRes)) },
                        modifier = Modifier.testTag("frame_shape_${shape.name.lowercase()}"),
                    )
                }
            }

            if (design.frameShape == ClockWidgetFrameShape.SquircleCard ||
                design.frameShape == ClockWidgetFrameShape.FrostedGlass
            ) {
                Spacer(Modifier.height(4.dp))
                LabeledSliderRow(
                    label = stringResource(R.string.clock_studio_corner_radius),
                    valueText = "${design.cornerRadiusDp} dp",
                    value = design.cornerRadiusDp.toFloat(),
                    valueRange = 8f..44f,
                    onValueChange = { onDesignChange(design.copy(cornerRadiusDp = it.roundToInt())) },
                    testTag = "clock_corner_radius_slider",
                )
            }
        }

        ControlCard(title = stringResource(R.string.clock_studio_section_alignment)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ClockWidgetAlignment.entries.forEach { alignment ->
                    val selected = design.alignment == alignment
                    Surface(
                        onClick = { onDesignChange(design.copy(alignment = alignment)) },
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("align_${alignment.name.lowercase()}"),
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLowest
                        },
                        border = BorderStroke(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                        ),
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = stringResource(alignment.labelRes),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                            )
                        }
                    }
                }
            }
        }

        ControlCard(title = stringResource(R.string.clock_studio_section_complications)) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ClockWidgetComplication.entries.forEach { complication ->
                    val enabled = complication in design.complications
                    FilterChip(
                        selected = enabled,
                        onClick = { onDesignChange(design.toggleComplication(complication)) },
                        label = { Text(stringResource(complication.labelRes)) },
                        leadingIcon = if (enabled) {
                            { LauncherIcon(LauncherSymbol.Check, Modifier.size(16.dp)) }
                        } else {
                            null
                        },
                        modifier = Modifier.testTag("complication_${complication.name.lowercase()}"),
                    )
                }
            }
        }
    }
}

@Composable
private fun ControlCard(
    title: String,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            content()
        }
    }
}

@Composable
private fun LabeledSliderRow(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    testTag: String,
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelLarge,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag),
        )
    }
}

@Composable
private fun ToggleControlRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.Switch) { onCheckedChange(!checked) }
            .padding(vertical = 4.dp)
            .testTag(testTag),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
        )
    }
}
