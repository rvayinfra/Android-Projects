package com.example.mapapplication.utility

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LiveData
import androidx.lifecycle.Observer

/**
 * Observes [liveData] with the current lifecycle owner, exactly like
 * `liveData.observe(this) { ... }` in an Activity. Use it for one-off reactions
 * (navigate, toast, save prefs) so behavior matches the old XML activities.
 */
@Composable
fun <T> ObserveLiveData(liveData: LiveData<T>, onChanged: (T) -> Unit) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnChanged by rememberUpdatedState(onChanged)
    DisposableEffect(liveData, lifecycleOwner) {
        val observer = Observer<T> { value -> currentOnChanged(value) }
        liveData.observe(lifecycleOwner, observer)
        onDispose { liveData.removeObserver(observer) }
    }
}

/** Calls [onEvent] for the given lifecycle event, like overriding onResume() etc. */
@Composable
fun OnLifecycleEvent(event: Lifecycle.Event, onEvent: () -> Unit) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnEvent by rememberUpdatedState(onEvent)
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, e ->
            if (e == event) currentOnEvent()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
}

/** Finds the hosting Activity from a Compose LocalContext. */
fun Context.findActivity(): Activity {
    var ctx = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    error("No Activity found in context chain")
}
