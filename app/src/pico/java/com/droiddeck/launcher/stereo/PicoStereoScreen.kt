package com.droiddeck.launcher.stereo

import android.app.Activity
import android.util.Log
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.Surface
import android.view.SurfaceHolder
import com.droiddeck.launcher.R
import com.droiddeck.launcher.input.JoyCon
import com.nautymac.picostereo.PicoButton
import com.nautymac.picostereo.PicoIcons
import com.nautymac.picostereo.PicoRow
import com.nautymac.picostereo.PicoScreen
import com.nautymac.picostereo.PicoStereo

/**
 * The session's picture on the headset's screen window (:picostereo). The compositor draws straight into the
 * window's surface; nothing is captured from the display.
 */
internal class PicoStereoScreen(private val activity: Activity, private val host: StereoScreenHost) : StereoScreen {
    private var screen: PicoScreen? = null
    private var layout = StereoPrefs.layout(activity)
    private var frame = StereoGeometry.frame(host.stereoOutputSize(), layout)
    private var converting = false
    private var rightClickNext = false
    private var pointerDown = false
    private var pointerRight = false

    override val engaged: Boolean get() = screen != null

    override var holder: SurfaceHolder? = null
        private set

    override val maxFps: Int get() = if (engaged && converting) StereoGeometry.CONVERT_FPS else 0

    override fun open() {
        if (screen != null) return
        layout = StereoPrefs.layout(activity)
        frame = StereoGeometry.frame(host.stereoOutputSize(), layout)
        converting = layout == StereoLayout.CONVERT
        rightClickNext = false
        val opened = runCatching { PicoStereo.open(activity, config(), Listener()) }
            .onFailure { Log.w(TAG, "could not open the screen window", it) }
            .getOrNull()
        screen = opened
        StereoScreens.engaged = opened != null
        if (opened == null) {
            host.onStereoClosed()
            return
        }
        opened.setDepth(StereoPrefs.depth(activity))
        Log.i(TAG, "screen window asked for: ${layout.id} ${frame.width}x${frame.height}")
        StereoPrefs.setOpen(activity, true)
        updateBar()
    }

    override fun close(remember: Boolean) {
        if (remember) StereoPrefs.setOpen(activity, false)
        val closing = screen ?: return
        releasePointer()
        dropSurface()
        screen = null
        StereoScreens.engaged = false
        closing.close()
    }

    override fun resized() {
        if (engaged) rebuildIfNeeded()
    }

    private fun config() = PicoScreen.Config(
        frame.width, frame.height, frame.eyeAspect,
        when (layout) {
            StereoLayout.SIDE_BY_SIDE -> PicoScreen.LAYOUT_SBS
            StereoLayout.TOP_BOTTOM -> PicoScreen.LAYOUT_TB
            else -> PicoScreen.LAYOUT_MONO
        },
        converting, true, StereoGeometry.CONVERT_FPS.toFloat(),
    )

    private fun choose(wanted: StereoLayout) {
        val wasConverting = converting
        layout = wanted
        converting = wanted == StereoLayout.CONVERT
        StereoPrefs.setLayout(activity, wanted)
        rebuildIfNeeded(force = converting != wasConverting)
        host.onStereoChanged()
        showLayouts()
    }

    /** The eye layout can change on the surface as it is; its size, its shape and the converter cannot. */
    private fun rebuildIfNeeded(force: Boolean = false) {
        val on = screen ?: return
        val next = StereoGeometry.frame(host.stereoOutputSize(), if (converting) StereoLayout.CONVERT else layout)
        if (force || next != frame) {
            frame = next
            on.reconfigure(config())
        } else on.setLayout(config().layout)
    }

    private fun dropSurface() {
        val lost = holder ?: return
        host.onStereoSurfaceLost(lost)
        holder = null
    }

    private fun releasePointer() {
        if (pointerDown) host.onStereoPointer(MotionEvent.ACTION_CANCEL, 0f, 0f, pointerRight)
        pointerDown = false
    }

