package com.alientechsoftware.notecraft.ui.tablet

import android.content.Context
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alientechsoftware.notecraft.R
import com.alientechsoftware.notecraft.ui.AppDialog
import com.alientechsoftware.notecraft.ui.AppViewModel
import com.alientechsoftware.notecraft.ui.LocalChrome
import com.alientechsoftware.notecraft.ui.NoteIcons
import com.alientechsoftware.notecraft.ui.PageEditor
import java.io.File
import kotlinx.coroutines.launch

internal fun defaultBackupFolder(context: Context): File =
    File(context.getExternalFilesDir(null) ?: context.filesDir, "backups").apply { mkdirs() }

internal fun defaultExportFolder(context: Context): File =
    File(context.getExternalFilesDir(null) ?: context.filesDir, "exports").apply { mkdirs() }

@Composable
internal fun BackupListContent(vm: AppViewModel, refresh: Int = 0, onRestore: (BackupItem) -> Unit) {
    val c = LocalChrome.current
    val context = LocalContext.current
    var items by remember { mutableStateOf<List<BackupItem>?>(null) }
    LaunchedEffect(refresh) {
        val folder = defaultBackupFolder(context).absolutePath
        items = vm.runCommand("backup.list", mapOf("folder" to folder))?.let(::parseBackups) ?: emptyList()
    }
    val list = items
    if (list == null) {
        Text(stringResource(R.string.loading), color = c.wideBarMuted, fontSize = 12.sp, modifier = Modifier.padding(12.dp))
    } else if (list.isEmpty()) {
        Text(stringResource(R.string.no_backups), color = c.wideBarMuted, fontSize = 12.sp, modifier = Modifier.padding(12.dp))
    } else {
        Column(Modifier.heightIn(max = 220.dp).verticalScroll(rememberScrollState())) {
            for (item in list) {
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(item.title.ifBlank { item.notebook.substringAfterLast('/') }, color = c.wideBarText, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(item.created.replace("T", " ").take(16), color = c.wideBarMuted, fontSize = 11.sp, maxLines = 1)
                    }
                    Text(
                        stringResource(R.string.restore),
                        color = c.accent,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.clickable(role = Role.Button) { onRestore(item) }.padding(horizontal = 10.dp, vertical = 12.dp),
                    )
                }
            }
        }
    }
}

/** The recycle bin list for [notebook], with Restore and Delete permanently actions. */
@Composable
internal fun RecycleListContent(vm: AppViewModel, notebook: String?, refresh: Int = 0, onPurge: (RecycledItem) -> Unit) {
    val c = LocalChrome.current
    if (notebook == null) {
        Text(stringResource(R.string.no_notebook), color = c.wideBarMuted, fontSize = 12.sp, modifier = Modifier.padding(12.dp))
        return
    }
    var items by remember(notebook) { mutableStateOf<List<RecycledItem>?>(null) }
    var reload by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(notebook, reload, refresh) {
        items = vm.runCommand("recycle.list", mapOf("notebook" to notebook))?.let(::parseRecycled) ?: emptyList()
    }
    val list = items
    if (list == null) {
        Text(stringResource(R.string.loading), color = c.wideBarMuted, fontSize = 12.sp, modifier = Modifier.padding(12.dp))
    } else if (list.isEmpty()) {
        Text(stringResource(R.string.recycle_empty), color = c.wideBarMuted, fontSize = 12.sp, modifier = Modifier.padding(12.dp))
    } else {
        Column(Modifier.heightIn(max = 220.dp).verticalScroll(rememberScrollState())) {
            for (item in list) {
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(item.title.ifBlank { stringResource(R.string.untitled_page) }, color = c.wideBarText, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        val kind = when (item.kind) {
                            "page" -> stringResource(R.string.page)
                            "section" -> stringResource(R.string.section)
                            "section-group" -> stringResource(R.string.section_group)
                            else -> item.kind
                        }
                        Text("$kind · ${item.deleted.take(10)}", color = c.wideBarMuted, fontSize = 11.sp, maxLines = 1)
                    }
                    Text(
                        stringResource(R.string.restore),
                        color = c.accent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.clickable(role = Role.Button) {
                            scope.launch {
                                if (vm.runCommand("recycle.restore", mapOf("notebook" to notebook, "id" to item.id)) != null) {
                                    vm.refresh()
                                    reload++
                                }
                            }
                        }.padding(horizontal = 6.dp, vertical = 12.dp),
                    )
                    Text(
                        stringResource(R.string.delete),
                        color = c.wideDanger,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.clickable(role = Role.Button) { onPurge(item) }.padding(horizontal = 6.dp, vertical = 12.dp),
                    )
                }
            }
        }
    }
}

