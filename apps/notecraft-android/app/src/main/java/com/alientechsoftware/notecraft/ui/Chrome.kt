package com.alientechsoftware.notecraft.ui

import androidx.compose.ui.res.stringResource
import com.alientechsoftware.notecraft.R
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.PopupProperties

// The frame's measurements, in dp at the phone's size: the bar, the ribbon's tabs and its row.
val BAR_HEIGHT = 64.dp

/** Compact windows (phones) are under 600 dp wide; Medium and wider get the tablet shell. */
fun isCompactWidth(widthDp: Int): Boolean = widthDp < 600

/**
 * The window's width in dp from the current window's container size, falling back to the
 * configuration's screen width when no laid-out window has reported a size yet.
 */
@Composable
fun windowWidthDp(): Int {
    val size = LocalWindowInfo.current.containerSize
    val density = LocalDensity.current
    if (size.width > 0) return with(density) { size.width.toDp().value }.toInt()
    return LocalConfiguration.current.screenWidthDp
}

/**
 * Compact windows (under 600 dp across the current window) get one list at a time, a plain bar
 * on the page and a row of commands on the keyboard, as phone note apps lay them out; wider
 * windows get the tablet shell with the two-column sidebar, floating pen dock and tab pill.
 */
@Composable
fun isNarrow(): Boolean = isCompactWidth(windowWidthDp())

/** The coloured bar's height: a phone's 56 dp when narrow, 64 dp otherwise. */
@Composable
fun barHeight(): Dp = if (isNarrow()) 56.dp else BAR_HEIGHT
private val BAR_ICON_WIDTH = 48.dp

/** The status bar's band, in the bar's darker colour, drawn under the clock and the icons. */
@Composable
fun StatusStrip() {
    Box(Modifier.fillMaxWidth().windowInsetsTopHeight(WindowInsets.statusBars).background(LocalChrome.current.statusBar))
}

/** The coloured bar at the top: an optional button at the left, a title, then icons at the right. */
@Composable
fun TopBar(
    title: String,
    navIcon: ImageVector? = null,
    navLabel: String = "",
    onNav: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val c = LocalChrome.current
    Row(Modifier.fillMaxWidth().height(barHeight()).background(c.bar), verticalAlignment = Alignment.CenterVertically) {
        if (navIcon != null && onNav != null) {
            BarIcon(navIcon, navLabel, onClick = onNav, modifier = Modifier.width(56.dp))
            Spacer(Modifier.width(16.dp))
        } else {
            Spacer(Modifier.width(16.dp))
        }
        Text(
            title,
            color = c.onBar,
            fontSize = 21.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        actions()
        Spacer(Modifier.width(2.dp))
    }
}

/** An icon in the bar; greyed and still when [enabled] is false. */
@Composable
fun BarIcon(icon: ImageVector, label: String, enabled: Boolean = true, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val c = LocalChrome.current
    Box(
        modifier.width(BAR_ICON_WIDTH).fillMaxHeight().clickable(enabled = enabled, role = Role.Button, onClickLabel = label, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = label, tint = if (enabled) c.onBar else c.onBarDim, modifier = Modifier.size(24.dp))
    }
}

/** The bar's More options button and its menu. */
@Composable
fun BarMenu(items: List<Pair<String, () -> Unit>>, enabled: (String) -> Boolean = { true }) {
    var open by remember { mutableStateOf(false) }
    Box {
        BarIcon(NoteIcons.More, stringResource(R.string.more_options)) { open = true }
        AppMenu(open, onDismiss = { open = false }) {
            for ((label, action) in items) MenuText(label, enabled = enabled(label)) { open = false; action() }
        }
    }
}

/** A popup menu in the frame's colours: square, black in the dark and white in the light. */
@Composable
fun AppMenu(open: Boolean, onDismiss: () -> Unit, keepKeyboard: Boolean = false, content: @Composable ColumnScope.() -> Unit) {
    val c = LocalChrome.current
    // Such a menu doesn't take the keys, so Back would go past it to the page: it closes the menu
    // first, as with any other (once the keyboard, which takes Back first, is down).
    if (open && keepKeyboard) BackHandler(onBack = onDismiss)
    DropdownMenu(
        expanded = open,
        onDismissRequest = onDismiss,
        containerColor = c.menu,
        shape = RectangleShape,
        // A menu opened while typing leaves the keyboard and the caret where they are.
        properties = PopupProperties(focusable = !keepKeyboard),
        content = content,
    )
}

@Composable
fun MenuText(label: String, selected: Boolean = false, enabled: Boolean = true, onClick: () -> Unit) {
    val c = LocalChrome.current
    DropdownMenuItem(
        text = { Text(label, color = if (enabled) c.navText else c.ribbonDisabled, fontSize = 16.sp, fontWeight = if (selected) FontWeight.Bold else null) },
        onClick = onClick,
        enabled = enabled,
        modifier = if (selected) Modifier.background(c.menuSelected) else Modifier,
    )
}

/** Dims what is behind an action: columns not being acted on, while a row is held. */
fun Modifier.dimmed(on: Boolean) = if (on) alpha(0.38f) else this

/**
 * A dialog that asks for a name, as phones ask: the question, one underlined field, and two
 * upper-case buttons at the right.
 */
@Composable
fun NameDialog(
    title: String,
    label: String,
    initial: String,
    confirm: String,
    onDone: (String) -> Unit,
    onDismiss: () -> Unit,
    check: (String) -> Int? = ::nameProblem,
) {
    var text by remember { mutableStateOf(initial) }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }
    val problem = if (text.isBlank()) null else check(text)
    val usable = text.isNotBlank() && problem == null
    val ok = { if (usable) { onDone(text.trim()); onDismiss() } }
    AppDialog(
        title = title,
        onDismiss = onDismiss,
        confirm = confirm,
        confirmEnabled = usable,
        onConfirm = ok,
    ) {
        Column {
            UnderlinedField(text, { text = it }, label, Modifier.focusRequester(focus), onDone = ok)
            if (problem != null) {
                Text(stringResource(problem, NAME_FORBIDDEN.toList().joinToString(" ")), color = if (LocalChrome.current.dark) Color(0xFFFF8A80) else Color(0xFFC62828), fontSize = 13.sp, modifier = Modifier.padding(top = 6.dp))
            }
        }
    }
}