    private inner class Listener : PicoScreen.Listener {
        override fun onSurfaceReady(surface: Surface, width: Int, height: Int) {
            if (!engaged) return
            val ready = SurfaceOnlyHolder(surface, width, height)
            holder = ready
            host.onStereoSurface(ready)
            host.onStereoChanged()
            // PICO OS leaves the session's own, now empty, window open behind the picture.
            screen?.hideApp(activity)
            screen?.explainHold()
        }

        override fun onSurfaceLost() = dropSurface()

        override fun onScreenClosed() {
            Log.i(TAG, "screen window closed by the viewer")
            releasePointer()
            dropSurface()
            screen = null
            StereoScreens.engaged = false
            StereoPrefs.setOpen(activity, false)
            host.onStereoClosed()
        }

        override fun onScreenVisible(visible: Boolean) {
            if (!visible) releasePointer()
            host.onStereoVisible(visible)
        }

        override fun onConverterFailed(reason: String): Boolean {
            Log.w(TAG, "the headset's converter is not in use: $reason")
            // The screen says so and goes on flat. The wish stays in the preferences for the next time.
            converting = false
            layout = StereoLayout.FLAT
            activity.window.decorView.post {
                if (!engaged) return@post
                host.onStereoChanged()
                if (screen?.isPanelOpen == true) showLayouts()
            }
            return true
        }

        override fun onTouch(action: Int, x: Float, y: Float): Boolean {
            if (action == MotionEvent.ACTION_DOWN) {
                pointerDown = true
                pointerRight = rightClickNext
            }
            if (!pointerDown) return false
            val (fx, fy) = StereoGeometry.inFrame(x, y, layout, StereoPrefs.pointerWholeFrame(activity))
            host.onStereoPointer(action, fx, fy, pointerRight)
            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                pointerDown = false
                if (rightClickNext) {
                    rightClickNext = false
                    updateBar()
                }
            }
            return true
        }

        override fun onKeyEvent(event: KeyEvent): Boolean {
            if (event.action == KeyEvent.ACTION_MULTIPLE) {
                @Suppress("DEPRECATION")
                val text = event.characters ?: return false
                host.onStereoText(text)
                return true
            }
            return host.onStereoKey(event)
        }

        override fun onMotionEvent(event: MotionEvent): Boolean {
            if (!event.isFromSource(InputDevice.SOURCE_CLASS_POINTER)) return host.onStereoMotion(event)
            if (event.actionMasked != MotionEvent.ACTION_HOVER_MOVE && event.actionMasked != MotionEvent.ACTION_SCROLL) return false
            val window = StereoScreens.windowSize() ?: return false
            if (event.actionMasked == MotionEvent.ACTION_SCROLL) return host.onStereoMotion(event)
            val (fx, fy) = StereoGeometry.inFrame(
                (event.x / window.first).coerceIn(0f, 1f), (event.y / window.second).coerceIn(0f, 1f),
                layout, StereoPrefs.pointerWholeFrame(activity))
            host.onStereoPointer(MotionEvent.ACTION_HOVER_MOVE, fx, fy, false)
            return true
        }

        override fun onText(text: CharSequence): Boolean {
            host.onStereoText(text.toString())
            return true
        }

