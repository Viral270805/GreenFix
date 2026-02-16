package com.example.greenfix

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class SignupActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_signup)

        val nameEditText = findViewById<EditText>(R.id.signupName)
        val emailEditText = findViewById<EditText>(R.id.signupEmail)
        val passwordEditText = findViewById<EditText>(R.id.signupPassword)
        val signupBtn = findViewById<Button>(R.id.signupBtn)
        val loginText = findViewById<TextView>(R.id.loginText)

        val selectedRole = intent.getStringExtra("ROLE") ?: "Student"

        signupBtn.setOnClickListener {
            val name = nameEditText.text.toString().trim()
            val email = emailEditText.text.toString().trim()
            val password = passwordEditText.text.toString().trim()

            if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // In a real app, you'd save this to a database
            Toast.makeText(this, "Account created for $name as $selectedRole", Toast.LENGTH_LONG).show()
            
            // Go back to login
            finish()
        }

        loginText.setOnClickListener {
            finish()
        }
    }
}
