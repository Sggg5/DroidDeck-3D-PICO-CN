package com.droiddeck.launcher.ui

import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp

/** Pull down to read the folder again. Material 1.4 no longer has the state this screen was written for. */
internal class PullRefresh(private val threshold: Float) {
    var isRefreshing by mutableStateOf(false)
        private set
    var verticalOffset by mutableFloatStateOf(0f)
        private set

    fun endRefresh() {
        isRefreshing = false
        verticalOffset = 0f
    }

    val nestedScrollConnection = object : NestedScrollConnection {
        override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset =
            if (available.y < 0f && !isRefreshing) pull(available.y) else Offset.Zero

        override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset =
            if (available.y > 0f && source == NestedScrollSource.UserInput && !isRefreshing) pull(available.y) else Offset.Zero

        override suspend fun onPreFling(available: Velocity): Velocity {
            if (isRefreshing || verticalOffset <= 0f) return Velocity.Zero
            isRefreshing = verticalOffset >= threshold
            if (!isRefreshing) verticalOffset = 0f
            return Velocity.Zero
        }
    }

    private fun pull(by: Float): Offset {
        val next = (verticalOffset + by * RESISTANCE).coerceIn(0f, threshold * 1.5f)
        val used = (next - verticalOffset) / RESISTANCE
        verticalOffset = next
        return Offset(0f, used)
    }

    private companion object {
        const val RESISTANCE = 0.5f
    }
}

@Composable
internal fun rememberPullRefresh(): PullRefresh {
    val threshold = with(LocalDensity.current) { 64.dp.toPx() }
    return remember(threshold) { PullRefresh(threshold) }
}

@Composable
internal fun PullRefreshIndicator(state: PullRefresh, modifier: Modifier) =
    CircularProgressIndicator(modifier.offset { IntOffset(0, (state.verticalOffset / 2).toInt()) }.padding(8.dp))
