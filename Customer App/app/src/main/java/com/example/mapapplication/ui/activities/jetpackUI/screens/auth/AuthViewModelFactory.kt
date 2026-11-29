package com.example.mapapplication.ui.activities.jetpackUI.screens.auth

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.example.mapapplication.factory.MainViewModelFactory
import com.example.mapapplication.repositories.MainRepository

/**
 * Builds the existing [MainViewModelFactory] with the host Activity as context —
 * the same arguments the old activities passed (`MainViewModelFactory(repo, this)`).
 */
@Composable
fun rememberAppViewModelFactory(): MainViewModelFactory {
    val context = LocalContext.current
    return remember(context) { MainViewModelFactory(MainRepository(context), context) }
}
