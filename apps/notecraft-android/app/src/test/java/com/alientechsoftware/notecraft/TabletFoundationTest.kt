package com.alientechsoftware.notecraft

import com.alientechsoftware.notecraft.engine.TreeNode
import com.alientechsoftware.notecraft.ui.isCompactWidth
import com.alientechsoftware.notecraft.ui.tablet.BackAction
import com.alientechsoftware.notecraft.ui.tablet.BackResult
import com.alientechsoftware.notecraft.ui.tablet.EditorMode
import com.alientechsoftware.notecraft.ui.tablet.siblingDropBefore
import com.alientechsoftware.notecraft.ui.tablet.PopoverKind
import com.alientechsoftware.notecraft.ui.tablet.SidebarExpansionState
import com.alientechsoftware.notecraft.ui.tablet.TabKey
import com.alientechsoftware.notecraft.ui.tablet.TabletUiState
import com.alientechsoftware.notecraft.ui.tablet.openPopover
import com.alientechsoftware.notecraft.ui.tablet.reduceBack
import com.alientechsoftware.notecraft.ui.tablet.selectTab
import com.alientechsoftware.notecraft.ui.tablet.sidebarRows
import com.alientechsoftware.notecraft.ui.tablet.usesInkUndo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TabletFoundationTest {
    @Test
    fun theBreakpointUsesTheWindowWidthNotTheSmallestSide() {
        assertTrue(isCompactWidth(360))
        assertTrue(isCompactWidth(599))
        assertFalse(isCompactWidth(600))
        assertFalse(isCompactWidth(800))
        assertFalse(isCompactWidth(1280))
    }

    @Test
    fun inkUndoFollowsTheActiveDrawingToolNotTheTab() {
        assertFalse(usesInkUndo(null, EditorMode.Text))
        assertTrue(usesInkUndo(0, EditorMode.Text))
        assertTrue(usesInkUndo(0, EditorMode.Ink))
        assertTrue(usesInkUndo(4, EditorMode.Ink))
        assertTrue(usesInkUndo(null, EditorMode.Ink))
        assertFalse(usesInkUndo(null, EditorMode.Link))
    }

    @Test
    fun backCascadeClosesOneLayerAtATimeInOrder() {
        val dirty = TabletUiState(
            activeTab = TabKey.Draw,
            popover = PopoverKind.InkColor(1),
            focusMode = true,
            hasInkSelection = true,
            linkBarOpen = true,
            pictureBarOpen = true,
            findOpen = true,
            drawerOverlayOpen = true,
            mode = EditorMode.Ink,
        )
        var state = dirty
        var result = reduceBack(state)
        assertEquals(BackAction.ClosePopover, result.action)
        assertNull(result.state.popover)
        state = result.state

        result = reduceBack(state)
        assertEquals(BackAction.ExitFocus, result.action)
        assertFalse(result.state.focusMode)
        state = result.state

        result = reduceBack(state)
        assertEquals(BackAction.ClearSelection, result.action)
        assertFalse(result.state.hasInkSelection || result.state.linkBarOpen || result.state.pictureBarOpen)
        state = result.state

        result = reduceBack(state)
        assertEquals(BackAction.CloseFind, result.action)
        assertFalse(result.state.findOpen)
        state = result.state

        result = reduceBack(state)
        assertEquals(BackAction.CloseTab, result.action)
        assertNull(result.state.activeTab)
        state = result.state

        result = reduceBack(state)
        assertEquals(BackAction.CloseDrawer, result.action)
        assertFalse(result.state.drawerOverlayOpen)
        state = result.state

        result = reduceBack(state)
        assertEquals(BackAction.ResetMode, result.action)
        assertEquals(EditorMode.Text, result.state.mode)
        state = result.state

        assertEquals(BackResult(state, BackAction.Delegate), reduceBack(state))
    }

    @Test
    fun tabsToggleAndPopoverIsSingle() {
        val s = openPopover(selectTab(TabletUiState(), TabKey.Home), PopoverKind.Font)
        assertEquals(TabKey.Home, s.activeTab)
        assertEquals(PopoverKind.Font, s.popover)
        assertEquals(PopoverKind.TextColor, openPopover(s, PopoverKind.TextColor).popover)
        val closed = selectTab(s, TabKey.Home)
        assertNull(closed.activeTab)
        assertNull(closed.popover)
    }

    private fun node(path: String, kind: String, title: String = "", children: List<TreeNode> = emptyList()) =
        TreeNode(path = path, kind = kind, title = title, color = null, format = null, id = "", readOnly = false, children = children)

    @Test
    fun sidebarNestsSectionsAndGroupsUnderNotebooksAndCollapsesThem() {
        val start = node("/nb/start", "section", "Start here")
        val how = node("/nb/en/how", "section", "How to")
        val english = node("/nb/en", "section-group", "English", listOf(how))
        val german = node("/nb/de", "section-group", "Deutsch")
        val welcome = node("/nb", "notebook", "Welcome", listOf(start, english, german))
        val other = node("/other", "notebook", "Other", listOf(node("/other/topic", "section", "Topic")))
        val expansion = SidebarExpansionState()
        val rows = sidebarRows(listOf(welcome, other), dark = false) {
            expansion.isExpanded(it, "/nb/en/how")
        }
        assertEquals(listOf("/nb", "/nb/start", "/nb/en", "/nb/en/how", "/nb/de", "/other", "/other/topic"), rows.map { it.id })
        assertTrue(rows[0].isNotebook)
        assertEquals(0, rows[0].depth)
        assertTrue(rows[0].expanded)
        assertEquals(1, rows[1].depth)
        assertTrue(rows[2].isGroup)
        assertTrue(rows[2].expanded)
        assertEquals(2, rows[3].depth)
        assertFalse(rows[4].expanded)

        expansion.toggle(welcome, "/nb/en/how")
        val collapsed = sidebarRows(listOf(welcome, other), dark = false) {
            expansion.isExpanded(it, "/nb/en/how")
        }
        assertEquals(listOf("/nb", "/other", "/other/topic"), collapsed.map { it.id })
        assertFalse(collapsed[0].expanded)

        expansion.toggle(welcome, "/nb/en/how")
        assertTrue(expansion.isExpanded(welcome, "/nb/en/how"))
    }

    @Test
    fun sidebarDropResolvesToSiblingRowsAndIgnoresOwnDescendants() {
        val parents = mapOf("G" to "/nb", "G/S" to "G", "T" to "/nb", "T/X" to "T", "U" to "/nb")
        val sections = listOf("G", "T", "U")
        // Dropping a group on its own child does not move it.
        assertNull(siblingDropBefore("G", "G/S", sections) { parents[it] })
        // Dropping it on the next sibling places it after that sibling's subtree.
        assertEquals("U", siblingDropBefore("G", "T", sections) { parents[it] })
        assertEquals("U", siblingDropBefore("G", "T/X", sections) { parents[it] })
        // Moving up places before the target sibling.
        assertEquals("T", siblingDropBefore("U", "T", sections) { parents[it] })
    }
}
