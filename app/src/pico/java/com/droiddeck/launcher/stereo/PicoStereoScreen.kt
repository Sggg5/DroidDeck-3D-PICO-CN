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
import com.nautymac.picostereo.PicoGroup
import com.nautymac.picostereo.PicoIcons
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
        updateBar()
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
                updateBar()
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

    /**
     * Out of sight until a pinch is held on the picture; a short one belongs to the game. Everything is in the
     * one line then, so that nothing takes a second step and the picture neither shrinks nor moves.
     */
    private fun updateBar() {
        val on = screen ?: return
        val whole = StereoPrefs.pointerWholeFrame(activity)
        on.setBarGroups(PicoScreen.BAR_HOLD, buildList {
            add(PicoGroup("", listOf(word(R.string.stereo_back, false) { goBack() })))
            add(PicoGroup("", listOf(
                way(R.string.stereo_flat, StereoLayout.FLAT),
                way(R.string.stereo_convert, StereoLayout.CONVERT),
                way(R.string.stereo_sbs, StereoLayout.SIDE_BY_SIDE),
                way(R.string.stereo_tb, StereoLayout.TOP_BOTTOM),
            )))
            if (layout == StereoLayout.CONVERT) add(PicoGroup(text(R.string.stereo_depth), listOf(
                depth(R.string.stereo_depth_subtle, PicoScreen.DEPTH_SUBTLE),
                depth(R.string.stereo_depth_moderate, PicoScreen.DEPTH_MODERATE),
                depth(R.string.stereo_depth_strong, PicoScreen.DEPTH_STRONG),
            )))
            if (layout == StereoLayout.SIDE_BY_SIDE || layout == StereoLayout.TOP_BOTTOM)
                add(PicoGroup(text(R.string.stereo_pointer), listOf(
                    word(R.string.stereo_pointer_whole, whole) { setWhole(true) },
                    word(R.string.stereo_pointer_half, !whole) { setWhole(false) },
                )))
            add(PicoGroup(text(R.string.stereo_size), listOf(
                PicoButton(PicoIcons.LESS, text(R.string.stereo_smaller), false, { on.changeSize(-1) }),
                PicoButton(PicoIcons.MORE, text(R.string.stereo_larger), false, { on.changeSize(1) }),
            )))
            add(PicoGroup("", buildList {
                if (host.stereoHasSteam) {
                    add(toGame(R.string.stereo_steam) { host.onStereoSteam() })
                    add(toGame(R.string.stereo_quick_access) { host.onStereoQuickAccess() })
                }
                add(toGame(R.string.stereo_keyboard) { on.toggleKeyboard() })
                add(toGame(R.string.stereo_right_click) {
                    rightClickNext = true
                    on.showMessage(text(R.string.stereo_right_click_hint))
                })
                add(toGame(R.string.stereo_menu) { host.onStereoMenu() })
                add(word(R.string.stereo_more, false) { showMore() })
            }))
        })
    }

    /** Closes an open page of the bar; with none open the picture goes back to the app's own window. */
    private fun goBack() {
        val on = screen ?: return
        if (on.isPageOpen) on.closePage()
        else {
            close(remember = true)
            host.onStereoClosed()
        }
    }

    /** What is set once and then left alone. */
    private fun showMore() {
        val on = screen ?: return
        on.showPage(listOf(
            PicoGroup(text(R.string.stereo_window), listOf(word(R.string.stereo_reset_place, false) {
                on.hideBar()
                on.resetPlace()
            })),
            PicoGroup(text(R.string.stereo_joycon), listOf(word(R.string.stereo_joycon_labels, JoyCon.facesByLabel) {
                JoyCon.setFacesByLabel(activity, !JoyCon.facesByLabel)
                showMore()
            })),
        ))
    }

    /** Its work goes on in the picture, where the next pinch must not be spent on closing the bar. */
    private fun toGame(label: Int, onClick: () -> Unit) = word(label, false) {
        screen?.hideBar()
        onClick()
    }

    private fun word(label: Int, selected: Boolean, onClick: () -> Unit) =
        PicoButton(0, text(label), true, { onClick() }, selected)

    private fun way(label: Int, wanted: StereoLayout) = word(label, layout == wanted) {
        choose(wanted)
        if (wanted == StereoLayout.SIDE_BY_SIDE || wanted == StereoLayout.TOP_BOTTOM)
            screen?.showMessage(text(R.string.stereo_pair_hint))
    }

    private fun depth(label: Int, depth: Int) = word(label, StereoPrefs.depth(activity) == depth) {
        StereoPrefs.setDepth(activity, depth)
        screen?.setDepth(depth)
        Log.i(TAG, "2D-to-3D depth $depth")
        updateBar()
    }

    private fun setWhole(whole: Boolean) {
        StereoPrefs.setPointerWholeFrame(activity, whole)
        updateBar()
    }

    private companion object {
        const val TAG = "StereoScreen"
    }
}
