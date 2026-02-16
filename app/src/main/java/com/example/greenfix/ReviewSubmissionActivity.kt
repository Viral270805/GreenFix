package com.example.greenfix

import android.os.Bundle
import android.widget.EditText
import android.widget.ImageView
import android.widget.RatingBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.google.android.material.button.MaterialButton
import com.google.firebase.firestore.FirebaseFirestore

class ReviewSubmissionActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_review_submission)

        val taskId = intent.getStringExtra("taskId")
        val taskName = intent.getStringExtra("taskName")
        val imageUrl = intent.getStringExtra("imageUrl")

        val nameText = findViewById<TextView>(R.id.reviewTaskName)
        val imageView = findViewById<ImageView>(R.id.submissionImage)
        val ratingBar = findViewById<RatingBar>(R.id.performanceRating)
        val reviewInput = findViewById<EditText>(R.id.reviewInput)
        val submitBtn = findViewById<MaterialButton>(R.id.submitReviewBtn)

        nameText.text = "Task: $taskName"

        if (!imageUrl.isNullOrEmpty()) {
            Glide.with(this).load(imageUrl).into(imageView)
        }

        submitBtn.setOnClickListener {
            val review = reviewInput.text.toString().trim()
            val rating = ratingBar.rating

            if (review.isEmpty()) {
                Toast.makeText(this, "Please enter a review", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (taskId != null) {
                val updates = hashMapOf<String, Any>(
                    "adminReview" to review,
                    "rating" to rating.toDouble()
                )

                db.collection("tasks").document(taskId)
                    .update(updates)
                    .addOnSuccessListener {
                        Toast.makeText(this, "Review submitted successfully", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
            }
        }
    }
}
