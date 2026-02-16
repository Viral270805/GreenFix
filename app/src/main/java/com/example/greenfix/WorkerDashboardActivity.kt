package com.example.greenfix

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class WorkerDashboardActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_worker_dashboard)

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
            val intent = Intent(this, RoleSelectionActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }
}
