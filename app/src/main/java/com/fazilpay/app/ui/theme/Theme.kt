package com.fazilpay.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ══════════════════════════════════════════════════════════════
//  LIGHT LIQUID GLASS THEME
// ══════════════════════════════════════════════════════════════

// ── Colors ──
val BgPrimary = Color(0xFFF0F4F8)
val BgMesh1 = Color(0x126366F1)
val BgMesh2 = Color(0x0DEC4899)
val BgMesh3 = Color(0x0F0EA5E9)

val GlassBg = Color.White.copy(alpha = 0.55f)
val GlassHeavy = Color.White.copy(alpha = 0.78f)
val GlassBorder = Color.White.copy(alpha = 0.85f)
val GlassBorderSubtle = Color.Black.copy(alpha = 0.05f)

val AccentBlue = Color(0xFF3B82F6)
val AccentDark = Color(0xFF2563EB)
val AccentLight = Color(0xFFDBEAFE)
val AccentPurple = Color(0xFF6366F1)

val SuccessGreen = Color(0xFF10B981)
val SuccessLight = Color(0xFFD1FAE5)
val WarningAmber = Color(0xFFF59E0B)
val WarningLight = Color(0xFFFEF3C7)
val DangerRed = Color(0xFFEF4444)
val DangerLight = Color(0xFFFEE2E2)

val TextPrimary = Color(0xFF0F172A)
val TextSecondary = Color(0xFF64748B)
val TextTertiary = Color(0xFF94A3B8)

val CategoryFood = Color(0xFFF59E0B)
val CategoryShopping = Color(0xFF8B5CF6)
val CategoryBills = Color(0xFF3B82F6)
val CategoryTransport = Color(0xFF06B6D4)
val CategoryEntertainment = Color(0xFFEC4899)
val CategoryEducation = Color(0xFF10B981)
val CategoryOther = Color(0xFF64748B)
val CategoryTransfer = Color(0xFF6366F1)

val PurpleBg = Color(0xFFEDE9FE)
val PinkBg = Color(0xFFFCE7F3)
val TealBg = Color(0xFFCCFBF1)
val OrangeBg = Color(0xFFFFEDD5)
val SkyBg = Color(0xFFE0F2FE)

// ── Typography ──
private val AppFontFamily = FontFamily.Default

val AppTypography = Typography(
    displayLarge = TextStyle(fontFamily = AppFontFamily, fontWeight = FontWeight.Black, fontSize = 36.sp, letterSpacing = (-1).sp),
    displayMedium = TextStyle(fontFamily = AppFontFamily, fontWeight = FontWeight.Bold, fontSize = 28.sp, letterSpacing = (-0.5).sp),
    displaySmall = TextStyle(fontFamily = AppFontFamily, fontWeight = FontWeight.Bold, fontSize = 22.sp),
    headlineLarge = TextStyle(fontFamily = AppFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, letterSpacing = (-0.3).sp),
    headlineMedium = TextStyle(fontFamily = AppFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp),
    headlineSmall = TextStyle(fontFamily = AppFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, letterSpacing = (-0.2).sp),
    titleLarge = TextStyle(fontFamily = AppFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp),
    titleMedium = TextStyle(fontFamily = AppFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
    titleSmall = TextStyle(fontFamily = AppFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 13.sp),
    bodyLarge = TextStyle(fontFamily = AppFontFamily, fontWeight = FontWeight.Normal, fontSize = 15.sp),
    bodyMedium = TextStyle(fontFamily = AppFontFamily, fontWeight = FontWeight.Normal, fontSize = 14.sp),
    bodySmall = TextStyle(fontFamily = AppFontFamily, fontWeight = FontWeight.Normal, fontSize = 13.sp),
    labelLarge = TextStyle(fontFamily = AppFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 13.sp),
    labelMedium = TextStyle(fontFamily = AppFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 12.sp),
    labelSmall = TextStyle(fontFamily = AppFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 11.sp, letterSpacing = 0.5.sp)
)

// ── Shapes ──
val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

// ── Color Scheme ──
private val LightColorScheme = lightColorScheme(
    primary = AccentBlue,
    onPrimary = Color.White,
    primaryContainer = AccentLight,
    onPrimaryContainer = AccentDark,
    secondary = AccentPurple,
    onSecondary = Color.White,
    secondaryContainer = PurpleBg,
    onSecondaryContainer = AccentPurple,
    tertiary = SuccessGreen,
    onTertiary = Color.White,
    background = BgPrimary,
    onBackground = TextPrimary,
    surface = GlassHeavy,
    onSurface = TextPrimary,
    surfaceVariant = GlassBg,
    onSurfaceVariant = TextSecondary,
    outline = GlassBorderSubtle,
    outlineVariant = GlassBorder,
    error = DangerRed,
    onError = Color.White,
    errorContainer = DangerLight,
    onErrorContainer = DangerRed,
)

@Composable
fun FazilPayTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
