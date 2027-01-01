package com.alientechsoftware.notecraft

import com.alientechsoftware.notecraft.ui.naturalPictureWidth
import org.junit.Assert.assertEquals
import org.junit.Test

class PictureWidthTest {
    @Test
    fun aPictureIsLaidOutInPagePointsSoItScalesWithTextAndInk() {
        // A 720 px image is 720 page points; the page's zoomed density turns it into more pixels.
        val pagePoints = naturalPictureWidth(720)
        assertEquals(720f, pagePoints, 0.001f)
        assertEquals(720f * 2f, pagePoints * 2f, 0.001f)
        assertEquals(720f * 0.5f, pagePoints * 0.5f, 0.001f)
    }

    @Test
    fun pdfUsesPagePointsForPicturesAndDensityForRenderedDrawings() {
        assertEquals(720f, com.alientechsoftware.notecraft.ui.pdfNaturalWidth(720, 2f, "picture"), 0.001f)
        assertEquals(360f, com.alientechsoftware.notecraft.ui.pdfNaturalWidth(720, 2f, "drawing"), 0.001f)
    }
}
