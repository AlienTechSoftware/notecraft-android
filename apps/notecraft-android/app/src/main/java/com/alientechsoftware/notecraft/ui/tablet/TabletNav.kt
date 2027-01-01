package com.alientechsoftware.notecraft.ui.tablet

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alientechsoftware.notecraft.R
import com.alientechsoftware.notecraft.engine.TreeNode
import com.alientechsoftware.notecraft.ui.AppViewModel
import com.alientechsoftware.notecraft.ui.LocalChrome
import com.alientechsoftware.notecraft.ui.NoteColors
import com.alientechsoftware.notecraft.ui.NoteIcons
import com.alientechsoftware.notecraft.ui.Screen
import com.alientechsoftware.notecraft.ui.pinToHome
import com.alientechsoftware.notecraft.ui.windowWidthDp

/**
 * The tablet home/navigation screen in the same visual language as the page shell: the
 * two-column NotebookTwoColumnSidebar (sections + pages) beside an empty workspace, under the
 * tablet top bar. The old three-column phone layout stays for narrow windows only.
 */
@Composable
fun TabletNavScreen(vm: AppViewModel) {
    val c = LocalChrome.current
    var popover by remember { mutableStateOf<PopoverKind?>(null) }
    var dialog by remember { mutableStateOf<ShellDialog?>(null) }
    var sidebarVisible by rememberSaveable { mutableStateOf(true) }
    var recentOpen by remember { mutableStateOf(false) }
    val notebook = vm.navNotebook?.let(vm::node)?.takeIf { it.isNotebook } ?: vm.tree.firstOrNull()
    val folder = vm.navFolder?.let(vm::node)?.takeIf {
        (it.isNotebook || it.isGroup) && notebook != null && (it.path == notebook.path || it.path.startsWith(notebook.path.trimEnd('/') + "/"))
    } ?: notebook
    val section = vm.navSection?.let(vm::node)?.takeIf {
        it.isSection && folder != null && (it.path == folder.path || it.path.startsWith(folder.path.trimEnd('/') + "/"))
    } ?: folder?.children?.firstOrNull { it.isSection }
    val breadcrumb = listOfNotNull(notebook?.title, section?.title).filter { it.isNotBlank() }.joinToString(" › ")
    // With a notebook open there is always a page: never a blank workspace with a notebook's
    // name over it. The page last read in this notebook goes first, then its first page.
    val targetPage = remember(vm.tree, vm.navNotebook, vm.navFolder, vm.navSection, vm.lastPage, vm.recent) {
        if (notebook != null) vm.defaultPagePath() else null
    }
    LaunchedEffect(notebook?.path, targetPage, vm.tree) {
        if (notebook != null) {
            sidebarVisible = true
            if (targetPage != null) vm.openPage(targetPage, fromRecent = false)
        }
    }
    Column(Modifier.fillMaxSize().background(c.wideCanvas)) {
        Column(Modifier.fillMaxWidth().background(c.wideBar)) {
            Spacer(Modifier.fillMaxWidth().windowInsetsTopHeight(WindowInsets.statusBars).background(c.wideBar))
            Row(Modifier.fillMaxWidth().height(48.dp), verticalAlignment = Alignment.CenterVertically) {
                if (notebook != null) {
                    TopIcon(NoteIcons.Menu, stringResource(R.string.navigation)) { sidebarVisible = !sidebarVisible }
                }
                if (breadcrumb.isNotBlank()) {
                    Text(
                        breadcrumb,
                        color = c.wideBarText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                    )
                } else {
                    Text(
                        stringResource(R.string.app_name),
                        color = c.wideBarText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f).padding(horizontal = 16.dp),
                    )
                }
                TopIcon(NoteIcons.Search, stringResource(R.string.search)) { vm.open(Screen.Search) }
                TopIcon(NoteIcons.Settings, stringResource(R.string.settings)) { vm.open(Screen.Settings) }
                Box {
                    TopIcon(NoteIcons.More, stringResource(R.string.more_options)) {
                        popover = if (popover == PopoverKind.More) null else PopoverKind.More
                    }
                    TabletPopover(
                        expanded = popover == PopoverKind.More,
                        onDismiss = { if (popover == PopoverKind.More) popover = null },
                        title = stringResource(R.string.more_options),
                        width = 290.dp,
                    ) { close ->
                        PanelRow(stringResource(R.string.recent_pages)) { close(); recentOpen = true }
                        PanelRow(stringResource(R.string.refresh)) { close(); vm.refresh() }
                        PanelRow(stringResource(R.string.new_section_group)) { close(); dialog = ShellDialog.NewGroup }
                        PanelRow(stringResource(R.string.new_notebook_title)) { close(); dialog = ShellDialog.NewNotebook }
                        PanelRow(stringResource(R.string.more_notebooks)) { close(); dialog = ShellDialog.MoreNotebooks }
                        PanelRow(stringResource(R.string.settings)) { close(); vm.open(Screen.Settings) }
                    }
                }
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(c.wideBarBorder))
        }
        Row(Modifier.weight(1f).fillMaxWidth()) {
            if (sidebarVisible && notebook != null) {
                TabletNavSidebar(
                    vm = vm,
                    notebook = notebook,
                    popover = popover,
                    setPopover = { popover = it },
                    dialog = { dialog = it },
                    onPageOpened = { path -> vm.openPage(path, fromRecent = false) },
                    onRecent = { recentOpen = true },
                )
            }
            Box(Modifier.weight(1f).fillMaxHeight().background(c.wideCanvas), contentAlignment = Alignment.Center) {
                if (notebook == null) {
                    // Upstream's notebooks list is the way back when every notebook is
                    // closed: create one, reopen a closed one (More notebooks), or refresh.
                    Column(
                        Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(NoteIcons.PageStack, contentDescription = null, tint = c.wideBarMuted, modifier = Modifier.size(44.dp))
                        Text(
                            stringResource(R.string.no_notebook),
                            color = c.wideBarText,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium,
                        )
                        Spacer(Modifier.height(4.dp))
                        Button(
                            onClick = { dialog = ShellDialog.NewNotebook },
                            colors = ButtonDefaults.buttonColors(containerColor = c.accent, contentColor = c.wideOnAccent),
                        ) {
                            Text(stringResource(R.string.new_notebook_title))
                        }
                        OutlinedButton(
                            onClick = { dialog = ShellDialog.MoreNotebooks },
                            border = BorderStroke(1.dp, c.wideBarBorder),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = c.wideBarText),
                        ) {
                            Text(stringResource(R.string.more_notebooks))
                        }
                        TextButton(onClick = { vm.refresh() }) {
                            Text(stringResource(R.string.refresh), color = c.accent)
                        }
                    }
                } else if (targetPage == null && vm.tree.isNotEmpty()) {
                    Column(
                        Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp),
                    ) {
                        if (section != null) {
                            Button(
                                onClick = { vm.createPage() },
                                colors = ButtonDefaults.buttonColors(containerColor = c.accent, contentColor = c.wideOnAccent),
                            ) {
                                Text(stringResource(R.string.add_page))
                            }
                        } else {
                            Text(stringResource(R.string.make_section_first), color = c.wideBarMuted, fontSize = 14.sp)
                        }
                    }
                }
            }
        }
    }
    ShellDialogs(vm, null, dialog) { dialog = null }
    if (recentOpen) RecentPagesDialog(vm) { recentOpen = false }
}

