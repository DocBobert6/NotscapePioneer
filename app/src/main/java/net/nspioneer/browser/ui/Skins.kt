package net.nspioneer.browser.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Design skins (alpha.70, Robert 2026-12-26): Classic (the
 * Mariner look Pioneer shipped with, still the default),
 * HIGdroid and Depthform, beside it. A skin is orthogonal to
 * the theme mode: System, Light and Dark keep working inside
 * every skin, because each skin carries its own light and dark
 * scheme, frost recipe, shape ladder and type scale. Material
 * You under Classic behaves exactly as before (the full dynamic
 * palette); inside HIGdroid or Depthform it becomes accent-only
 * — the accent roles come from the phone, the surfaces stay the
 * skin's (Robert's HIGform ruling, applied here).
 *
 * Everything in this file is pure: scheme and token resolution
 * takes plain values and returns plain values, so the whole
 * skin by theme-mode matrix is unit-tested without composition.
 * NotscapeTheme (AppTheme.kt) is the only caller that touches
 * the store, and FrostKit reads the resolved tokens.
 *
 * Sources: HIGdroid values follow HIGDROID-v1.md section 4
 * (Apple semantic roles) and the Frontglass Weather skins;
 * Depthform values follow DESIGN-LANGUAGE-RULES-v1.md (matte
 * paper white, softened near-black ink, no pure black in
 * chrome, layered opaque depth, light fixed from the top) with
 * the Frontglass cool-steel palette adapted to browser chrome.
 * Values authored here rather than taken from a spec or from
 * Frontglass are marked as judgment calls in the alpha.70
 * report.
 */
object Skin {
    const val CLASSIC = "classic"
    const val HIGDROID = "higdroid"
    const val DEPTHFORM = "depthform"

    /** Picker order: the default first, then Robert's two. */
    val ORDERED: List<String> = listOf(CLASSIC, HIGDROID, DEPTHFORM)

    /**
     * An unknown or missing stored value (an upgrader from
     * before skins, or a future value read by this build)
     * normalizes to Classic, so nothing changes visually until
     * Robert picks a skin.
     */
    fun normalize(stored: String?): String =
        if (stored in ORDERED) stored!! else CLASSIC
}

/**
 * Whether the resolved appearance is dark, for a stored theme
 * mode. The same branches NotscapeTheme and the start page have
 * always used; Material You has manual light and dark variants
 * that pin the palette instead of following the system.
 */
fun skinIsDark(themeMode: String, systemDark: Boolean): Boolean =
    when (themeMode) {
        "dark", "materialyou-dark" -> true
        "light", "materialyou-light" -> false
        else -> systemDark
    }

/** The skin's own scheme, before any Material You merge. */
fun skinScheme(skin: String, dark: Boolean): ColorScheme =
    when (Skin.normalize(skin)) {
        Skin.HIGDROID ->
            if (dark) higDroidDarkColors() else higDroidLightColors()
        Skin.DEPTHFORM ->
            if (dark) depthformDarkColors() else depthformLightColors()
        else ->
            if (dark) notscapeDarkColors() else notscapeLightColors()
    }

/**
 * Material You accent-only: the twelve accent roles (primary,
 * secondary and tertiary with their on-colors and containers)
 * come from the phone's dynamic scheme; background, surfaces,
 * outline, error and scrims stay the skin's.
 */
fun mergeMaterialYouAccent(
    base: ColorScheme,
    dynamic: ColorScheme
): ColorScheme = base.copy(
    primary = dynamic.primary,
    onPrimary = dynamic.onPrimary,
    primaryContainer = dynamic.primaryContainer,
    onPrimaryContainer = dynamic.onPrimaryContainer,
    secondary = dynamic.secondary,
    onSecondary = dynamic.onSecondary,
    secondaryContainer = dynamic.secondaryContainer,
    onSecondaryContainer = dynamic.onSecondaryContainer,
    tertiary = dynamic.tertiary,
    onTertiary = dynamic.onTertiary,
    tertiaryContainer = dynamic.tertiaryContainer,
    onTertiaryContainer = dynamic.onTertiaryContainer
)

