package com.alientechsoftware.notecraft.ui.tablet

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alientechsoftware.notecraft.R
import com.alientechsoftware.notecraft.engine.InkPalette
import com.alientechsoftware.notecraft.engine.Nib
import com.alientechsoftware.notecraft.ui.ERASER
import com.alientechsoftware.notecraft.ui.InkLayer
import com.alientechsoftware.notecraft.ui.LASSO
import com.alientechsoftware.notecraft.ui.LocalChrome
import com.alientechsoftware.notecraft.ui.NoteIcons
import com.alientechsoftware.notecraft.ui.inkColour
import kotlin.math.roundToInt

/**
 * The floating pen dock: Text mode, the six pen/highlighter presets, eraser, lasso, shapes
 * and Stop, plus the collapse chevron. Tapping the already active preset is
 * passed to [onSelectPreset] as the same index; the host opens the colour popover on that second
 * tap. A pen never opens the keyboard.
 */
@Composable
fun FloatingPenDock(
    mode: EditorMode,
    activePresetIndex: Int,
    nib: Nib? = null,
    onSelectPreset: (Int) -> Unit,
    onEditPreset: (Int) -> Unit,
    onSelectTool: (String) -> Unit,
    onCollapse: () -> Unit,
    onExpand: () -> Unit = onCollapse,
    onStop: () -> Unit,
    rack: List<Nib> = InkLayer.RACK,
    drawTool: Int? = activePresetIndex.takeIf { it >= 0 },
    enabled: Boolean = true,
    collapsed: Boolean = false,
) {
    val c = LocalChrome.current
    val shape = RoundedCornerShape(22.dp)
    val textLabel = stringResource(R.string.mode_text)
    val stopLabel = stringResource(R.string.stop_drawing)
    if (collapsed) {
        Row(
            Modifier.height(36.dp).shadow(4.dp, RoundedCornerShape(18.dp)).background(c.widePanel, RoundedCornerShape(18.dp))
                .border(1.dp, c.wideBarBorder, RoundedCornerShape(18.dp)).padding(horizontal = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DockIcon(NoteIcons.Down, stringResource(R.string.pens_show), onClick = onExpand)
        }
        return
    }
    Row(
        Modifier.height(44.dp).shadow(5.dp, shape).background(c.widePanel, shape)
            .border(1.dp, c.wideBarBorder, shape).horizontalScroll(rememberScrollState()).padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Text mode returns from drawing to typing.
        Row(
            Modifier.height(34.dp).background(if (mode == EditorMode.Text) c.widePillActive else Color.Transparent, RoundedCornerShape(17.dp))
                .clickable(enabled = enabled, role = Role.Button, onClickLabel = textLabel) { onSelectTool("text") }
                .semantics { contentDescription = textLabel; selected = mode == EditorMode.Text }
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(NoteIcons.Keyboard, contentDescription = null, tint = if (mode == EditorMode.Text) c.accent else c.wideBarText, modifier = Modifier.size(17.dp))
            Text(textLabel, color = if (mode == EditorMode.Text) c.accent else c.wideBarText, fontSize = 10.5.sp, fontWeight = FontWeight.Medium)
        }
        DockDivider()
        rack.forEachIndexed { index, preset ->
            val shown = if (index == activePresetIndex && nib != null) nib else preset
            PresetSlot(
                index = index,
                nib = shown,
                selected = mode == EditorMode.Ink && drawTool == index,
                enabled = enabled,
                onClick = {
                    if (mode == EditorMode.Ink && drawTool == index) onEditPreset(index) else onSelectPreset(index)
                },
            )
        }
        DockIcon(NoteIcons.Eraser, stringResource(R.string.stroke_eraser), selected = mode == EditorMode.Ink && drawTool == ERASER, enabled = enabled) {
            onSelectTool("eraser")
        }
        DockIcon(NoteIcons.Lasso, stringResource(R.string.lasso_select), selected = mode == EditorMode.Selection || (mode == EditorMode.Ink && drawTool == LASSO), enabled = enabled) {
            onSelectTool("lasso")
        }
        DockIcon(NoteIcons.Shapes, stringResource(R.string.shape_select), enabled = enabled) { onSelectTool("shapes") }
        DockDivider()
        Row(
            Modifier.height(34.dp).background(if (mode == EditorMode.Ink || mode == EditorMode.Selection) c.widePillActive else Color.Transparent, RoundedCornerShape(17.dp))
                .clickable(enabled = enabled, role = Role.Button, onClickLabel = stopLabel) { onStop() }
                .semantics { contentDescription = stopLabel }
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(NoteIcons.StopInk, contentDescription = null, tint = c.wideBarText, modifier = Modifier.size(17.dp))
            Text(stringResource(R.string.stop), color = c.wideBarText, fontSize = 10.5.sp, fontWeight = FontWeight.Medium)
        }
        DockIcon(NoteIcons.Up, stringResource(R.string.pens_fold), onClick = onCollapse)
    }
}


@Composable
internal fun PresetSlot(index: Int, nib: Nib, selected: Boolean, enabled: Boolean, onClick: () -> Unit) {
    val c = LocalChrome.current
    val label = localizedNibLabel(nib)
    Box(
        Modifier.size(36.dp).clickable(enabled = enabled, role = Role.RadioButton, onClickLabel = label, onClick = onClick)
            .semantics { contentDescription = label; this.selected = selected },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.size(30.dp).background(if (selected) c.widePillActive else Color.Transparent, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Box(Modifier.size(20.dp)) {
                val icon = if (nib.isHighlighter) NoteIcons.MarkerTip else NoteIcons.PenTip
                val band = if (nib.isHighlighter) NoteIcons.MarkerBand else NoteIcons.PenBand
                Icon(icon, contentDescription = null, tint = if (enabled) c.wideBarText else c.wideBarDisabled, modifier = Modifier.matchParentSize())
                Icon(
                    band,
                    contentDescription = null,
                    tint = (if (enabled) inkColour(nib.colour, c.dark, highlighter = false) else c.wideBarDisabled),
                    modifier = Modifier.matchParentSize(),
                )
            }
            Box(
                Modifier.align(Alignment.TopEnd).padding(top = 1.dp, end = 3.dp).size(6.dp)
                    .background(inkColour(nib.colour, c.dark, highlighter = false), CircleShape)
                    .border(1.dp, c.widePanel, CircleShape),
            )
        }
        if (selected) {
            Box(Modifier.align(Alignment.BottomCenter).padding(bottom = 1.dp).width(16.dp).height(2.dp).background(c.accent, RoundedCornerShape(2.dp)))
        }
    }
}

@Composable
private fun DockIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    selected: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val c = LocalChrome.current
    Box(
        Modifier.size(36.dp).clickable(enabled = enabled, role = Role.Button, onClickLabel = label, onClick = onClick)
            .semantics { contentDescription = label; this.selected = selected },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.size(30.dp).background(if (selected) c.widePillActive else Color.Transparent, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = if (enabled) c.wideBarText else c.wideBarDisabled, modifier = Modifier.size(17.dp))
        }
    }
}

