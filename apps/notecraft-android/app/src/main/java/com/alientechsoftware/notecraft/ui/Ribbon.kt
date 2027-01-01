package com.alientechsoftware.notecraft.ui

import androidx.compose.ui.res.stringResource
import com.alientechsoftware.notecraft.R
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** The font a span shows with no family of its own, as the phone draws it. */
const val DEFAULT_FONT = "Roboto"

/** The fonts offered, each drawn in the phone's nearest face (no font files are bundled for them). */
val FONTS = listOf(
    DEFAULT_FONT, "Arial", "Verdana", "Georgia", "Times New Roman", "Noto Serif", "Courier New",
)

val FONT_SIZES = listOf(8, 9, 10, 11, 12, 14, 16, 18, 20, 22, 24, 26, 28, 36, 48, 72)

/** Text colours: names a person knows (string resources), as CSS has them. */
val TEXT_COLOURS = listOf(
    R.string.colour_dark_red to "#8B0000", R.string.colour_red to "#FF0000", R.string.colour_gold to "#FFD700", R.string.colour_yellow to "#FFFF00", R.string.colour_lime to "#00FF00",
    R.string.colour_dark_green to "#006400", R.string.colour_turquoise to "#40E0D0", R.string.colour_navy_blue to "#000080", R.string.colour_dark_blue to "#00008B", R.string.colour_dark_purple to "#4B0082",
    R.string.colour_off_white to "#F5F5F5", R.string.colour_gray to "#808080", R.string.colour_black to "#000000",
)

/** Highlights, also CSS colours. */
val HIGHLIGHTS = listOf(
    R.string.colour_white to "#FFFFFF", R.string.colour_black to "#000000", R.string.colour_yellow to "#FFFF00", R.string.colour_lime to "#00FF00", R.string.colour_aqua to "#00FFFF",
    R.string.colour_magenta to "#FF00FF", R.string.colour_blue to "#0000FF", R.string.colour_red to "#FF0000", R.string.colour_navy to "#000080", R.string.colour_teal to "#008080",
    R.string.colour_green to "#008000", R.string.colour_purple to "#800080", R.string.colour_maroon to "#800000", R.string.colour_olive to "#808000", R.string.colour_gray to "#808080",
    R.string.colour_silver to "#C0C0C0", R.string.colour_orange to "#FFA500", R.string.colour_pink to "#FFC0CB", R.string.colour_light_blue to "#ADD8E6", R.string.colour_light_green to "#90EE90",
)

/** The symbol a tag is drawn as in front of its line, and its colour. */
fun tagLook(id: String): Pair<String, Color> = when (id) {
    "important" -> "★" to Color(0xFFE8A317)
    "question" -> "?" to Color(0xFF7A45B8)
    "remember" -> "✎" to Color(0xFFE07B00)
    "definition" -> "◆" to Color(0xFF1E8A44)
    "highlight" -> "▬" to Color(0xFFE6C200)
    "contact" -> "☺" to Color(0xFF1A5FD0)
    "address" -> "⌂" to Color(0xFF1A5FD0)
    "phone" -> "☎" to Color(0xFF1A5FD0)
    "website" -> "⊕" to Color(0xFF1A5FD0)
    "idea" -> "✦" to Color(0xFFE6C200)
    "critical" -> "!" to Color(0xFFC0392B)
    else -> "•" to Color.Gray
}

fun parseColour(hex: String?): Color? {
    val h = hex?.removePrefix("#") ?: return null
    if (h.length != 6) return null
    return h.toLongOrNull(16)?.let { Color(0xFF000000 or it) }
}

/** The phone's face for a family a page names: serif, monospace, or the usual sans. */
fun familyOf(name: String?): FontFamily? {
    val n = name?.lowercase() ?: return null
    return when {
        listOf("courier", "mono", "consolas", "cascadia", "menlo", "code").any { it in n } -> FontFamily.Monospace
        listOf("times", "georgia", "serif", "cambria", "constantia", "garamond", "caladea", "book", "palatino").any { it in n } && "sans" !in n -> FontFamily.Serif
        listOf("cursive", "script", "comic", "hand").any { it in n } -> FontFamily.Cursive
        else -> null
    }
}

/** How a style looks, shared by the page and the Styles menu. */
data class Look(val size: Float, val weight: FontWeight?, val style: FontStyle?, val family: FontFamily?, val colour: Color?)

fun headingLook(id: String, c: Chrome): Look {
    val pt = 16f / 11f
    return when (id) {
        "h1" -> Look(16 * pt, FontWeight.Light, null, null, c.accent)
        "h2" -> Look(13.5f * pt, FontWeight.Light, null, null, c.accent)
        "h3" -> Look(12 * pt, FontWeight.Bold, null, null, c.accent)
        "h4" -> Look(12 * pt, FontWeight.Bold, FontStyle.Italic, null, c.accent)
        "h5" -> Look(11 * pt, FontWeight.Bold, null, null, null)
        "h6" -> Look(11 * pt, null, FontStyle.Italic, null, c.accent)
        "quote" -> Look(11 * pt, null, FontStyle.Italic, null, c.muted)
        "code" -> Look(10 * pt, null, null, FontFamily.Monospace, null)
        else -> Look(11 * pt, null, null, null, null)
    }
}

