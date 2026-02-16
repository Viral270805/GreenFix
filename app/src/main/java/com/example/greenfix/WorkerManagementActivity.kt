package com.example.greenfix

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore

class WorkerManagementActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private val db = FirebaseFirestore.getInstance()
    private val workerList = mutableListOf<Worker>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_worker_management)

        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }

        recyclerView = findViewById(R.id.workerRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)

        fetchWorkers()
    }

    private fun fetchWorkers() {
        db.collection("users")
            .whereEqualTo("role", "Worker")
            .addSnapshotListener { value, error ->
                if (error != null) return@addSnapshotListener
                
                workerList.clear()
                value?.forEach { doc ->
                    val worker = doc.toObject(Worker::class.java)
                    workerList.add(worker)
                }
                recyclerView.adapter = WorkerAdapter(workerList)
            }
    }

    data class Worker(
        val name: String = "",
        val email: String = "",
        val role: String = ""
    )

    class WorkerAdapter(private val workers: List<Worker>) : RecyclerView.Adapter<WorkerAdapter.ViewHolder>() {
        class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val name: TextView = view.findViewById(R.id.workerNameText)
            val email: TextView = view.findViewById(R.id.workerEmailText)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_worker, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val worker = workers[position]
            holder.name.text = worker.name
            holder.email.text = worker.email
        }

        override fun getItemCount() = workers.size
    }
}
