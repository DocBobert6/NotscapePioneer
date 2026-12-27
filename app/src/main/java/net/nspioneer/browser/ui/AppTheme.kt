package net.nspioneer.browser.ui

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import net.nspioneer.browser.R
import net.nspioneer.browser.data.PioneerStore

/**
 * Mariner's theme, carried to Pioneer so Pioneer looks like
 * Mariner: the iOS-26 semantic colours, the SF type scale, the
 * concentric-radius shape ladder, the solid-frost recipe.
 * The banner typefaces are Mariner's Phase G pairing, carried
 * verbatim: Cormorant Garamond Bold carries the wordmark;
 * Montserrat carries the letterspaced line and the subtitle.
 * Both are OFL-licensed. Batch 4: the interface font and
 * size (uiFont / uiFontScale) apply here and only here —
 * every Material text style takes the family and the scale,
 * so the whole UI follows at once. The wordmark and the
 * reader keep theirs.
 *
 * Alpha.70: design skins. The shipped look is Classic and
 * stays the default; HIGdroid and Depthform sit beside it
 * (Skins.kt). A skin is orthogonal to the theme mode, and
 * Material You is the full dynamic palette under Classic but
 * accent-only inside the other skins.
 */
val WordmarkFontFamily = FontFamily(
    Font(R.font.cormorant_bold)
)
val SmallCapsFontFamily = FontFamily(
    Font(R.font.montserrat_regular, FontWeight.Normal),
    Font(R.font.montserrat_semibold, FontWeight.SemiBold)
)

/** The custom interface-font file (Mariner AppTheme.kt:156). */
fun uiFontFile(context: android.content.Context): java.io.File =
    java.io.File(context.filesDir, "fonts/ui-font")

/**
 * The interface font for the uiFont setting (Batch 4,
 * Mariner AppTheme.kt:159-202): the bundled faces, the
 * platform default, or the user's own imported file
 * (registered at four weights — one file carries one true
 * weight, the rest are the platform's synthesis). Null
 * means the platform default. The brand faces above are
 * NOT UI and never pass through here. A skin never overrides
 * this family; it tunes sizes, weights and tracking only.
 */
fun resolveUiFontFamily(
    context: android.content.Context,
    store: PioneerStore
): FontFamily? =
    when (store.setting("uiFont", "default")) {
        "opensans" -> FontFamily(Font(R.font.opensans))
        "inter" -> FontFamily(Font(R.font.inter))
        "roboto" -> FontFamily.SansSerif
        "custom" -> {
            val f = uiFontFile(context)
            if (f.exists()) {
                FontFamily(
                    Font(f, FontWeight.Normal),
                    Font(f, FontWeight.Medium),
                    Font(f, FontWeight.SemiBold),
                    Font(f, FontWeight.Bold)
                )
            } else {
                null
            }
        }
        else -> null
    }

@Composable
fun NotscapeTheme(store: PioneerStore, content: @Composable () -> Unit) {
    val rev = store.revision
    val mode = store.setting("themeMode", "system")
    // Alpha.70: the design skin, orthogonal to the theme mode.
    // Classic is the shipped look and the default; an unknown
    // stored value reads as Classic (Skin.normalize).
    val skin = Skin.normalize(store.setting("skin", Skin.CLASSIC))
    // Material You gained manual variants in Mariner: materialyou-light /
    // materialyou-dark pin the dynamic palette instead of following the
    // system. Pioneer keeps the same keys so a carried store reads the same.
    val systemDark = isSystemInDarkTheme()
    val dark = skinIsDark(mode, systemDark)
    // Material You: under Classic the full dynamic palette, as
    // before; inside HIGdroid or Depthform accent-only, the
    // skin keeping its surfaces (resolveScheme in Skins.kt).
    // Android 12+; older devices fall back to the skin scheme.
    val context = LocalContext.current
    val dynamic = if (
        mode.startsWith("materialyou") &&
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    ) {
        if (dark) {
            dynamicDarkColorScheme(context)
        } else {
            dynamicLightColorScheme(context)
        }
    } else {
        null
    }
    val scheme = resolveScheme(
        skin = skin,
        themeMode = mode,
        systemDark = systemDark,
        dynamicLight = if (dark) null else dynamic,
        dynamicDark = if (dark) dynamic else null
    )
    // The frost kit wears the resolved skin recipe. Set before
    // the content composes, so every Frost reader below sees
    // this skin; a skin flip recomposes through the store
    // revision and the token state together.
    Frost.tokens = skinTokens(skin, dark)
    // Batch 4: the interface font and size (Mariner 0.0.975).
    // The scale is coerced to 0.8–1.4, default 1.0.
    val uiFamily = resolveUiFontFamily(context, store)
    val uiScale = store.setting("uiFontScale", "1.0").toFloatOrNull()
        ?.coerceIn(0.8f, 1.4f) ?: 1.0f
    MaterialTheme(
        colorScheme = scheme,
        typography = skinTypography(skin, uiFamily, uiScale),
        shapes = skinShapes(skin)
    ) {
        // Material 3 does not seed LocalContentColor from the
        // colour scheme, so bare text and icons outside a Surface
        // fall back to its black default - invisible on dark
        // backgrounds. Seed it from the scheme so uncoloured
        // content always matches the app's own background.
        CompositionLocalProvider(
            LocalContentColor provides scheme.onBackground,
            content = content
        )
    }
}

/**
 * The shared screen header: a back button, a large title, optional
 * trailing actions, and a hairline below. Used by every sub-screen
 * so navigation looks and feels identical everywhere.
 */
@Composable
fun AppHeader(
    title: String,
    onBack: () -> Unit,
    contentColor: Color = Color.Unspecified,
    dividerColor: Color = Color.Unspecified,
    actions: @Composable RowScope.() -> Unit = {}
) {
    val tint = if (contentColor == Color.Unspecified) MaterialTheme.colorScheme.onSurface else contentColor
    Column {
        CompositionLocalProvider(LocalContentColor provides tint) {
            Row(
                modifier = Modifier.fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        Icons.Filled.ChevronLeft,
                        contentDescription = "Back",
                        modifier = Modifier.size(28.dp)
                    )
                }
                Text(
                    title,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                actions()
            }
        }
        HorizontalDivider(
            color = if (dividerColor == Color.Unspecified) {
                Frost.hairline()
            } else dividerColor
        )
    }
}
