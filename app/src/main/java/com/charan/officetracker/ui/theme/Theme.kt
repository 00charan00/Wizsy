package com.charan.officetracker.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/* Professional palette: a single navy accent on neutral slate surfaces; colour is reserved for categories. */

private val LightColors = lightColorScheme(
    primary = Color(0xFF2F4FA8), onPrimary = Color.White,
    primaryContainer = Color(0xFFDDE4F7), onPrimaryContainer = Color(0xFF0F1F4D),
    secondary = Color(0xFF475569), onSecondary = Color.White,
    secondaryContainer = Color(0xFFE2E8F0), onSecondaryContainer = Color(0xFF1E293B),
    tertiary = Color(0xFF0F766E), onTertiary = Color.White,
    tertiaryContainer = Color(0xFFCCF0EB), onTertiaryContainer = Color(0xFF042F2E),
    background = Color(0xFFF5F6F8), onBackground = Color(0xFF111827),
    surface = Color(0xFFF5F6F8), onSurface = Color(0xFF111827),
    surfaceVariant = Color(0xFFE5E7EB), onSurfaceVariant = Color(0xFF4B5563),
    surfaceContainerLowest = Color.White, surfaceContainerLow = Color.White,
    surfaceContainer = Color(0xFFF0F2F5), surfaceContainerHigh = Color(0xFFE9ECF0), surfaceContainerHighest = Color(0xFFE3E6EB),
    outline = Color(0xFF9CA3AF), outlineVariant = Color(0xFFE2E5EA),
    inverseSurface = Color(0xFF1F2937), inverseOnSurface = Color(0xFFF3F4F6),
    error = Color(0xFFB91C1C),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF9DB4FF), onPrimary = Color(0xFF0F1F4D),
    primaryContainer = Color(0xFF2A3F80), onPrimaryContainer = Color(0xFFDDE4F7),
    secondary = Color(0xFFCBD5E1), onSecondary = Color(0xFF1E293B),
    secondaryContainer = Color(0xFF334155), onSecondaryContainer = Color(0xFFE2E8F0),
    tertiary = Color(0xFF5EEAD4), onTertiary = Color(0xFF042F2E),
    tertiaryContainer = Color(0xFF134E4A), onTertiaryContainer = Color(0xFFCCF0EB),
    background = Color(0xFF0E1116), onBackground = Color(0xFFE5E7EB),
    surface = Color(0xFF0E1116), onSurface = Color(0xFFE5E7EB),
    surfaceVariant = Color(0xFF262B33), onSurfaceVariant = Color(0xFFA1A8B3),
    surfaceContainerLowest = Color(0xFF0A0C10), surfaceContainerLow = Color(0xFF161A21),
    surfaceContainer = Color(0xFF1A1F27), surfaceContainerHigh = Color(0xFF20262F), surfaceContainerHighest = Color(0xFF272E38),
    outline = Color(0xFF4B5563), outlineVariant = Color(0xFF2A3039),
    inverseSurface = Color(0xFFE5E7EB), inverseOnSurface = Color(0xFF111827),
    error = Color(0xFFF87171),
)

private val AppTypography = Typography().run {
    copy(
        displayMedium = displayMedium.copy(fontWeight = FontWeight.SemiBold, letterSpacing = (-0.5).sp),
        headlineMedium = headlineMedium.copy(fontWeight = FontWeight.SemiBold),
        headlineSmall = headlineSmall.copy(fontWeight = FontWeight.SemiBold),
        titleLarge = titleLarge.copy(fontWeight = FontWeight.SemiBold),
        titleMedium = titleMedium.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 0.1.sp),
        labelMedium = labelMedium.copy(letterSpacing = 0.2.sp),
    )
}

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
)

/**
 * Colours for every plan and attendance category. Each has its own hue (holidays use neutral slate) so no two
 * look alike: done = green / gold / sky / red / pink; planned = indigo / purple / teal / slate; tags = orange / lime.
 */
@Immutable
data class StatusColors(
    // What happened
    val office: Color, val onOffice: Color,
    val extra: Color, val onExtra: Color,
    val wfh: Color, val onWfh: Color,
    val leave: Color, val onLeave: Color,
    val holidayWork: Color, val onHolidayWork: Color,
    // Plans
    val mandatory: Color, val onMandatory: Color,
    val selfOffice: Color, val onSelfOffice: Color,
    val plannedWfh: Color, val onPlannedWfh: Color,
    val holiday: Color, val onHoliday: Color,
    // Tags
    val prodSupport: Color,
    val prodDeployment: Color,
)

/** Also used for the shared calendar image, which is always rendered light. */
val LightStatusColors = StatusColors(
    office = Color(0xFF15803D), onOffice = Color.White,
    extra = Color(0xFFCA8A04), onExtra = Color(0xFF1F1500),
    wfh = Color(0xFF0369A1), onWfh = Color.White,
    leave = Color(0xFFB91C1C), onLeave = Color.White,
    holidayWork = Color(0xFFBE185D), onHolidayWork = Color.White,
    mandatory = Color(0xFF4338CA), onMandatory = Color.White,
    selfOffice = Color(0xFFA21CAF), onSelfOffice = Color.White,
    plannedWfh = Color(0xFF0F766E), onPlannedWfh = Color.White,
    holiday = Color(0xFF64748B), onHoliday = Color.White,
    prodSupport = Color(0xFFEA580C),
    prodDeployment = Color(0xFF65A30D),
)

private val DarkStatusColors = StatusColors(
    office = Color(0xFF4ADE80), onOffice = Color(0xFF052E16),
    extra = Color(0xFFFACC15), onExtra = Color(0xFF2A1F00),
    wfh = Color(0xFF38BDF8), onWfh = Color(0xFF082F49),
    leave = Color(0xFFF87171), onLeave = Color(0xFF450A0A),
    holidayWork = Color(0xFFF472B6), onHolidayWork = Color(0xFF500724),
    mandatory = Color(0xFF818CF8), onMandatory = Color(0xFF1E1B4B),
    selfOffice = Color(0xFFE879F9), onSelfOffice = Color(0xFF4A044E),
    plannedWfh = Color(0xFF2DD4BF), onPlannedWfh = Color(0xFF042F2E),
    holiday = Color(0xFF94A3B8), onHoliday = Color(0xFF0F172A),
    prodSupport = Color(0xFFFB923C),
    prodDeployment = Color(0xFFA3E635),
)

val LocalStatusColors = staticCompositionLocalOf { LightStatusColors }

/** Understated navy gradient for header cards; white text reads well on it in both themes. */
val HeroGradient = listOf(Color(0xFF1E3A8A), Color(0xFF2F4FA8), Color(0xFF3B5BCF))

@Composable
fun OfficeTrackerTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalStatusColors provides if (darkTheme) DarkStatusColors else LightStatusColors) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = AppTypography,
            shapes = AppShapes,
            content = content,
        )
    }
}
