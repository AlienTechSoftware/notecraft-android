package com.alientechsoftware.notecraft

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.alientechsoftware.notecraft.engine.Block
import com.alientechsoftware.notecraft.ui.DarkChrome
import com.alientechsoftware.notecraft.ui.LightChrome
import com.alientechsoftware.notecraft.ui.headingLook
import com.alientechsoftware.notecraft.ui.linkColour
import com.alientechsoftware.notecraft.ui.textStyleOf
import org.junit.Assert.assertEquals
import org.junit.Test

/** Guards the upstream Android page look: note text is not restyled by the tablet shell. */
class PageUpstreamStyleTest {
    @Test
    fun stylesAndBodyKeepTheUpstreamSizesAndAccentColours() {
        val h1 = headingLook("h1", LightChrome)
        assertEquals(16f * 16f / 11f, h1.size, 0.001f)
        assertEquals(FontWeight.Light, h1.weight)
        assertEquals(LightChrome.accent, h1.colour)
        assertEquals(16f, textStyleOf(Block("paragraph"), LightChrome).fontSize.value, 0.001f)
        assertEquals(23.272726f, textStyleOf(Block("heading", level = 1), DarkChrome).fontSize.value, 0.001f)
        assertEquals(Color(0xFF0000FF), linkColour(dark = false))
        assertEquals(Color(0xFF84BFF4), linkColour(dark = true))
    }
}
