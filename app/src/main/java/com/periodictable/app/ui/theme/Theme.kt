package com.periodictable.app.ui.theme

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.periodictable.app.R

val PlusJakartaSansFontFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold),
    Font(R.font.plus_jakarta_sans, FontWeight.ExtraBold),
)

val JetBrainsMonoFontFamily = FontFamily(
    Font(R.font.jetbrains_mono, FontWeight.Normal),
    Font(R.font.jetbrains_mono, FontWeight.Medium),
    Font(R.font.jetbrains_mono, FontWeight.SemiBold),
    Font(R.font.jetbrains_mono, FontWeight.Bold),
)

private val AppTypography = Typography(
    displayLarge = TextStyle(fontFamily = PlusJakartaSansFontFamily),
    displayMedium = TextStyle(fontFamily = PlusJakartaSansFontFamily),
    displaySmall = TextStyle(fontFamily = PlusJakartaSansFontFamily),
    headlineLarge = TextStyle(fontFamily = PlusJakartaSansFontFamily),
    headlineMedium = TextStyle(fontFamily = PlusJakartaSansFontFamily),
    headlineSmall = TextStyle(fontFamily = PlusJakartaSansFontFamily),
    titleLarge = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
    ),
    titleSmall = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontSize = 15.sp,
        lineHeight = 22.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.5.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 10.5.sp,
    ),
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF0284C7),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE0F2FE),
    onPrimaryContainer = Color(0xFF0C4A6E),
    secondary = Color(0xFFD97706),
    onSecondary = Color(0xFFFFFFFF),
    background = Color(0xFFF8FAFC),
    onBackground = Color(0xFF0F172A),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFF1F5F9),
    onSurfaceVariant = Color(0xFF475569),
    outline = Color(0xFFE2E8F0),
    outlineVariant = Color(0xFFCBD5E1),
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF38BDF8),
    onPrimary = Color(0xFF082F49),
    primaryContainer = Color(0xFF0C4A6E),
    onPrimaryContainer = Color(0xFFBAE6FD),
    secondary = Color(0xFFFBBF24),
    onSecondary = Color(0xFF451A03),
    background = Color(0xFF070B12),
    onBackground = Color(0xFFF1F5F9),
    surface = Color(0xFF0F172A),
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF1E293B),
    onSurfaceVariant = Color(0xFF94A3B8),
    outline = Color(0xFF1E293B),
    outlineVariant = Color(0xFF334155),
)

data class CategoryPalette(
    val container: Color,
    val border: Color,
    val content: Color,
    val swatch: Color,
)

val CATEGORY_ORDER = listOf(
    "alkali-metal",
    "alkaline-earth",
    "transition-metal",
    "post-transition",
    "metalloid",
    "reactive-nonmetal",
    "noble-gas",
    "lanthanide",
    "actinide",
)

val STATE_ORDER = listOf("solid", "liquid", "gas")

fun categoryPalette(category: String, isDark: Boolean): CategoryPalette {
    return when (category) {
        "alkali-metal" -> if (isDark) {
            CategoryPalette(Color(0xFF4C0519), Color(0xFF9F1239), Color(0xFFFFE4E6), Color(0xFFF43F5E))
        } else {
            CategoryPalette(Color(0xFFFFF1F2), Color(0xFFFECDD3), Color(0xFF4C0519), Color(0xFFF43F5E))
        }
        "alkaline-earth" -> if (isDark) {
            CategoryPalette(Color(0xFF451A03), Color(0xFF92400E), Color(0xFFFEF3C7), Color(0xFFF59E0B))
        } else {
            CategoryPalette(Color(0xFFFFFBEB), Color(0xFFFDE68A), Color(0xFF451A03), Color(0xFFF59E0B))
        }
        "transition-metal" -> if (isDark) {
            CategoryPalette(Color(0xFF082F49), Color(0xFF075985), Color(0xFFE0F2FE), Color(0xFF0EA5E9))
        } else {
            CategoryPalette(Color(0xFFF0F9FF), Color(0xFFBAE6FD), Color(0xFF082F49), Color(0xFF0EA5E9))
        }
        "post-transition" -> if (isDark) {
            CategoryPalette(Color(0xFF042F2E), Color(0xFF115E59), Color(0xFFCCFBF1), Color(0xFF14B8A6))
        } else {
            CategoryPalette(Color(0xFFF0FDFA), Color(0xFF99F6E4), Color(0xFF042F2E), Color(0xFF14B8A6))
        }
        "metalloid" -> if (isDark) {
            CategoryPalette(Color(0xFF022C22), Color(0xFF065F46), Color(0xFFD1FAE5), Color(0xFF10B981))
        } else {
            CategoryPalette(Color(0xFFECFDF5), Color(0xFFA7F3D0), Color(0xFF022C22), Color(0xFF10B981))
        }
        "reactive-nonmetal" -> if (isDark) {
            CategoryPalette(Color(0xFF1E1B4B), Color(0xFF3730A3), Color(0xFFE0E7FF), Color(0xFF6366F1))
        } else {
            CategoryPalette(Color(0xFFEEF2FF), Color(0xFFC7D2FE), Color(0xFF1E1B4B), Color(0xFF6366F1))
        }
        "noble-gas" -> if (isDark) {
            CategoryPalette(Color(0xFF2E1065), Color(0xFF5B21B6), Color(0xFFEDE9FE), Color(0xFF8B5CF6))
        } else {
            CategoryPalette(Color(0xFFF5F3FF), Color(0xFFDDD6FE), Color(0xFF2E1065), Color(0xFF8B5CF6))
        }
        "lanthanide" -> if (isDark) {
            CategoryPalette(Color(0xFF431407), Color(0xFF9A3412), Color(0xFFFFEDD5), Color(0xFFF97316))
        } else {
            CategoryPalette(Color(0xFFFFF7ED), Color(0xFFFED7AA), Color(0xFF431407), Color(0xFFF97316))
        }
        else -> if (isDark) { // actinide
            CategoryPalette(Color(0xFF4A044E), Color(0xFF86198F), Color(0xFFFAE8FF), Color(0xFFD946EF))
        } else {
            CategoryPalette(Color(0xFFFDF4FF), Color(0xFFF5D0FE), Color(0xFF4A044E), Color(0xFFD946EF))
        }
    }
}

fun stateAccentColor(state: String, isDark: Boolean): Color {
    return when (state) {
        "liquid" -> if (isDark) Color(0xFF67E8F9) else Color(0xFF0E7490)
        "gas" -> if (isDark) Color(0xFF6EE7B7) else Color(0xFF047857)
        else -> if (isDark) Color(0xFFCBD5E1) else Color(0xFF334155)
    }
}

fun stateIcon(state: String): ImageVector {
    return when (state) {
        "liquid" -> Icons.Filled.WaterDrop
        "gas" -> Icons.Filled.Air
        else -> Icons.Filled.AcUnit
    }
}

@Composable
fun PeriodicTableTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = AppTypography,
        content = content,
    )
}
