package com.example.greenfix

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class ResetPasswordActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reset_password)

        val newPasswordEdit = findViewById<EditText>(R.id.newPassword)
        val confirmPasswordEdit = findViewById<EditText>(R.id.confirmPassword)
        val resetBtn = findViewById<Button>(R.id.resetPasswordBtn)

        resetBtn.setOnClickListener {
            val pass = newPasswordEdit.text.toString()
            val confirmPass = confirmPasswordEdit.text.toString()

            if (pass.isEmpty() || confirmPass.isEmpty()) {
                Toast.makeText(this, "Please fill both fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (pass != confirmPass) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Simulate password update
            Toast.makeText(this, "Password reset successful! Please login.", Toast.LENGTH_LONG).show()
            
            // Finish this and return to login
            finish()
        }
    }
}
