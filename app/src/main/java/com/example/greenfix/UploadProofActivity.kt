package com.example.greenfix

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import java.io.ByteArrayOutputStream
import java.util.*

class UploadProofActivity : AppCompatActivity() {

    private lateinit var proofImage: ImageView
    private lateinit var taskNameText: TextView
    private var imageUri: Uri? = null
    private var imageBitmap: Bitmap? = null
    private var taskId: String? = null
    private val db = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()

    private val galleryLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            imageUri = result.data?.data
            imageBitmap = null
            proofImage.setImageURI(imageUri)
            proofImage.scaleType = ImageView.ScaleType.FIT_CENTER
            proofImage.imageTintList = null
        }
    }

    private val cameraLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val bitmap = result.data?.extras?.get("data") as? Bitmap
            if (bitmap != null) {
                imageBitmap = bitmap
                imageUri = null
                proofImage.setImageBitmap(imageBitmap)
                proofImage.scaleType = ImageView.ScaleType.FIT_CENTER
                proofImage.imageTintList = null
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_upload_proof)

        taskId = intent.getStringExtra("taskId")
        val taskName = intent.getStringExtra("taskName")

        proofImage = findViewById(R.id.proofImage)
        taskNameText = findViewById(R.id.uploadTaskName)
        val galleryBtn = findViewById<MaterialButton>(R.id.galleryBtn)
        val cameraBtn = findViewById<MaterialButton>(R.id.cameraBtn)
        val submitBtn = findViewById<MaterialButton>(R.id.submitProofBtn)

        taskNameText.text = "Task: $taskName"

        galleryBtn.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
            galleryLauncher.launch(intent)
        }

        cameraBtn.setOnClickListener {
            val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            cameraLauncher.launch(intent)
        }

        submitBtn.setOnClickListener {
            if (imageUri == null && imageBitmap == null) {
                Toast.makeText(this, "Please select or take a proof image", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (taskId != null) {
                uploadProofToStorage()
            }
        }
    }

    private fun uploadProofToStorage() {
        val bitmap = when {
            imageBitmap != null -> imageBitmap
            imageUri != null -> {
                val inputStream = contentResolver.openInputStream(imageUri!!)
                BitmapFactory.decodeStream(inputStream)
            }
            else -> null
        }

        if (bitmap == null) {
            Toast.makeText(this, "Failed to load image", Toast.LENGTH_SHORT).show()
            return
        }

        val baos = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 70, baos)
        val data = baos.toByteArray()

        val storageRef = storage.reference.child("proofs/${UUID.randomUUID()}.jpg")
        val uploadTask = storageRef.putBytes(data)

        Toast.makeText(this, "Uploading proof...", Toast.LENGTH_SHORT).show()

        uploadTask.addOnSuccessListener {
            storageRef.downloadUrl.addOnSuccessListener { uri ->
                updateFirestore(uri.toString())
            }
        }.addOnFailureListener {
            Toast.makeText(this, "Upload failed: ${it.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun updateFirestore(imageUrl: String) {
        val updates = hashMapOf<String, Any>(
            "status" to "Completed",
            "completionTime" to System.currentTimeMillis(),
            "proofImageUrl" to imageUrl,
            "adminReview" to "Pending",
            "rating" to 0.0
        )

        db.collection("tasks").document(taskId!!)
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
