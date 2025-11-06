package com.example.easyfood.ui.activites

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.Navigation
import androidx.navigation.ui.NavigationUI
import com.example.easyfood.R
import com.example.easyfood.data.SessionManager
import com.google.android.material.bottomnavigation.BottomNavigationView

class AdminActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin)

        val sessionManager = SessionManager(this)
        if (!sessionManager.isLoggedIn() || sessionManager.getRole() != SessionManager.ROLE_ADMIN) {
            val i = Intent(this, LoginActivity::class.java)
            i.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(i)
            finish()
            return
        }

        val bottomNavigation = findViewById<BottomNavigationView>(R.id.bottom_navigation_admin)
        val navController = Navigation.findNavController(this, R.id.frag_host_admin)
        NavigationUI.setupWithNavController(bottomNavigation, navController)

        bottomNavigation.setOnItemSelectedListener { item: MenuItem ->
            if (item.itemId == R.id.action_logout_admin) {
                sessionManager.clearSession()
                val intent = Intent(this, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                true
            } else {
                NavigationUI.onNavDestinationSelected(item, navController)
                true
            }
        }
    }
}


