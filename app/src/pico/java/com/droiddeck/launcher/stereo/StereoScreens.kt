package com.droiddeck.launcher.stereo

import android.app.Activity
import android.app.ActivityManager
import android.app.Application
import android.os.Bundle
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.droiddeck.launcher.R
import com.droiddeck.launcher.SessionActivity
import com.nautymac.picostereo.PicoHost
import com.nautymac.picostereo.PicoScreenActivity
import com.nautymac.picostereo.PicoStereo
import java.lang.ref.WeakReference

object StereoScreens {
    /** False where the Spatial SDK does not start; the app is then the ordinary one. */
    var available = false
        private set

    private const val TAG = "StereoScreens"
    private var window = WeakReference<Activity>(null)

    /** The session's picture is on the screen window. */
    internal var engaged = false

    fun install(app: Application) {
        try {
            // The session is the window the picture is shown in: see PicoHost.
            PicoStereo.install(app, SessionActivity::class.java)
            available = true
        } catch (e: Exception) {
            Log.w(TAG, "no screen window on this system", e)
        } catch (e: LinkageError) {
            Log.w(TAG, "no screen window on this system", e)
        }
        if (!available) return
        app.registerActivityLifecycleCallbacks(object : Application.ActivityLifecycleCallbacks {
            override fun onActivityCreated(activity: Activity, state: Bundle?) {
                if (activity is PicoScreenActivity) window = WeakReference(activity)
            }
            override fun onActivityStarted(activity: Activity) {
                if (activity !is PicoScreenActivity && activity !is SessionActivity) home = WeakReference(activity)
            }
            override fun onActivityResumed(activity: Activity) {
                if (activity is SessionActivity) putHomeAway(activity)
            }
            override fun onActivityPaused(activity: Activity) = Unit
            override fun onActivityStopped(activity: Activity) {
                if (activity is SessionActivity && !engaged) bringHomeBack(activity)
            }
            override fun onActivitySaveInstanceState(activity: Activity, state: Bundle) = Unit
            override fun onActivityDestroyed(activity: Activity) {
                // Not for the instance that only passed its intent on: the session is still up.
                if (activity is SessionActivity && activity.isFinishing && passed.remove(activity) == null) bringHomeBack(activity)
            }
        })
    }

    // On a phone the session covers the rest of the app; PICO OS gives every task a window of its own and
    // leaves them all open, so the one with the library has to be taken away and brought back by hand.
    private var home = WeakReference<Activity>(null)
    private var homeAway = false

    private fun putHomeAway(session: Activity) {
        val other = home.get() ?: return
        if (homeAway || other.isFinishing || other.taskId == session.taskId) return
        homeAway = other.moveTaskToBack(true)
    }

    private fun bringHomeBack(session: Activity) {
        if (!homeAway) return
        homeAway = false
        val task = home.get()?.takeIf { !it.isFinishing }?.taskId ?: return
        runCatching { session.getSystemService(ActivityManager::class.java).moveTaskToFront(task, 0) }
            .onFailure { Log.w(TAG, "the app's first window stays away until its icon is used", it) }
    }

    private val passed = java.util.WeakHashMap<Activity, Boolean>()

    /**
     * First in the session's onCreate. True: this instance was started the ordinary way, has asked the headset for
     * a window that keeps its shape and takes the picture, and is to finish without doing anything.
     */
    fun passOn(activity: androidx.activity.ComponentActivity): Boolean {
        if (!available || !PicoHost.passOn(activity)) return false
        passed[activity] = true
        return true
    }

    /** The intent as it was sent, from one that came by way of that window. */
    fun unwrap(intent: android.content.Intent) = if (available) PicoHost.unwrap(intent) else intent

    /** In place of setContentView; false where the window is the ordinary one. */
    fun setContent(activity: androidx.activity.ComponentActivity, root: android.view.View) =
        available && PicoHost.setContent(activity, root)

    /** The picture is shown in the session's own window, not in one beside it. */
    fun inOwnWindow(activity: androidx.activity.ComponentActivity) = available && PicoHost.isHosted(activity)

    fun release(activity: androidx.activity.ComponentActivity) {
        if (available) PicoHost.release(activity)
    }

    fun create(activity: Activity, host: StereoScreenHost): StereoScreen? =
        if (available) PicoStereoScreen(activity, host) else null

    /** Always in sight while the picture is in the app's own window: the way to the large screen and to 3D. */
    @Composable
    fun OpenButton(onClick: () -> Unit) {
        val shape = RoundedCornerShape(24.dp)
        Box(Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.TopEnd) {
            Text(
                stringResource(R.string.stereo_open), color = Color.White, fontSize = 18.sp,
                modifier = Modifier.clip(shape).background(Color(0xCC1B2838)).border(1.dp, Color(0x80FFFFFF), shape)
                    .clickable(role = Role.Button, onClick = onClick).testTag("stereo-open")
                    .padding(horizontal = 22.dp, vertical = 14.dp),
            )
        }
    }

    /** Width and height of the screen window in its own pixels. */
    internal fun windowSize(): Pair<Int, Int>? =
        window.get()?.window?.decorView?.let { view -> (view.width to view.height).takeIf { it.first > 0 && it.second > 0 } }
}
