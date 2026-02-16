package com.example.greenfix

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ReportIssueActivity : AppCompatActivity() {

    private lateinit var issueTitle: EditText
    private lateinit var issueDesc: EditText
    private lateinit var submitBtn: Button
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_report_issue)

        issueTitle = findViewById(R.id.issueTitle)
        issueDesc = findViewById(R.id.issueDesc)
        submitBtn = findViewById(R.id.submitIssueBtn)

        submitBtn.setOnClickListener {
            submitIssue()
        }
    }

    private fun submitIssue() {
        val title = issueTitle.text.toString().trim()
        val desc = issueDesc.text.toString().trim()

        if (title.isEmpty() || desc.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        val user = auth.currentUser
        val issue = hashMapOf(
            "title" to title,
            "description" to desc,
            "studentId" to (user?.uid ?: "unknown"),
            "studentEmail" to (user?.email ?: "unknown"),
            "timestamp" to System.currentTimeMillis(),
            "status" to "Pending"
        )

        db.collection("issues")
            .add(issue)
            .addOnSuccessListener {
                Toast.makeText(this, "Issue reported successfully", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}
