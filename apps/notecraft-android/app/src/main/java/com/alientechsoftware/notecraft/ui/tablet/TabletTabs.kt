package com.alientechsoftware.notecraft.ui.tablet

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.PopupProperties
import com.alientechsoftware.notecraft.R
import com.alientechsoftware.notecraft.engine.Span
import com.alientechsoftware.notecraft.engine.SpanEdit
import com.alientechsoftware.notecraft.ui.AppViewModel
import com.alientechsoftware.notecraft.ui.FONTS
import com.alientechsoftware.notecraft.ui.FONT_SIZES
import com.alientechsoftware.notecraft.ui.HIGHLIGHTS
import com.alientechsoftware.notecraft.ui.LocalChrome
import com.alientechsoftware.notecraft.ui.NoteColors
import com.alientechsoftware.notecraft.ui.NoteIcons
import com.alientechsoftware.notecraft.ui.PageEditor
import com.alientechsoftware.notecraft.ui.TEXT_COLOURS
import com.alientechsoftware.notecraft.ui.TableMenu
import com.alientechsoftware.notecraft.ui.headingLook
import com.alientechsoftware.notecraft.ui.parseColour
import com.alientechsoftware.notecraft.ui.readableOnDark
import com.alientechsoftware.notecraft.ui.OrigIcons
import com.alientechsoftware.notecraft.ui.tagIcon
import com.alientechsoftware.notecraft.ui.tagLook

val HOME_STYLES = listOf("h1", "h2", "h3", "h4", "h5", "h6", "quote", "code", "normal")

/** The localized name of a NoteColors identifier. */
internal fun noteColourLabelRes(name: String): Int = when (name) {
    "purple" -> R.string.colour_purple
    "blue" -> R.string.colour_blue
    "teal" -> R.string.colour_teal
    "green" -> R.string.colour_green
    "yellow" -> R.string.colour_yellow
    "orange" -> R.string.colour_orange
    "red" -> R.string.colour_red
    "magenta" -> R.string.colour_magenta
    else -> R.string.colour_gray
}

/** The compact floating sub-bar of the selected tab: 44 dp high, r=22, with its close button. */
@Composable
internal fun TabSubBar(onCloseTab: () -> Unit, content: @Composable RowScope.() -> Unit) {
    val c = LocalChrome.current
    val shape = RoundedCornerShape(22.dp)
    Row(
        Modifier.height(44.dp).shadow(5.dp, shape).background(c.widePanel, shape)
            .border(1.dp, c.wideBarBorder, shape).padding(start = 4.dp, end = 0.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            Modifier.weight(1f, fill = false).horizontalScroll(rememberScrollState()),
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
        val close = stringResource(R.string.close)
        Box(
            Modifier.size(40.dp).clickable(role = Role.Button, onClickLabel = close, onClick = onCloseTab)
                .semantics { contentDescription = close },
            contentAlignment = Alignment.Center,
        ) {
            Icon(NoteIcons.Close, contentDescription = null, tint = c.wideBarMuted, modifier = Modifier.size(17.dp))
        }
    }
}

/** A compact button in a tab's floating sub-bar: a 36 dp pill inside the 44 dp bar. */
@Composable
internal fun SubBarButton(
    icon: ImageVector,
    label: String,
    active: Boolean = false,
    enabled: Boolean = true,
    opensPopover: Boolean = false,
    iconTint: Color? = null,
    onClick: () -> Unit,
) {
    val c = LocalChrome.current
    Row(
        Modifier.height(36.dp).padding(horizontal = 1.dp)
            .background(if (active) c.widePillActive else Color.Transparent, RoundedCornerShape(18.dp))
            .clickable(enabled = enabled, role = Role.Button, onClickLabel = label, onClick = onClick)
            .semantics { contentDescription = label; selected = active }
            .padding(horizontal = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        val tint = when {
            !enabled -> c.wideBarDisabled
            active -> c.accent
            else -> iconTint ?: c.wideBarText
        }
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(17.dp))
        Text(label, color = tint, fontSize = 11.sp, fontWeight = FontWeight.Medium, maxLines = 1)
        if (opensPopover) Icon(NoteIcons.Caret, contentDescription = null, tint = tint, modifier = Modifier.size(13.dp))
    }
}

/**
 * A sub-bar button that owns an anchored dropdown. Only one popover is open at a time because
 * the host keeps [popover]; [kind] identifies this button's one.
 */
@Composable
internal fun PopoverButton(
    kind: PopoverKind,
    popover: PopoverKind?,
    setPopover: (PopoverKind?) -> Unit,
    icon: ImageVector,
    label: String,
    enabled: Boolean = true,
    active: Boolean = false,
    keepKeyboard: Boolean = false,
    width: Dp = 330.dp,
    title: String = label,
    iconTint: Color? = null,
    onOpen: (() -> Unit)? = null,
    content: @Composable ColumnScope.(close: () -> Unit) -> Unit,
) {
    val open = popover == kind
    Box {
        SubBarButton(icon, label, active = active || open, enabled = enabled, opensPopover = true, iconTint = iconTint) {
            if (open) setPopover(null) else {
                onOpen?.invoke()
                setPopover(kind)
            }
        }
        TabletPopover(
            expanded = open,
            onDismiss = { if (popover == kind) setPopover(null) },
            title = title,
            keepKeyboard = keepKeyboard,
            width = width,
        ) { close -> content(close) }
    }
}

/** The rounded, bordered popover panel used by every tab and menu. */
@Composable
internal fun TabletPopover(
    expanded: Boolean,
    onDismiss: () -> Unit,
    title: String,
    keepKeyboard: Boolean = false,
    width: Dp = 330.dp,
    content: @Composable ColumnScope.(close: () -> Unit) -> Unit,
) {
    val c = LocalChrome.current
    if (expanded && keepKeyboard) BackHandler(onBack = onDismiss)
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        modifier = Modifier.width(width),
        shape = RoundedCornerShape(20.dp),
        containerColor = c.widePanel,
        tonalElevation = 0.dp,
        shadowElevation = 10.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, c.wideBarBorder),
        properties = PopupProperties(focusable = !keepKeyboard),
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
            Row(Modifier.fillMaxWidth().height(48.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(title, color = c.wideBarText, fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                val closeLabel = stringResource(R.string.close)
                Box(
                    Modifier.size(48.dp).clickable(role = Role.Button, onClickLabel = closeLabel, onClick = onDismiss)
                        .semantics { contentDescription = closeLabel },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(NoteIcons.Close, contentDescription = null, tint = c.wideBarMuted, modifier = Modifier.size(18.dp))
                }
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(c.wideBarBorder))
            Column(Modifier.padding(vertical = 4.dp)) { content(onDismiss) }
        }
    }
}

