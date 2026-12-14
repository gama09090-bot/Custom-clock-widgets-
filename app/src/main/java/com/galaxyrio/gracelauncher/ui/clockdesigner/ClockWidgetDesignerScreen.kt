@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.galaxyrio.gracelauncher.ui.clockdesigner

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.galaxyrio.gracelauncher.R
import com.galaxyrio.gracelauncher.ui.LauncherActions
import com.galaxyrio.gracelauncher.ui.LauncherUiState
import com.galaxyrio.gracelauncher.ui.components.LauncherIcon
import com.galaxyrio.gracelauncher.ui.components.LauncherSymbol
import java.time.LocalDateTime
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class ClockDesignerTab(@StringRes val labelRes: Int) {
    Presets(R.string.clock_studio_tab_presets),
    Face(R.string.clock_studio_tab_face),
    Colors(R.string.clock_studio_tab_colors),
    Layout(R.string.clock_studio_tab_layout),
}

/**
 * Full-featured Clock Widget Designer Studio integrated with Grace Launcher's persisted [ClockStyle].
 * Adapts automatically between vertical mobile layout and side-by-side tablet/foldable studio layout.
 */
@Composable
internal fun ClockWidgetDesignerScreen(
    uiState: LauncherUiState,
    actions: LauncherActions,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val initialDesign = remember(uiState.settings.clockStyle) {
        CustomClockWidgetDesign.fromClockStyle(uiState.settings.clockStyle)
    }
    var design by remember { mutableStateOf(initialDesign) }
    var activePresetId by rememberSaveable { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }

    BackHandler(enabled = !saving, onBack = onBack)

    ClockWidgetDesignerContent(
        design = design,
        activePresetId = activePresetId,
        saving = saving,
        onDesignChange = { updated ->
            design = updated
            activePresetId = null
        },
        onSelectPreset = { preset ->
            design = preset.design
            activePresetId = preset.id
        },
        onReset = {
            design = initialDesign
            activePresetId = null
        },
        onApply = {
            if (!saving) {
                saving = true
                val updatedClockStyle = design.toClockStyle(uiState.settings.clockStyle)
                scope.launch {
                    try {
                        val ok = actions.applyClockStyle(updatedClockStyle)
                        val msgRes = if (ok) R.string.clock_studio_applied else R.string.settings_storage_save_error
                        Toast.makeText(context, msgRes, Toast.LENGTH_SHORT).show()
                        if (ok) onBack()
                    } finally {
                        saving = false
                    }
                }
            }
        },
        onBack = onBack,
        modifier = modifier,
    )
}

/**
 * Stateless presentation shell for designing and previewing custom clock widgets.
 * Cleanly decoupled from [LauncherViewModel] so it can be embedded anywhere or previewed directly.
 */
@Composable
fun ClockWidgetDesignerContent(
    design: CustomClockWidgetDesign,
    activePresetId: String?,
    saving: Boolean,
    onDesignChange: (CustomClockWidgetDesign) -> Unit,
    onSelectPreset: (ClockWidgetPreset) -> Unit,
    onReset: () -> Unit,
    onApply: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var activeTab by rememberSaveable { mutableStateOf(ClockDesignerTab.Presets) }
    var backdrop by rememberSaveable { mutableStateOf(ClockWidgetBackdrop.MidnightDusk) }
    var sizePreset by rememberSaveable { mutableStateOf(ClockWidgetSizePreset.Standard4x2) }
    var colorTarget by rememberSaveable { mutableStateOf(ClockColorTarget.Hours) }
    var isLiveTime by rememberSaveable { mutableStateOf(true) }
    var scrubbedMinuteOfDay by rememberSaveable { mutableIntStateOf(9 * 60 + 41) }
    var liveNow by remember { mutableStateOf(LocalDateTime.now()) }

    LaunchedEffect(isLiveTime) {
        while (isLiveTime) {
            liveNow = LocalDateTime.now()
            delay(1000L)
        }
    }

    val previewTime = remember(isLiveTime, liveNow, scrubbedMinuteOfDay) {
        if (isLiveTime) {
            ClockWidgetPreviewTime.fromLocalDateTime(liveNow)
        } else {
            val h = (scrubbedMinuteOfDay / 60).coerceIn(0, 23)
            val m = (scrubbedMinuteOfDay % 60).coerceIn(0, 59)
            ClockWidgetPreviewTime.fromLocalDateTime(
                liveNow.withHour(h).withMinute(m).withSecond(24),
            )
        }
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("clock_widget_designer_screen"),
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.clock_studio_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        enabled = !saving,
                        modifier = Modifier.testTag("clock_studio_back"),
                    ) {
                        LauncherIcon(
                            symbol = LauncherSymbol.Chevron,
                            modifier = Modifier.rotate(90f),
                        )
                    }
                },
                actions = {
                    TextButton(
                        onClick = onReset,
                        enabled = !saving,
                        modifier = Modifier.testTag("clock_studio_reset"),
                    ) {
                        Text(stringResource(R.string.clock_studio_reset))
                    }
                    Button(
                        onClick = onApply,
                        enabled = !saving,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .testTag("clock_studio_apply"),
                    ) {
                        Text(stringResource(R.string.clock_studio_apply))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                ),
            )
        },
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding(),
        ) {
            val isWideLayout = maxWidth >= 700.dp

            if (isWideLayout) {
                // Adaptive tablet/foldable split studio: preview on left, inspector on right
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .weight(0.48f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        ClockWidgetPreviewStage(
                            design = design,
                            previewTime = previewTime,
                            isLiveTime = isLiveTime,
                            onToggleLiveTime = { isLiveTime = it },
                            onScrubMinuteOfDay = { scrubbedMinuteOfDay = it },
                            backdrop = backdrop,
                            onBackdropChange = { backdrop = it },
                            sizePreset = sizePreset,
                            onSizePresetChange = { sizePreset = it },
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(0.52f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        DesignerTabBar(
                            activeTab = activeTab,
                            onTabSelected = { activeTab = it },
                        )
                        InspectorPane(
                            activeTab = activeTab,
                            design = design,
                            activePresetId = activePresetId,
                            previewTime = previewTime,
                            colorTarget = colorTarget,
                            onColorTargetChange = { colorTarget = it },
                            onDesignChange = onDesignChange,
                            onSelectPreset = { preset ->
                                backdrop = preset.backdrop
                                onSelectPreset(preset)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .verticalScroll(rememberScrollState()),
                        )
                    }
                }
            } else {
                // Compact handheld layout: preview stage + tab bar + scrollable inspector
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 600.dp)
                        .align(Alignment.TopCenter)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    ClockWidgetPreviewStage(
                        design = design,
                        previewTime = previewTime,
                        isLiveTime = isLiveTime,
                        onToggleLiveTime = { isLiveTime = it },
                        onScrubMinuteOfDay = { scrubbedMinuteOfDay = it },
                        backdrop = backdrop,
                        onBackdropChange = { backdrop = it },
                        sizePreset = sizePreset,
                        onSizePresetChange = { sizePreset = it },
                    )

                    DesignerTabBar(
                        activeTab = activeTab,
                        onTabSelected = { activeTab = it },
                    )

                    InspectorPane(
                        activeTab = activeTab,
                        design = design,
                        activePresetId = activePresetId,
                        previewTime = previewTime,
                        colorTarget = colorTarget,
                        onColorTargetChange = { colorTarget = it },
                        onDesignChange = onDesignChange,
                        onSelectPreset = { preset ->
                            backdrop = preset.backdrop
                            onSelectPreset(preset)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                    )
                }
            }
        }
    }
}

