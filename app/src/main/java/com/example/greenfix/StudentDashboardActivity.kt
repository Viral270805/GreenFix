package com.example.greenfix

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.google.firebase.auth.FirebaseAuth

class StudentDashboardActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_student_dashboard)

        findViewById<CardView>(R.id.reportCard).setOnClickListener {
            startActivity(Intent(this, ReportIssueActivity::class.java))
        }

        findViewById<CardView>(R.id.trackCard).setOnClickListener {
            startActivity(Intent(this, TrackStatusActivity::class.java))
        }

        findViewById<CardView>(R.id.scoreCard).setOnClickListener {
            startActivity(Intent(this, SustainabilityScoreActivity::class.java))
        }

        findViewById<ImageView>(R.id.logoutBtn).setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
        
        // Aesthetic greeting
        val user = FirebaseAuth.getInstance().currentUser
        findViewById<TextView>(R.id.welcomeText).text = "Hello, ${user?.displayName ?: "Eco Warrior"}!"
    }
}