@Composable
private fun DockDivider() {
    Box(Modifier.padding(horizontal = 2.dp).width(1.dp).height(18.dp).background(LocalChrome.current.wideBarBorder))
}

/** The colour name a hex has in the palette, as a translated resource, or null off-palette. */
fun paletteColourName(hex: String): Int? = when (hex.lowercase()) {
    "#f2c200", "#ffdd33" -> R.string.colour_yellow
    "#ee7d1c", "#ffb347" -> R.string.colour_orange
    "#e4559a", "#ff8ad0" -> R.string.colour_pink
    "#d02121", "#ff5a4f" -> R.string.colour_red
    "#3d3db8" -> R.string.colour_indigo
    "#7a2fbf" -> R.string.colour_purple
    "#8b3c6c" -> R.string.colour_plum
    "#1a2e78" -> R.string.colour_dark_blue
    "#2f8fe0" -> R.string.colour_sky_blue
    "#7cc4f2", "#9cc9ff" -> R.string.colour_light_blue
    "#167f3d", "#3fbf5f" -> R.string.colour_green
    "#6cbf4a", "#6fe39a" -> R.string.colour_light_green
    "#202020" -> R.string.colour_black
    "#4a4a4a" -> R.string.colour_dark_grey
    "#8c8c8c", "#a0a0a0" -> R.string.colour_grey
    "#f1f1ec" -> R.string.colour_off_white
    "#c8f03c" -> R.string.colour_lime
    "#4fe3e3" -> R.string.colour_aqua
    "#f4a7b9" -> R.string.colour_rose
    "#e0475b" -> R.string.colour_crimson
    "#4c8df0" -> R.string.colour_blue
    "#c3a6f2" -> R.string.colour_lavender
    "#d0d0d0" -> R.string.colour_light_grey
    else -> null
}