        override fun onDeleteText(before: Int): Boolean {
            host.onStereoDelete(before)
            return true
        }
    }

    private fun text(id: Int) = activity.getString(id)

    /** Out of sight until a pinch is held on the picture; a short one belongs to the game. */
    private fun updateBar() {
        val on = screen ?: return
        val leading = listOf(PicoButton(PicoIcons.BACK, text(R.string.stereo_back), true, { goBack() }))
        val rest = buildList {
            add(PicoButton(PicoIcons.STEREO, text(R.string.stereo_3d), true, { showLayouts() }))
            if (host.stereoHasSteam) {
                add(PicoButton(PicoIcons.LIST, text(R.string.stereo_steam), true, toGame { host.onStereoSteam() }))
                add(PicoButton(PicoIcons.SETTINGS, text(R.string.stereo_quick_access), true, toGame { host.onStereoQuickAccess() }))
            }
            add(PicoButton(PicoIcons.KEYBOARD, text(R.string.stereo_keyboard), true, toGame { on.toggleKeyboard() }))
            add(PicoButton(PicoIcons.RIGHT_CLICK, text(R.string.stereo_right_click), true, toGame {
                rightClickNext = !rightClickNext
                updateBar()
                if (rightClickNext) on.showMessage(text(R.string.stereo_right_click_hint))
            }, rightClickNext))
            add(PicoButton(PicoIcons.MENU, text(R.string.stereo_menu), true, toGame { host.onStereoMenu() }))
        }
        on.setBar(PicoScreen.BAR_HOLD, leading, rest)
    }

    /** What follows is in the picture, where the next pinch must not be spent on closing the bar. */
    private fun toGame(action: () -> Unit) = Runnable {
        screen?.hideBar()
        action()
    }

    /** Closes what is open beside the picture; with nothing open the picture goes back to the app's own window. */
    private fun goBack() {
        val on = screen ?: return
        if (on.isPanelOpen) on.closePanel()
        else {
            close(remember = true)
            host.onStereoClosed()
        }
    }

    private fun showLayouts() {
        val on = screen ?: return
        val whole = StereoPrefs.pointerWholeFrame(activity)
        val rows = buildList {
            add(PicoRow.header(text(R.string.stereo_flat_game)))
            add(row(R.string.stereo_flat, 0, StereoLayout.FLAT))
            add(row(R.string.stereo_convert, R.string.stereo_convert_hint, StereoLayout.CONVERT))
            if (layout == StereoLayout.CONVERT) {
                add(PicoRow.header(text(R.string.stereo_depth)))
                add(depthRow(R.string.stereo_depth_subtle, PicoScreen.DEPTH_SUBTLE))
                add(depthRow(R.string.stereo_depth_moderate, PicoScreen.DEPTH_MODERATE))
                add(depthRow(R.string.stereo_depth_strong, PicoScreen.DEPTH_STRONG))
            }
            add(PicoRow.header(text(R.string.stereo_pair_game)))
            add(row(R.string.stereo_sbs, R.string.stereo_pair_hint, StereoLayout.SIDE_BY_SIDE))
            add(row(R.string.stereo_tb, 0, StereoLayout.TOP_BOTTOM))
            if (layout == StereoLayout.SIDE_BY_SIDE || layout == StereoLayout.TOP_BOTTOM) {
                add(PicoRow.header(text(R.string.stereo_pointer)))
                add(PicoRow.option(text(R.string.stereo_pointer_whole), text(R.string.stereo_pointer_whole_hint), whole, { setWhole(true) }))
                add(PicoRow.option(text(R.string.stereo_pointer_half), text(R.string.stereo_pointer_half_hint), !whole, { setWhole(false) }))
            }
            add(PicoRow.header(text(R.string.stereo_window)))
            add(PicoRow.stepper(text(R.string.stereo_size), on.sizeText, { resize(-1) }, { resize(1) }))
            // The session's own window is the headset's to place.
            if (!on.hosted) add(PicoRow.action(text(R.string.stereo_reset_place), "", {
                on.closePanel()
                on.resetPlace()
            }))
            add(PicoRow.header(text(R.string.stereo_joycon)))
            add(PicoRow.toggle(text(R.string.stereo_joycon_labels), JoyCon.facesByLabel) {
                JoyCon.setFacesByLabel(activity, !JoyCon.facesByLabel)
                showLayouts()
            })
        }
        on.showPanel(text(R.string.stereo_3d), rows, null)
    }

    private fun row(label: Int, hint: Int, wanted: StereoLayout) =
        PicoRow.option(text(label), if (hint == 0) "" else text(hint), layout == wanted, { choose(wanted) })

    private fun depthRow(label: Int, depth: Int) =
        PicoRow.option(text(label), StereoPrefs.depth(activity) == depth, {
            StereoPrefs.setDepth(activity, depth)
            screen?.setDepth(depth)
            Log.i(TAG, "2D-to-3D depth $depth")
            showLayouts()
        })

    private fun setWhole(whole: Boolean) {
        StereoPrefs.setPointerWholeFrame(activity, whole)
        showLayouts()
    }

    private fun resize(steps: Int) {
        screen?.changeSize(steps)
        showLayouts()
    }

    private companion object {
        const val TAG = "StereoScreen"
    }
}
