package com.alientechsoftware.notecraft

import com.alientechsoftware.notecraft.engine.TreeNode
import com.alientechsoftware.notecraft.ui.firstOpenPagePath
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DefaultPageTest {
    private fun node(path: String, kind: String, vararg children: TreeNode) =
        TreeNode(path = path, kind = kind, title = path.substringAfterLast('/'), color = null, format = null, id = path, readOnly = false, children = children.toList())

    private val bookA = node(
        "/nb/a", "notebook",
        node("/nb/a/sec", "section",
            node("/nb/a/sec/p1", "page"),
            node("/nb/a/sec/p2", "page"),
        ),
        node("/nb/a/other", "section", node("/nb/a/other/p3", "page")),
    )
    private val bookB = node("/nb/b", "notebook", node("/nb/b/sec", "section", node("/nb/b/sec/q1", "page")))
    private val tree = listOf(bookA, bookB)

    @Test
    fun theLastPageOfTheSelectedSectionComesFirst() {
        assertEquals(
            "/nb/a/sec/p2",
            firstOpenPagePath(tree, "/nb/a", "/nb/a", "/nb/a/sec", "/nb/a/sec/p2"),
        )
    }

    @Test
    fun aLastPageFromAnotherSectionOrNotebookIsNotUsed() {
        assertEquals(
            "/nb/a/sec/p1",
            firstOpenPagePath(tree, "/nb/a", "/nb/a", "/nb/a/sec", "/nb/a/other/p3"),
        )
        assertEquals(
            "/nb/b/sec/q1",
            firstOpenPagePath(tree, "/nb/b", "/nb/b", "/nb/b/sec", "/nb/a/sec/p2"),
        )
    }

    @Test
    fun aGroupOpensItsOwnFirstPageWhenNoneWasRead() {
        val grouped = node(
            "/nb/g", "notebook",
            node("/nb/g/grp", "section-group",
                node("/nb/g/grp/a", "section", node("/nb/g/grp/a/p1", "page")),
                node("/nb/g/grp/b", "section", node("/nb/g/grp/b/p2", "page")),
            ),
        )
        assertEquals("/nb/g/grp/a/p1", firstOpenPagePath(listOf(grouped), "/nb/g", "/nb/g/grp", null, null))
    }

    @Test
    fun anEmptySectionKeepsTheHomeScreenInsteadOfJumpingElsewhere() {
        val notebook = node(
            "/nb/a", "notebook",
            node("/nb/a/empty", "section"),
            node("/nb/a/other", "section", node("/nb/a/other/p3", "page")),
        )
        assertNull(firstOpenPagePath(listOf(notebook), "/nb/a", "/nb/a", "/nb/a/empty", "/nb/a/other/p3"))
    }

    @Test
    fun noPagesMeansNoPageToOpen() {
        val empty = listOf(node("/nb/empty", "notebook", node("/nb/empty/sec", "section")))
        assertNull(firstOpenPagePath(empty, "/nb/empty", "/nb/empty", "/nb/empty/sec", null))
        assertNull(firstOpenPagePath(emptyList(), null, null, null, null))
    }
}
