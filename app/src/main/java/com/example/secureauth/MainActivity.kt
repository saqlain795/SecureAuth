
package com.example.secureauth

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.secureauth.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var databaseHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        databaseHelper = DatabaseHelper(this)

        binding.signupButton.setOnClickListener {
            registerUser()
        }

        binding.loginLink.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
        }
    }

    private fun registerUser() {

        val name = binding.nameInput.text.toString().trim()
        val phone = binding.phoneInput.text.toString().trim()
        val email = binding.emailInput.text.toString().trim()
        val password = binding.passwordInput.text.toString()
        val confirmPassword =
            binding.retypePasswordInput.text.toString()

        if (name.isEmpty() || phone.isEmpty() ||
            email.isEmpty() || password.isEmpty() ||
            confirmPassword.isEmpty()
        ) {
            showMessage("Please fill all fields")
            return
        }

        if (phone.length < 7) {
            showMessage("Enter a valid phone number")
            return
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showMessage("Enter a valid email address")
            return
        }

        if (password.length < 8) {
            showMessage("Password must be at least 8 characters")
            return
        }

        if (password != confirmPassword) {
            showMessage("Passwords do not match")
            return
        }

        if (databaseHelper.isEmailOrPhoneExists(email, phone)) {
            showMessage("Email or phone number already exists")
            return
        }

        val success = databaseHelper.registerUser(
            name,
            phone,
            email,
            password
        )

        if (success) {
            showMessage("Account created successfully!")

            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
        } else {
            showMessage("Registration failed. Please try again.")
        }
    }

    private fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
