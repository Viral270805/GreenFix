package com.example.greenfix

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class OtpVerificationActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_otp_verification)

        val verifyBtn = findViewById<Button>(R.id.verifyOtpBtn)
        val otp1 = findViewById<EditText>(R.id.otp1)
        val otp2 = findViewById<EditText>(R.id.otp2)
        val otp3 = findViewById<EditText>(R.id.otp3)
        val otp4 = findViewById<EditText>(R.id.otp4)

        verifyBtn.setOnClickListener {
            val code = otp1.text.toString() + otp2.text.toString() + otp3.text.toString() + otp4.text.toString()
            
            if (code.length < 4) {
                Toast.makeText(this, "Please enter full 4-digit code", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Simulate OTP verification (e.g., 1234)
            if (code == "1234") {
                Toast.makeText(this, "OTP Verified", Toast.LENGTH_SHORT).show()
                val intent = Intent(this, ResetPasswordActivity::class.java)
                startActivity(intent)
                finish()
            } else {
                Toast.makeText(this, "Invalid OTP. Try 1234", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
