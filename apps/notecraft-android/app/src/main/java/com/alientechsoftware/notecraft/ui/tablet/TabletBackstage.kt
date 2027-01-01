package com.alientechsoftware.notecraft.ui.tablet

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alientechsoftware.notecraft.BuildConfig
import com.alientechsoftware.notecraft.R
import com.alientechsoftware.notecraft.ui.AppDialog
import com.alientechsoftware.notecraft.ui.AppViewModel
import com.alientechsoftware.notecraft.ui.CopyMoveDialog
import com.alientechsoftware.notecraft.ui.ListDialog
import com.alientechsoftware.notecraft.ui.LocalChrome
import com.alientechsoftware.notecraft.ui.MoreNotebooksDialog
import com.alientechsoftware.notecraft.ui.NameDialog
import com.alientechsoftware.notecraft.ui.PageEditor
import com.alientechsoftware.notecraft.ui.QuickNote
import com.alientechsoftware.notecraft.ui.pinToHome
import com.alientechsoftware.notecraft.ui.sendPage
import java.io.File
import kotlinx.coroutines.launch

/** The File backstage pages, in the order of the original NoteCraft desktop sidebar. */
enum class BackstagePage(@param:StringRes val labelRes: Int) {
    Info(R.string.file_info),
    New(R.string.file_new),
    Open(R.string.file_open),
    SaveCopy(R.string.file_save_copy),
    Print(R.string.file_print),
    ShareExport(R.string.file_share_export),
    Account(R.string.file_account),
    Options(R.string.file_options),
    About(R.string.file_about),
}

private enum class SettingsCategory(@param:StringRes val labelRes: Int) {
    General(R.string.options_general),
    Pages(R.string.options_pages),
    Notebooks(R.string.options_notebooks),
    SendToNoteCraft(R.string.options_send_to),
    Updates(R.string.options_updates),
    Privacy(R.string.options_privacy),
}

private sealed interface BackstageDialog {
    data object NewNotebook : BackstageDialog
    data object NewSection : BackstageDialog
    data object NewGroup : BackstageDialog
    data object MoreNotebooks : BackstageDialog
    data object RenamePage : BackstageDialog
    data object DeletePage : BackstageDialog
    data object CloseNotebook : BackstageDialog
    data object Organize : BackstageDialog
    data class Package(val summary: ExportSummary) : BackstageDialog
    data class RestoreBackup(val item: BackupItem) : BackstageDialog
    data class Purge(val item: RecycledItem) : BackstageDialog
    data object Theme : BackstageDialog
    data object Format : BackstageDialog
    data object Welcome : BackstageDialog
    data object About : BackstageDialog
    data object Privacy : BackstageDialog
}

/**
 * The original NoteCraft File backstage: a left list of file sections, and a page beside it.
 * File > Options is the three-column settings page of the desktop app (file sections, option
 * categories, and cards). Used both inside the tablet shell's File tab and as the tablet
 * Settings screen.
 */
