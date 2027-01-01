package com.alientechsoftware.notecraft.ui.tablet

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.alientechsoftware.notecraft.R
import com.alientechsoftware.notecraft.ui.AltTextDialog
import com.alientechsoftware.notecraft.ui.AppViewModel
import com.alientechsoftware.notecraft.ui.LocalChrome
import com.alientechsoftware.notecraft.ui.NoteIcons
import com.alientechsoftware.notecraft.ui.PageEditor
import com.alientechsoftware.notecraft.ui.OrigIcons
import com.alientechsoftware.notecraft.ui.tagIcon
import com.alientechsoftware.notecraft.ui.tagLook
import java.io.File
import kotlinx.coroutines.launch

private fun defaultTaskFolder(context: android.content.Context): File =
    File(context.getExternalFilesDir(null) ?: context.filesDir, "tasks").apply { mkdirs() }

/**
 * Review tab: tagged notes summary, task (.ics) creation, alt text, Android dictation and
 * on-device reviewed dictation (SpeechRecognizer, no voice.* engine commands).
 */
@Composable
fun ReviewTab(
    vm: AppViewModel,
    ed: PageEditor,
    popover: PopoverKind?,
    setPopover: (PopoverKind?) -> Unit,
    onCloseTab: () -> Unit,
    onVoice: () -> Unit,
) {
    val c = LocalChrome.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var taskDialog by remember { mutableStateOf(false) }
    var altTarget by remember { mutableStateOf<Int?>(null) }
    fun altIndex(): Int? = ed.pictureBar?.index?.takeIf { ed.blocks.getOrNull(it)?.let { b -> b.kind == "image" || b.fileCard != null } == true }
        ?: ed.blocks.indexOfFirst { it.kind == "image" || it.fileCard != null }.takeIf { it >= 0 }
    val canAlt = ed.editable && altIndex() != null
    val readOnly = ed.doc.readOnly
    TabSubBar(onCloseTab) {
        PopoverButton(
            PopoverKind.Tags, popover, setPopover, NoteIcons.Tag, stringResource(R.string.tags_summary),
            enabled = true, title = stringResource(R.string.tags_summary), width = 430.dp,
        ) { close -> TagsSummaryContent(vm, close) }
        SubBarButton(NoteIcons.Task, stringResource(R.string.new_task), enabled = ed.editable) { taskDialog = true }
        SubBarButton(NoteIcons.Page, stringResource(R.string.alt_text), enabled = canAlt) { altTarget = altIndex() }
        SubBarButton(NoteIcons.Dictate, stringResource(R.string.voice), enabled = ed.editable, onClick = onVoice)
        PopoverButton(
            PopoverKind.LocalDictation, popover, setPopover, NoteIcons.Mic, stringResource(R.string.local_dictation),
            enabled = ed.editable, title = stringResource(R.string.local_dictation), width = 380.dp,
        ) { close -> LocalDictationContent(vm, ed, close) }
        SubBarButton(NoteIcons.Check, stringResource(R.string.read_only_toggle), active = readOnly) {
            scope.launch {
                if (vm.flushSave()) {
                    vm.runCommand("page.read_only", mapOf("path" to ed.doc.path, "locked" to (!readOnly).toString()))
                    vm.openPage(ed.doc.path)
                }
            }
        }
    }
    if (taskDialog) {
        TaskDialog(
            defaultTitle = ed.title.ifBlank { vm.node(ed.doc.path)?.title.orEmpty() },
            defaultFolder = remember { defaultTaskFolder(context).absolutePath },
            onDismiss = { taskDialog = false },
            onDone = { title, folder, due, notes ->
                taskDialog = false
                scope.launch {
                    val params = buildMap {
                        put("path", ed.doc.path)
                        put("title", title)
                        put("folder", folder)
                        if (due.isNotBlank()) put("due", due)
                        if (notes.isNotBlank()) put("notes", notes)
                    }
                    runCatching { File(folder).mkdirs() }
                    val out = vm.runCommand("task.create", params)
                    if (out != null) vm.say(R.string.task_created, engineText(out))
                }
            },
        )
    }
    altTarget?.let { index ->
        val block = ed.blocks.getOrNull(index)
        if (block == null) {
            altTarget = null
        } else {
            val file = block.fileCard
            if (block.kind == "image") {
                AltTextDialog(block.alt, onDone = { ed.setPicture(index, alt = it); vm.edited() }) { altTarget = null }
            } else if (file != null) {
                AltTextDialog(file.alt, onDone = { ed.setFileAlt(index, it); vm.edited() }) { altTarget = null }
            } else {
                altTarget = null
            }
        }
    }
}

