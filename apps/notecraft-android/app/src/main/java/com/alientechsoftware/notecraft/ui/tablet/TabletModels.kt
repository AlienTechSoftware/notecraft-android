package com.alientechsoftware.notecraft.ui.tablet

import androidx.compose.ui.graphics.Color

/** The seven top tabs, kept as stable keys: UI text is never a state identifier. */
enum class TabKey { File, Home, Insert, Draw, History, Review, View }

/** What a touch on the page does right now. */
enum class EditorMode { Text, Ink, Link, Selection }

/** A notebook, section group or section row in the left column of the two-column sidebar. */
data class SidebarSection(
    val id: String,
    val title: String,
    val color: Color,
    val isGroup: Boolean = false,
    val depth: Int = 0,
    val isNotebook: Boolean = false,
    val hasChildren: Boolean = false,
    val expanded: Boolean = true,
)

/** A page row in the right column of the two-column sidebar. */
data class SidebarPageItem(
    val path: String,
    val title: String,
    val depth: Int = 0,
)

/** The single open popover. There is at most one at a time. */
sealed interface PopoverKind {
    data class InkColor(val slot: Int) : PopoverKind
    data object Shapes : PopoverKind
    data object Font : PopoverKind
    data object FontSize : PopoverKind
    data object TextColor : PopoverKind
    data object Highlight : PopoverKind
    data object Styles : PopoverKind
    data object Paragraph : PopoverKind
    data object Table : PopoverKind
    data object Tags : PopoverKind
    data object LinkModels : PopoverKind
    data object PageOptions : PopoverKind
    data object NotebookMenu : PopoverKind
    data object LocalDictation : PopoverKind
    data object Versions : PopoverKind
    data object Authors : PopoverKind
    data object Recycle : PopoverKind
    data object Backups : PopoverKind
    data object PaperLines : PopoverKind
    data object PageColor : PopoverKind
    data object More : PopoverKind
}

/** What the Back button did, for the shell to apply side effects to the editor/page. */
enum class BackAction { ClosePopover, ExitFocus, ClearSelection, CloseFind, CloseTab, CloseDrawer, ResetMode, Delegate }

/** All transient shell state that the Back cascade consults. */
data class TabletUiState(
    val activeTab: TabKey? = null,
    val popover: PopoverKind? = null,
    val focusMode: Boolean = false,
    val hasInkSelection: Boolean = false,
    val linkBarOpen: Boolean = false,
    val pictureBarOpen: Boolean = false,
    val findOpen: Boolean = false,
    val drawerOverlayOpen: Boolean = false,
    val mode: EditorMode = EditorMode.Text,
    val drawerExpanded: Boolean = true,
)

data class BackResult(val state: TabletUiState, val action: BackAction)

/**
 * The one ordered Back chain for the tablet shell: popover, focus mode, selection bars, Find on
 * Page, the active tab's sub-bar, the drawer overlay, the drawing/link mode, then the app's
 * own Back. Pure so the order is tested without Compose.
 */
fun reduceBack(state: TabletUiState): BackResult = when {
    state.popover != null -> BackResult(state.copy(popover = null), BackAction.ClosePopover)
    state.focusMode -> BackResult(state.copy(focusMode = false), BackAction.ExitFocus)
    state.hasInkSelection || state.linkBarOpen || state.pictureBarOpen ->
        BackResult(state.copy(hasInkSelection = false, linkBarOpen = false, pictureBarOpen = false), BackAction.ClearSelection)
    state.findOpen -> BackResult(state.copy(findOpen = false), BackAction.CloseFind)
    state.activeTab != null -> BackResult(state.copy(activeTab = null, popover = null), BackAction.CloseTab)
    state.drawerOverlayOpen -> BackResult(state.copy(drawerOverlayOpen = false), BackAction.CloseDrawer)
    state.mode != EditorMode.Text -> BackResult(state.copy(mode = EditorMode.Text), BackAction.ResetMode)
    else -> BackResult(state, BackAction.Delegate)
}

/** Tapping a tab selects it and opens its sub-bar; tapping the active tab again closes it. */
fun selectTab(state: TabletUiState, tab: TabKey): TabletUiState {
    val next = if (state.activeTab == tab) null else tab
    return state.copy(activeTab = next, popover = null)
}

/** Opening any popover replaces the previous one; null closes it. */
fun openPopover(state: TabletUiState, popover: PopoverKind?): TabletUiState = state.copy(popover = popover)

/**
 * The undo stack in use: ink whenever a drawing tool (pen, eraser, lasso, shapes) is active,
 * regardless of which tab is open; page-text undo otherwise. With the floating pen dock a pen
 * can stay active while another tab is shown.
 */
fun usesInkUndo(drawTool: Int?, mode: EditorMode): Boolean = drawTool != null || mode == EditorMode.Ink