/** Characters a notebook, section or section group name can't hold (file systems and links trip on them). */
const val NAME_FORBIDDEN = "\\/#&?*:<>|\"%"

/**
 * What is wrong with a notebook, section or section group name (a string resource), or null when it is fine: after
 * trimming it must not be empty, hold any of [NAME_FORBIDDEN], or start or end with a dot.
 */
fun nameProblem(name: String): Int? {
    val t = name.trim()
    return when {
        t.isEmpty() -> R.string.name_empty
        t.any { it in NAME_FORBIDDEN } -> R.string.name_forbidden
        t.startsWith('.') || t.endsWith('.') -> R.string.name_dot
        else -> null
    }
}

@Composable
fun UnderlinedField(value: String, onChange: (String) -> Unit, label: String, modifier: Modifier = Modifier, onDone: () -> Unit = {}) {
    val c = LocalChrome.current
    TextField(
        value = value,
        onValueChange = onChange,
        placeholder = { Text(label, color = c.muted) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { onDone() }),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            focusedIndicatorColor = c.accent,
            cursorColor = c.accent,
        ),
        modifier = modifier.fillMaxWidth(),
    )
}

/**
 * A list to pick from, as the phone's list dialogs are: a title and rows of choices and no
 * buttons; Back or a tap outside closes it. With [selected], each row has a round mark and the
 * chosen one's is filled. 389 dp across where the screen has room, rows 48 dp high.
 */
@Composable
fun ListDialog(
    title: String,
    options: List<String>,
    label: (String) -> String = { it },
    selected: String? = null,
    onPick: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val c = LocalChrome.current
    val screen = LocalConfiguration.current.screenWidthDp.dp
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss, properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            Modifier.width(minOf(389.dp, screen - 32.dp))
                .background(if (c.dark) Color(0xFF141414) else Color.White, androidx.compose.foundation.shape.RoundedCornerShape(2.dp))
                .verticalScroll(rememberScrollState())
                .padding(top = 18.dp, bottom = 8.dp),
        ) {
            Box(Modifier.padding(horizontal = 24.dp).height(27.dp), contentAlignment = Alignment.CenterStart) {
                Text(
                    title, fontSize = 20.sp, letterSpacing = 0.sp, fontWeight = FontWeight.Medium, color = dialogTitleColour(c), maxLines = 1,
                    overflow = TextOverflow.Ellipsis, modifier = Modifier.offset(y = 1.dp),
                )
            }
            Spacer(Modifier.height(8.dp))
            for (o in options) {
                Row(
                    Modifier.fillMaxWidth().height(48.dp)
                        .clickable(role = if (selected != null) Role.RadioButton else Role.Button) { onPick(o); onDismiss() }
                        .padding(start = if (selected != null) 18.dp else 24.dp, end = 24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (selected != null) {
                        RadioMark(o == selected)
                        Spacer(Modifier.width(7.dp))
                    }
                    Text(label(o), fontSize = 14.sp, letterSpacing = 0.sp, color = c.navText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

/** A choice's round mark: a ring, filled in the accent when chosen. */
@Composable
private fun RadioMark(on: Boolean) {
    val c = LocalChrome.current
    val ring = if (on) c.accent else if (c.dark) Color(0xFFB9B9B9) else Color(0xFF757575)
    Box(Modifier.size(20.dp).border(2.dp, ring, CircleShape), contentAlignment = Alignment.Center) {
        if (on) Box(Modifier.size(10.dp).background(c.accent, CircleShape))
    }
}

/** The app's dialog: a title, what it asks, and CANCEL and a confirming button in the accent. */
@Composable
fun AppDialog(
    title: String,
    onDismiss: () -> Unit,
    confirm: String,
    confirmEnabled: Boolean = true,
    dismiss: String? = stringResource(R.string.cancel),
    onConfirm: () -> Unit,
    content: @Composable () -> Unit,
) {
    val c = LocalChrome.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = if (c.dark) Color(0xFF2B2B2B) else Color.White,
        shape = androidx.compose.foundation.shape.RoundedCornerShape(4.dp),
        title = { Text(title, fontSize = 20.sp, fontWeight = FontWeight.Medium, color = c.navText) },
        text = content,
        confirmButton = {
            TextButton(enabled = confirmEnabled, onClick = onConfirm) {
                Text(confirm.uppercase(), color = if (confirmEnabled) c.accent else c.muted, fontWeight = FontWeight.Medium)
            }
        },
        dismissButton = dismiss?.let { label -> { TextButton(onClick = onDismiss) { Text(label.uppercase(), color = c.accent, fontWeight = FontWeight.Medium) } } },
    )
}