/**
 * The full resolution NotscapeTheme applies. The dynamic
 * schemes are null where the platform cannot provide them
 * (before Android 12), which falls back to the skin's own
 * scheme — the same fallback Classic has always had.
 */
fun resolveScheme(
    skin: String,
    themeMode: String,
    systemDark: Boolean,
    dynamicLight: ColorScheme?,
    dynamicDark: ColorScheme?
): ColorScheme {
    val normalized = Skin.normalize(skin)
    val dark = skinIsDark(themeMode, systemDark)
    val base = skinScheme(normalized, dark)
    if (!themeMode.startsWith("materialyou")) return base
    val dynamic = if (dark) dynamicDark else dynamicLight
    return when {
        dynamic == null -> base
        normalized == Skin.CLASSIC -> dynamic
        else -> mergeMaterialYouAccent(base, dynamic)
    }
}

/** Which scheme surface a frost gradient stop reads. */
enum class FrostSurface { SURFACE, SURFACE_BRIGHT, SURFACE_CONTAINER_LOW }

/**
 * The resolved frost recipe for one skin in one mode: shapes,
 * gradient stops, hairline strength, card material, switch
 * accent and the start page wallpaper fallback. FrostKit reads
 * these; Classic's values reproduce alpha.69 exactly.
 */
data class SkinTokens(
    val skin: String,
    val dark: Boolean,
    val sheetShape: Shape,
    val cardShape: Shape,
    val pillShape: Shape,
    val dialogShape: Shape,
    val brushTop: FrostSurface,
    val brushTopAlpha: Float,
    val brushBottom: FrostSurface,
    val brushBottomAlpha: Float,
    val hairlineAlpha: Float,
    /** Lit top edge of the floating bar; null is a solid hairline. */
    val rimColor: Color?,
    val barBorderWidth: Dp,
    val barElevation: Dp,
    val cardElevation: Dp,
    val cardBorderWidth: Dp,
    /** Raised lit-to-shaded card material (Depthform). */
    val cardGradient: Boolean,
    /** Checked switch track; null keeps the Material default. */
    val switchCheckedTrack: Color?,
    val wallpaperColor: Color
)

