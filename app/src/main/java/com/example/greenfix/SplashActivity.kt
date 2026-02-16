package com.example.greenfix

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        Handler(Looper.getMainLooper()).postDelayed({
            checkUserSession()
        }, 2000)
    }

    private fun checkUserSession() {
        val auth = FirebaseAuth.getInstance()
        val currentUser = auth.currentUser

        if (currentUser != null) {
            // User is signed in, fetch role to navigate to correct dashboard
            FirebaseFirestore.getInstance().collection("users").document(currentUser.uid).get()
                .addOnSuccessListener { document ->
                    if (document != null && document.exists()) {
                        val role = document.getString("role")
                        navigateToDashboard(role)
                    } else {
                        // User data not found, go to login
                        goToLogin()
                    }
                }
                .addOnFailureListener {
                    // Error fetching data, go to login
                    goToLogin()
                }
        } else {
            // No user signed in, go to login
            goToLogin()
        }
    }

    private fun navigateToDashboard(role: String?) {
        val intent = when (role) {
            "Student" -> Intent(this, StudentDashboardActivity::class.java)
            "Admin" -> Intent(this, AdminDashboardActivity::class.java)
            "Worker" -> Intent(this, WorkerDashboardActivity::class.java)
            else -> Intent(this, LoginActivity::class.java)
        }
        startActivity(intent)
        finish()
    }

    private fun goToLogin() {
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }
}
