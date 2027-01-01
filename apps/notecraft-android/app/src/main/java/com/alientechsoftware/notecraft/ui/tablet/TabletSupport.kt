package com.alientechsoftware.notecraft.ui.tablet

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alientechsoftware.notecraft.R
import com.alientechsoftware.notecraft.engine.TreeNode
import com.alientechsoftware.notecraft.ui.AppDialog
import com.alientechsoftware.notecraft.ui.AppViewModel
import com.alientechsoftware.notecraft.ui.ColourDialog
import com.alientechsoftware.notecraft.ui.CopyMoveDialog
import com.alientechsoftware.notecraft.ui.LocalChrome
import com.alientechsoftware.notecraft.ui.MoreNotebooksDialog
import com.alientechsoftware.notecraft.ui.NameDialog
import com.alientechsoftware.notecraft.ui.NoteIcons
import com.alientechsoftware.notecraft.ui.PageEditor
import com.alientechsoftware.notecraft.ui.nameProblem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/** All sidebar/menu dialogs in one layer. */
@Composable
internal fun ShellDialogs(vm: AppViewModel, ed: PageEditor?, dialog: ShellDialog?, close: () -> Unit) {
    val c = LocalChrome.current
    when (dialog) {
        null -> {}
        ShellDialog.NewNotebook -> NameDialog(stringResource(R.string.new_notebook_title), stringResource(R.string.notebook_name), "", stringResource(R.string.create), vm::createNotebook, close)
        ShellDialog.NewSection -> NameDialog(stringResource(R.string.new_section_title), stringResource(R.string.section_name), "", stringResource(R.string.create), vm::createSection, close)
        ShellDialog.NewGroup -> NameDialog(stringResource(R.string.new_section_group_title), stringResource(R.string.section_group_name), "", stringResource(R.string.create), vm::createGroup, close)
        ShellDialog.MoreNotebooks -> MoreNotebooksDialog(vm, close)
        is ShellDialog.RenameNode -> {
            val node = dialog.node
            val label = when {
                node.isNotebook -> R.string.notebook_name
                node.isGroup -> R.string.section_group_name
                node.isSection -> R.string.section_name
                else -> R.string.page_name
            }
            val title = when {
                node.isNotebook -> R.string.rename_notebook
                node.isGroup -> R.string.rename_section_group
                node.isSection -> R.string.rename_section
                else -> R.string.rename_page
            }
            NameDialog(
                stringResource(title),
                stringResource(label),
                node.title,
                stringResource(R.string.rename),
                { vm.rename(node.path, it) },
                close,
                check = if (node.isPage) { _ -> null } else ::nameProblem,
            )
        }
        is ShellDialog.ColourNode -> ColourDialog(onPick = { vm.recolor(dialog.node.path, it) }, onDismiss = close)
        is ShellDialog.CopyMoveNode -> CopyMoveDialog(vm.tree, dialog.node, onDone = { to, move -> vm.copyOrMove(dialog.node, to, move) }, onDismiss = close)
        is ShellDialog.DeleteNode -> AppDialog(
            stringResource(
                when {
                    dialog.node.isPage -> R.string.delete_page_title
                    dialog.node.isGroup -> R.string.delete_section_group_title
                    else -> R.string.delete_section_title
                },
            ),
            onDismiss = close,
            confirm = stringResource(R.string.delete),
            onConfirm = { vm.delete(dialog.node); close() },
        ) {
            Text(
                stringResource(R.string.delete_node_body, dialog.node.title.ifBlank { stringResource(R.string.untitled_page) }),
                color = c.wideBarText,
            )
        }
        is ShellDialog.CloseNotebook -> AppDialog(
            stringResource(R.string.close_notebook),
            onDismiss = close,
            confirm = stringResource(R.string.close_notebook),
            onConfirm = { vm.delete(dialog.node); close() },
        ) { Text(stringResource(R.string.close_notebook_body, dialog.node.title), color = c.wideBarText) }
    }
}

