package com.alientechsoftware.notecraft.ui.tablet

import org.json.JSONArray
import org.json.JSONObject
import org.json.JSONTokener

/** Unquotes a JSON string engine output, leaving an already-plain value as it was. */
fun engineText(raw: String?): String {
    if (raw == null) return ""
    val value = runCatching { JSONTokener(raw).nextValue() }.getOrNull()
    return when (value) {
        is String -> value
        null -> ""
        else -> value.toString()
    }
}

/** One saved version of the open page (`page.versions`). */
data class PageVersion(val id: String, val created: String, val bytes: Long, val files: Int?)

fun parseVersions(json: String): List<PageVersion> = runCatching {
    JSONArray(json).let { array ->
        (0 until array.length()).mapNotNull { i ->
            val o = array.optJSONObject(i) ?: return@mapNotNull null
            val id = o.optString("id")
            if (id.isBlank()) return@mapNotNull null
            PageVersion(
                id = id,
                created = o.optString("created"),
                bytes = o.optLong("bytes", 0),
                files = if (o.has("files") && !o.isNull("files")) o.optInt("files") else null,
            )
        }
    }
}.getOrDefault(emptyList())

/** A tagged line from `tags.find`. */
data class TagHit(
    val path: String,
    val page: String,
    val section: String,
    val tag: String,
    val label: String,
    val text: String,
    val done: Boolean?,
    val block: Int,
)

fun parseTagHits(json: String): List<TagHit> = runCatching {
    JSONArray(json).let { array ->
        (0 until array.length()).mapNotNull { i ->
            val o = array.optJSONObject(i) ?: return@mapNotNull null
            TagHit(
                path = o.optString("path"),
                page = o.optString("page"),
                section = o.optString("section"),
                tag = o.optString("tag"),
                label = o.optString("label"),
                text = o.optString("text"),
                done = if (o.has("done") && !o.isNull("done")) o.optBoolean("done") else null,
                block = o.optInt("block", 0),
            )
        }
    }
}.getOrDefault(emptyList())

/** One item in a notebook's recycle bin (`recycle.list`). */
data class RecycledItem(val id: String, val title: String, val deleted: String, val count: Int, val kind: String, val original: String)

fun parseRecycled(json: String): List<RecycledItem> = runCatching {
    JSONArray(json).let { array ->
        (0 until array.length()).mapNotNull { i ->
            val o = array.optJSONObject(i) ?: return@mapNotNull null
            val id = o.optString("id")
            if (id.isBlank()) return@mapNotNull null
            RecycledItem(id, o.optString("title"), o.optString("deleted"), o.optInt("count", 1), o.optString("kind"), o.optString("original"))
        }
    }
}.getOrDefault(emptyList())

/** One backup snapshot (`backup.list`). */
data class BackupItem(val path: String, val notebook: String, val title: String, val created: String, val pages: Int, val bytes: Long)

fun parseBackups(json: String): List<BackupItem> = runCatching {
    JSONArray(json).let { array ->
        (0 until array.length()).mapNotNull { i ->
            val o = array.optJSONObject(i) ?: return@mapNotNull null
            val path = o.optString("path")
            if (path.isBlank()) return@mapNotNull null
            BackupItem(path, o.optString("notebook"), o.optString("title"), o.optString("created"), o.optInt("pages", 0), o.optLong("bytes", 0))
        }
    }
}.getOrDefault(emptyList())

/** A page template line from `page.templates` (`id\tcategory\tname`). */
data class TemplateInfo(val id: String, val category: String, val name: String)

fun parseTemplates(text: String): List<TemplateInfo> = text.lineSequence().mapNotNull { line ->
    val parts = line.split('\t')
    if (parts.size < 3) return@mapNotNull null
    val id = parts[0].trim()
    if (id.isEmpty()) return@mapNotNull null
    TemplateInfo(id, parts[1].trim(), parts[2].trim())
}.toList()

/** Parses an export.prepare summary, returning the fields shown before writing. */
data class ExportSummary(val title: String, val pages: Int, val bytes: Long, val files: Int, val formats: Int)

fun parseExportSummary(json: String): ExportSummary? = runCatching {
    val o = JSONTokener(engineText(json)).nextValue() as? JSONObject ?: return null
    ExportSummary(
        title = o.optString("title"),
        pages = o.optInt("pages", 0),
        bytes = o.optLong("bytes", 0),
        files = o.optInt("files", 0),
        formats = o.optInt("formats", 0),
    )
}.getOrNull()

/** The summary fields of an export title from engine text lines like `authors.list`. */
fun parseCountLines(text: String): List<Pair<String, Int>> = text.lineSequence().mapNotNull { line ->
    val parts = line.split('\t')
    if (parts.size < 2) return@mapNotNull null
    val n = parts[1].trim().toIntOrNull() ?: return@mapNotNull null
    parts[0].trim() to n
}.toList()
