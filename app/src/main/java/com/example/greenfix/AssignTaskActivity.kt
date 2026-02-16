package com.example.greenfix

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore
import java.util.*

class AssignTaskActivity : AppCompatActivity() {

    private lateinit var taskNameInput: EditText
    private lateinit var categorySpinner: Spinner
    private lateinit var workerSpinner: Spinner
    private lateinit var assignBtn: Button
    private val db = FirebaseFirestore.getInstance()
    
    private val workersList = mutableListOf<WorkerInfo>()
    private val categories = listOf("Cleaning", "Repair", "Maintenance", "Inspection", "Other")
    private var selectedWorkerEmail: String? = null

    data class WorkerInfo(val name: String, val email: String, val expertise: String, val rating: Double) {
        override fun toString(): String = "$name ($expertise) - ★$rating"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_assign_task)

        taskNameInput = findViewById(R.id.taskNameInput)
        categorySpinner = findViewById(R.id.categorySpinner)
        workerSpinner = findViewById(R.id.workerSpinner)
        assignBtn = findViewById(R.id.assignBtn)

        setupCategorySpinner()
        loadWorkers()

        assignBtn.setOnClickListener {
            val taskName = taskNameInput.text.toString().trim()
            if (taskName.isEmpty() || selectedWorkerEmail == null) {
                Toast.makeText(this, "Please fill all fields and select a worker", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            assignTaskToFirebase(taskName, selectedWorkerEmail!!)
        }
    }

    private fun setupCategorySpinner() {
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categories)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        categorySpinner.adapter = adapter

        categorySpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                filterWorkersByCategory(categories[position])
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun loadWorkers() {
        db.collection("users")
            .whereEqualTo("role", "Worker")
            .get()
            .addOnSuccessListener { documents ->
                workersList.clear()
                for (doc in documents) {
                    val name = doc.getString("name") ?: ""
                    val email = doc.getString("email") ?: ""
                    val expertise = doc.getString("expertise") ?: "General"
                    val rating = doc.getDouble("rating") ?: 5.0
                    workersList.add(WorkerInfo(name, email, expertise, rating))
                }
                filterWorkersByCategory(categories[0])
            }
    }

    private fun filterWorkersByCategory(category: String) {
        val filteredWorkers = workersList.filter { 
            it.expertise.contains(category, ignoreCase = true) || it.expertise.equals("General", true) 
        }
        
        val displayList = if (filteredWorkers.isEmpty()) {
            listOf("No workers available for this category")
        } else {
            filteredWorkers.map { it.toString() }
        }

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, displayList)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        workerSpinner.adapter = adapter

        workerSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (filteredWorkers.isNotEmpty()) {
                    selectedWorkerEmail = filteredWorkers[position].email
                } else {
                    selectedWorkerEmail = null
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {
                selectedWorkerEmail = null
            }
        }
    }

    private fun assignTaskToFirebase(taskName: String, workerEmail: String) {
        assignBtn.isEnabled = false
        val taskId = UUID.randomUUID().toString()
        
        val taskData = hashMapOf(
            "taskId" to taskId,
            "taskName" to taskName,
            "workerEmail" to workerEmail,
            "status" to "Pending",
            "timestamp" to System.currentTimeMillis(),
            "assignedBy" to "Admin"
        )

        db.collection("tasks")
            .document(taskId)
            .set(taskData)
            .addOnSuccessListener {
                Toast.makeText(this, "Task Assigned Successfully!", Toast.LENGTH_LONG).show()
                taskNameInput.text.clear()
                assignBtn.isEnabled = true
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                assignBtn.isEnabled = true
            }
    }
}
