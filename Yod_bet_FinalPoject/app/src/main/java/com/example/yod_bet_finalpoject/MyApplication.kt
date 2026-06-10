package com.example.yod_bet_finalpoject

import android.app.Application
import com.example.yod_bet_finalpoject.utils.CartManager

class MyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Initialize CartManager globally
        CartManager.init(this)
        com.example.yod_bet_finalpoject.utils.FavoritesManager.init(this)
    }
}
