package com.example.greenfix

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.google.android.material.progressindicator.LinearProgressIndicator
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class WorkerDashboardActivity : AppCompatActivity() {

    private lateinit var progressText: TextView
    private lateinit var progressBar: LinearProgressIndicator
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_worker_dashboard)

        progressText = findViewById(R.id.progressText)
        progressBar = findViewById(R.id.progressBar)

        val dateTimeText = findViewById<TextView>(R.id.currentDateTime)
        val sdf = SimpleDateFormat("EEEE, dd MMM yyyy", Locale.getDefault())
        dateTimeText.text = sdf.format(Date())

        findViewById<CardView>(R.id.viewAssignedCard).setOnClickListener {
            startActivity(Intent(this, AssignedTaskActivity::class.java))
        }

        findViewById<CardView>(R.id.uploadProofCard).setOnClickListener {
            startActivity(Intent(this, UploadProofActivity::class.java))
        }

        findViewById<ImageView>(R.id.logoutBtn).setOnClickListener {
            auth.signOut()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }

        updateTaskProgress()
    }

    override fun onResume() {
        super.onResume()
        updateTaskProgress()
    }

    private fun updateTaskProgress() {
        val currentUserEmail = auth.currentUser?.email ?: return

        db.collection("tasks")
            .whereEqualTo("workerEmail", currentUserEmail)
            .addSnapshotListener { snapshots, e ->
                if (e != null || snapshots == null) return@addSnapshotListener

                val totalTasks = snapshots.size()
                val completedTasks = snapshots.count { it.getString("status") == "Completed" }

                progressText.text = "$completedTasks / $totalTasks Tasks Completed"
                if (totalTasks > 0) {
                    progressBar.progress = (completedTasks * 100) / totalTasks
                } else {
                    progressBar.progress = 0
                }
            }
    }
}