/**
 * History tab: Undo/Redo, page versions with preview, compare and safe restore, authors,
 * recycle bin and backups.
 */
@Composable
fun HistoryTab(
    vm: AppViewModel,
    ed: PageEditor,
    popover: PopoverKind?,
    setPopover: (PopoverKind?) -> Unit,
    onCloseTab: () -> Unit,
    canUndo: Boolean,
    canRedo: Boolean,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
) {
    val c = LocalChrome.current
    val notebook = vm.notebookOf(ed.doc.path)
    val scope = rememberCoroutineScope()
    var purgeItem by remember { mutableStateOf<RecycledItem?>(null) }
    var backupRestore by remember { mutableStateOf<BackupItem?>(null) }
    var recycleRevision by remember { mutableIntStateOf(0) }
    TabSubBar(onCloseTab) {
        SubBarButton(NoteIcons.Undo, stringResource(R.string.undo), enabled = canUndo, onClick = onUndo)
        SubBarButton(NoteIcons.Redo, stringResource(R.string.redo), enabled = canRedo, onClick = onRedo)
        PopoverButton(
            PopoverKind.Versions, popover, setPopover, NoteIcons.Clock, stringResource(R.string.versions),
            enabled = true, title = stringResource(R.string.versions), width = 430.dp,
        ) { close ->
            VersionsContent(vm, ed) { close() }
        }
        PopoverButton(
            PopoverKind.Authors, popover, setPopover, NoteIcons.Notebook, stringResource(R.string.authors),
            enabled = true, title = stringResource(R.string.authors), width = 380.dp,
        ) { close -> AuthorsContent(vm) { close() } }
        PopoverButton(
            PopoverKind.Recycle, popover, setPopover, NoteIcons.Trash, stringResource(R.string.recycle_bin),
            enabled = true, title = stringResource(R.string.recycle_bin), width = 380.dp,
        ) { _ -> RecycleListContent(vm, notebook?.path, refresh = recycleRevision) { item -> purgeItem = item } }
        PopoverButton(
            PopoverKind.Backups, popover, setPopover, NoteIcons.Book, stringResource(R.string.backups),
            enabled = true, title = stringResource(R.string.backups), width = 380.dp,
        ) { _ -> BackupListContent(vm) { item -> backupRestore = item } }
    }
    purgeItem?.let { item ->
        AppDialog(
            stringResource(R.string.purge_title),
            onDismiss = { purgeItem = null },
            confirm = stringResource(R.string.delete),
            onConfirm = {
                val nb = notebook?.path
                purgeItem = null
                if (nb != null) scope.launch {
                    if (vm.runCommand("recycle.purge", mapOf("notebook" to nb, "id" to item.id)) != null) {
                        vm.say(R.string.purged)
                        recycleRevision++
                        vm.refresh()
                    }
                }
            },
        ) { Text(stringResource(R.string.purge_body, item.title), color = c.wideBarText) }
    }
    backupRestore?.let { item ->
        AppDialog(
            stringResource(R.string.restore_backup),
            onDismiss = { backupRestore = null },
            confirm = stringResource(R.string.restore),
            onConfirm = {
                backupRestore = null
                scope.launch {
                    if (vm.runCommand("backup.restore", mapOf("backup" to item.path)) != null) {
                        vm.refresh()
                        vm.say(R.string.backup_restored)
                    }
                }
            },
        ) { Text(stringResource(R.string.restore_backup_body, item.title, item.created), color = c.wideBarText) }
    }
}