fun skinTokens(skin: String, dark: Boolean): SkinTokens =
    when (Skin.normalize(skin)) {
        Skin.HIGDROID -> SkinTokens(
            skin = Skin.HIGDROID,
            dark = dark,
            sheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            cardShape = RoundedCornerShape(20.dp),
            pillShape = RoundedCornerShape(50),
            dialogShape = RoundedCornerShape(28.dp),
            // Matte frost glass: more translucent than Classic,
            // defined edge, specular rim on the lit top edge
            // (HIGdroid section 3.3). The fill stays legible over
            // any page because the hairline and shadow carry it.
            brushTop = FrostSurface.SURFACE,
            brushTopAlpha = 0.90f,
            brushBottom = FrostSurface.SURFACE,
            brushBottomAlpha = 0.82f,
            // The outline role already carries the separator
            // alpha, so the hairline takes it whole.
            hairlineAlpha = 1f,
            rimColor = if (dark) {
                Color.White.copy(alpha = 0.35f)
            } else {
                Color.White.copy(alpha = 0.70f)
            },
            barBorderWidth = 0.5.dp,
            barElevation = 6.dp,
            cardElevation = 0.5.dp,
            cardBorderWidth = 0.5.dp,
            cardGradient = false,
            // iOS switch green (HIGdroid section 6.7).
            switchCheckedTrack =
                if (dark) Color(0xFF30D158) else Color(0xFF34C759),
            wallpaperColor =
                if (dark) Color(0xFF000000) else Color(0xFFF2F2F7)
        )
        Skin.DEPTHFORM -> SkinTokens(
            skin = Skin.DEPTHFORM,
            dark = dark,
            sheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            cardShape = RoundedCornerShape(24.dp),
            pillShape = RoundedCornerShape(50),
            dialogShape = RoundedCornerShape(24.dp),
            // Raised opaque material: lit paper at the top
            // shading to the foot, light fixed from above. The
            // bar is a solid slab of the material, not glass.
            brushTop = FrostSurface.SURFACE_BRIGHT,
            brushTopAlpha = 0.98f,
            brushBottom = FrostSurface.SURFACE_CONTAINER_LOW,
            brushBottomAlpha = 0.96f,
            hairlineAlpha = 1f,
            rimColor = null,
            barBorderWidth = 1.dp,
            barElevation = 8.dp,
            cardElevation = 7.dp,
            cardBorderWidth = 1.dp,
            cardGradient = true,
            // The steel accent already does the active work
            // through the primary role.
            switchCheckedTrack = null,
            wallpaperColor =
                if (dark) Color(0xFF0B1014) else Color(0xFFD9DEE2)
        )
        else -> SkinTokens(
            skin = Skin.CLASSIC,
            dark = dark,
            sheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            cardShape = RoundedCornerShape(20.dp),
            pillShape = RoundedCornerShape(50),
            dialogShape = RoundedCornerShape(28.dp),
            brushTop = FrostSurface.SURFACE,
            brushTopAlpha = 0.97f,
            brushBottom = FrostSurface.SURFACE,
            brushBottomAlpha = 0.92f,
            hairlineAlpha = 0.45f,
            rimColor = null,
            barBorderWidth = 0.5.dp,
            barElevation = 6.dp,
            cardElevation = 0.dp,
            cardBorderWidth = 0.dp,
            cardGradient = false,
            switchCheckedTrack = null,
            wallpaperColor =
                if (dark) Color(0xFF0A0A0A) else Color(0xFFFFFFFF)
        )
    }

/**
 * The Material shape ladder per skin. Classic is Mariner's
 * concentric ladder, unchanged. HIGdroid follows the Frontglass
 * concentric set; Depthform rounds further (Frontglass 12, 18,
 * 24).
 */
fun skinShapes(skin: String): Shapes =
    when (Skin.normalize(skin)) {
        Skin.HIGDROID -> Shapes(
            extraSmall = RoundedCornerShape(12.dp),
            small = RoundedCornerShape(16.dp),
            medium = RoundedCornerShape(20.dp),
            large = RoundedCornerShape(20.dp),
            extraLarge = RoundedCornerShape(20.dp)
        )
        Skin.DEPTHFORM -> Shapes(
            extraSmall = RoundedCornerShape(12.dp),
            small = RoundedCornerShape(16.dp),
            medium = RoundedCornerShape(18.dp),
            large = RoundedCornerShape(24.dp),
            extraLarge = RoundedCornerShape(18.dp)
        )
        else -> Shapes(
            extraSmall = RoundedCornerShape(8.dp),
            small = RoundedCornerShape(12.dp),
            medium = RoundedCornerShape(16.dp),
            large = RoundedCornerShape(20.dp),
            extraLarge = RoundedCornerShape(28.dp)
        )
    }

/**
 * The type scale per skin. The family is always Robert's
 * interface-font choice; a skin tunes sizes, weights and
 * tracking only. Classic is the SF scale Pioneer shipped with.
 * HIGdroid keeps the same quiet scale and adds Apple's tight
 * headline tracking. Depthform softens headline weight and
 * gives titles and labels a step more presence, one family
 * doing the hierarchy by weight.
 */
