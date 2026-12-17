package com.droiddeck.launcher.stereo

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StereoGeometryTest {
    private val wide = 16f / 9f

    @Test fun aSqueezedPairKeepsTheShapeOfItsFrame() {
        val frame = StereoGeometry.frame(1920 to 1080, StereoLayout.SIDE_BY_SIDE)
        assertEquals(1920 to 1080, frame.width to frame.height)
        assertEquals(wide, frame.eyeAspect, 0.001f)
        assertEquals(wide, StereoGeometry.frame(2560 to 1440, StereoLayout.TOP_BOTTOM).eyeAspect, 0.001f)
    }

    @Test fun aFullWidthPairIsShownOneHalfToAnEye() {
        val side = StereoGeometry.frame(3840 to 1080, StereoLayout.SIDE_BY_SIDE)
        assertEquals(3840 to 1080, side.width to side.height)
        assertEquals(wide, side.eyeAspect, 0.001f)
        assertEquals(wide, StereoGeometry.frame(1920 to 2160, StereoLayout.TOP_BOTTOM).eyeAspect, 0.001f)
    }

    @Test fun aVeryWideFlatGameStaysWide() {
        assertEquals(3440f / 1440f, StereoGeometry.frame(3440 to 1440, StereoLayout.FLAT).eyeAspect, 0.001f)
    }

    @Test fun theConverterGetsNoMoreThanFullHd() {
        val frame = StereoGeometry.frame(2560 to 1440, StereoLayout.CONVERT)
        assertEquals(1920 to 1080, frame.width to frame.height)
        val deck = StereoGeometry.frame(1280 to 800, StereoLayout.CONVERT)
        assertEquals(1280 to 800, deck.width to deck.height)
    }

    @Test fun sizesAreEvenAndWithinLimits() {
        for (size in listOf(5120 to 1440, 7680 to 4320, 1367 to 769, 1 to 1)) for (layout in StereoLayout.entries) {
            val frame = StereoGeometry.frame(size, layout)
            assertEquals(0, frame.width % 2 + frame.height % 2)
            assertTrue(frame.width in 2..3840 && frame.height in 2..2160)
        }
    }

    @Test fun aPinchLandsWhereTheViewerLooks() {
        assertEquals(0.25f to 0.5f, StereoGeometry.inFrame(0.5f, 0.5f, StereoLayout.SIDE_BY_SIDE, wholeFrame = false))
        assertEquals(0.5f to 0.25f, StereoGeometry.inFrame(0.5f, 0.5f, StereoLayout.TOP_BOTTOM, wholeFrame = false))
        assertEquals(0.5f to 0.5f, StereoGeometry.inFrame(0.5f, 0.5f, StereoLayout.SIDE_BY_SIDE, wholeFrame = true))
        assertEquals(0.5f to 0.5f, StereoGeometry.inFrame(0.5f, 0.5f, StereoLayout.CONVERT, wholeFrame = false))
    }

    @Test fun anUnknownChoiceIsFlat() {
        assertEquals(StereoLayout.FLAT, StereoLayout.of(null))
        assertEquals(StereoLayout.FLAT, StereoLayout.of("later"))
        for (layout in StereoLayout.entries) assertEquals(layout, StereoLayout.of(layout.id))
    }
}
