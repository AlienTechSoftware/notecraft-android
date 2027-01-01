package com.alientechsoftware.notecraft.ui.tablet

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alientechsoftware.notecraft.R
import com.alientechsoftware.notecraft.engine.TreeNode
import com.alientechsoftware.notecraft.ui.AppViewModel
import com.alientechsoftware.notecraft.ui.ERASER
import com.alientechsoftware.notecraft.ui.InkLayer
import com.alientechsoftware.notecraft.ui.LASSO
import com.alientechsoftware.notecraft.ui.LocalChrome
import com.alientechsoftware.notecraft.ui.NoteColors
import com.alientechsoftware.notecraft.ui.NoteIcons
import com.alientechsoftware.notecraft.ui.PageEditor
import com.alientechsoftware.notecraft.ui.Screen
import com.alientechsoftware.notecraft.ui.pinToHome
import com.alientechsoftware.notecraft.ui.windowWidthDp

internal sealed interface ShellDialog {
    data object NewNotebook : ShellDialog
    data object NewSection : ShellDialog
    data object NewGroup : ShellDialog
    data object MoreNotebooks : ShellDialog
    data class RenameNode(val node: TreeNode) : ShellDialog
    data class ColourNode(val node: TreeNode) : ShellDialog
    data class CopyMoveNode(val node: TreeNode) : ShellDialog
    data class DeleteNode(val node: TreeNode) : ShellDialog
    data class CloseNotebook(val node: TreeNode) : ShellDialog
}

internal enum class ExtraDialog { PageLink, Template }