private fun Color.luminance(): Float = 0.2126f * red + 0.7152f * green + 0.0722f * blue

/** A text colour as it is shown on a dark page: a dark one is lightened, so it still reads. */
fun readableOnDark(colour: Color): Color =
    if (colour.luminance() < 0.2f) androidx.compose.ui.graphics.lerp(colour, Color.White, 0.85f) else colour

/**
 * Table: in a table cell, the table's menu; elsewhere, a button ([button]) that puts a new
 * 3 x 3 table after the caret's line.
 */
@Composable
private fun MenuRow(selected: Boolean, onClick: () -> Unit, content: @Composable () -> Unit) {
    val c = LocalChrome.current
    Box(
        Modifier.fillMaxWidth().background(if (selected) c.menuSelected else Color.Transparent)
            .clickable(role = Role.Button, onClick = onClick).padding(horizontal = 16.dp, vertical = 10.dp),
    ) { content() }
}

@Composable
fun TableControl(vm: AppViewModel, ed: PageEditor, button: @Composable (insert: () -> Unit) -> Unit) {
    val c = LocalChrome.current
    val inCell = ed.editable && ed.tableCell?.let { (i, _, _) -> ed.blocks.getOrNull(i)?.kind == "table" } == true
    if (inCell) {
        var open by remember { mutableStateOf(false) }
        Box(Modifier.width(53.dp).fillMaxHeight(), contentAlignment = Alignment.Center) {
            Box(
                Modifier.fillMaxHeight().clickable(role = Role.Button, onClickLabel = stringResource(R.string.table)) { open = true }
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Icon(NoteIcons.Table, contentDescription = stringResource(R.string.table), tint = c.ribbonIcon, modifier = Modifier.size(24.dp))
            }
            AppMenu(open, onDismiss = { open = false }, keepKeyboard = true) {
                TableMenu(vm, ed) { open = false }
            }
        }
    } else {
        button { ed.insertTable(); vm.edited() }
    }
}

/**
 * The table's menu: add a row or column beside the caret's cell, or take one (or all) away; hide
 * or show the table's borders; give the caret's cell a colour (Cell Color opens the colours in
 * the menu's place).
 */
@Composable
fun TableMenu(vm: AppViewModel, ed: PageEditor, close: () -> Unit) {
    val c = LocalChrome.current
    var colours by remember { mutableStateOf(false) }
    val cell = ed.tableCell
    val table = cell?.let { ed.blocks.getOrNull(it.first) }
    if (colours && cell != null) {
        val current = table?.look?.cell(cell.second, cell.third)?.shade
        Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            for (row in NoteColors.names.chunked(5)) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    for (name in row) {
                        val on = name == current
                        Box(
                            Modifier.size(36.dp).clip(CircleShape)
                                .border(if (on) 3.dp else 1.dp, if (on) c.accent else c.divider, CircleShape)
                                .padding(if (on) 5.dp else 1.dp)
                                .background(NoteColors.cellShade(name, c.dark, c.page).let { androidx.compose.ui.graphics.lerp(it, NoteColors.of(name, 0, c.dark), 0.35f) }, CircleShape)
                                .clickable(role = Role.RadioButton, onClickLabel = name) {
                                    close()
                                    ed.setCellShade(name)
                                    vm.edited()
                                }
                                .semantics { contentDescription = name.replaceFirstChar { it.uppercase() }; selected = on },
                        )
                    }
                }
            }
            MenuRow(selected = false, onClick = {
                close()
                ed.setCellShade(null)
                vm.edited()
            }) {
                Text(stringResource(R.string.no_color), fontSize = 16.sp, color = c.navText, modifier = Modifier.widthIn(min = 180.dp))
            }
        }
        return
    }
    val hidden = table?.look?.borderless == true
    val items = listOf(
        "above" to stringResource(R.string.table_insert_above),
        "below" to stringResource(R.string.table_insert_below),
        "left" to stringResource(R.string.table_insert_left),
        "right" to stringResource(R.string.table_insert_right),
        "deleteRow" to stringResource(R.string.table_delete_row),
        "deleteColumn" to stringResource(R.string.table_delete_column),
        "deleteTable" to stringResource(R.string.table_delete),
    )
    for ((id, label) in items) {
        MenuRow(selected = false, onClick = {
            close()
            ed.tableCommand(id)
            vm.edited()
        }) {
            Text(label, fontSize = 16.sp, color = c.navText, modifier = Modifier.widthIn(min = 180.dp))
        }
    }
    MenuRow(selected = false, onClick = {
        close()
        ed.setBordersHidden(!hidden)
        vm.edited()
    }) {
        Text(stringResource(if (hidden) R.string.table_show_border else R.string.table_hide_border), fontSize = 16.sp, color = c.navText, modifier = Modifier.widthIn(min = 180.dp))
    }
    MenuRow(selected = false, onClick = { colours = true }) {
        Text(stringResource(R.string.table_cell_color), fontSize = 16.sp, color = c.navText, modifier = Modifier.widthIn(min = 180.dp))
    }
}
