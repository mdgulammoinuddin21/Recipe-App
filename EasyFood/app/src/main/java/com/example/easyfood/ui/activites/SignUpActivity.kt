package com.example.easyfood.ui.activites

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.easyfood.R
import com.example.easyfood.data.AuthManager

class SignUpActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sign_up)

        val emailInput = findViewById<EditText>(R.id.signup_email)
        val passwordInput = findViewById<EditText>(R.id.signup_password)
        val confirmPasswordInput = findViewById<EditText>(R.id.signup_confirm_password)
        val signUpButton = findViewById<Button>(R.id.button_create_account)

        val authManager = AuthManager(this)

        signUpButton.setOnClickListener {
            val email = emailInput.text.toString().trim()
            val password = passwordInput.text.toString().trim()
            val confirmPassword = confirmPasswordInput.text.toString().trim()

            if (email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
                Toast.makeText(this, R.string.signup_error_empty, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password != confirmPassword) {
                Toast.makeText(this, R.string.signup_error_password_mismatch, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            authManager.registerUser(email, password)
            Toast.makeText(this, R.string.signup_success, Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}