/**
 * The Medium+ shell over the page's editable canvas: 48 dp top chrome, 456 dp two-column
 * sidebar (or 64 dp rail and overlay), floating pen dock / compact tab sub-bars, footer paper
 * and zoom pills, and one ordered Back cascade. The page itself stays the existing
 * PageCanvas/PageEditor content passed in [pageContent].
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun TabletPageShell(
    vm: AppViewModel,
    ed: PageEditor,
    drawTool: Int?,
    onDrawTool: (Int?) -> Unit,
    zoom: Float,
    onZoom: (Float) -> Unit,
    canUndo: Boolean,
    canRedo: Boolean,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    recording: Boolean,
    onPicture: () -> Unit,
    onAudio: () -> Unit,
    onFile: () -> Unit,
    onLink: () -> Unit,
    onVoice: () -> Unit,
    onOrganize: () -> Unit,
    onSend: () -> Unit,
    onDeletePage: () -> Unit,
    pageContent: @Composable () -> Unit,
    findBar: @Composable () -> Unit,
    recordingBar: @Composable () -> Unit,
) {
    val c = LocalChrome.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val focus = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val widthDp = windowWidthDp()
    val screenDensity = LocalDensity.current.density
    val wideWindow = widthDp >= 1000

    var activeTab by rememberSaveable { mutableStateOf<TabKey?>(null) }
    var popover by remember { mutableStateOf<PopoverKind?>(null) }
    var focusMode by rememberSaveable { mutableStateOf(false) }
    var drawerExpanded by rememberSaveable { mutableStateOf(wideWindow) }
    var drawerOverlay by rememberSaveable { mutableStateOf(false) }
    var dockCollapsed by rememberSaveable { mutableStateOf(false) }
    var lastPreset by rememberSaveable { mutableIntStateOf(0) }
    var dialog by remember { mutableStateOf<ShellDialog?>(null) }
    var extraDialog by remember { mutableStateOf<ExtraDialog?>(null) }
    var recentOpen by rememberSaveable { mutableStateOf(false) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }

    LaunchedEffect(ed.doc.path) {
        popover = null
        drawerOverlay = false
    }

    val showPinnedSidebar = wideWindow && drawerExpanded && !focusMode
    val layer = ed.ink
    val chosenInk = layer != null && layer.chosen.isNotEmpty()
    val mode = when {
        drawTool == LASSO -> EditorMode.Selection
        drawTool != null -> EditorMode.Ink
        ed.linkBar != null -> EditorMode.Link
        else -> EditorMode.Text
    }
    val uiState = TabletUiState(
        activeTab = activeTab,
        popover = popover,
        focusMode = focusMode,
        hasInkSelection = chosenInk,
        linkBarOpen = ed.linkBar != null,
        pictureBarOpen = ed.pictureBar != null,
        findOpen = ed.find != null,
        drawerOverlayOpen = drawerOverlay,
        mode = mode,
        drawerExpanded = drawerExpanded,
    )
    val back = reduceBack(uiState)
    BackHandler(enabled = back.action != BackAction.Delegate) {
        when (back.action) {
            BackAction.ClosePopover -> popover = null
            BackAction.ExitFocus -> focusMode = false
            BackAction.ClearSelection -> {
                ed.ink?.clearChosen()
                ed.pictureBar = null
                ed.linkBar?.let { bar ->
                    val run = bar.run
                    bar.select(androidx.compose.ui.text.TextRange(run.end))
                }
                ed.linkBar = null
            }
            BackAction.CloseFind -> ed.find = null
            BackAction.CloseTab -> { activeTab = null; popover = null }
            BackAction.CloseDrawer -> drawerOverlay = false
            BackAction.ResetMode -> { onDrawTool(null); ed.ink?.clearChosen() }
            BackAction.Delegate -> vm.back()
        }
    }

    fun selectTab(tab: TabKey) {
        val next = selectTab(uiState.copy(activeTab = activeTab, popover = popover), tab)
        activeTab = next.activeTab
        popover = next.popover
        // A ribbon tab takes over the bar above the page; Draw keeps the pen dock and the
        // current drawing tool, while the other tabs put the pen down.
        if (next.activeTab != null && next.activeTab != TabKey.Draw) onDrawTool(null)
    }
    fun openPopover(kind: PopoverKind?) { popover = kind }
    fun hideKeyboardForInk() {
        focus.clearFocus()
        runCatching { keyboard?.hide() }
    }
    val closeTab = {
        activeTab = null
        popover = null
    }
    val onFind = {
        onDrawTool(null)
        ed.findAt = 0
        ed.find = ""
        popover = null
    }

    Box(Modifier.fillMaxSize().background(c.wideCanvas)) {
        Column(Modifier.fillMaxSize()) {
            if (!focusMode) {
                TabletTopChrome(
                    activeTab = activeTab,
                    darkTheme = c.dark,
                    onSelectTab = { selectTab(it) },
                    onUndo = onUndo,
                    onRedo = onRedo,
                    onSearch = { vm.open(Screen.Search) },
                    onShare = onSend,
                    onFocus = { focusMode = true; popover = null },
                    onMore = { openPopover(if (popover == PopoverKind.More) null else PopoverKind.More) },
                    notebook = vm.notebookOf(ed.doc.path)?.title.orEmpty(),
                    section = if (vm.fromRecent) stringResource(R.string.recent_pages) else vm.sectionOf(ed.doc.path)?.title.orEmpty(),
                    canUndo = canUndo,
                    canRedo = canRedo,
                    onToggleSidebar = {
                        // The hamburger always opens the notebooks/sections/pages beside the
                        // note: pinned on wide tablets, an overlay drawer on narrower ones.
                        if (wideWindow) {
                            drawerExpanded = !drawerExpanded
                            drawerOverlay = false
                        } else if (drawerOverlay) {
                            drawerOverlay = false
                        } else {
                            drawerOverlay = true
                        }
                    },
                    moreOpen = popover == PopoverKind.More,
                    onMoreDismiss = { if (popover == PopoverKind.More) popover = null },
                    moreContent = { close ->
                        PanelRow(stringResource(R.string.organize), leading = { Icon(NoteIcons.CopyMove, null, tint = c.wideBarText, modifier = Modifier.size(20.dp)) }) { close(); onOrganize() }
                        PanelRow(stringResource(R.string.send), leading = { Icon(NoteIcons.Forward, null, tint = c.wideBarText, modifier = Modifier.size(20.dp)) }) { close(); onSend() }
                        PanelRow(stringResource(R.string.find_on_page), leading = { Icon(NoteIcons.Search, null, tint = c.wideBarText, modifier = Modifier.size(20.dp)) }) { close(); onFind() }
                        PanelRow(stringResource(R.string.delete_page), leading = { Icon(NoteIcons.Trash, null, tint = c.wideDanger, modifier = Modifier.size(20.dp)) }) { close(); onDeletePage() }
                        PanelRow(stringResource(R.string.add_to_home), leading = { Icon(NoteIcons.Plus, null, tint = c.wideBarText, modifier = Modifier.size(20.dp)) }) {
                            close()
                            vm.node(ed.doc.path)?.let { node -> if (!pinToHome(context, node)) vm.say(R.string.no_home_shortcuts) }
                        }
                        PanelRow(stringResource(R.string.search), leading = { Icon(NoteIcons.Search, null, tint = c.wideBarText, modifier = Modifier.size(20.dp)) }) { close(); vm.open(Screen.Search) }
                        PanelRow(stringResource(R.string.focus_mode), leading = { Icon(NoteIcons.Focus, null, tint = c.wideBarText, modifier = Modifier.size(20.dp)) }) { close(); focusMode = true }
                        PanelRow(stringResource(R.string.settings), leading = { Icon(NoteIcons.Settings, null, tint = c.wideBarText, modifier = Modifier.size(20.dp)) }) { close(); vm.open(Screen.Settings) }
                    },
                )
            }
            Box(Modifier.weight(1f).fillMaxWidth()) {
                if (activeTab == TabKey.File && !focusMode) {
                    TabletBackstage(
                        vm = vm,
                        ed = ed,
                        initialPage = BackstagePage.Info,
                        onExit = { activeTab = null; popover = null },
                        onFindOnPage = onFind,
                        onOrganize = onOrganize,
                        onSend = onSend,
                        onDeletePage = onDeletePage,
                    )
                } else {
                Row(Modifier.fillMaxSize()) {
                    if (showPinnedSidebar) {
                        SidebarHost(
                            vm = vm,
                            ed = ed,
                            popover = popover,
                            setPopover = { openPopover(it) },
                            dialog = { dialog = it },
                            onPageOpened = { path -> vm.openPage(path, fromRecent = false) },
                            onRecent = { recentOpen = true },
                            onClose = { drawerExpanded = false },
                        )
                    }
                    Box(Modifier.weight(1f).fillMaxHeight()) {
                        Box(Modifier.fillMaxSize().onSizeChanged { canvasSize = it }) {
                            // The page canvas fills the whole area below the top chrome; PageCanvas
                            // draws the finite sheet or the endless canvas, with a top inset so the
                            // start of the page stays visible below the floating pen dock.
                            Box(Modifier.fillMaxSize()) { pageContent() }

                            // Zoom pill floats at the bottom-right of the canvas; PageCanvas leaves
                            // bottom room so the end of the page can always scroll clear of it.
                            if (!focusMode) {
                                Box(
                                    Modifier.align(Alignment.BottomEnd).padding(horizontal = 12.dp, vertical = 8.dp),
                                ) {
                                    ZoomControlPill(
                                        zoom = zoom,
                                        onZoomChange = onZoom,
                                        onReset100 = { onZoom(1f) },
                                        onFitWidth = {
                                            val wDp = canvasSize.width / screenDensity
                                            val target = if (wDp > 0f) wDp / 780f else 1f
                                            onZoom(target.coerceIn(0.5f, 3f))
                                        },
                                        onFitPage = {
                                            val wDp = canvasSize.width / screenDensity
                                            val hDp = canvasSize.height / screenDensity
                                            val byWidth = if (wDp > 0f) wDp / 780f else 1f
                                            val byHeight = if (hDp > 0f) hDp / 1050f else 1f
                                            onZoom(minOf(byWidth, byHeight).coerceIn(0.5f, 3f))
                                        },
                                    )
                                }
                            }
                        }

                        // Top floating slot over the page (the page has a matching top inset so
                        // content is never trapped underneath it): Find > active tab sub-bar /
                        // pen dock > recording bar.
                        if (ed.find != null) {
                            Box(
                                Modifier.align(Alignment.TopCenter).fillMaxWidth().padding(top = 8.dp, start = 12.dp, end = 12.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Box(
                                    Modifier.widthIn(max = 760.dp).fillMaxWidth().clip(RoundedCornerShape(24.dp)).shadow(6.dp, RoundedCornerShape(24.dp)),
                                ) { findBar() }
                            }
                        } else if (focusMode) {
                            Row(
                                Modifier.align(Alignment.TopCenter).padding(top = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                PenDockHost(
                                    vm = vm,
                                    ed = ed,
                                    mode = mode,
                                    drawTool = drawTool,
                                    lastPreset = lastPreset,
                                    collapsed = true,
                                    popover = popover,
                                    setPopover = { openPopover(it) },
                                    onLastPreset = { lastPreset = it },
                                    onDrawTool = { onDrawTool(it) },
                                    onHideKeyboard = { hideKeyboardForInk() },
                                    onExpand = { dockCollapsed = false; focusMode = false },
                                )
                                FloatingPill(
                                    Modifier.clickable(role = Role.Button, onClickLabel = stringResource(R.string.exit_focus)) { focusMode = false },
                                ) {
                                    Row(Modifier.padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(NoteIcons.Focus, contentDescription = null, tint = c.wideBarText, modifier = Modifier.size(18.dp))
                                        Text(stringResource(R.string.exit_focus), color = c.wideBarText, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                    }
                                }
                            }
                        } else {
                            Column(
                                Modifier.align(Alignment.TopCenter).fillMaxWidth().padding(top = 8.dp, start = 12.dp, end = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                if (activeTab == null || activeTab == TabKey.Draw) {
                                    PenDockHost(
                                        vm = vm,
                                        ed = ed,
                                        mode = mode,
                                        drawTool = drawTool,
                                        lastPreset = lastPreset,
                                        collapsed = dockCollapsed,
                                        popover = popover,
                                        setPopover = { openPopover(it) },
                                        onLastPreset = { lastPreset = it },
                                        onDrawTool = { onDrawTool(it) },
                                        onHideKeyboard = { hideKeyboardForInk() },
                                        onCollapse = { dockCollapsed = true; onDrawTool(null); popover = null },
                                        onExpand = { dockCollapsed = false },
                                    )
                                }
                                when (activeTab) {
                                    null, TabKey.Draw -> {}
                                    TabKey.Home -> HomeTab(vm, ed, popover, { openPopover(it) }, closeTab)
                                    TabKey.Insert -> InsertTab(
                                        vm, ed, popover, { openPopover(it) }, closeTab,
                                        recording = recording,
                                        onPicture = onPicture, onAudio = onAudio, onFile = onFile, onLink = onLink,
                                        onPageLink = { extraDialog = ExtraDialog.PageLink },
                                        onTemplate = { extraDialog = ExtraDialog.Template },
                                    )
                                    TabKey.File -> {}
                                    TabKey.History -> HistoryTab(vm, ed, popover, { openPopover(it) }, closeTab, canUndo, canRedo, onUndo, onRedo)
                                    TabKey.Review -> ReviewTab(vm, ed, popover, { openPopover(it) }, closeTab, onVoice)
                                    TabKey.View -> ViewTab(
                                        vm, ed, popover, { openPopover(it) }, closeTab,
                                        onFocusMode = { focusMode = true },
                                    )
                                }
                                if (recording) {
                                    Box(Modifier.widthIn(max = 420.dp).clip(RoundedCornerShape(16.dp))) { recordingBar() }
                                }
                            }
                        }
                    }
                }
                // Medium+ overlay drawer with scrim; opening a page closes it.
                if (drawerOverlay && !focusMode) {
                    Box(Modifier.fillMaxSize().background(c.wideScrim).clickable(role = Role.Button, onClickLabel = stringResource(R.string.close)) { drawerOverlay = false; popover = null })
                    Box(Modifier.align(Alignment.CenterStart).fillMaxHeight().shadow(10.dp, RoundedCornerShape(topEnd = 16.dp, bottomEnd = 16.dp))) {
                        SidebarHost(
                            vm = vm,
                            ed = ed,
                            popover = popover,
                            setPopover = { openPopover(it) },
                            dialog = { dialog = it },
                            onPageOpened = { path ->
                                drawerOverlay = false
                                popover = null
                                vm.openPage(path, fromRecent = false)
                            },
                            onRecent = { drawerOverlay = false; popover = null; recentOpen = true },
                            onClose = { drawerOverlay = false; popover = null },
                        )
                    }
                }
                }
            }
        }

        // Host-dialog layer.
        ShellDialogs(vm, ed, dialog) { dialog = null }
        ExtraDialogs(vm, ed, extraDialog, scope) { extraDialog = null; popover = null; activeTab = null }
        if (recentOpen) RecentPagesDialog(vm) { recentOpen = false }
    }
}

/** The pen dock and its colour/shape popovers. */
@Composable
private fun PenDockHost(
    vm: AppViewModel,
    ed: PageEditor,
    mode: EditorMode,
    drawTool: Int?,
    lastPreset: Int,
    collapsed: Boolean,
    popover: PopoverKind?,
    setPopover: (PopoverKind?) -> Unit,
    onLastPreset: (Int) -> Unit,
    onDrawTool: (Int?) -> Unit,
    onHideKeyboard: () -> Unit,
    onCollapse: (() -> Unit)? = null,
    onExpand: (() -> Unit)? = null,
) {
    val c = LocalChrome.current
    val active = activePresetIndex(drawTool).takeIf { it >= 0 } ?: lastPreset
    val rack = InkLayer.RACK
    val dockOpen = when (val p = popover) {
        is PopoverKind.InkColor -> p.slot >= 0 && p.slot < rack.size
        PopoverKind.Shapes -> true
        else -> false
    }
    Box {
        FloatingPenDock(
            mode = mode,
            activePresetIndex = active,
            nib = rack.getOrNull(active),
            onSelectPreset = { idx ->
                if (drawTool == idx) setPopover(PopoverKind.InkColor(idx))
                else {
                    onLastPreset(idx)
                    onDrawTool(idx)
                    onHideKeyboard()
                    setPopover(null)
                }
            },
            onEditPreset = { idx -> setPopover(PopoverKind.InkColor(idx)) },
            onSelectTool = { tool ->
                when (tool) {
                    "text" -> { onDrawTool(null); setPopover(null) }
                    "eraser" -> { onDrawTool(if (drawTool == ERASER) null else ERASER); onHideKeyboard(); setPopover(null) }
                    "lasso" -> { onDrawTool(if (drawTool == LASSO) null else LASSO); onHideKeyboard(); setPopover(null) }
                    "shapes" -> setPopover(if (popover == PopoverKind.Shapes) null else PopoverKind.Shapes)
                    "collapse" -> if (onExpand != null) onExpand() else setPopover(null)
                }
            },
            onCollapse = { onCollapse?.invoke() ?: if (onExpand != null) onExpand() else setPopover(null) },
            onExpand = { if (onExpand != null) onExpand() else setPopover(null) },
            onStop = { onDrawTool(null); ed.ink?.clearChosen(); setPopover(null) },
            rack = rack,
            drawTool = drawTool,
            enabled = ed.ink?.canDraw == true || mode == EditorMode.Text,
            collapsed = collapsed,
        )
        val title = when (val p = popover) {
            is PopoverKind.InkColor -> {
                val nib = rack.getOrNull(p.slot)
                if (nib != null) localizedNibLabel(nib) else stringResource(R.string.pen_colours)
            }
            PopoverKind.Shapes -> stringResource(R.string.shape_select)
            else -> ""
        }
        if (dockOpen) {
            TabletPopover(
                expanded = true,
                onDismiss = { setPopover(null) },
                title = title,
                width = if (popover is PopoverKind.InkColor) 330.dp else 320.dp,
            ) { close ->
                when (val p = popover) {
                    is PopoverKind.InkColor -> {
                        val nib = rack.getOrNull(p.slot)
                        if (nib == null) close() else PenColourPopover(
                            nib = nib,
                            onPick = { vm.setNib(p.slot, it) },
                        )
                    }
                    PopoverKind.Shapes -> Text(stringResource(R.string.shapes_unavailable), color = c.wideBarMuted, fontSize = 13.sp, modifier = Modifier.padding(12.dp))
                    else -> {}
                }
            }
        }
    }
}

