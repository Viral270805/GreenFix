package com.example.greenfix

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.google.firebase.auth.FirebaseAuth

class AdminDashboardActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_dashboard)

        findViewById<CardView>(R.id.assignCard).setOnClickListener {
            startActivity(Intent(this, AssignTaskActivity::class.java))
        }

        findViewById<CardView>(R.id.workerCard).setOnClickListener {
            startActivity(Intent(this, WorkerManagementActivity::class.java))
        }

        findViewById<CardView>(R.id.analyticsCard).setOnClickListener {
            startActivity(Intent(this, AnalyticsActivity::class.java))
        }

        findViewById<ImageView>(R.id.logoutBtn).setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }
}
