package net.nspioneer.browser

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import net.nspioneer.browser.ui.Skin
import net.nspioneer.browser.ui.depthformDarkColors
import net.nspioneer.browser.ui.depthformLightColors
import net.nspioneer.browser.ui.higDroidDarkColors
import net.nspioneer.browser.ui.higDroidLightColors
import net.nspioneer.browser.ui.mergeMaterialYouAccent
import net.nspioneer.browser.ui.notscapeDarkColors
import net.nspioneer.browser.ui.notscapeLightColors
import net.nspioneer.browser.ui.resolveScheme
import net.nspioneer.browser.ui.skinIsDark
import net.nspioneer.browser.ui.skinScheme
import net.nspioneer.browser.ui.skinShapes
import net.nspioneer.browser.ui.skinTokens
import net.nspioneer.browser.ui.skinTypography
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Design skins (alpha.70): the skin by theme-mode selection
 * matrix, the Material You accent-only merge, and the pinned
 * values that keep Classic identical to alpha.69. Pure logic —
 * no composition, no Robolectric.
 */
class SkinsTest {

    // A stand-in dynamic palette with unmistakable values, so a
    // role's source (skin or phone) is never ambiguous.
    private val dynamicLight: ColorScheme = lightColorScheme(
        primary = Color(0xFFAA0001),
        onPrimary = Color(0xFFAA0002),
        primaryContainer = Color(0xFFAA0003),
        onPrimaryContainer = Color(0xFFAA0004),
        secondary = Color(0xFFAA0005),
        onSecondary = Color(0xFFAA0006),
        secondaryContainer = Color(0xFFAA0007),
        onSecondaryContainer = Color(0xFFAA0008),
        tertiary = Color(0xFFAA0009),
        onTertiary = Color(0xFFAA000A),
        tertiaryContainer = Color(0xFFAA000B),
        onTertiaryContainer = Color(0xFFAA000C),
        background = Color(0xFFAA000D),
        surface = Color(0xFFAA000E),
        outline = Color(0xFFAA000F),
        error = Color(0xFFAA0010)
    )
    private val dynamicDark: ColorScheme = darkColorScheme(
        primary = Color(0xFFBB0001),
        background = Color(0xFFBB000D),
        surface = Color(0xFFBB000E)
    )

    @Test
    fun normalizeKeepsKnownSkinsAndDefaultsTheRest() {
        assertEquals(Skin.CLASSIC, Skin.normalize("classic"))
        assertEquals(Skin.HIGDROID, Skin.normalize("higdroid"))
        assertEquals(Skin.DEPTHFORM, Skin.normalize("depthform"))
        assertEquals(Skin.CLASSIC, Skin.normalize(null))
        assertEquals(Skin.CLASSIC, Skin.normalize(""))
        assertEquals(Skin.CLASSIC, Skin.normalize("higform"))
        assertEquals(Skin.CLASSIC, Skin.normalize("retro"))
    }

    @Test
    fun darkResolutionFollowsThemeMode() {
        assertFalse(skinIsDark("light", systemDark = true))
        assertTrue(skinIsDark("dark", systemDark = false))
        assertTrue(skinIsDark("system", systemDark = true))
        assertFalse(skinIsDark("system", systemDark = false))
        assertTrue(skinIsDark("materialyou", systemDark = true))
        assertFalse(skinIsDark("materialyou", systemDark = false))
        assertFalse(skinIsDark("materialyou-light", systemDark = true))
        assertTrue(skinIsDark("materialyou-dark", systemDark = false))
    }

