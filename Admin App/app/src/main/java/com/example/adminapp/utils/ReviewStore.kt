package com.example.adminapp.utils

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Restaurants submitted for review, and which of their menu items are proofread.
 *
 * The server has no review status yet, so this is kept on this phone only: other admins don't see
 * it, and it is lost when the app is uninstalled. When the server supports it, replace this class.
 */
@Singleton
class ReviewStore @Inject constructor(@ApplicationContext context: Context) {

    private val prefs = context.getSharedPreferences("menu_reviews", Context.MODE_PRIVATE)

    private val _reviews = MutableStateFlow(load())

    /** Business id to the ids of its proofread menu items. */
    val reviews: StateFlow<Map<String, Set<String>>> = _reviews.asStateFlow()

    fun submit(businessId: String) {
        if (businessId !in _reviews.value) save(businessId, emptySet())
    }

    fun markProofread(businessId: String, menuItemId: String) {
        save(businessId, _reviews.value[businessId].orEmpty() + menuItemId)
    }

    /** The review is over: the restaurant is onboarded or deleted. */
    fun remove(businessId: String) {
        if (businessId !in _reviews.value) return
        prefs.edit().remove(businessId).apply()
        _reviews.value = _reviews.value - businessId
    }

    private fun save(businessId: String, proofread: Set<String>) {
        prefs.edit().putStringSet(businessId, proofread).apply()
        _reviews.value = _reviews.value + (businessId to proofread)
    }

    private fun load(): Map<String, Set<String>> =
        prefs.all.mapValues { (_, ids) -> (ids as? Set<*>).orEmpty().filterIsInstance<String>().toSet() }
}
