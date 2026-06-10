package com.example.yod_bet_finalpoject.ui.main



import com.example.yod_bet_finalpoject.R
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)


        // Bypass Auth: Auto-login as Guest if needed
        val sessionManager = com.example.yod_bet_finalpoject.utils.SessionManager(this)
        if (!sessionManager.isLoggedIn()) {
            // Create a dummy session so the app functions
            sessionManager.saveAuthToken("guest_token_bypass")
            sessionManager.saveUser(999, "Guest")
        }

        // Setup Navigation Controller
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController

        // Setup Bottom Navigation
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        bottomNav.setupWithNavController(navController)
    }
}
