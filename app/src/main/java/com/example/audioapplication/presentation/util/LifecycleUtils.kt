package com.example.audioapplication.presentation.util

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * Collects latest state and performs action on it when Lifecycle Component State is **Lifecycle.State.STARTED**.
 * This can be useful when collecting data flows from activity.
 *
 * @param flow emits the state
 * @param callback action which will be performed on collected state
 * **/

fun <T> LifecycleOwner.collectLatestState(flow: Flow<T>, callback: (T) -> Unit) {
    lifecycleScope.launch {
        repeatOnLifecycle(Lifecycle.State.STARTED) {
            flow.collectLatest { state -> callback(state) }
        }
    }
}