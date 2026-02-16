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
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

data class Task(
    val taskId: String = "",
    val taskName: String = "",
    val status: String = "",
    val workerEmail: String = ""
)

class AssignedTaskActivity : AppCompatActivity() {

    private lateinit var tasksRecyclerView: RecyclerView
    private lateinit var emptyStateText: TextView
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val taskList = mutableListOf<Task>()
    private lateinit var adapter: TaskAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_assigned_task)

        tasksRecyclerView = findViewById(R.id.tasksRecyclerView)
        emptyStateText = findViewById(R.id.emptyStateText)

        tasksRecyclerView.layoutManager = LinearLayoutManager(this)
        adapter = TaskAdapter(taskList) { task ->
            val intent = Intent(this, UploadProofActivity::class.java)
            intent.putExtra("taskId", task.taskId)
            intent.putExtra("taskName", task.taskName)
            startActivity(intent)
        }
        tasksRecyclerView.adapter = adapter

        loadTasksFromFirebase()
    }

    private fun loadTasksFromFirebase() {
        val currentUserEmail = auth.currentUser?.email ?: return

        db.collection("tasks")
            .whereEqualTo("workerEmail", currentUserEmail)
            .addSnapshotListener { snapshots, e ->
                if (e != null) {
                    return@addSnapshotListener
                }

                taskList.clear()
                if (snapshots != null) {
                    for (doc in snapshots) {
                        val task = doc.toObject(Task::class.java)
                        taskList.add(task)
                    }
                }

                if (taskList.isEmpty()) {
                    emptyStateText.visibility = View.VISIBLE
                    tasksRecyclerView.visibility = View.GONE
                } else {
                    emptyStateText.visibility = View.GONE
                    tasksRecyclerView.visibility = View.VISIBLE
                }

                adapter.notifyDataSetChanged()
            }
    }

    class TaskAdapter(
        private val tasks: List<Task>,
        private val onCompleteClick: (Task) -> Unit
    ) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

        class TaskViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val name: TextView = view.findViewById(R.id.taskName)
            val status: TextView = view.findViewById(R.id.taskStatus)
            val completeBtn: Button = view.findViewById(R.id.completeBtn)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_task, parent, false)
            return TaskViewHolder(view)
        }

        override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
            val task = tasks[position]
            holder.name.text = task.taskName
            holder.status.text = "Status: ${task.status}"

            if (task.status == "Completed") {
                holder.completeBtn.visibility = View.GONE
            } else {
                holder.completeBtn.visibility = View.VISIBLE
                holder.completeBtn.setOnClickListener { onCompleteClick(task) }
            }
        }

        override fun getItemCount() = tasks.size
    }
}
