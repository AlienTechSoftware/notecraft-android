package com.alientechsoftware.notecraft.ui

import androidx.annotation.StringRes
import android.content.Context
import android.content.Intent
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import com.alientechsoftware.notecraft.MainActivity
import com.alientechsoftware.notecraft.R
import com.alientechsoftware.notecraft.engine.TreeNode

/** The extra a home-screen shortcut carries: the path of the page or section it opens. */
const val EXTRA_OPEN = "com.alientechsoftware.notecraft.OPEN"

/**
 * Add to Home screen: asks the launcher to pin a shortcut that opens [node], a page or a
 * section. False when the launcher takes no pinned shortcuts.
 */
fun pinToHome(context: Context, node: TreeNode): Boolean {
    if (!ShortcutManagerCompat.isRequestPinShortcutSupported(context)) return false
    val name = node.title.ifBlank { context.getString(if (node.isPage) R.string.untitled_page else R.string.section) }
    val open = Intent(context, MainActivity::class.java)
        .setAction(Intent.ACTION_VIEW)
        .putExtra(EXTRA_OPEN, node.path)
        // The window already open takes it (onNewIntent), so the page on it is saved as it is left.
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    val shortcut = ShortcutInfoCompat.Builder(context, "open:${node.path}")
        .setShortLabel(name.take(24))
        .setLongLabel(name.take(48))
        .setIcon(IconCompat.createWithResource(context, R.mipmap.ic_launcher))
        .setIntent(open)
        .build()
    return ShortcutManagerCompat.requestPinShortcut(context, shortcut, null)
}

/** What an app-icon shortcut starts: a page to write on, a to-do list, a photo or a recording. */
enum class QuickNote(@StringRes val label: Int, @StringRes val longLabel: Int, val icon: Int) {
    Note(R.string.quick_note, R.string.quick_note_long, R.drawable.quick_note),
    ToDo(R.string.quick_list, R.string.quick_list_long, R.drawable.quick_list),
    Photo(R.string.quick_photo, R.string.quick_photo_long, R.drawable.quick_photo),
    Audio(R.string.quick_audio, R.string.quick_audio_long, R.drawable.quick_audio),
}

/** The action of the app-icon shortcut for a [QuickNote], by its name. */
private const val QUICK = "com.alientechsoftware.notecraft.action.QUICK_"

/**
 * The app icon's shortcuts (a long press on it), each a new page in the default section. Set
 * from code rather than a resource file, so a debug build's shortcuts open the debug build.
 */
fun publishQuickNotes(context: Context) {
    val shortcuts = QuickNote.entries.mapIndexed { rank, kind ->
        ShortcutInfoCompat.Builder(context, "quick-${kind.name.lowercase()}")
            .setShortLabel(context.getString(kind.label))
            .setLongLabel(context.getString(kind.longLabel))
            .setIcon(IconCompat.createWithResource(context, kind.icon))
            .setIntent(quickIntent(context, kind))
            .setRank(rank)
            .build()
    }
    // The launcher may limit how often they are set; the ones it has are kept then.
    runCatching { ShortcutManagerCompat.setDynamicShortcuts(context, shortcuts) }
}

/** What opens the app for a new [kind] of note, from the app icon or the quick-capture widget. */
fun quickIntent(context: Context, kind: QuickNote): Intent = Intent(context, MainActivity::class.java).setAction(QUICK + kind.name.uppercase())

/** The quick note an intent's [action] asks for, when it is one of the app icon's shortcuts. */
fun quickNoteFor(action: String?): QuickNote? = QuickNote.entries.firstOrNull { action == QUICK + it.name.uppercase() }
