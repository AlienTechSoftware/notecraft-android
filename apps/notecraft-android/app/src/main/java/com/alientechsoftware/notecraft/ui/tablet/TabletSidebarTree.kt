package com.alientechsoftware.notecraft.ui.tablet

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import com.alientechsoftware.notecraft.engine.TreeNode
import com.alientechsoftware.notecraft.ui.NoteColors

/**
 * Flattens the notebooks, their section groups and their sections into the rows of the first
 * sidebar column. Notebooks sit at the top level; everything inside them is indented one level
 * per folder and hidden while its container is collapsed.
 */
internal fun sidebarRows(
    tree: List<TreeNode>,
    dark: Boolean,
    isExpanded: (TreeNode) -> Boolean,
): List<SidebarSection> {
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
                val hasKids = child.children.any { it.isSection || it.isGroup }
                val open = hasKids && isExpanded(child)
                out += SidebarSection(
                    id = child.path,
                    title = child.title,
                    color = NoteColors.of(child.color, index, dark),
                    isGroup = true,
                    depth = depth,
                    hasChildren = hasKids,
                    expanded = open,
                )
                index++
                if (open) walk(child, depth + 1)
            }
        }
    }
    tree.forEachIndexed { nbIndex, nb ->
        val hasKids = nb.children.any { it.isSection || it.isGroup }
        val open = hasKids && isExpanded(nb)
        out += SidebarSection(
            id = nb.path,
            title = nb.title,
            color = NoteColors.of(nb.color, nbIndex, dark),
            isNotebook = true,
            depth = 0,
            hasChildren = hasKids,
            expanded = open,
        )
        if (open) walk(nb, 1)
    }
    return out
}

/**
 * Which notebooks and section groups the sidebar has open. Notebooks start open, and the folders
 * above the chosen section start open so it is visible; tapping a disclosure arrow or a folder
 * row flips its own state.
 */
@Stable
internal class SidebarExpansionState {
    private val overrides = mutableStateMapOf<String, Boolean>()

    fun isExpanded(node: TreeNode, selected: String?): Boolean =
        overrides[node.path] ?: (
            node.isNotebook ||
                (selected != null && selected != node.path && selected.startsWith(node.path.trimEnd('/') + "/"))
            )

    fun toggle(node: TreeNode, selected: String?) {
        overrides[node.path] = !isExpanded(node, selected)
    }
}

@Composable
internal fun rememberSidebarExpansionState(): SidebarExpansionState =
    remember { SidebarExpansionState() }