@Composable
fun TabletBackstage(
    vm: AppViewModel,
    ed: PageEditor?,
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
    initialPage: BackstagePage = BackstagePage.Info,
    onFindOnPage: () -> Unit = {},
    onOrganize: () -> Unit = {},
    onSend: () -> Unit = {},
    onDeletePage: () -> Unit = {},
) {
    val c = LocalChrome.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var page by rememberSaveable { mutableStateOf(initialPage) }
    var category by rememberSaveable { mutableStateOf(SettingsCategory.General) }
    var dialog by remember { mutableStateOf<BackstageDialog?>(null) }
    var backupRevision by remember { mutableIntStateOf(0) }
    var recycleRevision by remember { mutableIntStateOf(0) }
    var welcomeForHelp by remember { mutableStateOf(false) }

    fun makeBackup() {
        val editor = ed ?: return
        val nb = vm.notebookOf(editor.doc.path)?.path
        scope.launch {
            if (vm.flushSave()) {
                val params = buildMap {
                    put("folder", defaultBackupFolder(context).absolutePath)
                    nb?.let { put("notebook", it) }
                }
                if (vm.runCommand("backup.now", params) != null) {
                    backupRevision++
                    vm.say(R.string.backup_done)
                }
            }
        }
    }
    fun preparePackage() {
        val editor = ed ?: return
        scope.launch {
            if (vm.flushSave()) {
                val out = vm.runCommand("export.prepare", mapOf("path" to editor.doc.path))
                val summary = out?.let(::parseExportSummary)
                if (summary != null) dialog = BackstageDialog.Package(summary)
            }
        }
    }
    fun send(how: String) {
        val editor = ed ?: return
        scope.launch { sendPage(context, vm, editor, how) }
    }

    Box(modifier.fillMaxSize().background(c.column)) {
        Row(Modifier.fillMaxSize()) {
            BackstageSidebar(page, onPick = { page = it }, onExit = onExit)
            Box(Modifier.width(1.dp).fillMaxHeight().background(c.divider))
            Box(Modifier.weight(1f).fillMaxHeight()) {
                when (page) {
                    BackstagePage.Info -> InfoPage(
                        vm, ed, backupRevision, recycleRevision,
                        onPickPage = { page = it }, onDialog = { dialog = it },
                        onBackup = ::makeBackup, onRename = { dialog = BackstageDialog.RenamePage },
                        onOrganize = onOrganize, onFind = onFindOnPage, onDelete = onDeletePage,
                    )
                    BackstagePage.New -> NewPage(vm, onDialog = { dialog = it }, onExit = onExit)
                    BackstagePage.Open -> OpenPage(vm, onDialog = { dialog = it })
                    BackstagePage.SaveCopy -> SaveCopyPage(
                        vm, ed, backupRevision, onPackage = ::preparePackage, onBackup = ::makeBackup,
                        onDialog = { dialog = it },
                        onShare = { page = BackstagePage.ShareExport },
                    )
                    BackstagePage.Print -> PrintPage(vm, ed, onPrintPdf = { send("PDF") })
                    BackstagePage.ShareExport -> ShareExportPage(vm, ed, onSend = ::send, onPackage = ::preparePackage)
                    BackstagePage.Account -> AccountPage()
                    BackstagePage.Options -> OptionsPage(
                        vm, category, { category = it },
                        onDialog = { dialog = it },
                        onShare = { page = BackstagePage.ShareExport },
                    )
                    BackstagePage.About -> AboutPage(vm, onDialog = { dialog = it }, onExit = onExit, onSetWelcomeForHelp = { welcomeForHelp = it })
                }
            }
        }

        val notebook = ed?.let { vm.notebookOf(it.doc.path) }
        val pageNode = ed?.let { vm.node(it.doc.path) }
        when (val d = dialog) {
            null -> {}
            BackstageDialog.NewNotebook -> NameDialog(stringResource(R.string.new_notebook_title), stringResource(R.string.notebook_name), "", stringResource(R.string.create), vm::createNotebook, onDismiss = { dialog = null })
            BackstageDialog.NewSection -> NameDialog(stringResource(R.string.new_section_title), stringResource(R.string.section_name), "", stringResource(R.string.create), vm::createSection, onDismiss = { dialog = null })
            BackstageDialog.NewGroup -> NameDialog(stringResource(R.string.new_section_group_title), stringResource(R.string.section_group_name), "", stringResource(R.string.create), vm::createGroup, onDismiss = { dialog = null })
            BackstageDialog.MoreNotebooks -> MoreNotebooksDialog(vm) { dialog = null }
            BackstageDialog.RenamePage -> {
                if (pageNode == null) dialog = null else NameDialog(
                    stringResource(R.string.rename_page),
                    stringResource(R.string.page_name),
                    pageNode.title,
                    stringResource(R.string.rename),
                    { vm.rename(pageNode.path, it) },
                    { dialog = null },
                    check = { null },
                )
            }
            BackstageDialog.DeletePage -> {
                if (pageNode == null) dialog = null else AppDialog(
                    stringResource(R.string.delete_page_title),
                    onDismiss = { dialog = null },
                    confirm = stringResource(R.string.delete),
                    onConfirm = {
                        dialog = null
                        vm.delete(pageNode)
                    },
                ) { Text(stringResource(R.string.delete_page_body), color = c.navText) }
            }
            BackstageDialog.CloseNotebook -> {
                if (notebook == null) dialog = null else AppDialog(
                    stringResource(R.string.close_notebook),
                    onDismiss = { dialog = null },
                    confirm = stringResource(R.string.close_notebook),
                    onConfirm = { dialog = null; vm.delete(notebook) },
                ) { Text(stringResource(R.string.close_notebook_body, notebook.title), color = c.navText) }
            }
            BackstageDialog.Organize -> {
                val node = pageNode
                if (node == null) dialog = null else {
                    val section = vm.sectionOf(node.path)
                    val place = listOfNotNull(vm.notebookOf(node.path)?.title, section?.title).joinToString(" >> ")
                    CopyMoveDialog(vm.tree, node, onDone = { to, _ -> vm.organize(to) }, onDismiss = { dialog = null }, organize = true, place = place, section = section?.path)
                }
            }
            is BackstageDialog.Package -> AppDialog(
                stringResource(R.string.portable_package),
                onDismiss = { dialog = null },
                confirm = stringResource(R.string.export_write),
                onConfirm = {
                    dialog = null
                    scope.launch {
                        val written = vm.runCommand("export.write", mapOf("folder" to defaultExportFolder(context).absolutePath))
                        if (written != null) vm.say(R.string.export_saved, engineText(written))
                    }
                },
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(stringResource(R.string.export_summary, d.summary.title, d.summary.pages, d.summary.files, d.summary.bytes), color = c.navText)
                }
            }
            is BackstageDialog.RestoreBackup -> AppDialog(
                stringResource(R.string.restore_backup),
                onDismiss = { dialog = null },
                confirm = stringResource(R.string.restore),
                onConfirm = {
                    dialog = null
                    scope.launch {
                        val out = vm.runCommand("backup.restore", mapOf("backup" to d.item.path))
                        if (out != null) {
                            vm.refresh()
                            vm.say(R.string.backup_restored)
                        }
                    }
                },
            ) { Text(stringResource(R.string.restore_backup_body, d.item.title, d.item.created), color = c.navText) }
            is BackstageDialog.Purge -> AppDialog(
                stringResource(R.string.purge_title),
                onDismiss = { dialog = null },
                confirm = stringResource(R.string.delete),
                onConfirm = {
                    dialog = null
                    val nb = notebook?.path ?: ed?.let { vm.notebookOf(it.doc.path)?.path }
                    if (nb != null) scope.launch {
                        if (vm.runCommand("recycle.purge", mapOf("notebook" to nb, "id" to d.item.id)) != null) {
                            vm.say(R.string.purged)
                            recycleRevision++
                            vm.refresh()
                        }
                    }
                },
            ) { Text(stringResource(R.string.purge_body, d.item.title), color = c.navText) }
            BackstageDialog.Theme -> {
                val options = listOf("light", "dark", "system")
                val labels = mapOf(
                    "light" to stringResource(R.string.theme_light),
                    "dark" to stringResource(R.string.theme_dark),
                    "system" to stringResource(R.string.theme_system),
                )
                ListDialog(stringResource(R.string.theme), options, { labels[it] ?: it }, selected = vm.themeMode, onPick = vm::setTheme) { dialog = null }
            }
            BackstageDialog.Format -> {
                val md = stringResource(R.string.markdown)
                ListDialog(stringResource(R.string.setting_format), listOf("html", "cmgfm"), { if (it == "cmgfm") md else "HTML" }, selected = vm.defaultFormat, onPick = { vm.setDefaultFormat(it) }) { dialog = null }
            }
            BackstageDialog.Welcome -> {
                val close = { dialog = null; welcomeForHelp = false }
                AppDialog(
                    stringResource(R.string.add_welcome),
                    onDismiss = close,
                    confirm = "HTML",
                    dismiss = null,
                    onConfirm = {
                        vm.addWelcome("html", thenHelp = welcomeForHelp)
                        close()
                        onExit()
                    },
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (welcomeForHelp) Text(stringResource(R.string.help_needs_welcome), color = c.navText)
                        Text(stringResource(R.string.welcome_formats), color = c.navText)
                        Text(
                            stringResource(R.string.as_markdown).uppercase(),
                            color = c.accent,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.clickable {
                                vm.addWelcome("cmgfm", thenHelp = welcomeForHelp)
                                close()
                                onExit()
                            }.padding(vertical = 8.dp),
                        )
                    }
                }
            }
            BackstageDialog.About -> AppDialog(
                stringResource(R.string.app_name),
                onDismiss = { dialog = null },
                confirm = stringResource(R.string.ok),
                dismiss = null,
                onConfirm = { dialog = null },
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.version, BuildConfig.VERSION_NAME), color = c.navText)
                    Text(stringResource(R.string.about_notebooks), color = c.muted)
                    Text(stringResource(R.string.about_official), color = c.muted)
                    Text(stringResource(R.string.about_licence), color = c.muted, fontSize = 13.sp)
                }
            }
            BackstageDialog.Privacy -> AppDialog(
                stringResource(R.string.privacy),
                onDismiss = { dialog = null },
                confirm = stringResource(R.string.ok),
                dismiss = null,
                onConfirm = { dialog = null },
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.privacy_internet), color = c.navText)
                    Text(stringResource(R.string.privacy_files), color = c.navText)
                    Text(stringResource(R.string.privacy_microphone), color = c.muted)
                }
            }
        }
    }
}

