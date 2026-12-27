package net.nspioneer.browser.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text

import androidx.compose.ui.window.DialogProperties
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.contentColorFor
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * The solid-frost design kit, carried from Mariner (Phase C) so
 * Pioneer looks like Mariner. Same recipe: floating bars and
 * panels wear a near-solid vertical gradient, a hairline and a
 * real shadow — no blur anywhere. Sheets are solid
 * surfaceContainerLow with 28dp top corners. Radii follow the
 * theme's concentric ladder: cards 20, sheets 28, pills full.
 *
 * Alpha.70: the recipe is skin-aware. NotscapeTheme resolves
 * the active skin into [tokens] before content composes, and
 * every Frost surface reads them, so Classic, HIGdroid and
 * Depthform dress the same components in their own material.
 * Classic's tokens reproduce the shipped recipe exactly.
 */
object Frost {
    /**
     * The resolved skin recipe. Starts at Classic light so a
     * reader outside the theme still gets the shipped look;
     * NotscapeTheme overwrites it on every composition.
     */
    var tokens: SkinTokens by mutableStateOf(
        skinTokens(Skin.CLASSIC, dark = false)
    )

    val SheetShape: Shape get() = tokens.sheetShape
    val CardShape: Shape get() = tokens.cardShape
    val PillShape: Shape get() = tokens.pillShape
    val DialogShape: Shape get() = tokens.dialogShape

    /** Start page wallpaper fallback for the active skin. */
    val wallpaperColor: Color get() = tokens.wallpaperColor

    private fun surfaceOf(scheme: ColorScheme, which: FrostSurface): Color =
        when (which) {
            FrostSurface.SURFACE -> scheme.surface
            FrostSurface.SURFACE_BRIGHT -> scheme.surfaceBright
            FrostSurface.SURFACE_CONTAINER_LOW -> scheme.surfaceContainerLow
        }

    /**
     * The floating-bar gradient: near-solid, lighter at the top.
     * Depthform shades lit paper to its foot; HIGdroid thins the
     * fill toward glass; Classic is the shipped near-solid pair.
     */
    @Composable
    fun brush(): Brush {
        val scheme = MaterialTheme.colorScheme
        val t = tokens
        return Brush.verticalGradient(
            listOf(
                surfaceOf(scheme, t.brushTop).copy(alpha = t.brushTopAlpha),
                surfaceOf(scheme, t.brushBottom).copy(alpha = t.brushBottomAlpha)
            )
        )
    }

    @Composable
    fun hairline(): Color =
        MaterialTheme.colorScheme.outline.copy(alpha = tokens.hairlineAlpha)

    /**
     * The floating-bar edge. HIGdroid carries a specular rim of
     * light on the lit top edge, fading into the hairline;
     * Classic and Depthform wear the solid hairline.
     */
    @Composable
    fun borderBrush(): Brush {
        val rim = tokens.rimColor
        val line = hairline()
        return if (rim == null) {
            Brush.verticalGradient(listOf(line, line))
        } else {
            Brush.verticalGradient(
                0f to rim,
                0.3f to line,
                1f to line
            )
        }
    }

    /** The solid sheet colour — never an alpha colour. */
    @Composable
    fun sheetColor(): Color = MaterialTheme.colorScheme.surfaceContainerLow

    /** The grouped-card colour used on sheets and grouped lists. */
    @Composable
    fun cardColor(): Color = MaterialTheme.colorScheme.surfaceBright
}

/**
 * The floating frost material as a modifier: shadow, clip, gradient,
 * hairline — in that order. An unspecified elevation takes the
 * skin's bar shadow; callers that pass one keep theirs.
 */
@Composable
fun Modifier.frostBar(
    shape: Shape = Frost.PillShape,
    elevation: Dp = Dp.Unspecified
): Modifier {
    val elev = if (elevation == Dp.Unspecified) {
        Frost.tokens.barElevation
    } else {
        elevation
    }
    return this.shadow(elev, shape)
        .clip(shape)
        .background(Frost.brush())
        .border(Frost.tokens.barBorderWidth, Frost.borderBrush(), shape)
}

/**
 * A switch in the skin's accent. HIGdroid checks green, the iOS
 * way; Classic and Depthform keep the Material default, where
 * the primary role already does the active work.
 */
@Composable
fun FrostSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val track = Frost.tokens.switchCheckedTrack
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = modifier,
        enabled = enabled,
        colors = if (track == null) {
            SwitchDefaults.colors()
        } else {
            SwitchDefaults.colors(
                checkedTrackColor = track,
                checkedThumbColor = Color.White,
                checkedBorderColor = Color.Transparent
            )
        }
    )
}

/** A floating search bar in the kit's pill material: search
 *  icon, placeholder text and a clear button — the same
 *  treatment as the floating find bar (BrowserChrome).
 *  alpha.18: the Library pages' search boxes wear this
 *  instead of a plain OutlinedTextField. */
