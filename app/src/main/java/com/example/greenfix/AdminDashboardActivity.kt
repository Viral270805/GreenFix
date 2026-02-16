package com.example.greenfix

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class AdminDashboardActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_dashboard)

        findViewById<CardView>(R.id.assignCard).setOnClickListener {
            startActivity(Intent(this, AssignTaskActivity::class.java))
        }

        findViewById<CardView>(R.id.issuesCard).setOnClickListener {
            startActivity(Intent(this, ManageIssuesActivity::class.java))
        }

        findViewById<CardView>(R.id.workerCard).setOnClickListener {
            startActivity(Intent(this, WorkerManagementActivity::class.java))
        }

        findViewById<CardView>(R.id.analyticsCard).setOnClickListener {
            startActivity(Intent(this, ManageTasksActivity::class.java))
        }

        // Clickable Stats
        findViewById<LinearLayout>(R.id.activeTasksStats).setOnClickListener {
            // Show tasks that are not yet completed
            val intent = Intent(this, ManageTasksActivity::class.java)
            intent.putExtra("filterStatus", "Assigned")
            startActivity(intent)
        }

        findViewById<LinearLayout>(R.id.pendingReportsStats).setOnClickListener {
            startActivity(Intent(this, ManageIssuesActivity::class.java))
        }

        findViewById<ImageView>(R.id.logoutBtn).setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }

        updateStats()
    }

    private fun updateStats() {
        // Update Pending Issues (Student Reports)
        db.collection("issues")
            .whereEqualTo("status", "Pending")
            .addSnapshotListener { value, _ ->
                findViewById<TextView>(R.id.pendingReportsCount).text = (value?.size() ?: 0).toString()
            }

        // Update Active Tasks (Worker Assignments)
        db.collection("tasks")
            .whereEqualTo("status", "Assigned")
            .addSnapshotListener { value, _ ->
                findViewById<TextView>(R.id.activeTasksCount).text = (value?.size() ?: 0).toString()
            }
    }
}