@Composable
private fun BackstageSidebar(current: BackstagePage, onPick: (BackstagePage) -> Unit, onExit: () -> Unit) {
    val c = LocalChrome.current
    Column(
        Modifier.width(220.dp).fillMaxHeight().verticalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 12.dp),
    ) {
        Box(
            Modifier.fillMaxWidth().heightIn(min = 38.dp)
                .background(c.widePill, RoundedCornerShape(4.dp))
                .clickable(role = Role.Button, onClick = onExit)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(stringResource(R.string.back_to_notebook), color = c.navText, fontSize = 13.sp, fontWeight = FontWeight.Medium, maxLines = 1)
        }
        Spacer(Modifier.height(10.dp))
        for (page in BackstagePage.entries) {
            if (page == BackstagePage.SaveCopy || page == BackstagePage.Account) {
                Spacer(Modifier.height(6.dp))
                Box(Modifier.fillMaxWidth().height(1.dp).background(c.divider))
                Spacer(Modifier.height(6.dp))
            }
            BackstageNavItem(stringResource(page.labelRes), selected = page == current) { onPick(page) }
        }
    }
}

@Composable
private fun BackstageNavItem(label: String, selected: Boolean, onClick: () -> Unit) {
    val c = LocalChrome.current
    Row(
        Modifier.fillMaxWidth().heightIn(min = 40.dp)
            .background(if (selected) c.widePillActive else Color.Transparent, RoundedCornerShape(4.dp))
            .clickable(role = Role.Tab) { onClick() }
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (selected) {
            Box(Modifier.width(3.dp).height(20.dp).background(c.accent, RoundedCornerShape(2.dp)))
            Spacer(Modifier.width(8.dp))
        }
        Text(
            label,
            color = if (selected) c.accent else c.navText,
            fontSize = 14.sp,
            fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun BackstageHeading(text: String) {
    val c = LocalChrome.current
    Text(text, color = c.navText, fontSize = 26.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(bottom = 14.dp))
}

@Composable
private fun BackstageCard(title: String? = null, content: @Composable ColumnScope.() -> Unit) {
    val c = LocalChrome.current
    Column(
        Modifier.fillMaxWidth().padding(bottom = 12.dp)
            .background(c.widePanel, RoundedCornerShape(8.dp))
            .border(1.dp, c.wideBarBorder, RoundedCornerShape(8.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (!title.isNullOrBlank()) Text(title, color = c.navText, fontSize = 15.sp, fontWeight = FontWeight.Medium)
        content()
    }
}

@Composable
private fun BackstageTextButton(
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    danger: Boolean = false,
    primary: Boolean = false,
    filled: Boolean = true,
    onClick: () -> Unit,
) {
    val c = LocalChrome.current
    val shape = RoundedCornerShape(4.dp)
    val bg = if (primary && enabled) c.accent else Color.Transparent
    val fg = when {
        !enabled -> c.muted
        danger -> c.wideDanger
        primary -> c.wideOnAccent
        else -> c.navText
    }
    Box(
        modifier.heightIn(min = 34.dp)
            .then(if (filled && !primary) Modifier.border(1.dp, if (enabled) c.wideBarBorder else c.divider, shape) else Modifier)
            .background(bg, shape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, color = fg, fontSize = 13.sp, fontWeight = FontWeight.Medium, maxLines = 1)
    }
}

@Composable
private fun BackstageRow(
    title: String,
    description: String? = null,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val c = LocalChrome.current
    Row(
        Modifier.fillMaxWidth().heightIn(min = 44.dp)
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = c.navText, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            if (!description.isNullOrBlank()) Text(description, color = c.muted, fontSize = 12.sp, lineHeight = 16.sp)
        }
        trailing?.invoke()
    }
}

@Composable
private fun BackstageRowDivider() {
    val c = LocalChrome.current
    Box(Modifier.fillMaxWidth().height(1.dp).background(c.divider))
}

@Composable
private fun BackstageScroll(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(start = 24.dp, end = 28.dp, top = 16.dp, bottom = 32.dp)) { content() }
}

@Composable
private fun InfoPage(
    vm: AppViewModel,
    ed: PageEditor?,
    backupRevision: Int,
    recycleRevision: Int,
    onPickPage: (BackstagePage) -> Unit,
    onDialog: (BackstageDialog) -> Unit,
    onBackup: () -> Unit,
    onRename: () -> Unit,
    onOrganize: () -> Unit,
    onFind: () -> Unit,
    onDelete: () -> Unit,
) {
    val c = LocalChrome.current
    val context = LocalContext.current
    val notebook = ed?.let { vm.notebookOf(it.doc.path) }
    BackstageScroll {
        BackstageHeading(stringResource(R.string.file_info))
        BackstageCard(stringResource(R.string.notebook_information)) {
            Text(stringResource(R.string.notebooks_folder), color = c.muted, fontSize = 12.sp)
            Text(vm.notebooksFolder, color = c.navText, fontSize = 13.sp)
            if (notebook != null) {
                BackstageRowDivider()
                BackstageRow(notebook.title, vm.notebooksFolder)
            }
            val page = vm.node(ed?.doc?.path.orEmpty())
            if (page != null) {
                BackstageRowDivider()
                BackstageRow(page.title.ifBlank { stringResource(R.string.untitled_page) }, stringResource(R.string.page))
            }
        }
        if (ed != null) {
            BackstageCard(stringResource(R.string.page_options)) {
                BackstageRow(stringResource(R.string.rename_page), onClick = onRename)
                BackstageRowDivider()
                BackstageRow(stringResource(R.string.organize), onClick = onOrganize)
                BackstageRowDivider()
                BackstageRow(stringResource(R.string.find_on_page), onClick = onFind)
                BackstageRowDivider()
                BackstageRow(stringResource(R.string.add_to_home), onClick = {
                    val node = vm.node(ed.doc.path)
                    if (node == null || !pinToHome(context, node)) vm.say(R.string.no_home_shortcuts)
                })
                BackstageRowDivider()
                BackstageRow(stringResource(R.string.delete_page), onClick = onDelete)
            }
        }
        BackstageCard(stringResource(R.string.backups)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BackstageTextButton(stringResource(R.string.backup_now), enabled = ed != null, onClick = onBackup)
                BackstageTextButton(stringResource(R.string.file_save_copy), onClick = { onPickPage(BackstagePage.SaveCopy) })
            }
            BackupListContent(vm, refresh = backupRevision) { onDialog(BackstageDialog.RestoreBackup(it)) }
        }
        BackstageCard(stringResource(R.string.recycle_bin)) {
            RecycleListContent(vm, notebook?.path, refresh = recycleRevision) { onDialog(BackstageDialog.Purge(it)) }
        }
    }
}

@Composable
private fun NewPage(vm: AppViewModel, onDialog: (BackstageDialog) -> Unit, onExit: () -> Unit) {
    BackstageScroll {
        BackstageHeading(stringResource(R.string.file_new))
        BackstageCard(stringResource(R.string.notebook)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BackstageTextButton(stringResource(R.string.new_notebook_title), primary = true) { onDialog(BackstageDialog.NewNotebook) }
                BackstageTextButton(stringResource(R.string.new_section_title)) { onDialog(BackstageDialog.NewSection) }
                BackstageTextButton(stringResource(R.string.new_section_group_title)) { onDialog(BackstageDialog.NewGroup) }
            }
        }
        BackstageCard(stringResource(R.string.quick_notes_title)) {
            for (kind in QuickNote.entries) {
                BackstageRow(stringResource(kind.longLabel), onClick = { vm.quickNote(kind); onExit() })
            }
        }
    }
}

@Composable
private fun OpenPage(vm: AppViewModel, onDialog: (BackstageDialog) -> Unit) {
    val c = LocalChrome.current
    val current = vm.editor?.let { vm.notebookOf(it.doc.path) }
    BackstageScroll {
        BackstageHeading(stringResource(R.string.open_a_notebook))
        BackstageCard {
            BackstageRow(stringResource(R.string.more_notebooks), onClick = { onDialog(BackstageDialog.MoreNotebooks) })
            if (current != null) {
                BackstageRowDivider()
                BackstageRow(stringResource(R.string.close_notebook), current.title, onClick = { onDialog(BackstageDialog.CloseNotebook) })
            }
        }
        Text(stringResource(R.string.recently_opened_hint), color = c.muted, fontSize = 13.sp)
    }
}

@Composable
private fun SaveCopyPage(vm: AppViewModel, ed: PageEditor?, backupRevision: Int, onPackage: () -> Unit, onBackup: () -> Unit, onDialog: (BackstageDialog) -> Unit, onShare: () -> Unit) {
    val c = LocalChrome.current
    BackstageScroll {
        BackstageHeading(stringResource(R.string.file_save_copy))
        if (ed == null) {
            Text(stringResource(R.string.no_notebook), color = c.muted, fontSize = 13.sp)
        } else {
            BackstageCard(stringResource(R.string.portable_package)) {
                Text(ed.title.ifBlank { stringResource(R.string.untitled_page) }, color = c.muted, fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BackstageTextButton(stringResource(R.string.portable_package), primary = true, onClick = onPackage)
                    BackstageTextButton(stringResource(R.string.file_share_export), onClick = onShare)
                }
            }
            BackstageCard(stringResource(R.string.backups)) {
                BackstageTextButton(stringResource(R.string.backup_now), onClick = onBackup)
                BackupListContent(vm, refresh = backupRevision) { onDialog(BackstageDialog.RestoreBackup(it)) }
            }
        }
    }
}

@Composable
private fun PrintPage(vm: AppViewModel, ed: PageEditor?, onPrintPdf: () -> Unit) {
    val c = LocalChrome.current
    BackstageScroll {
        BackstageHeading(stringResource(R.string.file_print))
        BackstageCard(stringResource(R.string.send_pdf)) {
            if (ed == null) {
                Text(stringResource(R.string.no_notebook), color = c.muted, fontSize = 13.sp)
            } else {
                Text(ed.title.ifBlank { stringResource(R.string.untitled_page) }, color = c.navText, fontSize = 14.sp)
                Text(stringResource(R.string.printout), color = c.muted, fontSize = 12.sp)
                BackstageTextButton(stringResource(R.string.file_print), primary = true, onClick = onPrintPdf)
            }
        }
    }
}

@Composable
private fun ShareExportPage(vm: AppViewModel, ed: PageEditor?, onSend: (String) -> Unit, onPackage: () -> Unit) {
    val c = LocalChrome.current
    BackstageScroll {
        BackstageHeading(stringResource(R.string.file_share_export))
        BackstageCard(stringResource(R.string.send_as)) {
            if (ed == null) {
                Text(stringResource(R.string.no_notebook), color = c.muted, fontSize = 13.sp)
            } else {
                BackstageRow(stringResource(R.string.send_pdf), onClick = { onSend("PDF") })
                BackstageRowDivider()
                BackstageRow(stringResource(R.string.send_plain_text), onClick = { onSend("Plain Text") })
                BackstageRowDivider()
                BackstageRow(stringResource(R.string.link), onClick = { onSend("Link") })
                BackstageRowDivider()
                BackstageRow(stringResource(R.string.portable_package), onClick = onPackage)
            }
        }
    }
}

@Composable
private fun AccountPage() {
    val c = LocalChrome.current
    BackstageScroll {
        BackstageHeading(stringResource(R.string.file_account))
        BackstageCard(stringResource(R.string.account_no_account_needed)) {
            Text(stringResource(R.string.account_signed_out), color = c.navText, fontSize = 13.sp)
            Text(stringResource(R.string.privacy_internet), color = c.muted, fontSize = 12.sp)
        }
    }
}

@Composable
private fun AboutPage(vm: AppViewModel, onDialog: (BackstageDialog) -> Unit, onExit: () -> Unit, onSetWelcomeForHelp: (Boolean) -> Unit) {
    val c = LocalChrome.current
    BackstageScroll {
        BackstageHeading(stringResource(R.string.about_notecraft))
        BackstageCard(stringResource(R.string.app_name)) {
            Text(stringResource(R.string.version, BuildConfig.VERSION_NAME), color = c.navText, fontSize = 14.sp)
            Text(stringResource(R.string.about_notebooks), color = c.muted, fontSize = 12.sp)
            Text(stringResource(R.string.about_official), color = c.muted, fontSize = 12.sp)
        }
        BackstageCard(stringResource(R.string.code_and_licence)) {
            Text(stringResource(R.string.about_licence), color = c.navText, fontSize = 13.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BackstageTextButton(stringResource(R.string.about)) { onDialog(BackstageDialog.About) }
                BackstageTextButton(stringResource(R.string.privacy)) { onDialog(BackstageDialog.Privacy) }
            }
        }
        BackstageCard(stringResource(R.string.help)) {
            Text(stringResource(R.string.help_hint), color = c.muted, fontSize = 12.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BackstageTextButton(stringResource(R.string.help), primary = true) {
                    if (!vm.openHelp()) {
                        onSetWelcomeForHelp(true)
                        onDialog(BackstageDialog.Welcome)
                    } else {
                        onExit()
                    }
                }
                BackstageTextButton(stringResource(R.string.add_welcome)) { onDialog(BackstageDialog.Welcome) }
            }
        }
    }
}

@Composable
private fun OptionsPage(
    vm: AppViewModel,
    category: SettingsCategory,
    onCategory: (SettingsCategory) -> Unit,
    onDialog: (BackstageDialog) -> Unit,
    onShare: () -> Unit,
) {
    val c = LocalChrome.current
    Column(Modifier.fillMaxSize()) {
        Column(Modifier.padding(start = 24.dp, top = 16.dp)) { BackstageHeading(stringResource(R.string.file_options)) }
        Row(Modifier.fillMaxSize()) {
            Column(Modifier.width(220.dp).padding(horizontal = 12.dp)) {
                for (cat in SettingsCategory.entries) {
                    BackstageNavItem(stringResource(cat.labelRes), selected = cat == category) { onCategory(cat) }
                }
            }
            Box(Modifier.width(1.dp).fillMaxHeight().background(c.divider))
            Column(Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState()).padding(start = 24.dp, end = 28.dp, top = 4.dp, bottom = 32.dp)) {
                Text(stringResource(category.labelRes), color = c.navText, fontSize = 18.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(12.dp))
                when (category) {
                    SettingsCategory.General -> GeneralOptions(vm, onDialog)
                    SettingsCategory.Pages -> PagesOptions(vm, onDialog)
                    SettingsCategory.Notebooks -> NotebooksOptions(vm, onDialog)
                    SettingsCategory.SendToNoteCraft -> SendToOptions(onShare)
                    SettingsCategory.Updates -> UpdatesOptions()
                    SettingsCategory.Privacy -> PrivacyOptions()
                }
            }
        }
    }
}

