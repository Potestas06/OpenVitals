package tech.mmarca.openvitals.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.platform.LocalContext
import tech.mmarca.openvitals.domain.preferences.AppThemeMode

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFA9DFC8),
    onPrimary = Color(0xFF10372C),
    primaryContainer = Color(0xFF22483B),
    onPrimaryContainer = Color(0xFFC9F4DF),
    secondary = Color(0xFFBBCCDC),
    onSecondary = Color(0xFF233342),
    secondaryContainer = Color(0xFF364757),
    onSecondaryContainer = Color(0xFFDCEAFF),
    tertiary = Color(0xFFCDBEFA),
    onTertiary = Color(0xFF34265A),
    tertiaryContainer = Color(0xFF483B6C),
    onTertiaryContainer = Color(0xFFECE3FF),
    error = Color(0xFFFFB4AB),
    errorContainer = Color(0xFF93000A),
    onError = Color(0xFF690005),
    onErrorContainer = Color(0xFFFFDAD6),
    // background == surface, as M3 prescribes; a darker value made every card float.
    background = SurfaceDark,
    onBackground = Color(0xFFEBF1EF),
    surface = SurfaceDark,
    onSurface = Color(0xFFEBF1EF),
    surfaceVariant = Color(0xFF3B4C4C),
    onSurfaceVariant = Color(0xFFB8CAC7),
    outline = Color(0xFF90A5A1),
    outlineVariant = Color(0xFF3B4C4C),
    surfaceContainerLowest = Color(0xFF0B1316),
    surfaceContainerLow = Color(0xFF192427),
    surfaceContainer = SurfaceContainerDark,
    surfaceContainerHigh = Color(0xFF2A393C),
    surfaceContainerHighest = Color(0xFF344649),
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF235E4E),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDAEDE2),
    onPrimaryContainer = Color(0xFF122F25),
    secondary = Color(0xFF435E70),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDCE8F0),
    onSecondaryContainer = Color(0xFF142E3D),
    tertiary = Color(0xFF5E4D8A),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFEDE6FA),
    onTertiaryContainer = Color(0xFF2A1D45),
    error = Color(0xFFBA1A1A),
    errorContainer = Color(0xFFFFDAD6),
    onError = Color.White,
    onErrorContainer = Color(0xFF410002),
    background = SurfaceLight,
    onBackground = Color(0xFF182523),
    surface = SurfaceLight,
    onSurface = Color(0xFF182523),
    surfaceVariant = Color(0xFFE0E9E3),
    onSurfaceVariant = Color(0xFF435550),
    outline = Color(0xFF617770),
    outlineVariant = Color(0xFFC5D4CC),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF0F3EC),
    surfaceContainer = Color(0xFFEAF0E9),
    surfaceContainerHigh = Color(0xFFE4ECE4),
    surfaceContainerHighest = Color(0xFFDCE7DF),
)

/** The shape scale, one name per [Radii] step. `medium` is the default card corner. */
private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(Radii.xs),
    small = RoundedCornerShape(Radii.sm),
    medium = RoundedCornerShape(Radii.md),
    large = RoundedCornerShape(Radii.lg),
    extraLarge = RoundedCornerShape(Radii.xl),
)

@Composable
fun OpenVitalsTheme(
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val systemInDarkTheme = isSystemInDarkTheme()
    val darkTheme = when (themeMode) {
        AppThemeMode.SYSTEM -> systemInDarkTheme
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK,
        AppThemeMode.AMOLED -> true
    }
    val colorScheme = when {
        themeMode == AppThemeMode.AMOLED -> {
            val baseColorScheme = if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                dynamicDarkColorScheme(LocalContext.current)
            } else {
                DarkColorScheme
            }
            baseColorScheme.toAmoledColorScheme()
        }
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    // Resolved once, so every screen reads the same answer.
    val reducedMotion = !animatorsEnabled()

    CompositionLocalProvider(LocalReducedMotion provides reducedMotion) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content,
        )
    }
}

private fun ColorScheme.toAmoledColorScheme(): ColorScheme =
    copy(
        background = Color.Black,
        surface = Color.Black,
        surfaceContainerLowest = Color.Black,
        surfaceContainerLow = Color(0xFF030303),
        surfaceContainer = Color(0xFF080808),
        surfaceContainerHigh = Color(0xFF101010),
        surfaceContainerHighest = Color(0xFF181818),
        surfaceVariant = Color(0xFF242424),
        outlineVariant = Color(0xFF3A3A3A),
    )

/** Whether the running scheme is the AMOLED one, told from its defining property. */
@Composable
fun isAmoledColorScheme(): Boolean {
    val colorScheme = MaterialTheme.colorScheme
    return colorScheme.background == Color.Black && colorScheme.surface == Color.Black
}

@Composable
fun accentSurfaceContainerColor(
    accentColor: Color,
    amoledAlpha: Float = 0.10f,
    fallback: Color? = null,
): Color =
    if (isAmoledColorScheme()) {
        accentColor.copy(alpha = amoledAlpha).compositeOver(Color.Black)
    } else {
        fallback ?: MaterialTheme.colorScheme.surfaceContainer
    }
