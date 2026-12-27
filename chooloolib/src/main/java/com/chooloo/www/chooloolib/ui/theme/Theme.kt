package com.chooloo.www.chooloolib.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.chooloo.www.chooloolib.domain.enum.ThemeMode
import com.m3.designsystem.theme.M3AdaptiveTheme
import com.m3.designsystem.theme.M3ThemeStyle

/** Set when the M3 Design System is the active theme, so shared screens can use its components. */
val LocalM3DesignSystem = staticCompositionLocalOf { false }

@Composable
fun ChoolooTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    m3PaletteIndex: Int? = null,
    content: @Composable () -> Unit,
) {
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    SystemBarIcons(isDark)

    // The design system needs Android 11; the setting is hidden before.
    if (m3PaletteIndex != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        CompositionLocalProvider(LocalM3DesignSystem provides true) {
            M3AdaptiveTheme(
                style = M3ThemeStyle.ReadYou,
                darkTheme = isDark,
                readYouThemeIndex = m3PaletteIndex,
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    content()
                }
            }
        }
        return
    }

    val context = LocalContext.current
    val colorScheme = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
            if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)

        isDark -> darkColorScheme()

        else -> lightColorScheme()
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = ChoolooTypography,
        shapes = ChoolooShapes,
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            content()
        }
    }
}

@Composable
private fun SystemBarIcons(isDark: Boolean) {
    val view = LocalView.current
    if (view.isInEditMode) return
    SideEffect {
        val window = (view.context as? Activity)?.window ?: return@SideEffect
        WindowCompat.getInsetsController(window, view).apply {
            isAppearanceLightStatusBars = !isDark
            isAppearanceLightNavigationBars = !isDark
        }
    }
}
