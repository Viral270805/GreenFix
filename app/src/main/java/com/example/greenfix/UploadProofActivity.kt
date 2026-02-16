package com.example.greenfix

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.firebase.firestore.FirebaseFirestore

class UploadProofActivity : AppCompatActivity() {

    private lateinit var proofImage: ImageView
    private lateinit var taskNameText: TextView
    private var imageUri: Uri? = null
    private var taskId: String? = null
    private val db = FirebaseFirestore.getInstance()

    private val resultLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            imageUri = result.data?.data
            proofImage.setImageURI(imageUri)
            proofImage.scaleType = ImageView.ScaleType.CENTER_CROP
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_upload_proof)

        taskId = intent.getStringExtra("taskId")
        val taskName = intent.getStringExtra("taskName")

        proofImage = findViewById(R.id.proofImage)
        taskNameText = findViewById(R.id.uploadTaskName)
        val selectImageCard = findViewById<MaterialCardView>(R.id.selectImageCard)
        val submitBtn = findViewById<MaterialButton>(R.id.submitProofBtn)

        taskNameText.text = "Task: $taskName"

        selectImageCard.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
            resultLauncher.launch(intent)
        }

        submitBtn.setOnClickListener {
            if (imageUri == null) {
                Toast.makeText(this, "Please select a proof image", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (taskId != null) {
                updateTaskStatus(taskId!!)
            }
        }
    }

    private fun updateTaskStatus(id: String) {
        val updates = hashMapOf<String, Any>(
            "status" to "Completed",
            "completionTime" to System.currentTimeMillis()
        )

        db.collection("tasks").document(id)
            .update(updates)
            .addOnSuccessListener {
                Toast.makeText(this, "Task marked as completed!", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}
