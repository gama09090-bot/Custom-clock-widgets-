package com.galaxyrio.gracelauncher.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import com.galaxyrio.gracelauncher.data.AppStackAppearance
import com.galaxyrio.gracelauncher.data.ShortcutsFoldersSettings

/**
 * SDK 36 compatibility shim for per-region wallpaper blur (Android API 37+ BlurRegion API).
 * Preserves the full public/internal API surface as a safe no-op on API <= 36.
 */
internal val LocalNotificationShadeBlur = staticCompositionLocalOf<NotificationShadeBlur?> { null }

internal class NotificationShadeBlur {
    fun requestUpdate() = Unit
}

@Composable
internal fun rememberNotificationShadeBlur(
    settings: ShortcutsFoldersSettings,
    visible: Boolean,
    stack: AppStackAppearance? = null,
): NotificationShadeBlur? = null

@Composable
internal fun NotificationShadeBlurSurface(
    scene: NotificationShadeBlur?,
    modifier: Modifier,
) = Unit

@Composable
internal fun Modifier.notificationShadeBlur(
    shape: Shape? = null,
    mask: ImageBitmap? = null,
    radius: Dp? = null,
): Modifier = this
