package com.alientechsoftware.notecraft.ui.tablet

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alientechsoftware.notecraft.R
import com.alientechsoftware.notecraft.ui.LocalChrome
import com.alientechsoftware.notecraft.ui.NoteIcons
import kotlin.math.roundToInt

/** The width of the expanded two-column sidebar: 210 sections + 1 divider + 245 pages. */
val SIDEBAR_WIDTH = 456.dp
val SIDEBAR_SECTIONS_WIDTH = 210.dp
val SIDEBAR_PAGES_WIDTH = 245.dp

/**
 * The two-column sidebar: sections on the left (210 dp) and the selected section's pages on
 * the right (245 dp), flat against the canvas edge. Rows can be reordered by holding and
 * dragging their grip.
 */
@Composable
fun NotebookTwoColumnSidebar(
    notebookTitle: String,
    sections: List<SidebarSection>,
    pages: List<SidebarPageItem>,
    selectedSectionId: String?,
    selectedPagePath: String?,
    darkTheme: Boolean = false,
    onClose: () -> Unit = {},
    onNotebookClick: () -> Unit,
    onSectionClick: (String) -> Unit,
    onPageClick: (String) -> Unit,
    onAddPage: () -> Unit,
    onAddSection: () -> Unit,
    onAddNotebook: () -> Unit,
    onPageOptions: () -> Unit,
    onReorder: (Int, Int, Boolean) -> Unit,
    notebookMenuExpanded: Boolean = false,
    onNotebookMenuDismiss: () -> Unit = {},
    notebookMenuContent: (@Composable ColumnScope.(close: () -> Unit) -> Unit)? = null,
    optionsExpanded: Boolean = false,
    onOptionsDismiss: () -> Unit = {},
    optionsContent: (@Composable ColumnScope.(close: () -> Unit) -> Unit)? = null,
    sectionsWidth: Dp = SIDEBAR_SECTIONS_WIDTH,
    pagesWidth: Dp = SIDEBAR_PAGES_WIDTH,
    onResizeSections: ((Float) -> Unit)? = null,
    onResizeTotal: ((Float) -> Unit)? = null,
    onSectionLongClick: ((String) -> Unit)? = null,
    onPageLongClick: ((String) -> Unit)? = null,
    showCollapse: Boolean = true,
    onToggleExpand: ((String) -> Unit)? = null,
    addPageEnabled: Boolean = true,
) {
    val c = chromeFor(darkTheme)
    val totalWidth = sectionsWidth + 1.dp + pagesWidth
    val resizeSectionsLabel = stringResource(R.string.resize_sections)
    val resizeSidebarLabel = stringResource(R.string.resize_sidebar)
    Box(Modifier.width(totalWidth).fillMaxHeight().background(c.sideSecBg)) {
    Row(Modifier.fillMaxSize().background(c.sideSecBg)) {
        Column(Modifier.width(sectionsWidth).fillMaxHeight().background(c.sideSecBg)) {
            // Header: collapse chevron, notebook badge and name.
            Box(Modifier.fillMaxWidth()) {
                Row(
                    Modifier.fillMaxWidth().height(54.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (showCollapse) {
                        Box(
                            Modifier.width(48.dp).fillMaxHeight().clickable(role = Role.Button, onClickLabel = stringResource(R.string.collapse_sidebar), onClick = onClose),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(NoteIcons.Up, contentDescription = stringResource(R.string.collapse_sidebar), tint = c.wideBarText, modifier = Modifier.size(20.dp))
                        }
                    } else {
                        Spacer(Modifier.width(16.dp))
                    }
                    Row(
                        Modifier.weight(1f).fillMaxHeight().clickable(role = Role.Button, onClick = onNotebookClick).padding(start = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            stringResource(R.string.options_notebooks).uppercase(),
                            color = c.wideBarText,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                if (notebookMenuContent != null) {
                    TabletPopover(
                        expanded = notebookMenuExpanded,
                        onDismiss = onNotebookMenuDismiss,
                        title = notebookTitle.ifBlank { stringResource(R.string.notebook) },
                        width = 290.dp,
                    ) { close -> notebookMenuContent(close) }
                }
            }
            LazyColumn(Modifier.weight(1f)) {
                itemsIndexed(sections, key = { _, s -> s.id }) { index, section ->
                    SectionRow(
                        section = section,
                        selected = !section.isNotebook && section.id == selectedSectionId,
                        index = index,
                        onClick = { onSectionClick(section.id) },
                        onLongClick = onSectionLongClick?.let { { it(section.id) } },
                        onReorder = onReorder,
                        onToggleExpand = if (section.hasChildren) onToggleExpand?.let { toggle -> { toggle(section.id) } } else null,
                    )
                }
            }
            AddRow(
                label = stringResource(R.string.new_section_label),
                enabled = notebookTitle.isNotBlank(),
                onClick = onAddSection,
            )
            Spacer(Modifier.height(12.dp))
            AddRow(
                label = stringResource(R.string.new_notebook_label),
                enabled = true,
                onClick = onAddNotebook,
                modifier = Modifier.padding(bottom = 18.dp),
            )
        }
        Box(Modifier.width(1.dp).fillMaxHeight().background(c.sideBorder))
        Column(Modifier.width(pagesWidth).fillMaxHeight().background(c.sidePgBg)) {
            Row(Modifier.fillMaxWidth().height(54.dp), verticalAlignment = Alignment.CenterVertically) {
                Row(
                    Modifier.weight(1f).fillMaxHeight().clickable(enabled = addPageEnabled, role = Role.Button, onClickLabel = stringResource(R.string.add_page), onClick = onAddPage).padding(start = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PageAddIcon(if (addPageEnabled) c.pageAddBlue else c.wideBarDisabled)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        stringResource(R.string.add_page),
                        color = if (addPageEnabled) c.wideBarText else c.wideBarDisabled,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                    )
                }
                Box {
                    Box(
                        Modifier.size(48.dp).clickable(role = Role.Button, onClickLabel = stringResource(R.string.page_options), onClick = onPageOptions),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(NoteIcons.Menu, contentDescription = stringResource(R.string.page_options), tint = c.sideSort, modifier = Modifier.size(21.dp))
                    }
                    if (optionsContent != null) {
                        TabletPopover(
                            expanded = optionsExpanded,
                            onDismiss = onOptionsDismiss,
                            title = stringResource(R.string.page_options),
                            width = 300.dp,
                        ) { close -> optionsContent(close) }
                    }
                }
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(c.sideBorder))
            LazyColumn(Modifier.weight(1f), contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 16.dp)) {
                itemsIndexed(pages, key = { _, p -> p.path }) { index, page ->
                    PageRow(
                        page = page,
                        selected = page.path == selectedPagePath,
                        index = index,
                        onClick = { onPageClick(page.path) },
                        onLongClick = onPageLongClick?.let { { it(page.path) } },
                        onReorder = onReorder,
                    )
                }
            }
        }
    }
    if (onResizeSections != null) {
        VerticalDragHandle(
            label = resizeSectionsLabel,
            line = false,
            modifier = Modifier.align(Alignment.CenterStart).offset(x = sectionsWidth - 4.dp),
            onDrag = onResizeSections,
        )
    }
    if (onResizeTotal != null) {
        VerticalDragHandle(
            label = resizeSidebarLabel,
            line = false,
            modifier = Modifier.align(Alignment.CenterEnd),
            onDrag = onResizeTotal,
        )
    }
    }
}

@Composable
internal fun GripDots(colour: Color, modifier: Modifier = Modifier) {
    Canvas(modifier.size(width = 10.dp, height = 18.dp)) {
        val r = 1.05.dp.toPx()
        val xs = floatArrayOf(size.width * 0.25f, size.width * 0.75f)
        val ys = floatArrayOf(size.height * 0.2f, size.height * 0.5f, size.height * 0.8f)
        for (y in ys) for (x in xs) drawCircle(colour, r, Offset(x, y))
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SectionRow(
    section: SidebarSection,
    selected: Boolean,
    index: Int,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)?,
    onReorder: (Int, Int, Boolean) -> Unit,
    onToggleExpand: (() -> Unit)?,
) {
    val c = LocalChrome.current
    val density = LocalDensity.current
    val rowPx = with(density) { 44.dp.toPx() }
    val ltr = LocalLayoutDirection.current == LayoutDirection.Ltr
    val indent = (section.depth * 12).coerceAtMost(36).dp
    var acc by remember(section.id) { mutableFloatStateOf(0f) }
    var target by remember(section.id) { mutableIntStateOf(index) }
    Row(
        Modifier.fillMaxWidth().height(44.dp).padding(start = 8.dp + indent, end = 8.dp)
            .then(if (selected) Modifier.background(c.sideSelBg, RoundedCornerShape(8.dp)) else Modifier)
            .combinedClickable(
                role = if (section.isNotebook) Role.Button else Role.Tab,
                onClickLabel = section.title,
                onClick = onClick,
                onLongClick = onLongClick,
            )
            .semantics { this.selected = selected; contentDescription = section.title },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (!section.isNotebook) {
            Box(
                Modifier.width(24.dp).fillMaxHeight().pointerInput(section.id, index, rowPx) {
                    detectDragGesturesAfterLongPress(
                        onDragStart = { acc = 0f; target = index },
                        onDrag = { change, drag ->
                            change.consume()
                            acc += drag.y
                            target = (index + (acc / rowPx).roundToInt()).coerceAtLeast(0)
                        },
                        onDragEnd = { if (target != index) onReorder(index, target, false) },
                        onDragCancel = { acc = 0f; target = index },
                    )
                },
                contentAlignment = Alignment.Center,
            ) {
                GripDots(c.sideGrip)
            }
        }
        if (section.hasChildren) {
            val toggleLabel = stringResource(
                if (section.expanded) R.string.collapse_navigation else R.string.expand_navigation,
                section.title,
            )
            val rotation = if (section.expanded) 0f else if (ltr) -90f else 90f
            Box(
                Modifier.size(24.dp)
                    .then(
                        if (onToggleExpand != null) {
                            Modifier.clickable(role = Role.Button, onClickLabel = toggleLabel, onClick = onToggleExpand)
                                .semantics { contentDescription = toggleLabel }
                        } else {
                            Modifier
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    NoteIcons.Caret,
                    contentDescription = null,
                    tint = c.wideBarMuted,
                    modifier = Modifier.size(16.dp).rotate(rotation),
                )
            }
        }
        if (section.isNotebook) {
            Icon(NoteIcons.Book, contentDescription = null, tint = section.color, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        } else {
            Box(Modifier.width(4.dp).height(20.dp).background(section.color, RoundedCornerShape(2.dp)))
            Spacer(Modifier.width(8.dp))
            if (section.isGroup) {
                Icon(NoteIcons.Folder, contentDescription = stringResource(R.string.section_group), tint = section.color, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(6.dp))
            }
        }
        Text(
            section.title,
            color = c.wideBarText,
            fontSize = 13.5.sp,
            fontWeight = if (selected || section.isNotebook) FontWeight.Medium else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PageRow(
    page: SidebarPageItem,
    selected: Boolean,
    index: Int,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)?,
    onReorder: (Int, Int, Boolean) -> Unit,
) {
    val c = LocalChrome.current
    val density = LocalDensity.current
    val rowPx = with(density) { (if (selected) 56 else 54).dp.toPx() }
    val height = if (selected) 56.dp else 54.dp
    var acc by remember(page.path) { mutableFloatStateOf(0f) }
    var target by remember(page.path) { mutableIntStateOf(index) }
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 2.dp).height(height)
            .then(if (selected) Modifier.background(c.sideSelBg, RoundedCornerShape(8.dp)) else Modifier)
            .combinedClickable(role = Role.Button, onClickLabel = page.title, onClick = onClick, onLongClick = onLongClick)
            .semantics { this.selected = selected; contentDescription = page.title },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.width(30.dp).fillMaxHeight().padding(start = (page.depth * 10).coerceAtMost(20).dp)
                .pointerInput(page.path, index, rowPx) {
                    detectDragGesturesAfterLongPress(
                        onDragStart = { acc = 0f; target = index },
                        onDrag = { change, drag ->
                            change.consume()
                            acc += drag.y
                            target = (index + (acc / rowPx).roundToInt()).coerceAtLeast(0)
                        },
                        onDragEnd = {
                            if (target != index) onReorder(index, target, true)
                        },
                        onDragCancel = { acc = 0f; target = index },
                    )
                },
            contentAlignment = Alignment.Center,
        ) {
            GripDots(c.sideGrip)
        }
        Column(Modifier.weight(1f).padding(end = 10.dp)) {
            Text(
                page.title,
                color = c.wideBarText,
                fontSize = 13.5.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun PageAddIcon(colour: Color) {
    Box(Modifier.size(20.dp), contentAlignment = Alignment.Center) {
        Icon(NoteIcons.Page, contentDescription = null, tint = colour, modifier = Modifier.size(19.dp))
        Box(Modifier.align(Alignment.BottomEnd).size(10.dp).background(Color.Transparent), contentAlignment = Alignment.Center) {
            Icon(NoteIcons.Plus, contentDescription = null, tint = colour, modifier = Modifier.size(10.dp))
        }
    }
}

@Composable
private fun AddRow(label: String, enabled: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val c = LocalChrome.current
    Row(
        modifier.fillMaxWidth().heightIn(min = 48.dp)
            .clickable(enabled = enabled, role = Role.Button, onClickLabel = label, onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(NoteIcons.Plus, contentDescription = null, tint = if (enabled) c.sidePlus else c.wideBarDisabled, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        Text(label, color = if (enabled) c.sidePlus else c.wideBarDisabled, fontSize = 13.5.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** Maps a dragged index to the clamped drop index in a list of [count] items. */
fun clampedReorderTarget(from: Int, to: Int, count: Int): Int = to.coerceIn(0, (count - 1).coerceAtLeast(0)).let { if (from !in 0 until count) from else it }

/** Width of a sidebar edge's drag hit area; the visible line is still a hairline. */
private val SIDEBAR_HANDLE_WIDTH = 9.dp

/**
 * A vertical hairline with a wider drag target that reports horizontal drag deltas in dp.
 * Used on the tablet sidebar's section split and outer edge.
 */
@Composable
private fun VerticalDragHandle(
    label: String,
    modifier: Modifier = Modifier,
    line: Boolean = true,
    onDrag: (Float) -> Unit,
) {
    val c = LocalChrome.current
    val density = LocalDensity.current
    val drag by rememberUpdatedState(onDrag)
    var dragging by remember { mutableStateOf(false) }
    val gripColour by androidx.compose.animation.animateColorAsState(if (dragging) c.accent else c.sideGrip, label = "resizeGripColour")
    val gripWidth by androidx.compose.animation.core.animateDpAsState(if (dragging) 5.dp else 3.dp, label = "resizeGripWidth")
    val gripHeight by androidx.compose.animation.core.animateDpAsState(if (dragging) 56.dp else 32.dp, label = "resizeGripHeight")
    Box(
        modifier.width(SIDEBAR_HANDLE_WIDTH).fillMaxHeight()
            .pointerInput(density) {
                detectHorizontalDragGestures(
                    onDragStart = { dragging = true },
                    onDragEnd = { dragging = false },
                    onDragCancel = { dragging = false },
                ) { change, dragAmount ->
                    change.consume()
                    drag(dragAmount / density.density)
                }
            }
            .semantics { contentDescription = label; role = Role.Button },
        contentAlignment = Alignment.Center,
    ) {
        if (line) Box(Modifier.width(1.dp).fillMaxHeight().background(c.divider))
        Box(
            Modifier.width(gripWidth).height(gripHeight)
                .background(if (dragging) gripColour else gripColour.copy(alpha = 0.55f), RoundedCornerShape(50)),
        )
    }
}

/**
 * The sibling to place [moved] before when dropped on [droppedOn], working from flattened
 * sidebar rows. Drops on the item's own descendants or on an ancestor do nothing; a drop on a
 * descendant of another sibling resolves to that sibling's row. Null means no reorder.
 */
internal fun siblingDropBefore(
    moved: String,
    droppedOn: String,
    siblings: List<String>,
    parentOf: (String) -> String?,
): String? {
    if (moved == droppedOn || moved !in siblings) return null
    val parent = parentOf(moved)
    var anchor: String? = droppedOn
    val seen = HashSet<String>()
    while (anchor != null && parentOf(anchor) != parent && seen.add(anchor)) anchor = parentOf(anchor)
    if (anchor == null || anchor == moved) return null
    val from = siblings.indexOf(moved)
    val to = siblings.indexOf(anchor)
    if (to < 0 || to == from) return null
    return if (to < from) anchor else siblings.getOrNull(to + 1).orEmpty()
}

/** Moves a sidebar row to the sibling drop position [droppedOn], keeping it in its own parent. */
internal fun moveSidebarRow(vm: com.alientechsoftware.notecraft.ui.AppViewModel, path: String, droppedOn: String, isPage: Boolean): Boolean {
    val parent = vm.parentOf(path)?.path ?: return false
    val siblings = vm.node(parent)?.children.orEmpty()
        .filter { if (isPage) it.isPage else it.isSection || it.isGroup }
        .map { it.path }
    val before = siblingDropBefore(path, droppedOn, siblings) { vm.parentOf(it)?.path } ?: return false
    vm.place(path, parent, before)
    return true
}