/** A 48 dp row inside a popover, optionally selected or with a leading glyph. */
@Composable
internal fun PanelRow(
    label: String,
    selected: Boolean = false,
    enabled: Boolean = true,
    leading: (@Composable () -> Unit)? = null,
    trailing: String? = null,
    onClick: () -> Unit,
) {
    val c = LocalChrome.current
    Row(
        Modifier.fillMaxWidth().heightIn(min = 48.dp)
            .background(if (selected) c.widePillActive else Color.Transparent, RoundedCornerShape(10.dp))
            .clickable(enabled = enabled, role = Role.Button, onClickLabel = label, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leading != null) {
            Box(Modifier.width(28.dp), contentAlignment = Alignment.Center) { leading() }
            Spacer(Modifier.width(8.dp))
        }
        Text(
            label,
            color = if (!enabled) c.wideBarDisabled else if (selected) c.accent else c.wideBarText,
            fontSize = 14.sp,
            fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (trailing != null) Text(trailing, color = c.wideBarMuted, fontSize = 12.sp, maxLines = 1)
    }
}

/** A row with an icon in front, as menus show marks, lists and alignment. */
@Composable
internal fun GlyphRow(icon: ImageVector, label: String, active: Boolean = false, enabled: Boolean = true, onClick: () -> Unit) {
    val c = LocalChrome.current
    PanelRow(label, selected = active, enabled = enabled, leading = {
        Icon(icon, contentDescription = null, tint = if (!enabled) c.wideBarDisabled else if (active) c.accent else c.wideBarText, modifier = Modifier.size(20.dp))
    }, onClick = onClick)
}

/** A small grid of round colour swatches, 44 dp touch cells, with localized names. */
@Composable
internal fun TabletSwatches(
    colours: List<Pair<Int, String>>,
    selected: String?,
    columns: Int = 5,
    lighten: Boolean = false,
    onPick: (String) -> Unit,
) {
    val c = LocalChrome.current
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        for (row in colours.chunked(columns)) {
            Row {
                for ((nameId, hex) in row) {
                    val name = stringResource(nameId)
                    val base = parseColour(hex) ?: c.muted
                    val shown = if (lighten) readableOnDark(base) else base
                    val on = hex.equals(selected, ignoreCase = true)
                    Box(
                        Modifier.size(44.dp).clickable(role = Role.RadioButton, onClickLabel = name) { onPick(hex) }
                            .semantics { contentDescription = name; this.selected = on },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (on) Box(Modifier.size(33.dp).border(1.5.dp, c.wideBarText, CircleShape))
                        Box(Modifier.size(28.dp).background(shown, CircleShape).border(1.dp, c.wideBarBorder, CircleShape))
                    }
                }
            }
        }
    }
}

