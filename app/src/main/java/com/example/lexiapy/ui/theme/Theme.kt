package com.example.lexiapy.ui.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.example.lexiapy.R

// Palette extracted from lexiapy-maqueta-app__8__858925e6.html
val Navy950 = Color(0xFF081221)
val Navy900 = Color(0xFF0C1B31)
val Navy800 = Color(0xFF122644)
val Navy700 = Color(0xFF1B3660)

val SidebarDark = Color(0xFF161A20)
val SidebarDarkAlt = Color(0xFF20242C)

val GoldPrimary = Color(0xFFC9A45C)
val GoldLight = Color(0xFFE4CB93)
val GoldDeep = Color(0xFFA9823F)
val GoldInk = Color(0xFF1A1408)

val CreamBg = Color(0xFFEFE9DD)
val CreamSoft = Color(0xFFF7F3EA)
val PaperLight = Color(0xFFFCFAF5)
val LineCream = Color(0xFFE3DCCB)
val IconBoxCream = Color(0xFFF1E9D8)

val InkDark = Color(0xFF1B2434)
val MutedInk = Color(0xFF5E6572)
val MutedLightInk = Color(0xFFA9A294)

// Dark mode warm-paper & deep-navy tokens
val DarkCreamText = Color(0xFFF4ECDA)
val DarkWarmText = Color(0xFFE9DFC8)
val DarkMutedText = Color(0xFFC9C2B2)
val DarkSurfaceCard = Color(0xFF0F203A)
val DarkSurfaceElevated = Color(0xFF152A4A)
val DarkGoldBorder = Color(0x38E4CB93) // rgba(228, 203, 147, 0.22)
val DarkIconBox = Color(0x2EE4CB93)

@Immutable
data class LexiaExtendedColors(
    val isDark: Boolean,
    val background: Color,
    val paperCard: Color,
    val warmSurface: Color,
    val cardBorder: Color,
    val gold: Color,
    val goldLight: Color,
    val goldDeep: Color,
    val goldInk: Color,
    val iconTileBg: Color,
    val iconTileTint: Color,
    val textPrimary: Color,
    val textMuted: Color,
    val textSubtle: Color,
    val sidebarBg: Color,
    val sidebarText: Color,
    val navBarBg: Color
)

val LocalLexiaColors = staticCompositionLocalOf {
    LexiaExtendedColors(
        isDark = false,
        background = CreamBg,
        paperCard = PaperLight,
        warmSurface = CreamSoft,
        cardBorder = LineCream,
        gold = GoldPrimary,
        goldLight = GoldLight,
        goldDeep = GoldDeep,
        goldInk = GoldInk,
        iconTileBg = IconBoxCream,
        iconTileTint = GoldDeep,
        textPrimary = InkDark,
        textMuted = MutedInk,
        textSubtle = MutedLightInk,
        sidebarBg = SidebarDark,
        sidebarText = Color(0xFFC7C2B8),
        navBarBg = PaperLight
    )
}

val CormorantGaramondFamily = FontFamily(
    Font(R.font.cormorant_garamond, FontWeight.Normal),
    Font(R.font.cormorant_garamond, FontWeight.Medium),
    Font(R.font.cormorant_garamond, FontWeight.SemiBold),
    Font(R.font.cormorant_garamond, FontWeight.Bold)
)

val ManropeFamily = FontFamily(
    Font(R.font.manrope, FontWeight.Normal),
    Font(R.font.manrope, FontWeight.Medium),
    Font(R.font.manrope, FontWeight.SemiBold),
    Font(R.font.manrope, FontWeight.Bold)
)

val LexiaTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = CormorantGaramondFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 36.sp,
        lineHeight = 42.sp
    ),
    headlineLarge = TextStyle(
        fontFamily = CormorantGaramondFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 30.sp,
        lineHeight = 35.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = CormorantGaramondFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 25.sp,
        lineHeight = 30.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = CormorantGaramondFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 27.sp
    ),
    titleLarge = TextStyle(
        fontFamily = CormorantGaramondFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 28.sp
    ),
    titleMedium = TextStyle(
        fontFamily = ManropeFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        lineHeight = 21.sp
    ),
    titleSmall = TextStyle(
        fontFamily = ManropeFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.5.sp,
        lineHeight = 19.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = ManropeFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = ManropeFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = ManropeFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 18.sp
    ),
    labelLarge = TextStyle(
        fontFamily = ManropeFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelMedium = TextStyle(
        fontFamily = ManropeFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.5.sp,
        lineHeight = 16.sp
    ),
    labelSmall = TextStyle(
        fontFamily = ManropeFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 10.5.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.8.sp
    )
)

val LexiaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp)
)

private val LightColorScheme = lightColorScheme(
    primary = Navy900,
    onPrimary = DarkCreamText,
    primaryContainer = Navy800,
    onPrimaryContainer = DarkCreamText,
    secondary = GoldPrimary,
    onSecondary = GoldInk,
    secondaryContainer = IconBoxCream,
    onSecondaryContainer = GoldDeep,
    tertiary = GoldDeep,
    onTertiary = PaperLight,
    background = CreamBg,
    onBackground = InkDark,
    surface = PaperLight,
    onSurface = InkDark,
    surfaceVariant = CreamSoft,
    onSurfaceVariant = MutedInk,
    outline = LineCream,
    error = Color(0xFFB91C1C),
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = GoldPrimary,
    onPrimary = GoldInk,
    primaryContainer = DarkSurfaceElevated,
    onPrimaryContainer = DarkCreamText,
    secondary = GoldLight,
    onSecondary = GoldInk,
    secondaryContainer = DarkIconBox,
    onSecondaryContainer = GoldLight,
    tertiary = GoldPrimary,
    onTertiary = GoldInk,
    background = Navy950,
    onBackground = DarkCreamText,
    surface = DarkSurfaceCard,
    onSurface = DarkCreamText,
    surfaceVariant = Navy800,
    onSurfaceVariant = DarkMutedText,
    outline = DarkGoldBorder,
    error = Color(0xFFEF4444),
    onError = Color.White
)

@Composable
fun LexIAParaguayTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val animSpec = tween<Color>(durationMillis = 320)

    val bgAnim by animateColorAsState(if (darkTheme) Navy950 else CreamBg, animSpec, label = "bg")
    val paperAnim by animateColorAsState(if (darkTheme) DarkSurfaceCard else PaperLight, animSpec, label = "paper")
    val warmSurfaceAnim by animateColorAsState(if (darkTheme) DarkSurfaceElevated else CreamSoft, animSpec, label = "warmSurface")
    val borderAnim by animateColorAsState(if (darkTheme) DarkGoldBorder else LineCream, animSpec, label = "border")
    val iconTileBgAnim by animateColorAsState(if (darkTheme) DarkIconBox else IconBoxCream, animSpec, label = "iconBg")
    val iconTileTintAnim by animateColorAsState(if (darkTheme) GoldLight else GoldDeep, animSpec, label = "iconTint")
    val textPrimaryAnim by animateColorAsState(if (darkTheme) DarkCreamText else InkDark, animSpec, label = "textPrimary")
    val textMutedAnim by animateColorAsState(if (darkTheme) DarkMutedText else MutedInk, animSpec, label = "textMuted")
    val textSubtleAnim by animateColorAsState(if (darkTheme) Color(0xFF9C9484) else MutedLightInk, animSpec, label = "textSubtle")
    val navBarBgAnim by animateColorAsState(if (darkTheme) Navy900 else PaperLight, animSpec, label = "navBarBg")

    val extendedColors = LexiaExtendedColors(
        isDark = darkTheme,
        background = bgAnim,
        paperCard = paperAnim,
        warmSurface = warmSurfaceAnim,
        cardBorder = borderAnim,
        gold = GoldPrimary,
        goldLight = GoldLight,
        goldDeep = GoldDeep,
        goldInk = GoldInk,
        iconTileBg = iconTileBgAnim,
        iconTileTint = iconTileTintAnim,
        textPrimary = textPrimaryAnim,
        textMuted = textMutedAnim,
        textSubtle = textSubtleAnim,
        sidebarBg = SidebarDark,
        sidebarText = Color(0xFFC7C2B8),
        navBarBg = navBarBgAnim
    )

    val baseScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val animatedScheme = baseScheme.copy(
        background = bgAnim,
        surface = paperAnim,
        surfaceVariant = warmSurfaceAnim,
        onBackground = textPrimaryAnim,
        onSurface = textPrimaryAnim,
        onSurfaceVariant = textMutedAnim,
        outline = borderAnim
    )

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            view.context.findActivity()?.window?.let { window ->
                val insetsController = WindowCompat.getInsetsController(window, view)
                // Top bar is always dark corporate navy/charcoal, so status bar icons look crisp light
                insetsController.isAppearanceLightStatusBars = false
                insetsController.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(LocalLexiaColors provides extendedColors) {
        MaterialTheme(
            colorScheme = animatedScheme,
            typography = LexiaTypography,
            shapes = LexiaShapes,
            content = content
        )
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