@Composable
private fun TagsSummaryContent(vm: AppViewModel, onOpen: () -> Unit) {
    val c = LocalChrome.current
    var filter by remember { mutableStateOf<String?>(null) }
    var hits by remember { mutableStateOf<List<TagHit>?>(null) }
    LaunchedEffect(filter) {
        val params = buildMap {
            filter?.let { put("tag", it) }
            put("limit", "200")
        }
        hits = vm.runCommand("tags.find", params)?.let(::parseTagHits) ?: emptyList()
    }
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(vertical = 4.dp)) {
        for ((id, labelRes) in listOf(null to R.string.all_tags, "todo" to R.string.to_do, "important" to R.string.tag_important)) {
            val on = filter == id
            FilterChip(
                selected = on,
                onClick = { filter = id },
                label = { Text(stringResource(labelRes)) },
                modifier = Modifier.semantics { selected = on },
            )
        }
    }
    val list = hits
    if (list == null) {
        Text(stringResource(R.string.loading), color = c.wideBarMuted, fontSize = 12.sp, modifier = Modifier.padding(12.dp))
    } else if (list.isEmpty()) {
        Text(stringResource(R.string.no_results), color = c.wideBarMuted, fontSize = 12.sp, modifier = Modifier.padding(12.dp))
    } else {
        Column(Modifier.heightIn(max = 360.dp).verticalScroll(rememberScrollState())) {
            for (hit in list) {
                val (_, colour) = tagLook(hit.tag)
                val label = when (hit.tag) {
                    "todo" -> stringResource(R.string.to_do)
                    else -> PageEditor.TAGS.firstOrNull { it.first == hit.tag }?.let { stringResource(it.second) } ?: hit.label
                }
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 52.dp).clickable(role = Role.Button) { onOpen(); vm.openPage(hit.path, fromRecent = false) }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.size(28.dp), contentAlignment = Alignment.Center) {
                        Icon(if (hit.tag == "todo") OrigIcons.Todo else tagIcon(hit.tag), contentDescription = null, tint = colour, modifier = Modifier.size(19.dp))
                    }
                    Spacer(Modifier.size(8.dp))
                    Column(Modifier.weight(1f)) {
                        Text(hit.text.ifBlank { label }, color = c.wideBarText, fontSize = 13.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Text(listOf(label, hit.section, hit.page).filter { it.isNotBlank() }.joinToString(" · "), color = c.wideBarMuted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}

@Composable
private fun TaskDialog(defaultTitle: String, defaultFolder: String, onDismiss: () -> Unit, onDone: (String, String, String, String) -> Unit) {
    val c = LocalChrome.current
    var title by remember { mutableStateOf(defaultTitle) }
    var folder by remember { mutableStateOf(defaultFolder) }
    var due by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    val dueOk = due.isBlank() || Regex("""\d{4}-\d{2}-\d{2}""").matches(due.trim())
    val ok = title.isNotBlank() && folder.isNotBlank() && dueOk
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = c.widePanel,
        title = { Text(stringResource(R.string.new_task), color = c.wideBarText, fontWeight = FontWeight.Medium) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.heightIn(max = 380.dp).verticalScroll(rememberScrollState())) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text(stringResource(R.string.task_title)) }, singleLine = true)
                OutlinedTextField(value = folder, onValueChange = { folder = it }, label = { Text(stringResource(R.string.task_folder)) }, singleLine = true)
                OutlinedTextField(value = due, onValueChange = { due = it }, label = { Text(stringResource(R.string.task_due)) }, singleLine = true, isError = !dueOk)
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text(stringResource(R.string.task_notes)) }, maxLines = 3)
            }
        },
        confirmButton = {
            TextButton(enabled = ok, onClick = { onDone(title.trim(), folder.trim(), due.trim(), notes.trim()) }) {
                Text(stringResource(R.string.create).uppercase(), color = if (ok) c.accent else c.wideBarDisabled)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel).uppercase(), color = c.accent) } },
    )
}