fun skinTypography(
    skin: String,
    family: FontFamily? = null,
    scale: Float = 1f
): Typography {
    val fam = family ?: FontFamily.Default
    val normalized = Skin.normalize(skin)
    fun ts(
        size: Float,
        line: Float,
        weight: FontWeight? = null,
        tracking: Float = 0f
    ) = TextStyle(
        fontFamily = fam,
        fontSize = (size * scale).sp,
        lineHeight = (line * scale).sp,
        fontWeight = weight,
        // Zero tracking stays unspecified, exactly as the
        // shipped Classic scale left it.
        letterSpacing = if (tracking == 0f) {
            androidx.compose.ui.unit.TextUnit.Unspecified
        } else {
            (tracking * scale).sp
        }
    )
    return when (normalized) {
        Skin.HIGDROID -> Typography(
            displayLarge = ts(34f, 41f, FontWeight.Bold, -0.4f),
            headlineLarge = ts(28f, 34f, FontWeight.Bold, -0.35f),
            headlineMedium = ts(22f, 28f, FontWeight.Bold, -0.3f),
            headlineSmall = ts(20f, 25f, FontWeight.SemiBold, -0.25f),
            titleLarge = ts(20f, 25f, FontWeight.SemiBold, -0.25f),
            titleMedium = ts(17f, 22f, FontWeight.SemiBold, -0.2f),
            titleSmall = ts(15f, 20f, FontWeight.SemiBold, -0.15f),
            bodyLarge = ts(17f, 22f),
            bodyMedium = ts(15f, 20f),
            bodySmall = ts(13f, 18f),
            labelLarge = ts(15f, 20f, FontWeight.Medium),
            labelMedium = ts(12f, 16f, FontWeight.Medium),
            labelSmall = ts(11f, 13f, FontWeight.Medium)
        )
        Skin.DEPTHFORM -> Typography(
            displayLarge = ts(34f, 41f, FontWeight.Bold),
            headlineLarge = ts(28f, 34f, FontWeight.Bold),
            headlineMedium = ts(22f, 28f, FontWeight.SemiBold),
            headlineSmall = ts(20f, 25f, FontWeight.SemiBold),
            titleLarge = ts(21f, 26f, FontWeight.SemiBold),
            titleMedium = ts(17f, 22f, FontWeight.SemiBold),
            titleSmall = ts(15f, 20f, FontWeight.SemiBold),
            bodyLarge = ts(17f, 22f),
            bodyMedium = ts(15f, 20f),
            bodySmall = ts(13f, 18f),
            labelLarge = ts(15f, 20f, FontWeight.SemiBold),
            labelMedium = ts(12f, 16f, FontWeight.Medium),
            labelSmall = ts(11f, 13f, FontWeight.Medium)
        )
        else -> Typography(
            displayLarge = ts(34f, 41f, FontWeight.Bold),
            headlineLarge = ts(28f, 34f, FontWeight.Bold),
            headlineMedium = ts(22f, 28f, FontWeight.Bold),
            headlineSmall = ts(20f, 25f, FontWeight.SemiBold),
            titleLarge = ts(20f, 25f, FontWeight.SemiBold),
            titleMedium = ts(17f, 22f, FontWeight.SemiBold),
            titleSmall = ts(15f, 20f, FontWeight.SemiBold),
            bodyLarge = ts(17f, 22f),
            bodyMedium = ts(15f, 20f),
            bodySmall = ts(13f, 18f),
            labelLarge = ts(15f, 20f, FontWeight.Medium),
            labelMedium = ts(12f, 16f, FontWeight.Medium),
            labelSmall = ts(11f, 13f, FontWeight.Medium)
        )
    }
}

// ------------------------------------------------------------------
// Classic schemes: Mariner's iOS-26 semantic colours, carried to
// Pioneer so Pioneer looks like Mariner. Moved here verbatim from
// AppTheme.kt in alpha.70; values unchanged.
// ------------------------------------------------------------------

val IosInk = Color(0xFF1C1C1E)
val IosInkDark = Color(0xFFF2F2F7)
val IosRed = Color(0xFFFF3B30)
val IosRedDark = Color(0xFFFF453A)

