
package com.example.secureauth

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.secureauth.databinding.ActivityLoginBinding

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var databaseHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        databaseHelper = DatabaseHelper(this)

        binding.loginButton.setOnClickListener {
            loginUser()
        }

        binding.signupLink.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
    }

    private fun loginUser() {

        val emailOrPhone =
            binding.emailPhoneInput.text.toString().trim()

        val password =
            binding.passwordInput.text.toString()

        if (emailOrPhone.isEmpty() || password.isEmpty()) {
            showMessage("Please fill all fields")
            return
        }

        val isValidEmail =
            Patterns.EMAIL_ADDRESS.matcher(emailOrPhone).matches()

        if (!isValidEmail && emailOrPhone.length < 7) {
            showMessage("Enter a valid email or phone number")
            return
        }

        if (databaseHelper.loginUser(emailOrPhone, password)) {
            showMessage("Login successful!")

            // Home screen will be added in the next step.
        } else {
            showMessage("Invalid email/phone or password")
        }
    }

    private fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