@Composable
fun FrostSearchBar(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .frostBar(Frost.PillShape)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.Filled.Search,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 8.dp).size(19.dp)
        )
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge.copy(
                color = MaterialTheme.colorScheme.onSurface
            ),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            decorationBox = { innerTextField ->
                Box {
                    if (value.isEmpty()) {
                        Text(
                            placeholder,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme
                                .onSurfaceVariant
                        )
                    }
                    innerTextField()
                }
            },
            modifier = Modifier.weight(1f).padding(horizontal = 10.dp)
        )
        if (value.isNotEmpty()) {
            IconButton(
                onClick = { onValueChange("") },
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    Icons.Filled.Close,
                    contentDescription = "Clear search",
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}

/**
 * The raised card material (Depthform): lit paper shading to
 * its foot, a hairline edge and a soft shadow from the one top
 * light. Content wears onSurface, as the card path provides.
 */
@Composable
private fun GradientCard(
    modifier: Modifier,
    shape: Shape,
    content: @Composable ColumnScope.() -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val t = Frost.tokens
    Box(
        modifier = modifier
            .shadow(elevation = t.cardElevation, shape = shape, clip = false)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(scheme.surfaceBright, scheme.surfaceContainerLow)
                )
            )
            .border(t.cardBorderWidth, Frost.hairline(), shape)
    ) {
        CompositionLocalProvider(
            LocalContentColor provides scheme.onSurface
        ) {
            Column(content = content)
        }
    }
}

/** The card border for the active skin, null where the skin
 *  wears none (Classic), so the shipped card is untouched. */
@Composable
private fun cardBorder(): BorderStroke? {
    val width = Frost.tokens.cardBorderWidth
    return if (width == 0.dp) null else BorderStroke(width, Frost.hairline())
}

/** A grouped card in the kit's card material and radius. */
@Composable
fun GroupedCard(
    modifier: Modifier = Modifier,
    shape: Shape = Frost.CardShape,
    content: @Composable ColumnScope.() -> Unit
) {
    if (Frost.tokens.cardGradient) {
        GradientCard(modifier, shape, content)
    } else {
        Card(
            modifier = modifier,
            shape = shape,
            colors = CardDefaults.cardColors(containerColor = Frost.cardColor()),
            elevation = CardDefaults.cardElevation(
                defaultElevation = Frost.tokens.cardElevation
            ),
            border = cardBorder(),
            content = content
        )
    }
}

/**
 * A panel card in the kit's panel material: the tinted container
 * colour at the card radius, for cards sitting directly on the
 * plain page background — one step off the backdrop. An explicit
 * container colour (the start page banner swatch) keeps the
 * flat card path in every skin.
 */
@Composable
fun PanelCard(
    modifier: Modifier = Modifier,
    shape: Shape = Frost.CardShape,
    containerColor: Color = Color.Unspecified,
    content: @Composable ColumnScope.() -> Unit
) {
    if (Frost.tokens.cardGradient && containerColor == Color.Unspecified) {
        GradientCard(modifier, shape, content)
    } else {
        Card(
            modifier = modifier,
            shape = shape,
            colors = if (containerColor == Color.Unspecified) {
                CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                )
            } else {
                CardDefaults.cardColors(
                    containerColor = containerColor,
                    contentColor = contentColorFor(containerColor)
                )
            },
            elevation = CardDefaults.cardElevation(
                defaultElevation = Frost.tokens.cardElevation
            ),
            border = cardBorder(),
            content = content
        )
    }
}

/** A bottom sheet in the kit's sheet material and shape.
 * skipPartiallyExpanded opens it at its full content
 * height (alpha.17: the menu sheet wants to open showing
 * its sections, not parked at half height); the default
 * keeps the existing sheets' behaviour. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FrostSheet(
    onDismiss: () -> Unit,
    draggable: Boolean = true,
    skipPartiallyExpanded: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(
            skipPartiallyExpanded = skipPartiallyExpanded
        ),
        sheetGesturesEnabled = draggable,
        containerColor = Frost.sheetColor(),
        shape = Frost.SheetShape,
        content = content
    )
}

/** A dialog in the kit's material: the sheets' 28dp shape and
 * sheet colour, so dialogs, sheets and cards all read as one
 * family. Same slots as AlertDialog. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FrostDialog(
    onDismissRequest: () -> Unit,
    title: @Composable (() -> Unit)? = null,
    text: @Composable (() -> Unit)? = null,
    icon: @Composable (() -> Unit)? = null,
    confirmButton: @Composable () -> Unit,
    dismissButton: @Composable (() -> Unit)? = null,
    properties: DialogProperties = DialogProperties()
) {
    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = title,
        text = text,
        icon = icon,
        confirmButton = confirmButton,
        dismissButton = dismissButton,
        properties = properties,
        shape = Frost.DialogShape,
        containerColor = Frost.sheetColor()
    )
}