private fun activePresetIndex(drawTool: Int?): Int = if (drawTool != null && drawTool >= 0) drawTool else -1

private fun insideFolder(path: String, folder: TreeNode): Boolean =
    path == folder.path || path.startsWith(folder.path.trimEnd('/') + "/")

private fun sidebarFolder(vm: AppViewModel, ed: PageEditor): TreeNode? {
    val notebook = vm.notebookOf(ed.doc.path) ?: return null
    return vm.navFolder?.let(vm::node)?.takeIf { (it.isNotebook || it.isGroup) && insideFolder(it.path, notebook) } ?: notebook
}

private fun sidebarSections(vm: AppViewModel, ed: PageEditor, dark: Boolean): List<SidebarSection> {
    val folder = sidebarFolder(vm, ed) ?: return emptyList()
    val out = ArrayList<SidebarSection>()
    fun walk(node: TreeNode, depth: Int) {
        var index = 0
        for (child in node.children) {
            if (child.isSection) {
                out += SidebarSection(
                    id = child.path,
                    title = child.title,
                    color = NoteColors.of(child.color, index, dark),
                    isGroup = false,
                    depth = depth,
                )
                index++
            } else if (child.isGroup) {
                out += SidebarSection(
                    id = child.path,
                    title = child.title,
                    color = NoteColors.of(child.color, index, dark),
                    isGroup = true,
                    depth = depth,
                )
                index++
                walk(child, depth + 1)
            }
        }
    }
    walk(folder, 0)
    return out
}