@Composable
private fun GeneralOptions(vm: AppViewModel, onDialog: (BackstageDialog) -> Unit) {
    val c = LocalChrome.current
    val themeName = mapOf(
        "light" to stringResource(R.string.theme_light),
        "dark" to stringResource(R.string.theme_dark),
        "system" to stringResource(R.string.theme_system),
    )
    BackstageCard(stringResource(R.string.appearance)) {
        BackstageRow(
            stringResource(R.string.theme),
            onClick = { onDialog(BackstageDialog.Theme) },
            trailing = { Text(themeName[vm.themeMode] ?: stringResource(R.string.theme_system), color = c.muted, fontSize = 13.sp) },
        )
    }
}

@Composable
private fun PagesOptions(vm: AppViewModel, onDialog: (BackstageDialog) -> Unit) {
    val c = LocalChrome.current
    BackstageCard(stringResource(R.string.page_layout)) {
        BackstageRow(
            stringResource(R.string.setting_format),
            onClick = { onDialog(BackstageDialog.Format) },
            trailing = { Text(if (vm.defaultFormat == "cmgfm") stringResource(R.string.markdown) else "HTML", color = c.muted, fontSize = 13.sp) },
        )
    }
    BackstageCard(stringResource(R.string.add_welcome)) {
        Text(stringResource(R.string.add_welcome_hint), color = c.muted, fontSize = 12.sp)
        BackstageTextButton(stringResource(R.string.add_welcome), primary = true) { onDialog(BackstageDialog.Welcome) }
    }
}