fun nibToolNameRes(tool: String): Int = if (tool == "highlighter") R.string.pen_tool_highlighter else R.string.pen_tool_pen

@Composable
fun localizedNibLabel(nib: Nib): String {
    val tool = stringResource(nibToolNameRes(nib.tool))
    val colour = paletteColourName(nib.colour)?.let { stringResource(it) } ?: stringResource(R.string.colour_purple)
    return stringResource(R.string.pen_preset_label, colour, tool)
}

/**
 * The colour and width popover for one preset: a live wave sample, the nib kind's palette in
 * a six-column grid and a nine-step width slider.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PenColourPopover(
    nib: Nib,
    onPick: (Nib) -> Unit,
) {
    val c = LocalChrome.current
    val highlighter = nib.isHighlighter
    val widths = InkPalette.widths(nib.tool)
    Column(Modifier.width(330.dp).padding(horizontal = 16.dp, vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        val sample = inkColour(nib.colour, c.dark, highlighter)
        Canvas(Modifier.fillMaxWidth().height(48.dp)) {
            val w = size.width * 0.66f
            val x = (size.width - w) / 2f
            val y = size.height / 2f
            val wave = Path().apply {
                moveTo(x, y + 6.dp.toPx())
                cubicTo(x + w * 0.22f, y - 9.dp.toPx(), x + w * 0.42f, y - 6.dp.toPx(), x + w * 0.62f, y + 4.dp.toPx())
                cubicTo(x + w * 0.8f, y + 11.dp.toPx(), x + w * 0.93f, y + 7.dp.toPx(), x + w, y - 1.dp.toPx())
            }
            val thick = (nib.width * density).coerceIn(1f, 16.dp.toPx())
            drawPath(wave, sample, style = Stroke(width = thick, cap = if (highlighter) StrokeCap.Butt else StrokeCap.Round, join = StrokeJoin.Round))
        }
        for (row in InkPalette.colours(nib.tool).chunked(6)) {
            Row(Modifier.fillMaxWidth()) {
                for ((fallbackName, hex) in row) {
                    val name = paletteColourName(hex)?.let { stringResource(it) } ?: fallbackName
                    val on = hex.equals(nib.colour, ignoreCase = true)
                    Box(
                        Modifier.size(44.dp).clickable(role = Role.RadioButton, onClickLabel = name) { onPick(nib.with(colour = hex)) }
                            .semantics { contentDescription = name; selected = on },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (on) Box(Modifier.size(32.dp).border(1.5.dp, c.wideBarText, CircleShape))
                        Box(
                            Modifier.size(27.dp).background(inkColour(hex, c.dark, highlighter = false), CircleShape)
                                .border(1.dp, c.wideBarBorder, CircleShape),
                        )
                    }
                }
            }
        }
        val step = widths.indexOfFirst { it == nib.width }.coerceAtLeast(0)
        val strokeWidth = stringResource(R.string.stroke_width)
        Slider(
            value = step.toFloat(),
            onValueChange = { v -> widths.getOrNull(v.roundToInt())?.let { if (it != nib.width) onPick(nib.with(width = it)) } },
            valueRange = 0f..(widths.size - 1).toFloat(),
            steps = (widths.size - 2).coerceAtLeast(0),
            thumb = { Box(Modifier.size(16.dp).background(c.accent, CircleShape)) },
            track = { state ->
                Canvas(Modifier.fillMaxWidth().height(16.dp)) {
                    val span = state.valueRange.endInclusive - state.valueRange.start
                    val f = if (span > 0f) ((state.value - state.valueRange.start) / span).coerceIn(0f, 1f) else 0f
                    val y = size.height / 2f
                    val line = 2.dp.toPx()
                    drawLine(c.wideBarBorder, Offset(0f, y), Offset(size.width, y), line, StrokeCap.Round)
                    drawLine(c.accent, Offset(0f, y), Offset(size.width * f, y), line, StrokeCap.Round)
                }
            },
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp).semantics { contentDescription = strokeWidth },
        )
    }
}
