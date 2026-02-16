package com.example.greenfix

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class RoleSelectionActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_role_selection)

        val student = findViewById<Button>(R.id.studentBtn)
        val admin = findViewById<Button>(R.id.adminBtn)
        val worker = findViewById<Button>(R.id.workerBtn)

        student.setOnClickListener {
            openLogin("Student")
        }

        admin.setOnClickListener {
            openLogin("Admin")
        }

        worker.setOnClickListener {
            openLogin("Worker")
        }
    }

    private fun openLogin(role : String){
        val i = Intent(this, LoginActivity::class.java)
        i.putExtra("ROLE", role)
        startActivity(i)
    }
}