@Composable
private fun DesignerTabBar(
    activeTab: ClockDesignerTab,
    onTabSelected: (ClockDesignerTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("clock_studio_tab_bar"),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            ClockDesignerTab.entries.forEach { tab ->
                val selected = tab == activeTab
                Surface(
                    onClick = { onTabSelected(tab) },
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("clock_studio_tab_${tab.name.lowercase()}"),
                    shape = CircleShape,
                    color = if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHigh
                    },
                    contentColor = if (selected) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(tab.labelRes),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InspectorPane(
    activeTab: ClockDesignerTab,
    design: CustomClockWidgetDesign,
    activePresetId: String?,
    previewTime: ClockWidgetPreviewTime,
    colorTarget: ClockColorTarget,
    onColorTargetChange: (ClockColorTarget) -> Unit,
    onDesignChange: (CustomClockWidgetDesign) -> Unit,
    onSelectPreset: (ClockWidgetPreset) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        AnimatedContent(
            targetState = activeTab,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "clockStudioInspectorTab",
        ) { tab ->
            when (tab) {
                ClockDesignerTab.Presets -> ClockPresetGalleryPanel(
                    presets = ClockWidgetPresets,
                    activePresetId = activePresetId,
                    previewTime = previewTime,
                    onSelectPreset = onSelectPreset,
                )
                ClockDesignerTab.Face -> ClockFaceAndTypographyPanel(
                    design = design,
                    onDesignChange = onDesignChange,
                )
                ClockDesignerTab.Colors -> ClockColorPalettePanel(
                    design = design,
                    selectedTarget = colorTarget,
                    onTargetChange = onColorTargetChange,
                    onDesignChange = onDesignChange,
                )
                ClockDesignerTab.Layout -> ClockFrameAndComplicationsPanel(
                    design = design,
                    onDesignChange = onDesignChange,
                )
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

/**
 * Prominent banner card used in the launcher settings home screen to open the Clock Widget Studio.
 */
@Composable
fun ClockWidgetStudioEntryCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .testTag("settings_open_clock_studio"),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        tonalElevation = 2.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(44.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    LauncherIcon(LauncherSymbol.Clock, Modifier.size(22.dp))
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = stringResource(R.string.clock_studio_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = stringResource(R.string.clock_studio_entry_summary),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f),
                )
            }
            LauncherIcon(LauncherSymbol.DesignServices, Modifier.size(22.dp))
        }
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 880)
@Composable
private fun PreviewClockWidgetDesignerScreen() {
    MaterialTheme {
        ClockWidgetDesignerContent(
            design = ClockWidgetPresets.first().design,
            activePresetId = ClockWidgetPresets.first().id,
            saving = false,
            onDesignChange = {},
            onSelectPreset = {},
            onReset = {},
            onApply = {},
            onBack = {},
        )
    }
}