/**
 * On-device reviewed dictation: Android SpeechRecognizer (API 31+, no network) fills an
 * editable draft; Insert commits through [PageEditor.insertDictated] as one undo step.
 */
@Composable
private fun LocalDictationContent(vm: AppViewModel, ed: PageEditor, close: () -> Unit) {
    val c = LocalChrome.current
    val context = LocalContext.current
    val available = remember {
        Build.VERSION.SDK_INT >= 31 && runCatching { SpeechRecognizer.isOnDeviceRecognitionAvailable(context) }.getOrDefault(false)
    }
    val recognizer = remember {
        if (available && Build.VERSION.SDK_INT >= 31) runCatching { SpeechRecognizer.createOnDeviceSpeechRecognizer(context) }.getOrNull() else null
    }
    val draft = remember { mutableStateOf("") }
    val partial = remember { mutableStateOf("") }
    val listening = remember { mutableStateOf(false) }
    val failed = remember { mutableStateOf(false) }
    DisposableEffect(recognizer) {
        if (recognizer != null) {
            recognizer.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: android.os.Bundle?) {}
                override fun onBeginningOfSpeech() { failed.value = false }
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() { listening.value = false }
                override fun onError(error: Int) {
                    listening.value = false
                    failed.value = true
                }
                override fun onResults(results: android.os.Bundle?) {
                    listening.value = false
                    val said = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.joinToString(" ").orEmpty().trim()
                    if (said.isNotEmpty()) {
                        draft.value = listOf(draft.value.trim(), said).filter { it.isNotEmpty() }.joinToString(" ")
                    }
                    partial.value = ""
                }
                override fun onPartialResults(partialResults: android.os.Bundle?) {
                    val part = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                    if (part.isNotEmpty()) partial.value = part
                }
                override fun onEvent(eventType: Int, params: android.os.Bundle?) {}
            })
        }
        onDispose { runCatching { recognizer?.destroy() } }
    }
    if (!available || recognizer == null) {
        Text(stringResource(R.string.dictation_unavailable), color = c.wideBarMuted, fontSize = 13.sp, modifier = Modifier.padding(12.dp))
        return
    }
    val startListening = {
        runCatching {
            val intent = android.content.Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                .putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
                .putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            recognizer.startListening(intent)
            listening.value = true
            failed.value = false
        }.onFailure { failed.value = true }
        Unit
    }
    val askMic = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) startListening() else failed.value = true
    }
    Text(stringResource(R.string.local_dictation_hint), color = c.wideBarMuted, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
        SubBarButton(
            if (listening.value) NoteIcons.Close else NoteIcons.Mic,
            stringResource(if (listening.value) R.string.stop else R.string.voice),
            active = listening.value,
        ) {
            if (listening.value) {
                runCatching { recognizer.stopListening() }
                listening.value = false
            } else if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                startListening()
            } else {
                askMic.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
        if (partial.value.isNotBlank()) {
            Text(partial.value, color = c.wideBarMuted, fontSize = 13.sp, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(start = 8.dp))
        }
    }
    if (failed.value) Text(stringResource(R.string.dictation_failed), color = c.wideDanger, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 8.dp))
    OutlinedTextField(
        value = draft.value,
        onValueChange = { draft.value = it },
        label = { Text(stringResource(R.string.dictation_draft_hint)) },
        modifier = Modifier.fillMaxWidth().heightIn(min = 96.dp).padding(vertical = 4.dp),
        maxLines = 6,
    )
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
        TextButton(onClick = { draft.value = "" }) { Text(stringResource(R.string.discard).uppercase(), color = c.wideBarMuted) }
        TextButton(
            enabled = draft.value.isNotBlank() && ed.editable,
            onClick = {
                ed.insertDictated(draft.value)
                vm.edited()
                draft.value = ""
                close()
            },
        ) { Text(stringResource(R.string.insert).uppercase(), color = if (draft.value.isNotBlank()) c.accent else c.wideBarDisabled) }
    }
}