fun notscapeLightColors(): ColorScheme = lightColorScheme(
    primary = IosInk,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE5E5EA),
    onPrimaryContainer = Color(0xFF1C1C1E),
    secondary = IosInk,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF2F2F7),
    onSecondaryContainer = Color(0xFF1C1C1E),
    tertiary = IosInk,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE5E5EA),
    onTertiaryContainer = Color(0xFF1C1C1E),
    background = Color(0xFFFFFFFF),
    onBackground = Color(0xFF000000),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF000000),
    surfaceVariant = Color(0xFFF2F2F7),
    onSurfaceVariant = Color(0xFF3C3C43),
    surfaceDim = Color(0xFFE5E5EA),
    surfaceBright = Color(0xFFFFFFFF),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF2F2F7),
    surfaceContainer = Color(0xFFF2F2F7),
    surfaceContainerHigh = Color(0xFFE9E9EE),
    surfaceContainerHighest = Color(0xFFE5E5EA),
    outline = Color(0xFFC6C6C8),
    outlineVariant = Color(0xFFE5E5EA),
    error = IosRed,
    onError = Color.White,
    errorContainer = Color(0xFFFFE9E7),
    onErrorContainer = Color(0xFF7A1008),
    inverseSurface = Color(0xFF1C1C1E),
    inverseOnSurface = Color(0xFFF2F2F7),
    inversePrimary = Color(0xFFF2F2F7),
    scrim = Color.Black
)

fun notscapeDarkColors(): ColorScheme = darkColorScheme(
    primary = IosInkDark,
    onPrimary = Color.Black,
    primaryContainer = Color(0xFF3A3A3C),
    onPrimaryContainer = Color(0xFFF2F2F7),
    secondary = IosInkDark,
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFF2C2C2E),
    onSecondaryContainer = Color(0xFFF2F2F7),
    tertiary = IosInkDark,
    onTertiary = Color.Black,
    tertiaryContainer = Color(0xFF3A3A3C),
    onTertiaryContainer = Color(0xFFF2F2F7),
    background = Color(0xFF000000),
    onBackground = Color(0xFFFFFFFF),
    surface = Color(0xFF1C1C1E),
    onSurface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFF2C2C2E),
    onSurfaceVariant = Color(0xFF98989F),
    surfaceDim = Color(0xFF000000),
    surfaceBright = Color(0xFF2C2C2E),
    surfaceContainerLowest = Color(0xFF000000),
    surfaceContainerLow = Color(0xFF1C1C1E),
    surfaceContainer = Color(0xFF1C1C1E),
    surfaceContainerHigh = Color(0xFF2C2C2E),
    surfaceContainerHighest = Color(0xFF3A3A3C),
    outline = Color(0xFF38383A),
    outlineVariant = Color(0xFF48484A),
    error = IosRedDark,
    onError = Color.White,
    errorContainer = Color(0xFF4A1712),
    onErrorContainer = Color(0xFFFFDAD4),
    inverseSurface = Color(0xFFF2F2F7),
    inverseOnSurface = Color(0xFF1C1C1E),
    inversePrimary = Color(0xFF1C1C1E),
    scrim = Color.Black
)

// ------------------------------------------------------------------
// HIGdroid schemes: Apple semantic roles (HIGDROID-v1.md section
// 4). Grouped backgrounds, label hierarchy carried by the
// onSurface roles, systemBlue accent, systemRed error. The
// outline role carries the separator with its alpha; the
// outlineVariant carries the opaque separator.
// ------------------------------------------------------------------

