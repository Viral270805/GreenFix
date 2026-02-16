package com.example.greenfix

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.card.MaterialCardView
import androidx.core.content.ContextCompat

class LoginActivity : AppCompatActivity() {

    private var selectedRole = "Student" // Default role

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        // Cards
        val cardStudent = findViewById<MaterialCardView>(R.id.cardStudent)
        val cardWorker = findViewById<MaterialCardView>(R.id.cardWorker)
        val cardAdmin = findViewById<MaterialCardView>(R.id.cardAdmin)

        // Inputs & Buttons
        val emailEditText = findViewById<EditText>(R.id.email)
        val passwordEditText = findViewById<EditText>(R.id.password)
        val loginBtn = findViewById<Button>(R.id.loginBtn)
        val signupText = findViewById<TextView>(R.id.signupText)
        val forgotPasswordText = findViewById<TextView>(R.id.forgotPasswordText)

        // Initialize UI
        updateRoleUI()

        cardStudent.setOnClickListener {
            selectedRole = "Student"
            updateRoleUI()
        }

        cardWorker.setOnClickListener {
            selectedRole = "Worker"
            updateRoleUI()
        }

        cardAdmin.setOnClickListener {
            selectedRole = "Admin"
            updateRoleUI()
        }

        loginBtn.setOnClickListener {
            val email = emailEditText.text.toString().trim()
            val password = passwordEditText.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please enter email and password", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Credential check
            val isValid = when (selectedRole) {
                "Student" -> email == "student@greenfix.com" && password == "student123"
                "Admin" -> email == "admin@greenfix.com" && password == "admin123"
                "Worker" -> email == "worker@greenfix.com" && password == "worker123"
                else -> false
            }

            if (isValid) {
                val intent = when (selectedRole) {
                    "Student" -> Intent(this, StudentDashboardActivity::class.java)
                    "Admin" -> Intent(this, AdminDashboardActivity::class.java)
                    "Worker" -> Intent(this, WorkerDashboardActivity::class.java)
                    else -> null
                }
                intent?.let {
                    startActivity(it)
                    finish()
                }
            } else {
                Toast.makeText(this, "Invalid credentials for $selectedRole", Toast.LENGTH_SHORT).show()
            }
        }

        signupText.setOnClickListener {
            val i = Intent(this, SignupActivity::class.java)
            i.putExtra("ROLE", selectedRole)
            startActivity(i)
        }

        forgotPasswordText.setOnClickListener {
            val intent = Intent(this, ForgotPasswordActivity::class.java)
            startActivity(intent)
        }
    }

    private fun updateRoleUI() {
        val cardStudent = findViewById<MaterialCardView>(R.id.cardStudent)
        val cardWorker = findViewById<MaterialCardView>(R.id.cardWorker)
        val cardAdmin = findViewById<MaterialCardView>(R.id.cardAdmin)

        val imgStudent = findViewById<ImageView>(R.id.imgStudent)
        val imgWorker = findViewById<ImageView>(R.id.imgWorker)
        val imgAdmin = findViewById<ImageView>(R.id.imgAdmin)

        val txtStudent = findViewById<TextView>(R.id.txtStudent)
        val txtWorker = findViewById<TextView>(R.id.txtWorker)
        val txtAdmin = findViewById<TextView>(R.id.txtAdmin)

        // Reset all
        resetCard(cardStudent, imgStudent, txtStudent)
        resetCard(cardWorker, imgWorker, txtWorker)
        resetCard(cardAdmin, imgAdmin, txtAdmin)

        // Highlight selected
        when (selectedRole) {
            "Student" -> highlightCard(cardStudent, imgStudent, txtStudent)
            "Worker" -> highlightCard(cardWorker, imgWorker, txtWorker)
            "Admin" -> highlightCard(cardAdmin, imgAdmin, txtAdmin)
        }
    }

    private fun highlightCard(card: MaterialCardView, img: ImageView, txt: TextView) {
        card.setCardBackgroundColor(ContextCompat.getColor(this, R.color.cardBg))
        card.strokeWidth = 4
        card.strokeColor = ContextCompat.getColor(this, R.color.primary)
        img.setColorFilter(ContextCompat.getColor(this, R.color.primary))
        txt.setTextColor(ContextCompat.getColor(this, R.color.primary))
    }

    private fun resetCard(card: MaterialCardView, img: ImageView, txt: TextView) {
        card.setCardBackgroundColor(ContextCompat.getColor(this, R.color.cardBg))
        card.strokeWidth = 0
        img.setColorFilter(ContextCompat.getColor(this, R.color.textGrey))
        txt.setTextColor(ContextCompat.getColor(this, R.color.textGrey))
    }
}