@Composable
private fun TabletNavSidebar(
    vm: AppViewModel,
    notebook: TreeNode,
    popover: PopoverKind?,
    setPopover: (PopoverKind?) -> Unit,
    dialog: (ShellDialog) -> Unit,
    onPageOpened: (String) -> Unit,
    onRecent: () -> Unit,
) {
    val c = LocalChrome.current
    val context = LocalContext.current
    val folder = vm.navFolder?.let(vm::node)?.takeIf {
        (it.isNotebook || it.isGroup) && (it.path == notebook.path || it.path.startsWith(notebook.path.trimEnd('/') + "/"))
    } ?: notebook
    val sections = remember(folder, c.dark) { navSections(folder, c.dark) }
    fun inFolder(node: TreeNode) = node.path == folder.path || node.path.startsWith(folder.path.trimEnd('/') + "/")
    val selected = vm.navSection?.let(vm::node)?.takeIf { it.isSection && inFolder(it) }
        ?: vm.defaultSection?.let(vm::node)?.takeIf { it.isSection && inFolder(it) }
        ?: folder.children.firstOrNull { it.isSection }
    val pages = selected?.pagesWithDepth().orEmpty().map { (page, depth) ->
        SidebarPageItem(
            path = page.path,
            title = page.title.ifBlank { stringResource(R.string.untitled_page) },
            depth = depth,
        )
    }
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
        selectedPagePath = null,
        darkTheme = c.dark,
        onNotebookClick = { setPopover(if (popover == PopoverKind.NotebookMenu) null else PopoverKind.NotebookMenu) },
        onSectionClick = { id ->
            val node = vm.node(id) ?: return@NotebookTwoColumnSidebar
            if (node.isGroup) vm.selectFolder(node) else vm.selectSection(id)
        },
        onPageClick = onPageOpened,
        onAddPage = {
            val section = selected?.takeIf { it.isSection }
            if (section == null) {
                vm.say(R.string.make_section_first)
            } else {
                if (vm.navNotebook != notebook.path) vm.selectNotebook(notebook.path)
                vm.selectSection(section.path)
                vm.createPage()
            }
        },
        onAddSection = {
            if (vm.navNotebook != notebook.path) vm.selectNotebook(notebook.path)
            dialog(ShellDialog.NewSection)
        },
        onAddNotebook = { dialog(ShellDialog.NewNotebook) },
        onPageOptions = {
            if (popover == PopoverKind.PageOptions) {
                optionsTarget = null
                setPopover(null)
            } else {
                optionsTarget = selected?.path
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
        sectionsWidth = sectionsWidthDp.dp,
        pagesWidth = pagesWidthDp.dp,
        onResizeSections = { dx -> vm.resizeSidebarSections(dx) },
        onResizeTotal = { dx -> vm.resizeSidebarWidth(dx) },
        groupTitle = folder.takeIf { it.isGroup }?.title,
        onBackGroup = folder.takeIf { it.isGroup }?.let { group ->
            {
                val parent = vm.parentOf(group.path)
                if (parent != null && parent.isGroup) vm.selectFolder(parent) else vm.selectNotebook(notebook.path)
            }
        },
        showCollapse = false,
        addPageEnabled = selected != null,
        notebookMenuExpanded = popover == PopoverKind.NotebookMenu,
        onNotebookMenuDismiss = { if (popover == PopoverKind.NotebookMenu) setPopover(null) },
        notebookMenuContent = { close ->
            if (vm.tree.size > 1) {
                for (nb in vm.tree) {
                    PanelRow(nb.title.ifBlank { stringResource(R.string.untitled_page) }, selected = nb.path == notebook.path) {
                        close(); vm.selectNotebook(nb.path)
                    }
                }
                Box(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Box(Modifier.fillMaxWidth().height(1.dp).background(c.divider))
                }
            }
            PanelRow(stringResource(R.string.recent_pages)) { close(); onRecent() }
            PanelRow(stringResource(R.string.rename_notebook)) { close(); dialog(ShellDialog.RenameNode(notebook)) }
            PanelRow(stringResource(R.string.colour)) { close(); dialog(ShellDialog.ColourNode(notebook)) }
            PanelRow(stringResource(R.string.new_section_title)) { close(); dialog(ShellDialog.NewSection) }
            PanelRow(stringResource(R.string.new_section_group_title)) { close(); dialog(ShellDialog.NewGroup) }
            PanelRow(stringResource(R.string.more_notebooks)) { close(); dialog(ShellDialog.MoreNotebooks) }
            PanelRow(stringResource(R.string.close_notebook)) { close(); dialog(ShellDialog.CloseNotebook(notebook)) }
        },
        optionsExpanded = popover == PopoverKind.PageOptions,
        onOptionsDismiss = { if (popover == PopoverKind.PageOptions) { optionsTarget = null; setPopover(null) } },
        optionsContent = { close ->
            val target = optionsTarget?.let(vm::node) ?: selected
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
                PanelRow(stringResource(delete)) { close(); dialog(ShellDialog.DeleteNode(target)) }
            }
        },
    )
}

private fun navSections(folder: TreeNode, dark: Boolean): List<SidebarSection> {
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