fun higDroidLightColors(): ColorScheme = lightColorScheme(
    primary = Color(0xFF007AFF),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6E9FF),
    onPrimaryContainer = Color(0xFF003A75),
    secondary = Color(0xFF8E8E93),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF2F2F7),
    onSecondaryContainer = Color(0xFF1C1C1E),
    tertiary = Color(0xFF5AC8FA),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFD9F2FE),
    onTertiaryContainer = Color(0xFF0B4258),
    background = Color(0xFFF2F2F7),
    onBackground = Color(0xFF000000),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF000000),
    surfaceVariant = Color(0xFFE5E5EA),
    // secondaryLabel, alpha carried in the role.
    onSurfaceVariant = Color(0x993C3C43),
    surfaceDim = Color(0xFFE5E5EA),
    surfaceBright = Color(0xFFFFFFFF),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    // Sheets wear the grouped background (HIGdroid section 6.5);
    // grouped cards on them are secondary grouped, white.
    surfaceContainerLow = Color(0xFFF2F2F7),
    surfaceContainer = Color(0xFFFFFFFF),
    surfaceContainerHigh = Color(0xFFF2F2F7),
    surfaceContainerHighest = Color(0xFFE5E5EA),
    outline = Color(0x4A3C3C43),
    outlineVariant = Color(0xFFC6C6C8),
    error = Color(0xFFFF3B30),
    onError = Color.White,
    errorContainer = Color(0xFFFFE9E7),
    onErrorContainer = Color(0xFF7A1008),
    inverseSurface = Color(0xFF1C1C1E),
    inverseOnSurface = Color(0xFFF2F2F7),
    inversePrimary = Color(0xFF0A84FF),
    scrim = Color.Black
)

fun higDroidDarkColors(): ColorScheme = darkColorScheme(
    primary = Color(0xFF0A84FF),
    onPrimary = Color.White,
    primaryContainer = Color(0xFF0A2E4D),
    onPrimaryContainer = Color(0xFFD6E9FF),
    secondary = Color(0xFF8E8E93),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF2C2C2E),
    onSecondaryContainer = Color(0xFFFFFFFF),
    tertiary = Color(0xFF64D2FF),
    onTertiary = Color(0xFF06222E),
    tertiaryContainer = Color(0xFF0B3542),
    onTertiaryContainer = Color(0xFFD2F2FF),
    background = Color(0xFF000000),
    onBackground = Color(0xFFFFFFFF),
    surface = Color(0xFF1C1C1E),
    onSurface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFF2C2C2E),
    onSurfaceVariant = Color(0x99EBEBF5),
    surfaceDim = Color(0xFF000000),
    surfaceBright = Color(0xFF2C2C2E),
    surfaceContainerLowest = Color(0xFF000000),
    surfaceContainerLow = Color(0xFF1C1C1E),
    surfaceContainer = Color(0xFF1C1C1E),
    surfaceContainerHigh = Color(0xFF2C2C2E),
    surfaceContainerHighest = Color(0xFF3A3A3C),
    outline = Color(0x99545458),
    outlineVariant = Color(0xFF38383A),
    error = Color(0xFFFF453A),
    onError = Color.White,
    errorContainer = Color(0xFF4A1712),
    onErrorContainer = Color(0xFFFFDAD4),
    inverseSurface = Color(0xFFF2F2F7),
    inverseOnSurface = Color(0xFF1C1C1E),
    inversePrimary = Color(0xFF007AFF),
    scrim = Color.Black
)

// ------------------------------------------------------------------
// Depthform schemes: layered depth on a matte paper foundation,
// the Frontglass cool-steel palette adapted to browser chrome.
// Light is a steel-grey ground with neutral paper surfaces
// raised over it; ink is softened near-black and no role is
// pure black. Dark is a real dark with visible depth steps —
// near-black ground, stepped panels, separation by edges —
// rather than the Frontglass OLED true-black ground, per the
// no-pure-black rule for chrome.
// ------------------------------------------------------------------

