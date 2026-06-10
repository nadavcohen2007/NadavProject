package com.example.yod_bet_finalpoject.utils

import com.example.yod_bet_finalpoject.models.MenuItem
import com.example.yod_bet_finalpoject.models.OrderItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

data class CartItem(
    val menuItem: MenuItem,
    var quantity: Int,
    var note: String? = null
)

object CartManager {
    private const val PREFS_NAME = "cart_prefs"
    private const val KEY_CART_ITEMS = "cart_items"
    private lateinit var prefs: SharedPreferences
    private val gson = Gson()

    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()

    fun init(context: Context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        loadCart()
    }

    private fun loadCart() {
        val json = prefs.getString(KEY_CART_ITEMS, null)
        if (json != null) {
            val type = object : TypeToken<List<CartItem>>() {}.type
            val items: List<CartItem> = gson.fromJson(json, type)
            _cartItems.value = items
        }
    }

    private fun saveCart() {
        val json = gson.toJson(_cartItems.value)
        prefs.edit().putString(KEY_CART_ITEMS, json).apply()
    }

    private val _selectedTableNumber = MutableStateFlow<Int?>(null)
    val selectedTableNumber: StateFlow<Int?> = _selectedTableNumber.asStateFlow()

    fun addToCart(item: MenuItem, quantity: Int = 1, note: String? = null) {
        _cartItems.update { currentItems ->
            val existingItem = currentItems.find { it.menuItem.id == item.id && it.note == note }
            if (existingItem != null) {
                // Return new list with updated quantity
                currentItems.map {
                    if (it == existingItem) it.copy(quantity = it.quantity + quantity) else it
                }
            } else {
                currentItems + CartItem(item, quantity, note)
            }
        }
        saveCart()
    }

    fun removeFromCart(item: CartItem) {
        _cartItems.update { currentItems ->
            currentItems.filter { it != item }
        }
        saveCart()
    }
    
    fun clearCart() {
        _cartItems.value = emptyList()
        _selectedTableNumber.value = null
        saveCart()
    }

    fun setSelectedTable(tableNumber: Int?) {
        _selectedTableNumber.value = tableNumber
    }

    fun getTotalPrice(): Double {
        return _cartItems.value.sumOf { it.menuItem.price * it.quantity }
    }
}
