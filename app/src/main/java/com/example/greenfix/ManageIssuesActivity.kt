package com.example.greenfix

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore

class ManageIssuesActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private val db = FirebaseFirestore.getInstance()
    private val issuesList = mutableListOf<IssueItem>()
    private lateinit var adapter: IssuesAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_manage_issues)

        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }

        recyclerView = findViewById(R.id.issuesRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)
        
        adapter = IssuesAdapter(issuesList) { issueId ->
            resolveIssue(issueId)
        }
        recyclerView.adapter = adapter

        fetchIssues()
    }

    private fun fetchIssues() {
        // Using a listener that explicitly clears and repopulates to avoid "ghost" issues
        db.collection("issues")
            .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .addSnapshotListener { value, error ->
                if (error != null) {
                    Toast.makeText(this, "Error fetching: ${error.message}", Toast.LENGTH_SHORT).show()
                    return@addSnapshotListener
                }
                
                issuesList.clear()
                if (value != null && !value.isEmpty) {
                    for (doc in value.documents) {
                        val issue = doc.toObject(IssueItem::class.java)?.copy(id = doc.id)
                        if (issue != null) {
                            issuesList.add(issue)
                        }
                    }
                }
                adapter.notifyDataSetChanged()
            }
    }

    private fun resolveIssue(id: String) {
        db.collection("issues").document(id)
            .update("status", "Completed")
            .addOnSuccessListener {
                Toast.makeText(this, "Issue marked as resolved", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to update: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }

    data class IssueItem(
        val id: String = "",
        val title: String = "",
        val description: String = "",
        val studentEmail: String = "",
        val status: String = "Pending",
        val timestamp: Long = 0,
        val issueImageUrl: String? = null
    )

    class IssuesAdapter(
        private val issues: List<IssueItem>,
        private val onResolveClick: (String) -> Unit
    ) : RecyclerView.Adapter<IssuesAdapter.ViewHolder>() {

        class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val title: TextView = view.findViewById(R.id.issueTitleText)
            val desc: TextView = view.findViewById(R.id.issueDescText)
            val status: TextView = view.findViewById(R.id.issueStatusText)
            val student: TextView = view.findViewById(R.id.issueStudentText)
            val resolveBtn: Button = view.findViewById(R.id.resolveIssueBtn)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_issue, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val issue = issues[position]
            holder.title.text = issue.title
            holder.desc.text = issue.description
            holder.status.text = issue.status
            holder.student.text = "By: ${issue.studentEmail}"

            if (issue.status == "Completed") {
                holder.resolveBtn.visibility = View.GONE
                holder.status.setTextColor(android.graphics.Color.GREEN)
                holder.status.setBackgroundColor(android.graphics.Color.parseColor("#3300FF00"))
            } else {
                holder.resolveBtn.visibility = View.VISIBLE
                holder.status.setTextColor(android.graphics.Color.parseColor("#FFB300"))
                holder.status.setBackgroundColor(android.graphics.Color.parseColor("#33FFB300"))
                holder.resolveBtn.setOnClickListener { onResolveClick(issue.id) }
            }
        }

        override fun getItemCount() = issues.size
    }
}
