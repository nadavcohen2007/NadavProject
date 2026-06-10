package com.example.yod_bet_finalpoject.utils

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

object FavoritesManager {
    private const val PREF_NAME = "foodmaster_favorites"
    private const val KEY_FAVORITES = "favorite_ids"
    private lateinit var prefs: SharedPreferences

    private val _favorites = MutableStateFlow<Set<Int>>(emptySet())
    val favorites: StateFlow<Set<Int>> = _favorites

    fun init(context: Context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val saved = prefs.getStringSet(KEY_FAVORITES, emptySet()) ?: emptySet()
        _favorites.value = saved.map { it.toInt() }.toSet()
    }

    fun toggleFavorite(itemId: Int) {
        val current = _favorites.value.toMutableSet()
        if (current.contains(itemId)) {
            current.remove(itemId)
        } else {
            current.add(itemId)
        }
        _favorites.value = current
        saveFavorites(current)
    }

    private fun saveFavorites(favorites: Set<Int>) {
        prefs.edit().putStringSet(KEY_FAVORITES, favorites.map { it.toString() }.toSet()).apply()
    }

    fun isFavorite(itemId: Int): Boolean {
        return _favorites.value.contains(itemId)
    }
}
