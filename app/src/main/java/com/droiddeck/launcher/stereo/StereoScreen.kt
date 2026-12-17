package com.droiddeck.launcher.stereo

import android.content.Context
import android.graphics.Canvas
import android.graphics.Rect
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.Surface
import android.view.SurfaceHolder

/** How the two eyes get their pictures. [id] is what the preferences hold. */
enum class StereoLayout(val id: String) {
    FLAT("flat"),
    SIDE_BY_SIDE("sbs"),
    TOP_BOTTOM("tb"),

    /** The game is flat and the headset's own converter makes the pair from its one picture. */
    CONVERT("convert");

    companion object {
        fun of(id: String?): StereoLayout = entries.firstOrNull { it.id == id } ?: FLAT
    }
}

/** What the frames for the screen look like. */
data class StereoFrame(val width: Int, val height: Int, val eyeAspect: Float)

object StereoGeometry {
    private const val MAX_WIDTH = 3840
    private const val MAX_HEIGHT = 2160
    private const val CONVERT_WIDTH = 1920
    private const val CONVERT_HEIGHT = 1080

    /** The most the headset's converter takes. */
    const val CONVERT_FPS = 60

    fun frame(output: Pair<Int, Int>, layout: StereoLayout): StereoFrame {
        val size = if (layout == StereoLayout.CONVERT) fit(output, CONVERT_WIDTH, CONVERT_HEIGHT)
            else fit(output, MAX_WIDTH, MAX_HEIGHT)
        return StereoFrame(size.first, size.second, eyeAspect(size.first, size.second, layout))
    }

    private fun fit(size: Pair<Int, Int>, width: Int, height: Int): Pair<Int, Int> {
        val w = size.first.coerceAtLeast(2)
        val h = size.second.coerceAtLeast(2)
        val scale = minOf(1f, width.toFloat() / w, height.toFloat() / h)
        return ((w * scale).toInt() and 1.inv()).coerceAtLeast(2) to ((h * scale).toInt() and 1.inv()).coerceAtLeast(2)
    }

    /**
     * Width over height of what one eye should see. A frame far wider than a screen holds two full-width eyes, one
     * that is hardly wider than tall holds two stacked ones; a squeezed pair has the shape of the frame itself.
     */
    fun eyeAspect(width: Int, height: Int, layout: StereoLayout): Float {
        val frame = width.toFloat() / height
        return when {
            layout == StereoLayout.SIDE_BY_SIDE && frame > 2.6f -> frame / 2f
            layout == StereoLayout.TOP_BOTTOM && frame < 1.05f -> frame * 2f
            else -> frame
        }
    }

    /**
     * Where a pinch at [x], [y] of the picture one eye sees belongs in the whole frame, both 0 to 1. A game that
     * squeezes itself into each half still takes the pointer over the whole screen ([wholeFrame]); a film or a
     * desktop is clicked in the half that is looked at.
     */
    fun inFrame(x: Float, y: Float, layout: StereoLayout, wholeFrame: Boolean): Pair<Float, Float> = when {
        wholeFrame -> x to y
        layout == StereoLayout.SIDE_BY_SIDE -> x / 2f to y
        layout == StereoLayout.TOP_BOTTOM -> x to y / 2f
        else -> x to y
    }
}

object StereoPrefs {
    private const val LAYOUT = "stereo_layout"
    private const val DEPTH = "stereo_depth"
    private const val OPEN = "stereo_screen_open"
    private const val WHOLE_FRAME = "stereo_pointer_whole_frame"

    private fun prefs(context: Context) = context.getSharedPreferences("stereo_screen", Context.MODE_PRIVATE)

    /** A flat game through the headset's converter until something else is picked: the screen is opened for 3D. */
    fun layout(context: Context): StereoLayout =
        prefs(context).getString(LAYOUT, null)?.let(StereoLayout::of) ?: StereoLayout.CONVERT
    fun setLayout(context: Context, layout: StereoLayout) = prefs(context).edit().putString(LAYOUT, layout.id).apply()

    /** 1 to 3, the steps of the headset's converter; it starts in the middle as PICO's own player does. */
    fun depth(context: Context): Int = prefs(context).getInt(DEPTH, 2).coerceIn(1, 3)
    fun setDepth(context: Context, depth: Int) = prefs(context).edit().putInt(DEPTH, depth).apply()

    /** The viewer was on the screen window last time, so the next session goes there by itself. */
    fun open(context: Context): Boolean = prefs(context).getBoolean(OPEN, false)
    fun setOpen(context: Context, open: Boolean) = prefs(context).edit().putBoolean(OPEN, open).apply()

    fun pointerWholeFrame(context: Context): Boolean = prefs(context).getBoolean(WHOLE_FRAME, true)
    fun setPointerWholeFrame(context: Context, whole: Boolean) = prefs(context).edit().putBoolean(WHOLE_FRAME, whole).apply()
}

/** What the session does for its screen window. Everything arrives on the main thread. */
interface StereoScreenHost {
    /** The size the session draws at now. */
    fun stereoOutputSize(): Pair<Int, Int>

    fun onStereoSurface(holder: SurfaceHolder)

    /** The surface goes away as soon as this returns. */
    fun onStereoSurfaceLost(holder: SurfaceHolder)

    /** The layout or the rate the screen takes has changed. */
    fun onStereoChanged()

    /** The window is closed, by the viewer or because it could not be shown; the picture goes back to the app's own. */
    fun onStereoClosed()

    fun onStereoVisible(visible: Boolean)

    /** [x] and [y] run from 0 to 1 over the whole frame. */
    fun onStereoPointer(action: Int, x: Float, y: Float, secondary: Boolean)

    fun onStereoKey(event: KeyEvent): Boolean
    fun onStereoMotion(event: MotionEvent): Boolean
    fun onStereoText(text: String)
    fun onStereoDelete(before: Int)

    fun onStereoMenu()
    fun onStereoSteam()
    fun onStereoQuickAccess()
    val stereoHasSteam: Boolean
}

/** A window of the headset that shows the session's picture and can give each eye its own half of it. */
interface StereoScreen {
    /** Wanted on the screen window, from the moment it is asked for until it is closed. */
    val engaged: Boolean

    /** The surface the compositor draws into; null while there is none. */
    val holder: SurfaceHolder?

    /** Frames a second the screen can take; 0 for no limit of its own. */
    val maxFps: Int

    fun open()

    /** [remember] also keeps the next session from opening it. */
    fun close(remember: Boolean)

    /** The session draws at another size now. */
    fun resized()
}

/** Wraps a bare [Surface] for code that is written for a SurfaceView. */
class SurfaceOnlyHolder(private val target: Surface, width: Int, height: Int) : SurfaceHolder {
    private val frame = Rect(0, 0, width, height)

    override fun getSurface(): Surface = target
    override fun getSurfaceFrame(): Rect = Rect(frame)
    override fun isCreating(): Boolean = false
    override fun addCallback(callback: SurfaceHolder.Callback?) = Unit
    override fun removeCallback(callback: SurfaceHolder.Callback?) = Unit
    @Deprecated("Deprecated in Java") override fun setType(type: Int) = Unit
    override fun setFixedSize(width: Int, height: Int) = Unit
    override fun setSizeFromLayout() = Unit
    override fun setFormat(format: Int) = Unit
    override fun setKeepScreenOn(screenOn: Boolean) = Unit
    override fun lockCanvas(): Canvas? = null
    override fun lockCanvas(dirty: Rect?): Canvas? = null
    override fun unlockCanvasAndPost(canvas: Canvas?) = Unit
}
