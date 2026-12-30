package com.example.restaurantapp.utils

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

object Session {

    private val _expired = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    /** Emits when the token could not be renewed and the user has to log in again. */
    val expired: SharedFlow<Unit> = _expired.asSharedFlow()

    fun expire() {
        logout()
        _expired.tryEmit(Unit)
    }

    /** Forgets the token and the saved login. */
    fun logout() {
        SharedPrefManager.setStringPreference(Constants.ACCESS_TOKEN, null)
        CredentialStore.clear()
    }
}
