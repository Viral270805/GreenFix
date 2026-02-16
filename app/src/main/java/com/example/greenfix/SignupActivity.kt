package com.example.greenfix

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.card.MaterialCardView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class SignupActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private var selectedRole = "Student" // Default role

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_signup)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        val nameEditText = findViewById<EditText>(R.id.signupName)
        val emailEditText = findViewById<EditText>(R.id.signupEmail)
        val passwordEditText = findViewById<EditText>(R.id.signupPassword)
        val signupBtn = findViewById<Button>(R.id.signupBtn)
        val loginText = findViewById<TextView>(R.id.loginText)

        // Cards
        val cardStudent = findViewById<MaterialCardView>(R.id.signupCardStudent)
        val cardWorker = findViewById<MaterialCardView>(R.id.signupCardWorker)
        val cardAdmin = findViewById<MaterialCardView>(R.id.signupCardAdmin)

        updateRoleUI()

        cardStudent.setOnClickListener { selectedRole = "Student"; updateRoleUI() }
        cardWorker.setOnClickListener { selectedRole = "Worker"; updateRoleUI() }
        cardAdmin.setOnClickListener { selectedRole = "Admin"; updateRoleUI() }

        signupBtn.setOnClickListener {
            val name = nameEditText.text.toString().trim()
            val email = emailEditText.text.toString().trim()
            val password = passwordEditText.text.toString().trim()

            if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this) { task ->
                    if (task.isSuccessful) {
                        val userId = auth.currentUser?.uid
                        val user = hashMapOf(
                            "name" to name,
                            "email" to email,
                            "role" to selectedRole,
                            "uid" to userId
                        )

                        if (userId != null) {
                            db.collection("users").document(userId)
                                .set(user)
                                .addOnSuccessListener {
                                    Toast.makeText(this, "Account created successfully", Toast.LENGTH_SHORT).show()
                                    startActivity(Intent(this, LoginActivity::class.java))
                                    finish()
                                }
                        }
                    } else {
                        Toast.makeText(this, "Signup failed: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                    }
                }
        }

        loginText.setOnClickListener { finish() }
    }

    private fun updateRoleUI() {
        val cardStudent = findViewById<MaterialCardView>(R.id.signupCardStudent)
        val cardWorker = findViewById<MaterialCardView>(R.id.signupCardWorker)
        val cardAdmin = findViewById<MaterialCardView>(R.id.signupCardAdmin)

        val imgStudent = findViewById<ImageView>(R.id.signupImgStudent)
        val imgWorker = findViewById<ImageView>(R.id.signupImgWorker)
        val imgAdmin = findViewById<ImageView>(R.id.signupImgAdmin)

        val txtStudent = findViewById<TextView>(R.id.signupTxtStudent)
        val txtWorker = findViewById<TextView>(R.id.signupTxtWorker)
        val txtAdmin = findViewById<TextView>(R.id.signupTxtAdmin)

        resetCard(cardStudent, imgStudent, txtStudent)
        resetCard(cardWorker, imgWorker, txtWorker)
        resetCard(cardAdmin, imgAdmin, txtAdmin)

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
