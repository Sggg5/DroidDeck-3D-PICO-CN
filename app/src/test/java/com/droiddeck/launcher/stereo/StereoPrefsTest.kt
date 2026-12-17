package com.droiddeck.launcher.stereo

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], manifest = Config.NONE)
class StereoPrefsTest {
    private val context get() = RuntimeEnvironment.getApplication()

    @Test fun theFirstTimeTheHeadsetConvertsAndEveryChoiceIsKept() {
        assertEquals(StereoLayout.CONVERT, StereoPrefs.layout(context))
        assertFalse(StereoPrefs.open(context))
        for (layout in StereoLayout.entries) {
            StereoPrefs.setLayout(context, layout)
            assertEquals(layout, StereoPrefs.layout(context))
        }
        StereoPrefs.setOpen(context, true)
        assertTrue(StereoPrefs.open(context))
    }

    @Test fun theDepthStartsInTheMiddleAndStaysWithinTheConvertersSteps() {
        assertEquals(2, StereoPrefs.depth(context))
        for (depth in 1..3) {
            StereoPrefs.setDepth(context, depth)
            assertEquals(depth, StereoPrefs.depth(context))
        }
        StereoPrefs.setDepth(context, 9)
        assertEquals(3, StereoPrefs.depth(context))
    }
}
