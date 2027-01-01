package com.alientechsoftware.notecraft

import androidx.compose.ui.text.TextRange
import com.alientechsoftware.notecraft.ui.tablet.clampedReorderTarget
import com.alientechsoftware.notecraft.ui.tablet.engineText
import com.alientechsoftware.notecraft.ui.tablet.parseBackups
import com.alientechsoftware.notecraft.ui.tablet.parseCountLines
import com.alientechsoftware.notecraft.ui.tablet.parseExportSummary
import com.alientechsoftware.notecraft.ui.tablet.parseRecycled
import com.alientechsoftware.notecraft.ui.tablet.parseTagHits
import com.alientechsoftware.notecraft.ui.tablet.parseTemplates
import com.alientechsoftware.notecraft.ui.tablet.parseVersions
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class TabletEngineTest {
    @Test
    fun engineParsersReadRealShapesWithoutBreakingOnMissingFields() {
        assertEquals("hello", engineText("\"hello\""))
        assertEquals("plain", engineText("plain"))
        assertEquals("", engineText(null))

        val versions = parseVersions("""[{"id":"v2","created":"2026-12-31T10:00:00Z","bytes":120,"files":2},{"id":"v1","created":"2026-12-30T10:00:00Z","bytes":80}]""")
        assertEquals(listOf("v2", "v1"), versions.map { it.id })
        assertEquals(2, versions[0].files)
        assertNull(versions[1].files)
        assertEquals(emptyList<Any>(), parseVersions("junk"))

        val tags = parseTagHits("""[{"path":"n/s/p","page":"P","section":"S","tag":"todo","label":"To Do","text":"Buy milk","done":false,"block":2},{"path":"n/s/p","page":"P","section":"S","tag":"important","label":"Important","text":"Remember","block":3}]""")
        assertEquals(2, tags.size)
        assertEquals(false, tags[0].done)
        assertNull(tags[1].done)
        assertEquals("important", tags[1].tag)

        val recycled = parseRecycled("""[{"id":"abc","title":"Old","deleted":"2026-12-30T00:00:00Z","count":2,"kind":"page","original":"s/old"}]""")
        assertEquals("abc", recycled[0].id)
        assertEquals(2, recycled[0].count)

        val backups = parseBackups("""[{"path":"/tmp/b/1","notebook":"/tmp/b/1/nb","title":"Notes","created":"2026-12-30T00:00:00Z","pages":3,"bytes":999}]""")
        assertEquals("Notes", backups[0].title)
        assertEquals(3, backups[0].pages)

        assertEquals(listOf(com.alientechsoftware.notecraft.ui.tablet.TemplateInfo("t1", "Work", "Meeting")), parseTemplates("t1\tWork\tMeeting\nbad line\n"))
        assertEquals(listOf("Alice" to 2, "(unknown)" to 1), parseCountLines("Alice\t2\n(unknown)\t1"))

        val summaryJson = """{"title":"Notes","pages":2,"bytes":42,"files":3,"formats":1,"dependencies":[],"externalLinks":[]}"""
        val summary = parseExportSummary(summaryJson)
        assertEquals("Notes", summary?.title)
        assertEquals(2, summary?.pages)
        // The bridge sends engine text as a JSON string; parse it after unwrapping.
        assertEquals("Notes", parseExportSummary(JSONObject.quote(summaryJson))?.title)
    }

    @Test
    fun reorderClampIsStable() {
        assertEquals(0, clampedReorderTarget(0, -3, 4))
        assertEquals(3, clampedReorderTarget(1, 99, 4))
        assertEquals(1, clampedReorderTarget(1, 1, 4))
        assertEquals("an invalid source keeps the invalid source", 9, clampedReorderTarget(9, 2, 2))
        assertFalse(clampedReorderTarget(2, 2, 3) != 2)
        assertEquals(TextRange(0), TextRange.Zero)
    }
}