    @Test
    fun classicSchemesAreTheShippedValues() {
        val light = skinScheme(Skin.CLASSIC, dark = false)
        assertEquals(Color(0xFF1C1C1E), light.primary)
        assertEquals(Color(0xFFFFFFFF), light.background)
        assertEquals(Color(0xFFFFFFFF), light.surface)
        assertEquals(Color(0xFFF2F2F7), light.surfaceContainerLow)
        assertEquals(Color(0xFFC6C6C8), light.outline)
        assertEquals(Color(0xFFFF3B30), light.error)
        val dark = skinScheme(Skin.CLASSIC, dark = true)
        assertEquals(Color(0xFFF2F2F7), dark.primary)
        assertEquals(Color(0xFF000000), dark.background)
        assertEquals(Color(0xFF1C1C1E), dark.surface)
        assertEquals(Color(0xFFFF453A), dark.error)
        // The moved functions themselves are the same schemes.
        assertEquals(notscapeLightColors().primary, light.primary)
        assertEquals(notscapeDarkColors().primary, dark.primary)
    }

    @Test
    fun everySkinHasALightAndADarkScheme() {
        for (skin in Skin.ORDERED) {
            val light = skinScheme(skin, dark = false)
            val dark = skinScheme(skin, dark = true)
            assertTrue(
                "$skin light background must be light",
                light.background.luminance() > 0.5f
            )
            assertTrue(
                "$skin dark background must be dark",
                dark.background.luminance() < 0.05f
            )
            assertTrue(
                "$skin light ink must be dark on it",
                light.onBackground.luminance() < 0.1f
            )
            assertTrue(
                "$skin dark ink must be light on it",
                dark.onBackground.luminance() > 0.7f
            )
        }
    }

    @Test
    fun higDroidCarriesTheSemanticTokens() {
        val light = higDroidLightColors()
        assertEquals(Color(0xFF007AFF), light.primary)
        assertEquals(Color(0xFFF2F2F7), light.background)
        assertEquals(Color(0xFFFFFFFF), light.surface)
        assertEquals(Color(0xFFFF3B30), light.error)
        val dark = higDroidDarkColors()
        assertEquals(Color(0xFF0A84FF), dark.primary)
        assertEquals(Color(0xFF000000), dark.background)
        assertEquals(Color(0xFF1C1C1E), dark.surface)
        assertEquals(Color(0xFFFF453A), dark.error)
    }

    @Test
    fun depthformHasNoPureBlackAndRealDepthSteps() {
        for (scheme in listOf(depthformLightColors(), depthformDarkColors())) {
            val roles = listOf(
                scheme.primary, scheme.onPrimary, scheme.primaryContainer,
                scheme.onPrimaryContainer, scheme.secondary, scheme.onSecondary,
                scheme.secondaryContainer, scheme.onSecondaryContainer,
                scheme.tertiary, scheme.onTertiary, scheme.tertiaryContainer,
                scheme.onTertiaryContainer, scheme.background, scheme.onBackground,
                scheme.surface, scheme.onSurface, scheme.surfaceVariant,
                scheme.onSurfaceVariant, scheme.surfaceDim, scheme.surfaceBright,
                scheme.surfaceContainerLowest, scheme.surfaceContainerLow,
                scheme.surfaceContainer, scheme.surfaceContainerHigh,
                scheme.surfaceContainerHighest, scheme.error, scheme.onError,
                scheme.errorContainer, scheme.onErrorContainer,
                scheme.inverseSurface, scheme.inverseOnSurface,
                scheme.inversePrimary, scheme.scrim
            )
            assertFalse(
                "Depthform chrome must not contain pure black",
                roles.any { it == Color.Black }
            )
        }
        // Dark depth steps: ground, sheet and card are three
        // distinct, rising tones — not flat black slabs.
        val dark = depthformDarkColors()
        assertTrue(dark.background.luminance() < dark.surfaceContainerLow.luminance())
        assertTrue(dark.surfaceContainerLow.luminance() < dark.surfaceBright.luminance())
        // Light: steel ground, shaded sheet, paper card rising.
        val light = depthformLightColors()
        assertTrue(light.background.luminance() < light.surfaceContainerLow.luminance())
        assertTrue(light.surfaceContainerLow.luminance() < light.surfaceBright.luminance())
        // Softened near-black ink, matte paper surfaces.
        assertEquals(Color(0xFF16191C), light.onSurface)
        assertEquals(Color(0xFFF4F6F7), light.surface)
    }

