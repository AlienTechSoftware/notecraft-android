package com.alientechsoftware.notecraft.ui.tablet

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alientechsoftware.notecraft.R
import com.alientechsoftware.notecraft.ui.DarkChrome
import com.alientechsoftware.notecraft.ui.LightChrome
import com.alientechsoftware.notecraft.ui.LocalChrome
import com.alientechsoftware.notecraft.ui.MenuText
import com.alientechsoftware.notecraft.ui.NoteIcons
import kotlin.math.roundToInt

/** The string resource naming a tab; the tab's identity is always [TabKey], never this text. */
fun TabKey.labelRes(): Int = when (this) {
    TabKey.File -> R.string.tab_file
    TabKey.Home -> R.string.tab_home
    TabKey.Insert -> R.string.tab_insert
    TabKey.Draw -> R.string.tab_draw
    TabKey.History -> R.string.tab_history
    TabKey.Review -> R.string.tab_review
    TabKey.View -> R.string.tab_view
}

/** The chrome tokens chosen by an explicit design theme flag, or the app's current theme. */
@Composable
internal fun chromeFor(darkTheme: Boolean) = LocalChrome.current.let { base ->
    if (darkTheme == base.dark) base else if (darkTheme) DarkChrome else LightChrome
}

/**
 * The tablet top chrome: the real status-bar inset, then a 48 dp bar with the navigation
 * button and notebook breadcrumb, the segmented seven-tab pill, and undo/redo/search/share/
 * focus/more. Narrower tablet windows scroll the pill and keep the remaining actions in More.
 */
