@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.droiddeck.launcher.ui

import androidx.compose.material3.pulltorefresh.PullToRefreshContainer
import androidx.compose.material3.pulltorefresh.PullToRefreshState
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

internal typealias PullRefresh = PullToRefreshState

@Composable
internal fun rememberPullRefresh(): PullRefresh = rememberPullToRefreshState()

@Composable
internal fun PullRefreshIndicator(state: PullRefresh, modifier: Modifier) = PullToRefreshContainer(state = state, modifier = modifier)