    @Test
    fun classicMaterialYouIsTheFullDynamicPalette() {
        val resolved = resolveScheme(
            Skin.CLASSIC, "materialyou", systemDark = false,
            dynamicLight, dynamicDark
        )
        assertEquals(dynamicLight.primary, resolved.primary)
        assertEquals(dynamicLight.background, resolved.background)
        assertEquals(dynamicLight.surface, resolved.surface)
        assertEquals(dynamicLight.outline, resolved.outline)
        val resolvedDark = resolveScheme(
            Skin.CLASSIC, "materialyou-dark", systemDark = false,
            dynamicLight, dynamicDark
        )
        assertEquals(dynamicDark.primary, resolvedDark.primary)
        assertEquals(dynamicDark.background, resolvedDark.background)
    }

    @Test
    fun skinMaterialYouIsAccentOnly() {
        for (skin in listOf(Skin.HIGDROID, Skin.DEPTHFORM)) {
            val base = skinScheme(skin, dark = false)
            val resolved = resolveScheme(
                skin, "materialyou-light", systemDark = true,
                dynamicLight, dynamicDark
            )
            // Accent roles come from the phone.
            assertEquals(dynamicLight.primary, resolved.primary)
            assertEquals(dynamicLight.onPrimary, resolved.onPrimary)
            assertEquals(dynamicLight.primaryContainer, resolved.primaryContainer)
            assertEquals(
                dynamicLight.onPrimaryContainer, resolved.onPrimaryContainer
            )
            assertEquals(dynamicLight.secondary, resolved.secondary)
            assertEquals(dynamicLight.tertiary, resolved.tertiary)
            assertEquals(
                dynamicLight.tertiaryContainer, resolved.tertiaryContainer
            )
            // Surfaces, outline and error stay the skin's.
            assertEquals(base.background, resolved.background)
            assertEquals(base.surface, resolved.surface)
            assertEquals(base.surfaceContainerLow, resolved.surfaceContainerLow)
            assertEquals(base.surfaceBright, resolved.surfaceBright)
            assertEquals(base.outline, resolved.outline)
            assertEquals(base.error, resolved.error)
            assertEquals(base.onSurface, resolved.onSurface)
        }
    }

    @Test
    fun mergeTouchesOnlyTheTwelveAccentRoles() {
        val base = depthformDarkColors()
        val merged = mergeMaterialYouAccent(base, dynamicLight)
        assertEquals(dynamicLight.primary, merged.primary)
        assertEquals(dynamicLight.secondaryContainer, merged.secondaryContainer)
        assertEquals(base.background, merged.background)
        assertEquals(base.surfaceVariant, merged.surfaceVariant)
        assertEquals(base.scrim, merged.scrim)
        assertEquals(base.inverseSurface, merged.inverseSurface)
    }

    @Test
    fun materialYouWithoutDynamicFallsBackToTheSkin() {
        // Before Android 12 there is no dynamic scheme; every
        // skin, Classic included, keeps its own palette.
        for (skin in Skin.ORDERED) {
            val resolved = resolveScheme(
                skin, "materialyou", systemDark = true,
                dynamicLight = null, dynamicDark = null
            )
            val base = skinScheme(skin, dark = true)
            assertEquals(base.primary, resolved.primary)
            assertEquals(base.background, resolved.background)
        }
    }

    @Test
    fun plainModesIgnoreDynamicSchemes() {
        val resolved = resolveScheme(
            Skin.DEPTHFORM, "dark", systemDark = false,
            dynamicLight, dynamicDark
        )
        assertEquals(depthformDarkColors().primary, resolved.primary)
        assertEquals(depthformDarkColors().background, resolved.background)
    }

