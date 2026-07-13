package com.evchargenext.app.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Primary Brand Colors
val BrandPrimary = Color(0xFF4CAF50)
val BrandPrimaryDark = Color(0xFF2E7D32)
val BrandAccent = Color(0xFF00BCD4)

// Background Colors
val BackgroundLight = Color(0xFFF9FAFB)
val BackgroundDark = Color(0xFF0F1117)
val SurfaceLight = Color(0xFFFFFFFF)
val SurfaceDark = Color(0xFF1A1D24)

// Text Colors
val TextPrimaryLight = Color(0xFF111827)
val TextSecondaryLight = Color(0xFF6B7280)
val TextPrimaryDark = Color(0xFFF3F4F6)
val TextSecondaryDark = Color(0xFF9CA3AF)

// Status Colors
val Success = Color(0xFF10B981)
val Warning = Color(0xFFF59E0B)
val Error = Color(0xFFEF4444)
val Info = Color(0xFF3B82F6)

// Card Colors (Light Mode)
val CardLight = Color(0xFFFFFFFF)
val CardBorderLight = Color(0xFFE5E7EB)

// Card Colors (Dark Mode)
val CardDark = Color(0xFF1F2937)
val CardBorderDark = Color(0xFF374151)

// Network Colors (unchanged for consistency)
val NetworkTata = Color(0xFF1565C0)
val NetworkStatiq = Color(0xFF2E7D32)
val NetworkChargeZone = Color(0xFFE65100)
val NetworkZeon = Color(0xFF6A1B9A)
val NetworkRelux = Color(0xFFC62828)

// Network Background Colors
val NetworkTataBg = Color(0xFFE8F0FE)
val NetworkStatiqBg = Color(0xFFE8F5E9)
val NetworkChargeZoneBg = Color(0xFFFFF3E0)
val NetworkZeonBg = Color(0xFFF3E5F5)
val NetworkReluxBg = Color(0xFFFFEBEE)

// Status availability
val StatusAvailable = Color(0xFF10B981)
val StatusOccupied = Color(0xFFEF4444)
val StatusCompleting = Color(0xFFF59E0B)

// Modern Light Theme
val AppLightColorScheme = lightColorScheme(
    primary = BrandPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD1FAE5),
    onPrimaryContainer = Color(0xFF064E3B),
    secondary = Color(0xFF3B82F6),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDBEAFE),
    onSecondaryContainer = Color(0xFF1E3A8A),
    tertiary = Color(0xFF8B5CF6),
    onTertiary = Color.White,
    background = BackgroundLight,
    onBackground = TextPrimaryLight,
    surface = SurfaceLight,
    onSurface = TextPrimaryLight,
    surfaceVariant = Color(0xFFF3F4F6),
    onSurfaceVariant = TextSecondaryLight,
    error = Error,
    onError = Color.White,
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF7F1D1D),
    outline = Color(0xFFD1D5DB),
    outlineVariant = Color(0xFFE5E7EB)
)

// Modern Dark Theme
val AppDarkColorScheme = darkColorScheme(
    primary = Color(0xFF6EE7B7),
    onPrimary = Color(0xFF065F46),
    primaryContainer = Color(0xFF064E3B),
    onPrimaryContainer = Color(0xFFD1FAE5),
    secondary = Color(0xFF93C5FD),
    onSecondary = Color(0xFF1E3A8A),
    secondaryContainer = Color(0xFF1E3A8A),
    onSecondaryContainer = Color(0xFFDBEAFE),
    tertiary = Color(0xFFA78BFA),
    onTertiary = Color(0xFF4C1D95),
    background = BackgroundDark,
    onBackground = TextPrimaryDark,
    surface = SurfaceDark,
    onSurface = TextPrimaryDark,
    surfaceVariant = Color(0xFF374151),
    onSurfaceVariant = TextSecondaryDark,
    error = Color(0xFFFCA5A5),
    onError = Color(0xFF7F1D1D),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFEE2E2),
    outline = Color(0xFF4B5563),
    outlineVariant = Color(0xFF374151)
)