@Composable
fun TabletTopChrome(
    activeTab: TabKey?,
    darkTheme: Boolean = LocalChrome.current.dark,
    onSelectTab: (TabKey) -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onSearch: () -> Unit,
    onShare: () -> Unit,
    onFocus: () -> Unit,
    onMore: () -> Unit,
    notebook: String = "",
    section: String = "",
    canUndo: Boolean = true,
    canRedo: Boolean = true,
    onToggleSidebar: () -> Unit,
    moreOpen: Boolean = false,
    onMoreDismiss: () -> Unit = {},
    moreContent: (@Composable ColumnScope.(close: () -> Unit) -> Unit)? = null,
) {
    val c = chromeFor(darkTheme)
    Column(Modifier.fillMaxWidth().background(c.wideBar)) {
        Spacer(Modifier.fillMaxWidth().windowInsetsTopHeight(WindowInsets.statusBars).background(c.wideBar))
        BoxWithConstraints(Modifier.fillMaxWidth().height(48.dp)) {
            val wide = maxWidth >= 900.dp
            val breadcrumb = listOf(notebook, section).filter { it.isNotBlank() }.joinToString(" › ")
            Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                Row(Modifier.fillMaxHeight(), verticalAlignment = Alignment.CenterVertically) {
                    TopIcon(
                        NoteIcons.Menu,
                        stringResource(R.string.navigation),
                        onClick = onToggleSidebar,
                    )
                    if (wide) {
                        Spacer(Modifier.width(8.dp))
                        Text(
                            breadcrumb,
                            color = c.wideBarText,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.widthIn(max = 250.dp),
                        )
                        Spacer(Modifier.width(12.dp))
                    } else {
                        Spacer(Modifier.width(6.dp))
                    }
                }
                Box(
                    Modifier.weight(1f).fillMaxHeight().padding(horizontal = 6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(
                        Modifier.horizontalScroll(rememberScrollState())
                            .background(c.widePill, RoundedCornerShape(19.dp))
                            .padding(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        for (tab in TabKey.entries) {
                            val on = tab == activeTab
                            val label = stringResource(tab.labelRes())
                            Box(
                                Modifier.height(32.dp)
                                    .background(if (on) c.accent else Color.Transparent, RoundedCornerShape(16.dp))
                                    .clickable(role = Role.Tab, onClickLabel = label) { onSelectTab(tab) }
                                    .semantics { selected = on; contentDescription = label }
                                    .padding(horizontal = 13.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    label,
                                    color = if (on) c.wideOnAccent else c.wideBarText,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
                Row(Modifier.fillMaxHeight(), verticalAlignment = Alignment.CenterVertically) {
                    TopIcon(NoteIcons.Undo, stringResource(R.string.undo), enabled = canUndo, onClick = onUndo)
                    TopIcon(NoteIcons.Redo, stringResource(R.string.redo), enabled = canRedo, onClick = onRedo)
                    if (wide) {
                        TopIcon(NoteIcons.Search, stringResource(R.string.search), onClick = onSearch)
                        TopIcon(NoteIcons.Forward, stringResource(R.string.send), onClick = onShare)
                        TopIcon(NoteIcons.Focus, stringResource(R.string.focus_mode), onClick = onFocus)
                    }
                    Box {
                        TopIcon(NoteIcons.More, stringResource(R.string.more_options), onClick = { if (moreOpen) onMoreDismiss() else onMore() })
                        if (moreContent != null) {
                            TabletPopover(
                                expanded = moreOpen,
                                onDismiss = onMoreDismiss,
                                title = stringResource(R.string.more_options),
                                width = 310.dp,
                            ) { close -> moreContent(close) }
                        }
                    }
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(c.wideBarBorder))
    }
}

@Composable
internal fun TopIcon(
    icon: ImageVector,
    label: String,
    enabled: Boolean = true,
    tint: Color? = null,
    onClick: () -> Unit,
) {
    val c = LocalChrome.current
    val ink = tint ?: if (enabled) c.wideBarText else c.wideBarDisabled
    Box(
        Modifier.size(48.dp).minimumInteractiveComponentSize()
            .clickable(enabled = enabled, role = Role.Button, onClickLabel = label, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = label, tint = ink, modifier = Modifier.size(21.dp))
    }
}

/** Zoom pill: minus, percentage (resets 100%), plus, and fit menu. */
@Composable
fun ZoomControlPill(
    zoom: Float,
    onZoomChange: (Float) -> Unit,
    onReset100: () -> Unit,
    onFitWidth: () -> Unit,
    onFitPage: () -> Unit,
) {
    val c = LocalChrome.current
    val shape = RoundedCornerShape(24.dp)
    var menu by remember { mutableStateOf(false) }
    Row(
        Modifier.height(48.dp).shadow(4.dp, shape).background(c.widePanel, shape).border(1.dp, c.wideBarBorder, shape).padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TopIcon(NoteIcons.Minus, stringResource(R.string.zoom_out), tint = c.wideBarText) { onZoomChange((zoom / 1.25f).coerceAtLeast(0.5f)) }
        val percent = "${(zoom * 100).roundToInt()}%"
        Box(
            Modifier.height(48.dp).clickable(role = Role.Button, onClickLabel = stringResource(R.string.zoom_100), onClick = onReset100)
                .padding(horizontal = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(percent, color = c.wideBarText, fontSize = 15.sp, fontWeight = FontWeight.Medium)
        }
        TopIcon(NoteIcons.Plus, stringResource(R.string.zoom_in), tint = c.wideBarText) { onZoomChange((zoom * 1.25f).coerceAtMost(3f)) }
        Box(Modifier.width(1.dp).height(26.dp).background(c.wideBarBorder))
        Box {
            TopIcon(NoteIcons.Zoom, stringResource(R.string.zoom_fit), tint = c.wideBarText) { menu = true }
            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }, containerColor = c.widePanel) {
                MenuText(stringResource(R.string.zoom_100)) { menu = false; onReset100() }
                MenuText(stringResource(R.string.fit_width)) { menu = false; onFitWidth() }
                MenuText(stringResource(R.string.fit_page)) { menu = false; onFitPage() }
            }
        }
    }
}

/** A pill floating over the canvas with a minimum 48 dp target for its controls. */
@Composable
internal fun FloatingPill(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val c = LocalChrome.current
    val shape = RoundedCornerShape(24.dp)
    Box(
        modifier.height(48.dp).shadow(4.dp, shape).background(c.widePanel, shape).border(1.dp, c.wideBarBorder, shape),
        contentAlignment = Alignment.Center,
    ) { content() }
}