    @Test
    fun classicTokensReproduceAlpha69() {
        val light = skinTokens(Skin.CLASSIC, dark = false)
        assertEquals(0.97f, light.brushTopAlpha)
        assertEquals(0.92f, light.brushBottomAlpha)
        assertEquals(0.45f, light.hairlineAlpha)
        assertNull(light.rimColor)
        assertEquals(0.5.dp, light.barBorderWidth)
        assertEquals(6.dp, light.barElevation)
        assertEquals(0.dp, light.cardElevation)
        assertEquals(0.dp, light.cardBorderWidth)
        assertFalse(light.cardGradient)
        assertNull(light.switchCheckedTrack)
        assertEquals(Color(0xFFFFFFFF), light.wallpaperColor)
        val dark = skinTokens(Skin.CLASSIC, dark = true)
        assertEquals(Color(0xFF0A0A0A), dark.wallpaperColor)
        // Frost shapes: sheet 28 top, card 20, dialog 28.
        val density = Density(1f)
        val size = androidx.compose.ui.geometry.Size(200f, 200f)
        assertEquals(
            28f,
            light.sheetShape.topStart.calculateSizePx(size, density)
        )
        assertEquals(
            20f,
            light.cardShape.topStart.calculateSizePx(size, density)
        )
        assertEquals(
            28f,
            light.dialogShape.topStart.calculateSizePx(size, density)
        )
    }

    @Test
    fun skinTokensCarryTheirMaterial() {
        val hig = skinTokens(Skin.HIGDROID, dark = false)
        assertTrue(hig.rimColor != null)
        assertEquals(Color(0xFF34C759), hig.switchCheckedTrack)
        assertFalse(hig.cardGradient)
        val higDark = skinTokens(Skin.HIGDROID, dark = true)
        assertEquals(Color(0xFF30D158), higDark.switchCheckedTrack)
        val depth = skinTokens(Skin.DEPTHFORM, dark = false)
        assertTrue(depth.cardGradient)
        assertEquals(7.dp, depth.cardElevation)
        assertEquals(1.dp, depth.cardBorderWidth)
        assertNull(depth.rimColor)
        val density = Density(1f)
        val size = androidx.compose.ui.geometry.Size(200f, 200f)
        assertEquals(
            24f,
            depth.cardShape.topStart.calculateSizePx(size, density)
        )
    }

    @Test
    fun classicShapesAndTypeAreUnchanged() {
        val density = Density(1f)
        val size = androidx.compose.ui.geometry.Size(200f, 200f)
        val shapes = skinShapes(Skin.CLASSIC)
        assertEquals(8f, shapes.extraSmall.topStart.calculateSizePx(size, density))
        assertEquals(12f, shapes.small.topStart.calculateSizePx(size, density))
        assertEquals(16f, shapes.medium.topStart.calculateSizePx(size, density))
        assertEquals(20f, shapes.large.topStart.calculateSizePx(size, density))
        assertEquals(28f, shapes.extraLarge.topStart.calculateSizePx(size, density))
        val type = skinTypography(Skin.CLASSIC)
        assertEquals(34.sp, type.displayLarge.fontSize)
        assertEquals(FontWeight.Bold, type.displayLarge.fontWeight)
        assertEquals(17.sp, type.bodyLarge.fontSize)
        assertEquals(22.sp, type.headlineMedium.lineHeight)
        assertEquals(FontWeight.Bold, type.headlineMedium.fontWeight)
        // The interface-font scale still multiplies the scale.
        val scaled = skinTypography(Skin.CLASSIC, scale = 1.2f)
        assertEquals(20.4f, scaled.bodyLarge.fontSize.value, 0.001f)
    }

    @Test
    fun skinTypeTunesWithoutTouchingTheFamily() {
        val hig = skinTypography(Skin.HIGDROID)
        assertTrue(hig.displayLarge.letterSpacing.value < 0f)
        assertEquals(17.sp, hig.bodyLarge.fontSize)
        val depth = skinTypography(Skin.DEPTHFORM)
        assertEquals(FontWeight.SemiBold, depth.headlineMedium.fontWeight)
        assertEquals(FontWeight.SemiBold, depth.labelLarge.fontWeight)
        assertEquals(21.sp, depth.titleLarge.fontSize)
    }
}
