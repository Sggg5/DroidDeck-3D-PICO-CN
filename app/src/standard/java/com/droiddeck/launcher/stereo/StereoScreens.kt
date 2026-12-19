package com.droiddeck.launcher.stereo

import android.app.Activity
import android.app.Application
import androidx.compose.runtime.Composable

/** Only headset builds have a screen window. */
object StereoScreens {
    const val available = false

    fun install(@Suppress("UNUSED_PARAMETER") app: Application) = Unit

    @Suppress("UNUSED_PARAMETER")
    fun create(activity: Activity, host: StereoScreenHost): StereoScreen? = null

    @Suppress("UNUSED_PARAMETER")
    @Composable
    fun OpenButton(onClick: () -> Unit) = Unit

    // A headset's session window is one of the headset's own kind; here it is the plain one.

    @Suppress("UNUSED_PARAMETER")
    fun passOn(activity: androidx.activity.ComponentActivity) = false

    fun unwrap(intent: android.content.Intent) = intent

    @Suppress("UNUSED_PARAMETER")
    fun setContent(activity: androidx.activity.ComponentActivity, root: android.view.View) = false

    @Suppress("UNUSED_PARAMETER")
    fun inOwnWindow(activity: androidx.activity.ComponentActivity) = false

    @Suppress("UNUSED_PARAMETER")
    fun release(activity: androidx.activity.ComponentActivity) = Unit
}
