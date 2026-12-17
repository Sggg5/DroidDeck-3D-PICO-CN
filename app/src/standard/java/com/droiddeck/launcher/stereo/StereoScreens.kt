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
}
