package com.example.greenfix

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore

class ManageTasksActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private val db = FirebaseFirestore.getInstance()
    private val submittedTasks = mutableListOf<SubmittedTask>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_manage_tasks)

        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }

        recyclerView = findViewById(R.id.tasksRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)

        fetchSubmissions()
    }

    private fun fetchSubmissions() {
        db.collection("tasks")
            .whereEqualTo("status", "Completed")
            .addSnapshotListener { value, error ->
                if (error != null) return@addSnapshotListener
                
                submittedTasks.clear()
                value?.forEach { doc ->
                    val task = doc.toObject(SubmittedTask::class.java).copy(id = doc.id)
                    submittedTasks.add(task)
                }
                recyclerView.adapter = SubmissionsAdapter(submittedTasks) { task ->
                    val intent = Intent(this, ReviewSubmissionActivity::class.java)
                    intent.putExtra("taskId", task.id)
                    intent.putExtra("taskName", task.taskName)
                    intent.putExtra("imageUrl", task.proofImageBase64)
                    startActivity(intent)
                }
            }
    }

    data class SubmittedTask(
        val id: String = "",
        val taskName: String = "",
        val workerEmail: String = "",
        val status: String = "",
        val proofImageBase64: String = "",
        val adminReview: String = "Pending"
    )

    class SubmissionsAdapter(
        private val tasks: List<SubmittedTask>,
        private val onViewClick: (SubmittedTask) -> Unit
    ) : RecyclerView.Adapter<SubmissionsAdapter.ViewHolder>() {

        class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val name: TextView = view.findViewById(R.id.taskNameText)
            val worker: TextView = view.findViewById(R.id.workerEmailText)
            val review: TextView = view.findViewById(R.id.reviewText)
            val viewBtn: Button = view.findViewById(R.id.viewSubmissionBtn)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_submitted_task, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val task = tasks[position]
            holder.name.text = task.taskName
            holder.worker.text = "By: ${task.workerEmail}"
            holder.review.text = "Review: ${task.adminReview}"
            holder.viewBtn.setOnClickListener { onViewClick(task) }
        }

        override fun getItemCount() = tasks.size
    }
}