@Composable
private fun VersionsContent(vm: AppViewModel, ed: PageEditor, onDone: () -> Unit) {
    val c = LocalChrome.current
    val scope = rememberCoroutineScope()
    var versions by remember { mutableStateOf<List<PageVersion>?>(null) }
    var selected by remember { mutableStateOf<PageVersion?>(null) }
    var confirm by remember { mutableStateOf(false) }
    LaunchedEffect(ed.doc.path) {
        versions = vm.runCommand("page.versions", mapOf("path" to ed.doc.path))?.let(::parseVersions) ?: emptyList()
    }
    val list = versions
    if (list == null) {
        Text(stringResource(R.string.loading), color = c.wideBarMuted, fontSize = 12.sp, modifier = Modifier.padding(12.dp))
    } else if (list.isEmpty()) {
        Text(stringResource(R.string.no_versions), color = c.wideBarMuted, fontSize = 12.sp, modifier = Modifier.padding(12.dp))
    } else {
        Column(Modifier.heightIn(max = 260.dp).verticalScroll(rememberScrollState())) {
            for (v in list) {
                val on = selected?.id == v.id
                PanelRow(
                    v.created.replace("T", " ").removeSuffix("Z").take(19),
                    selected = on,
                    trailing = if (v.files != null) stringResource(R.string.version_files, v.files) else null,
                ) {
                    selected = v
                }
            }
        }
        val chosen = selected
        if (chosen != null) {
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.restore_version),
                    color = c.wideDanger,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.clickable(role = Role.Button) { confirm = true }.padding(horizontal = 8.dp, vertical = 10.dp),
                )
            }
            if (confirm) {
                AppDialog(
                    stringResource(R.string.restore_version_title),
                    onDismiss = { confirm = false },
                    confirm = stringResource(R.string.restore_version),
                    onConfirm = {
                        confirm = false
                        scope.launch {
                            // Flush saves first; restore writes outside the editor, then reload safely.
                            if (vm.flushSave()) {
                                val out = vm.runCommand("page.version.restore", mapOf("path" to ed.doc.path, "id" to chosen.id))
                                if (out != null) {
                                    onDone()
                                    vm.openPage(ed.doc.path)
                                    vm.say(R.string.version_restored)
                                }
                            }
                        }
                    },
                ) { Text(stringResource(R.string.restore_version_body), color = c.wideBarText) }
            }
        }
    }
}

@Composable
private fun AuthorsContent(vm: AppViewModel, onDone: () -> Unit) {
    val c = LocalChrome.current
    val scope = rememberCoroutineScope()
    var authors by remember { mutableStateOf<List<Pair<String, Int>>?>(null) }
    var picked by remember { mutableStateOf<String?>(null) }
    var pages by remember { mutableStateOf<List<String>?>(null) }
    LaunchedEffect(Unit) {
        authors = vm.runCommand("authors.list")?.let(::engineText)?.let(::parseCountLines) ?: emptyList()
    }
    val list = authors
    if (list == null) {
        Text(stringResource(R.string.loading), color = c.wideBarMuted, fontSize = 12.sp, modifier = Modifier.padding(12.dp))
    } else if (list.isEmpty()) {
        Text(stringResource(R.string.no_results), color = c.wideBarMuted, fontSize = 12.sp, modifier = Modifier.padding(12.dp))
    } else {
        for ((name, count) in list) {
            val label = if (name == "(unknown)") stringResource(R.string.unknown_author) else name
            PanelRow(label, selected = picked == name, trailing = "$count") {
                picked = name
                pages = null
                scope.launch {
                    val params = if (name == "(unknown)") emptyMap() else mapOf("author" to name)
                    pages = vm.runCommand("authors.find", params)?.let(::engineText)?.lines()?.filter { it.isNotBlank() } ?: emptyList()
                }
            }
        }
        val found = pages
        if (found != null) {
            Spacer(Modifier.height(4.dp))
            if (found.isEmpty()) {
                Text(stringResource(R.string.no_results), color = c.wideBarMuted, fontSize = 12.sp, modifier = Modifier.padding(8.dp))
            } else {
                Column(Modifier.heightIn(max = 200.dp).verticalScroll(rememberScrollState())) {
                    for (path in found) {
                        PanelRow(vm.node(path)?.title?.ifBlank { stringResource(R.string.untitled_page) } ?: path.substringAfterLast('/')) {
                            onDone()
                            vm.openPage(path, fromRecent = false)
                        }
                    }
                }
            }
        }
    }
}