@Composable
private fun styleLabel(id: String): String = when (id) {
    "quote" -> stringResource(R.string.style_quote)
    "code" -> stringResource(R.string.style_code)
    "normal" -> stringResource(R.string.style_normal)
    else -> stringResource(R.string.style_heading, id.removePrefix("h").toIntOrNull() ?: 1)
}

@Composable
private fun StyleSample(id: String, label: String) {
    val c = LocalChrome.current
    val s = headingLook(id, c)
    Text(label, fontSize = s.size.sp, fontWeight = s.weight, fontStyle = s.style, fontFamily = s.family, color = s.colour ?: c.wideBarText, maxLines = 1)
}

/**
 * Home tab's floating sub-bar and formatting popovers. Reuses HomeRibbon's exact editor
 * operations and enable rules (formatting works in a line or table cell; lists, indents and
 * styles only on whole lines).
 */
@Composable
fun HomeTab(
    vm: AppViewModel,
    ed: PageEditor,
    popover: PopoverKind?,
    setPopover: (PopoverKind?) -> Unit,
    onCloseTab: () -> Unit,
) {
    val c = LocalChrome.current
    ed.revision
    ed.selection
    ed.cellSelection
    val on = (ed.caretIn || ed.cellIn) && ed.editable
    val lines = ed.caretIn && ed.editable
    val span = if (on) ed.spanAtCaret() else null
    val change = { f: (Span) -> Span ->
        ed.setSpan(f)
        vm.edited()
    }
    TabSubBar(onCloseTab) {
        PopoverButton(
            PopoverKind.Font, popover, setPopover, NoteIcons.Styles, span?.family ?: "Roboto",
            enabled = on, keepKeyboard = true, title = stringResource(R.string.font), width = 280.dp,
        ) { close ->
            val current = span?.family ?: com.alientechsoftware.notecraft.ui.DEFAULT_FONT
            for (name in FONTS) {
                PanelRow(name, selected = name.equals(current, ignoreCase = true)) {
                    change { it.copy(family = if (name == com.alientechsoftware.notecraft.ui.DEFAULT_FONT) null else name) }
                    close()
                }
            }
        }
        PopoverButton(
            PopoverKind.FontSize, popover, setPopover, NoteIcons.Page, "${span?.size ?: 11}",
            enabled = on, keepKeyboard = true, title = stringResource(R.string.font_size), width = 220.dp,
        ) { close ->
            val current = span?.size ?: 11
            for (size in FONT_SIZES) {
                PanelRow("$size", selected = size == current) {
                    change { it.copy(size = if (size == 11) null else size) }
                    close()
                }
            }
        }
        for ((mark, icon, labelRes) in listOf(
            Triple(SpanEdit.Mark.Bold, NoteIcons.Bold, R.string.bold),
            Triple(SpanEdit.Mark.Italic, NoteIcons.Italic, R.string.italic),
            Triple(SpanEdit.Mark.Underline, NoteIcons.Underline, R.string.underline),
            Triple(SpanEdit.Mark.Strike, NoteIcons.Strike, R.string.strikethrough),
        )) {
            val label = stringResource(labelRes)
            SubBarButton(icon, label, active = on && ed.markActive(mark), enabled = on) {
                ed.toggleMark(mark)
                vm.edited()
            }
        }
        PopoverButton(
            PopoverKind.TextColor, popover, setPopover, NoteIcons.FontColor, stringResource(R.string.font_color),
            enabled = on, keepKeyboard = true, title = stringResource(R.string.font_color), width = 300.dp,
        ) { close ->
            TabletSwatches(TEXT_COLOURS, selected = span?.colour, columns = 5, lighten = c.dark) { hex ->
                change { it.copy(colour = hex) }
                close()
            }
            PanelRow(stringResource(R.string.automatic)) {
                change { it.copy(colour = null) }
                close()
            }
        }
        PopoverButton(
            PopoverKind.Highlight, popover, setPopover, NoteIcons.Highlighter, stringResource(R.string.highlight),
            enabled = on, keepKeyboard = true, title = stringResource(R.string.highlight), width = 300.dp,
        ) { close ->
            TabletSwatches(HIGHLIGHTS, selected = span?.highlight, columns = 5) { hex ->
                change { it.copy(highlight = hex) }
                close()
            }
            PanelRow(stringResource(R.string.no_color)) {
                change { it.copy(highlight = null) }
                close()
            }
        }
        PopoverButton(
            PopoverKind.Paragraph, popover, setPopover, NoteIcons.Bullets, stringResource(R.string.lists),
            enabled = on, keepKeyboard = true, title = stringResource(R.string.paragraph), width = 280.dp,
        ) { close ->
            GlyphRow(NoteIcons.Bullets, stringResource(R.string.bullets), enabled = lines) {
                ed.toggleList(ordered = false, task = false); vm.edited(); close()
            }
            GlyphRow(NoteIcons.Numbers, stringResource(R.string.numbering), enabled = lines) {
                ed.toggleList(ordered = true, task = false); vm.edited(); close()
            }
            GlyphRow(NoteIcons.Task, stringResource(R.string.to_do), enabled = lines) {
                ed.toggleList(ordered = false, task = true); vm.edited(); close()
            }
            GlyphRow(NoteIcons.Outdent, stringResource(R.string.indent_decrease), enabled = lines) {
                ed.indent(-1); vm.edited(); close()
            }
            GlyphRow(NoteIcons.Indent, stringResource(R.string.indent_increase), enabled = lines) {
                ed.indent(1); vm.edited(); close()
            }
            GlyphRow(NoteIcons.AlignLeft, stringResource(R.string.align_left), active = ed.alignOfFocused() == "left", enabled = on) {
                ed.setAlign("left"); vm.edited(); close()
            }
            GlyphRow(NoteIcons.AlignCenter, stringResource(R.string.align_center), active = ed.alignOfFocused() == "center", enabled = on) {
                ed.setAlign("center"); vm.edited(); close()
            }
            GlyphRow(NoteIcons.AlignRight, stringResource(R.string.align_right), active = ed.alignOfFocused() == "right", enabled = on) {
                ed.setAlign("right"); vm.edited(); close()
            }
        }
        PopoverButton(
            PopoverKind.Styles, popover, setPopover, NoteIcons.Styles, stringResource(R.string.styles),
            enabled = lines, keepKeyboard = true, title = stringResource(R.string.styles), width = 300.dp,
        ) { close ->
            val current = ed.blockStyleOfFocused()
            Column(Modifier.heightIn(max = 320.dp).verticalScroll(rememberScrollState())) {
                for (id in HOME_STYLES) {
                    val on = id == current
                    Box(
                        Modifier.fillMaxWidth().heightIn(min = 48.dp)
                            .background(if (on) c.widePillActive else Color.Transparent, RoundedCornerShape(10.dp))
                            .clickable(role = Role.Button) { ed.setBlockStyle(id); vm.edited(); close() }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) { StyleSample(id, styleLabel(id)) }
                }
            }
        }
    }
}

