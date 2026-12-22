package com.example.docsheba.ui.workspace

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.docsheba.core.network.RetrofitClient
import com.example.docsheba.core.session.SessionManager
import com.example.docsheba.databinding.ActivityAdminDashboardBinding
import com.example.docsheba.ui.auth.SignInActivity
import kotlinx.coroutines.launch

class AdminDashboardActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAdminDashboardBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val session = SessionManager(this)
        if (session.getRole() != "admin") {
            finish()
            return
        }

        val api = RetrofitClient.getApi(this)
        lifecycleScope.launch {
            try {
                val users = api.getUsers()
                binding.lvUsers.adapter = ArrayAdapter(
                    this@AdminDashboardActivity,
                    android.R.layout.simple_list_item_1,
                    users.map { "${it.email} (${it.role})" }
                )
                binding.lvUsers.setOnItemClickListener { _, _, pos, _ ->
                    val user = users[pos]
                    val nextRole = if (user.role == "doctor") "patient" else "doctor"
                    lifecycleScope.launch {
                        api.updateUserRole(user._id.orEmpty(), mapOf("role" to nextRole))
                        Toast.makeText(this@AdminDashboardActivity, "Role -> $nextRole", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (_: Exception) {
                Toast.makeText(this@AdminDashboardActivity, "Failed to load users", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnLogout.setOnClickListener {
            session.clearSession()
            startActivity(Intent(this, SignInActivity::class.java))
            finishAffinity()
        }
    }
}