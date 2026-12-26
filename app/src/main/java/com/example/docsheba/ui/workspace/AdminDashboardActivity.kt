package com.example.docsheba.ui.workspace

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.docsheba.core.network.RetrofitClient
import com.example.docsheba.core.session.SessionManager
import com.example.docsheba.data.repository.FirestoreRepository
import com.example.docsheba.databinding.ActivityAdminDashboardBinding
import com.example.docsheba.ui.adapters.UserAdapter
import com.example.docsheba.ui.auth.SignInActivity
import kotlinx.coroutines.launch

class AdminDashboardActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAdminDashboardBinding
    private val firestoreRepo = FirestoreRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val session = SessionManager(this)
        if (session.getRole() != "admin") {
            finish()
            return
        }

        binding.lvUsers.layoutManager = LinearLayoutManager(this)

        val api = RetrofitClient.getApi(this)
        lifecycleScope.launch {
            try {
                var users = try {
                    firestoreRepo.getAllUsers()
                } catch (_: Exception) {
                    emptyList()
                }

                if (users.isEmpty()) {
                    users = api.getUsers()
                }

                binding.lvUsers.adapter = UserAdapter(users) { user ->
                    val nextRole = if (user.role == "doctor") "patient" else "doctor"
                    lifecycleScope.launch {
                        try {
                            firestoreRepo.updateUserRole(user._id.orEmpty(), nextRole)
                        } catch (_: Exception) {}
                        try {
                            api.updateUserRole(user._id.orEmpty(), mapOf("role" to nextRole))
                        } catch (_: Exception) {}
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