/** Insert tab: media, audio, file, to-do, tags, link, table and the link/template/models panel. */
@Composable
fun InsertTab(
    vm: AppViewModel,
    ed: PageEditor,
    popover: PopoverKind?,
    setPopover: (PopoverKind?) -> Unit,
    onCloseTab: () -> Unit,
    recording: Boolean,
    onPicture: () -> Unit,
    onAudio: () -> Unit,
    onFile: () -> Unit,
    onLink: () -> Unit,
    onPageLink: () -> Unit,
    onTemplate: () -> Unit,
) {
    val c = LocalChrome.current
    ed.revision
    ed.cellSelection
    val on = ed.caretIn && ed.editable
    val inCell = ed.editable && ed.tableCell?.let { (i, _, _) -> ed.blocks.getOrNull(i)?.kind == "table" } == true
    TabSubBar(onCloseTab) {
        SubBarButton(NoteIcons.Camera, stringResource(R.string.pictures), enabled = ed.editable, onClick = onPicture)
        SubBarButton(NoteIcons.Mic, stringResource(R.string.audio), active = recording, enabled = ed.editable, onClick = onAudio)
        SubBarButton(NoteIcons.Attach, stringResource(R.string.file), enabled = ed.editable, onClick = onFile)
        SubBarButton(NoteIcons.Task, stringResource(R.string.to_do), active = false, enabled = on) {
            ed.toggleList(ordered = false, task = true); vm.edited()
        }
        PopoverButton(
            PopoverKind.Tags, popover, setPopover, NoteIcons.Tag, stringResource(R.string.tags),
            enabled = on, keepKeyboard = true, title = stringResource(R.string.tags), width = 300.dp,
        ) { close ->
            Row(
                Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable(role = Role.Button) {
                    ed.toggleList(ordered = false, task = true); vm.edited(); close()
                },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.width(28.dp), contentAlignment = Alignment.Center) { Icon(OrigIcons.Todo, contentDescription = null, tint = c.accent, modifier = Modifier.size(20.dp)) }
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.to_do), color = c.wideBarText, fontSize = 14.sp)
            }
            for ((id, label) in PageEditor.TAGS) {
                val (_, colour) = tagLook(id)
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable(role = Role.Button) {
                        ed.toggleTag(id); vm.edited(); close()
                    },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.width(28.dp), contentAlignment = Alignment.Center) { Icon(tagIcon(id), contentDescription = null, tint = colour, modifier = Modifier.size(20.dp)) }
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(label), color = c.wideBarText, fontSize = 14.sp)
                }
            }
        }
        SubBarButton(NoteIcons.Link, stringResource(R.string.link), enabled = on, onClick = onLink)
        if (inCell) {
            PopoverButton(
                PopoverKind.Table, popover, setPopover, NoteIcons.Table, stringResource(R.string.table),
                enabled = true, keepKeyboard = true, title = stringResource(R.string.table), width = 300.dp,
            ) { close -> TableMenu(vm, ed, close) }
        } else {
            SubBarButton(NoteIcons.Table, stringResource(R.string.table), enabled = ed.editable) {
                ed.insertTable(); vm.edited()
            }
        }
        PopoverButton(
            PopoverKind.LinkModels, popover, setPopover, NoteIcons.Book, stringResource(R.string.link_and_models),
            enabled = ed.editable, keepKeyboard = false, title = stringResource(R.string.link_and_models), width = 320.dp,
        ) { close ->
            PanelRow(stringResource(R.string.link), leading = { Icon(NoteIcons.Link, contentDescription = null, tint = c.wideBarText, modifier = Modifier.size(20.dp)) }) { close(); onLink() }
            PanelRow(stringResource(R.string.page_link), leading = { Icon(NoteIcons.Page, contentDescription = null, tint = c.wideBarText, modifier = Modifier.size(20.dp)) }) { close(); onPageLink() }
            PanelRow(stringResource(R.string.insert_template), leading = { Icon(NoteIcons.Page, contentDescription = null, tint = c.wideBarText, modifier = Modifier.size(20.dp)) }) { close(); onTemplate() }
        }
    }
}