fun depthformLightColors(): ColorScheme = lightColorScheme(
    primary = Color(0xFF0F5E8C),
    onPrimary = Color(0xFFF4F6F7),
    primaryContainer = Color(0xFFC9DCE8),
    onPrimaryContainer = Color(0xFF1E2E3A),
    secondary = Color(0xFF5B6B75),
    onSecondary = Color(0xFFF4F6F7),
    secondaryContainer = Color(0xFFDDE3E7),
    onSecondaryContainer = Color(0xFF16191C),
    tertiary = Color(0xFF47606F),
    onTertiary = Color(0xFFF4F6F7),
    tertiaryContainer = Color(0xFFD9E4EA),
    onTertiaryContainer = Color(0xFF1E2E3A),
    background = Color(0xFFD9DEE2),
    onBackground = Color(0xFF16191C),
    surface = Color(0xFFF4F6F7),
    onSurface = Color(0xFF16191C),
    surfaceVariant = Color(0xFFC9D3DA),
    onSurfaceVariant = Color(0xFF4A545C),
    surfaceDim = Color(0xFFC9D3DA),
    surfaceBright = Color(0xFFF4F6F7),
    surfaceContainerLowest = Color(0xFFF4F6F7),
    // The sheet is the shaded layer; grouped cards are lit
    // paper raised over it, gradient foot meeting this tone.
    surfaceContainerLow = Color(0xFFDDE3E7),
    surfaceContainer = Color(0xFFE6EBEE),
    surfaceContainerHigh = Color(0xFFC9D3DA),
    surfaceContainerHighest = Color(0xFFB8C4CC),
    outline = Color(0x38141C22),
    outlineVariant = Color(0x24141C22),
    error = Color(0xFFA63A2E),
    onError = Color(0xFFF4F6F7),
    errorContainer = Color(0xFFF3DDD8),
    onErrorContainer = Color(0xFF5C1A12),
    inverseSurface = Color(0xFF16191C),
    inverseOnSurface = Color(0xFFF0F3F5),
    inversePrimary = Color(0xFF4FA8D8),
    scrim = Color(0xFF141C22)
)

fun depthformDarkColors(): ColorScheme = darkColorScheme(
    primary = Color(0xFF4FA8D8),
    onPrimary = Color(0xFF0B1014),
    primaryContainer = Color(0xFF1E3A4A),
    onPrimaryContainer = Color(0xFFD9EAF4),
    secondary = Color(0xFFA5B2BA),
    onSecondary = Color(0xFF10161B),
    secondaryContainer = Color(0xFF1C262E),
    onSecondaryContainer = Color(0xFFF0F3F5),
    tertiary = Color(0xFF7FB3C8),
    onTertiary = Color(0xFF0B1014),
    tertiaryContainer = Color(0xFF22333F),
    onTertiaryContainer = Color(0xFFEAF2F7),
    background = Color(0xFF0B1014),
    onBackground = Color(0xFFF0F3F5),
    surface = Color(0xFF10161B),
    onSurface = Color(0xFFF0F3F5),
    surfaceVariant = Color(0xFF1C262E),
    onSurfaceVariant = Color(0xFFA5B2BA),
    surfaceDim = Color(0xFF080C0F),
    surfaceBright = Color(0xFF16222B),
    surfaceContainerLowest = Color(0xFF080C0F),
    surfaceContainerLow = Color(0xFF10161B),
    surfaceContainer = Color(0xFF141D24),
    surfaceContainerHigh = Color(0xFF1C262E),
    surfaceContainerHighest = Color(0xFF28363F),
    outline = Color(0x40FFFFFF),
    outlineVariant = Color(0x2EFFFFFF),
    error = Color(0xFFD96C4F),
    onError = Color(0xFF1A0E08),
    errorContainer = Color(0xFF4A241A),
    onErrorContainer = Color(0xFFF3D9D0),
    inverseSurface = Color(0xFFF0F3F5),
    inverseOnSurface = Color(0xFF16191C),
    inversePrimary = Color(0xFF0F5E8C),
    scrim = Color(0xFF05080A)
)