/** Insert popover extra dialogs: internal page links and templates. */
@Composable
internal fun ExtraDialogs(
    vm: AppViewModel,
    ed: PageEditor,
    dialog: ExtraDialog?,
    scope: CoroutineScope,
    close: () -> Unit,
) {
    val c = LocalChrome.current
    when (dialog) {
        null -> {}
        ExtraDialog.PageLink -> {
            var query by remember { mutableStateOf("") }
            val pages = remember(vm.tree) {
                fun collect(node: TreeNode, out: MutableList<TreeNode>) {
                    if (node.isPage) out += node
                    node.children.forEach { collect(it, out) }
                }
                val out = ArrayList<TreeNode>()
                vm.tree.forEach { collect(it, out) }
                out
            }
            AlertDialog(
                onDismissRequest = close,
                containerColor = c.widePanel,
                title = { Text(stringResource(R.string.page_link), color = c.wideBarText, fontWeight = FontWeight.Medium) },
                text = {
                    Column {
                        OutlinedTextField(
                            value = query,
                            onValueChange = { query = it },
                            label = { Text(stringResource(R.string.search)) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        val shown = pages.filter { it.path != ed.doc.path && (query.isBlank() || it.title.contains(query, ignoreCase = true)) }.take(80)
                        LazyColumn(Modifier.heightIn(max = 320.dp).padding(top = 6.dp)) {
                            items(shown, key = { it.path }) { page ->
                                Row(
                                    Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable(role = Role.Button) {
                                        scope.launch {
                                            val link = vm.linkTo(page.path)
                                            if (!link.isNullOrBlank()) {
                                                ed.setLink(page.title.ifBlank { ed.selectedText() }, link)
                                                vm.edited()
                                            }
                                            close()
                                        }
                                    },
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(NoteIcons.Page, contentDescription = null, tint = c.accent, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(10.dp))
                                    Text(page.title.ifBlank { stringResource(R.string.untitled_page) }, color = c.wideBarText, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                },
                confirmButton = { TextButton(onClick = close) { Text(stringResource(R.string.close).uppercase(), color = c.accent) } },
            )
        }
        ExtraDialog.Template -> {
            var templates by remember { mutableStateOf<List<TemplateInfo>?>(null) }
            LaunchedEffect(Unit) {
                templates = vm.runCommand("page.templates")?.let(::engineText)?.let(::parseTemplates) ?: emptyList()
            }
            val list = templates
            AlertDialog(
                onDismissRequest = close,
                containerColor = c.widePanel,
                title = { Text(stringResource(R.string.insert_template), color = c.wideBarText, fontWeight = FontWeight.Medium) },
                text = {
                    if (list == null) {
                        Text(stringResource(R.string.loading), color = c.wideBarMuted, fontSize = 13.sp)
                    } else if (list.isEmpty()) {
                        Text(stringResource(R.string.no_results), color = c.wideBarMuted, fontSize = 13.sp)
                    } else {
                        LazyColumn(Modifier.heightIn(max = 340.dp)) {
                            items(list, key = { it.id }) { t ->
                                Row(
                                    Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable(role = Role.Button) {
                                        scope.launch {
                                            val parent = vm.sectionOf(ed.doc.path)?.path ?: vm.notebookOf(ed.doc.path)?.path
                                            if (parent != null && vm.flushSave()) {
                                                val out = vm.runCommand("page.from_template", mapOf("parent" to parent, "template" to t.id))
                                                val path = out?.let(::engineText)
                                                if (!path.isNullOrBlank()) {
                                                    vm.refresh()
                                                    vm.openPage(path, fromRecent = false)
                                                }
                                            }
                                            close()
                                        }
                                    },
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(NoteIcons.Page, contentDescription = null, tint = c.accent, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(10.dp))
                                    Column {
                                        Text(t.name, color = c.wideBarText, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        if (t.category.isNotBlank()) Text(t.category, color = c.wideBarMuted, fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = { TextButton(onClick = close) { Text(stringResource(R.string.close).uppercase(), color = c.accent) } },
            )
        }
    }
}

/** The pages opened lately, newest first, as a dialog to jump back to one. */
@Composable
internal fun RecentPagesDialog(vm: AppViewModel, onDismiss: () -> Unit) {
    val c = LocalChrome.current
    val recent = vm.recent.take(30).mapNotNull(vm::node)
    AppDialog(
        stringResource(R.string.recent_pages),
        onDismiss = onDismiss,
        confirm = stringResource(R.string.close),
        dismiss = null,
        onConfirm = onDismiss,
    ) {
        if (recent.isEmpty()) {
            Text(stringResource(R.string.no_results), color = c.wideBarText, fontSize = 14.sp)
        } else {
            LazyColumn(Modifier.heightIn(max = 420.dp)) {
                items(recent, key = { it.path }) { page ->
                    Row(
                        Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable(role = Role.Button) {
                            onDismiss()
                            vm.openPage(page.path, fromRecent = false)
                        }.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(page.title.ifBlank { stringResource(R.string.untitled_page) }, color = c.wideBarText, fontSize = 14.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}
