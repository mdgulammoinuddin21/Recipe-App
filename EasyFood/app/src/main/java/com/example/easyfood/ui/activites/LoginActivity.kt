package com.example.easyfood.ui.activites

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.easyfood.R
import com.example.easyfood.data.SessionManager
import com.example.easyfood.data.AuthManager

class LoginActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val sessionManager = SessionManager(this)
        if (sessionManager.isLoggedIn()) {
            navigateAccordingToRole(sessionManager.getRole())
            finish()
            return
        }

        setContentView(R.layout.activity_login)

        val emailInput = findViewById<EditText>(R.id.input_email)
        val passwordInput = findViewById<EditText>(R.id.input_password)
        val roleSpinner = findViewById<Spinner>(R.id.spinner_role)
        val loginButton = findViewById<Button>(R.id.button_login)
        val signUpButton = findViewById<Button>(R.id.button_go_to_signup)

        val roles = listOf(SessionManager.ROLE_USER, SessionManager.ROLE_ADMIN)
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, roles)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        roleSpinner.adapter = adapter

        val authManager = AuthManager(this)

        signUpButton.setOnClickListener {
            startActivity(Intent(this, SignUpActivity::class.java))
        }

        loginButton.setOnClickListener {
            val email = emailInput.text.toString().trim()
            val password = passwordInput.text.toString().trim()
            val role = roleSpinner.selectedItem?.toString() ?: SessionManager.ROLE_USER

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, R.string.login_error_empty, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val isAdmin = role == SessionManager.ROLE_ADMIN
            val isValid = if (isAdmin) {
                email.equals("admin@easyfood.com", true) && password == "admin123"
            } else {
                authManager.hasUser() && authManager.validateCredentials(email, password)
            }

            if (isValid) {
                sessionManager.setLoggedIn(true, role)
                navigateAccordingToRole(role)
                finish()
            } else {
                Toast.makeText(this, R.string.login_error_invalid, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun navigateAccordingToRole(role: String?) {
        if (role == SessionManager.ROLE_ADMIN) {
            startActivity(Intent(this, AdminActivity::class.java))
        } else {
            startActivity(Intent(this, MainActivity::class.java))
        }
    }
}