@Composable
private fun NotebooksOptions(vm: AppViewModel, onDialog: (BackstageDialog) -> Unit) {
    val c = LocalChrome.current
    BackstageCard(stringResource(R.string.notebook_storage)) {
        Text(vm.notebooksFolder, color = c.navText, fontSize = 13.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
        Text(stringResource(R.string.notebooks_folder_hint), color = c.muted, fontSize = 12.sp)
    }
    BackstageCard(stringResource(R.string.add_welcome)) {
        Text(stringResource(R.string.add_welcome_hint), color = c.muted, fontSize = 12.sp)
        BackstageTextButton(stringResource(R.string.add_welcome), primary = true) { onDialog(BackstageDialog.Welcome) }
    }
}

@Composable
private fun SendToOptions(onShare: () -> Unit) {
    val c = LocalChrome.current
    BackstageCard(stringResource(R.string.options_send_to)) {
        Text(stringResource(R.string.send_not_available), color = c.navText, fontSize = 13.sp)
        BackstageTextButton(stringResource(R.string.file_share_export), onClick = onShare)
    }
}

@Composable
private fun UpdatesOptions() {
    val c = LocalChrome.current
    BackstageCard(stringResource(R.string.version_and_updates)) {
        Text(stringResource(R.string.version, BuildConfig.VERSION_NAME), color = c.navText, fontSize = 13.sp)
        Text(stringResource(R.string.privacy_internet), color = c.muted, fontSize = 12.sp)
    }
}

@Composable
private fun PrivacyOptions() {
    val c = LocalChrome.current
    Text(stringResource(R.string.privacy_priority), color = c.navText, fontSize = 13.5.sp, lineHeight = 19.sp)
    Spacer(Modifier.height(12.dp))
    BackstageCard(stringResource(R.string.local_diagnostics_usage)) {
        Text(stringResource(R.string.privacy_internet), color = c.navText, fontSize = 13.sp)
        BackstageRowDivider()
        Text(stringResource(R.string.privacy_files), color = c.navText, fontSize = 13.sp)
        BackstageRowDivider()
        Text(stringResource(R.string.privacy_microphone), color = c.muted, fontSize = 12.sp)
    }
}