private fun effectiveSection(vm: AppViewModel, ed: PageEditor): TreeNode? {
    val notebook = vm.notebookOf(ed.doc.path) ?: return null
    val folder = sidebarFolder(vm, ed) ?: return null
    val chosen = vm.navSection?.let(vm::node)?.takeIf { it.isSection && insideFolder(it.path, folder) }
    if (chosen != null) return chosen
    if (folder.isGroup) return null
    val fallback = vm.defaultSection?.let(vm::node)?.takeIf { it.isSection && insideFolder(it.path, notebook) }
    if (fallback != null) return fallback
    val current = vm.sectionOf(ed.doc.path)?.takeIf { insideFolder(it.path, notebook) }
    return current ?: folder.children.firstOrNull { it.isSection }
}

private fun selectSidebarSection(vm: AppViewModel, id: String) {
    val node = vm.node(id) ?: return
    if (node.isGroup) {
        vm.selectFolder(node)
    } else {
        vm.selectSection(id)
    }
}

private fun prepareNotebook(vm: AppViewModel, ed: PageEditor) {
    val nb = vm.notebookOf(ed.doc.path) ?: return
    if (vm.navNotebook != nb.path) vm.selectNotebook(nb.path)
}

/** The two-column sidebar wired to the view model and its organisation dialogs. */
@Composable
private fun SidebarHost(
    vm: AppViewModel,
    ed: PageEditor,
    popover: PopoverKind?,
    setPopover: (PopoverKind?) -> Unit,
    dialog: (ShellDialog) -> Unit,
    onPageOpened: (String) -> Unit,
    onRecent: () -> Unit,
    onClose: () -> Unit,
) {
    val c = LocalChrome.current
    val context = LocalContext.current
    val notebook = vm.notebookOf(ed.doc.path)
    if (notebook == null) {
        Column(Modifier.width(SIDEBAR_WIDTH).fillMaxHeight().background(c.sideSecBg).padding(16.dp)) {
            Text(stringResource(R.string.make_section_first), color = c.wideBarMuted, fontSize = 13.sp)
        }
        return
    }
    LaunchedEffect(notebook.path) { prepareNotebook(vm, ed) }
    val folder = sidebarFolder(vm, ed) ?: notebook
    val sections = sidebarSections(vm, ed, c.dark)
    val selected = effectiveSection(vm, ed)
    val pages = selected?.takeIf { it.isSection }?.pagesWithDepth().orEmpty().map { (page, depth) ->
        SidebarPageItem(
            path = page.path,
            title = page.title.ifBlank { stringResource(R.string.untitled_page) },
            depth = depth,
        )
    }
    val page = vm.node(ed.doc.path)
    val selectedNode = vm.navSection?.let(vm::node) ?: selected
    var optionsTarget by remember { mutableStateOf<String?>(null) }
    val maxTotal = (windowWidthDp() - 64f).coerceIn(340f, 720f)
    val total = vm.sidebarWidthDp.coerceIn(340f, maxTotal)
    val sectionsWidthDp = vm.sidebarSectionsWidthDp.coerceIn(140f, (total - 181f).coerceAtLeast(140f))
    val pagesWidthDp = (total - 1f - sectionsWidthDp).coerceAtLeast(180f)
    NotebookTwoColumnSidebar(
        notebookTitle = notebook.title.ifBlank { stringResource(R.string.untitled_page) },
        sections = sections,
        pages = pages,
        selectedSectionId = selected?.path,
        selectedPagePath = ed.doc.path,
        darkTheme = c.dark,
        onClose = onClose,
        addPageEnabled = selected != null,
        onNotebookClick = { setPopover(if (popover == PopoverKind.NotebookMenu) null else PopoverKind.NotebookMenu) },
        onSectionClick = { id -> prepareNotebook(vm, ed); selectSidebarSection(vm, id) },
        onPageClick = { path -> onPageOpened(path) },
        onAddPage = {
            val section = selected?.takeIf { it.isSection }
            if (section == null) {
                vm.say(R.string.make_section_first)
            } else {
                val nb = vm.notebookOf(ed.doc.path)
                if (nb != null && vm.navNotebook != nb.path) vm.selectNotebook(nb.path)
                vm.selectSection(section.path)
                vm.createPage()
            }
        },
        onAddSection = { prepareNotebook(vm, ed); dialog(ShellDialog.NewSection) },
        onAddNotebook = { dialog(ShellDialog.NewNotebook) },
        onPageOptions = {
            if (popover == PopoverKind.PageOptions) {
                optionsTarget = null
                setPopover(null)
            } else {
                optionsTarget = page?.path ?: selectedNode?.path
                setPopover(PopoverKind.PageOptions)
            }
        },
        onSectionLongClick = { id -> optionsTarget = id; setPopover(PopoverKind.PageOptions) },
        onPageLongClick = { path -> optionsTarget = path; setPopover(PopoverKind.PageOptions) },
        onReorder = { from, to, isPage ->
            val list = if (isPage) pages.map { it.path } else sections.map { it.id }
            val target = clampedReorderTarget(from, to, list.size)
            val path = list.getOrNull(from) ?: return@NotebookTwoColumnSidebar
            val droppedOn = list.getOrNull(target) ?: return@NotebookTwoColumnSidebar
            if (target != from) moveSidebarRow(vm, path, droppedOn, isPage)
        },
        notebookMenuExpanded = popover == PopoverKind.NotebookMenu,
        onNotebookMenuDismiss = { if (popover == PopoverKind.NotebookMenu) setPopover(null) },
        notebookMenuContent = { close ->
            if (vm.tree.size > 1) {
                for (nb in vm.tree) {
                    PanelRow(nb.title.ifBlank { stringResource(R.string.untitled_page) }, selected = nb.path == notebook.path) {
                        close()
                        if (nb.path != notebook.path) {
                            vm.selectNotebook(nb.path)
                            val target = vm.defaultPagePath()
                            if (target != null) vm.openPage(target, fromRecent = false) else vm.showNav()
                        }
                    }
                }
                Box(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Box(Modifier.fillMaxWidth().height(1.dp).background(c.divider))
                }
            }
            PanelRow(stringResource(R.string.recent_pages)) { close(); onRecent() }
            PanelRow(stringResource(R.string.rename_notebook)) { close(); dialog(ShellDialog.RenameNode(notebook)) }
            PanelRow(stringResource(R.string.colour)) { close(); dialog(ShellDialog.ColourNode(notebook)) }
            PanelRow(stringResource(R.string.new_section_title)) { close(); prepareNotebook(vm, ed); dialog(ShellDialog.NewSection) }
            PanelRow(stringResource(R.string.new_section_group_title)) { close(); prepareNotebook(vm, ed); dialog(ShellDialog.NewGroup) }
            PanelRow(stringResource(R.string.more_notebooks)) { close(); dialog(ShellDialog.MoreNotebooks) }
            PanelRow(stringResource(R.string.close_notebook)) { close(); dialog(ShellDialog.CloseNotebook(notebook)) }
        },
        optionsExpanded = popover == PopoverKind.PageOptions,
        onOptionsDismiss = { if (popover == PopoverKind.PageOptions) { optionsTarget = null; setPopover(null) } },
        optionsContent = { close ->
            val target = optionsTarget?.let(vm::node) ?: page ?: selectedNode
            if (target != null) {
                val rename = when {
                    target.isNotebook -> R.string.rename_notebook
                    target.isGroup -> R.string.rename_section_group
                    target.isSection -> R.string.rename_section
                    else -> R.string.rename_page
                }
                PanelRow(stringResource(rename)) { close(); dialog(ShellDialog.RenameNode(target)) }
                if (target.isPage) {
                    PanelRow(stringResource(R.string.copy_or_move_page)) { close(); dialog(ShellDialog.CopyMoveNode(target)) }
                } else {
                    PanelRow(stringResource(R.string.colour)) { close(); dialog(ShellDialog.ColourNode(target)) }
                }
                if (!target.isNotebook) {
                    PanelRow(stringResource(R.string.move_up)) { close(); vm.moveUp(target.path, true) }
                    PanelRow(stringResource(R.string.move_down)) { close(); vm.moveUp(target.path, false) }
                }
                if (target.isPage) {
                    PanelRow(stringResource(R.string.make_subpage)) { close(); vm.demote(target.path, true) }
                    PanelRow(stringResource(R.string.promote_subpage)) { close(); vm.demote(target.path, false) }
                }
                if (target.isSection && target.path != vm.defaultSection) {
                    PanelRow(stringResource(R.string.set_as_default)) { close(); vm.setDefault(target) }
                }
                if (target.isPage || target.isSection) {
                    PanelRow(stringResource(R.string.add_to_home)) {
                        close()
                        if (!pinToHome(context, target)) vm.say(R.string.no_home_shortcuts)
                    }
                }
                val delete = when {
                    target.isNotebook -> R.string.close_notebook
                    target.isGroup -> R.string.delete_section_group
                    target.isSection -> R.string.delete_section
                    else -> R.string.delete_page
                }
                PanelRow(stringResource(delete)) {
                    close()
                    dialog(if (target.isNotebook) ShellDialog.CloseNotebook(target) else ShellDialog.DeleteNode(target))
                }
            }
        },
        sectionsWidth = sectionsWidthDp.dp,
        pagesWidth = pagesWidthDp.dp,
        onResizeSections = { delta -> vm.resizeSidebarSections(delta) },
        onResizeTotal = { delta -> vm.resizeSidebarWidth(delta) },
        groupTitle = folder.takeIf { it.isGroup }?.title,
        onBackGroup = folder.takeIf { it.isGroup }?.let { group ->
            {
                val parent = vm.parentOf(group.path)
                if (parent != null && parent.isGroup) vm.selectFolder(parent) else vm.selectNotebook(notebook.path)
            }
        },
    )
}
