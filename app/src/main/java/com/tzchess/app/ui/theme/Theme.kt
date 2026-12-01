package com.tzchess.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

@Immutable
data class TzBoardPalette(
    val lightSquare: Color,
    val darkSquare: Color,
    val selectedSquare: Color,
    val lastMoveSquare: Color,
    val checkSquare: Color,
    val legalDot: Color,
    val legalRing: Color,
    val whitePieceFill: Color,
    val whitePieceStroke: Color,
    val blackPieceFill: Color,
    val blackPieceStroke: Color,
    val surfaceCard: Color,
    val surfaceElevated: Color,
    val borderHairline: Color,
    val accentPrimary: Color,
    val textMuted: Color
)

val LightBoardPalette = TzBoardPalette(
    lightSquare = Color(0xFFF2EFE9),
    darkSquare = Color(0xFFC7C2B8),
    selectedSquare = Color(0xFFD5E2EE),
    lastMoveSquare = Color(0xFFE7E2CF),
    checkSquare = Color(0xFFE8B7B7),
    legalDot = Color(0x55181A1F),
    legalRing = Color(0x88181A1F),
    whitePieceFill = Color(0xFFFCFCFA),
    whitePieceStroke = Color(0xFF14161A),
    blackPieceFill = Color(0xFF1B1E23),
    blackPieceStroke = Color(0xFF1B1E23),
    surfaceCard = Color(0xFFF7F6F3),
    surfaceElevated = Color(0xFFFFFFFF),
    borderHairline = Color(0xFFE0DDD6),
    accentPrimary = Color(0xFF14161A),
    textMuted = Color(0xFF666B73)
)

val DarkBoardPalette = TzBoardPalette(
    lightSquare = Color(0xFF3A3F47),
    darkSquare = Color(0xFF23272D),
    selectedSquare = Color(0xFF2E475C),
    lastMoveSquare = Color(0xFF3B382A),
    checkSquare = Color(0xFF5E2929),
    legalDot = Color(0x66ECEFF4),
    legalRing = Color(0x99ECEFF4),
    whitePieceFill = Color(0xFFF3F4F6),
    whitePieceStroke = Color(0xFF0E1013),
    blackPieceFill = Color(0xFF111317),
    blackPieceStroke = Color(0xFFE5E7EB),
    surfaceCard = Color(0xFF16191E),
    surfaceElevated = Color(0xFF1E2229),
    borderHairline = Color(0xFF2B303A),
    accentPrimary = Color(0xFFF3F4F6),
    textMuted = Color(0xFF98A0AC)
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF14161A),
    onPrimary = Color(0xFFFFFFFF),
    background = Color(0xFFFAF9F6),
    onBackground = Color(0xFF14161A),
    surface = Color(0xFFF7F6F3),
    onSurface = Color(0xFF14161A),
    outline = Color(0xFFE0DDD6)
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFF3F4F6),
    onPrimary = Color(0xFF111317),
    background = Color(0xFF101216),
    onBackground = Color(0xFFF3F4F6),
    surface = Color(0xFF16191E),
    onSurface = Color(0xFFF3F4F6),
    outline = Color(0xFF2B303A)
)

val TzTypography = Typography(
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        letterSpacing = (-0.3).sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        letterSpacing = (-0.1).sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        letterSpacing = 0.2.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        letterSpacing = 0.4.sp
    )
)

@Composable
fun TZChessTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = TzTypography,
        content = content
    )
}
