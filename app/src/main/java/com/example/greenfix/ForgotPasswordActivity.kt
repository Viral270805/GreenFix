package com.example.greenfix

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class ForgotPasswordActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_forgot_password)

        val emailEdit = findViewById<EditText>(R.id.forgotEmail)
        val sendOtpBtn = findViewById<Button>(R.id.sendOtpBtn)
        val backToLogin = findViewById<TextView>(R.id.backToLogin)

        sendOtpBtn.setOnClickListener {
            val email = emailEdit.text.toString().trim()
            if (email.isEmpty()) {
                Toast.makeText(this, "Please enter your email", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Simulate sending OTP
            Toast.makeText(this, "OTP sent to $email", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, OtpVerificationActivity::class.java)
            startActivity(intent)
        }

        backToLogin.setOnClickListener {
            finish()
        }
    }
}