/** View tab: paper, page colour and focus. */
@Composable
fun ViewTab(
    vm: AppViewModel,
    ed: PageEditor,
    popover: PopoverKind?,
    setPopover: (PopoverKind?) -> Unit,
    onCloseTab: () -> Unit,
    onFocusMode: () -> Unit,
) {
    val c = LocalChrome.current
    TabSubBar(onCloseTab) {
        PopoverButton(
            PopoverKind.PaperLines, popover, setPopover, NoteIcons.Paper, stringResource(R.string.paper),
            enabled = true, title = stringResource(R.string.paper), width = 320.dp,
        ) { close ->
            for ((id, labelRes) in listOf(
                "none" to R.string.paper_none,
                "college" to R.string.paper_ruled,
                "grid-medium" to R.string.paper_grid,
            )) {
                PanelRow(stringResource(labelRes), selected = ed.paper == id) { vm.setLook(paper = id); close() }
            }
        }
        PopoverButton(
            PopoverKind.PageColor, popover, setPopover, NoteIcons.PageColor, stringResource(R.string.page_color),
            enabled = true, title = stringResource(R.string.page_color), width = 280.dp,
        ) { close ->
            PanelRow(stringResource(R.string.no_color), selected = ed.pageColor == null, leading = {
                Box(Modifier.size(18.dp).background(c.page, CircleShape).border(1.dp, c.wideBarBorder, CircleShape))
            }) { vm.setLook(color = "none"); close() }
            for (row in NoteColors.names.chunked(5)) {
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    for (name in row) {
                        val on = ed.pageColor == name
                        val label = stringResource(noteColourLabelRes(name))
                        val tint = NoteColors.pageTint(name, c.dark, c.page).let {
                            if (c.dark) it else androidx.compose.ui.graphics.lerp(it, NoteColors.of(name, 0, false), 0.25f)
                        }
                        Box(
                            Modifier.size(44.dp).clickable(role = Role.RadioButton, onClickLabel = label) { vm.setLook(color = name); close() }
                                .semantics { contentDescription = label; selected = on },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (on) Box(Modifier.size(31.dp).border(1.5.dp, c.wideBarText, CircleShape))
                            Box(Modifier.size(24.dp).background(tint, CircleShape).border(1.dp, c.wideBarBorder, CircleShape))
                        }
                    }
                }
            }
        }
        SubBarButton(NoteIcons.Focus, stringResource(R.string.focus_mode)) { onFocusMode() }
    }
}
