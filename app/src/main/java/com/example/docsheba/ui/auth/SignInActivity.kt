package com.example.docsheba.ui.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.docsheba.core.network.RetrofitClient
import com.example.docsheba.core.network.SignInEmailRequest
import com.example.docsheba.core.session.SessionManager
import com.example.docsheba.core.utils.RoleRouter
import com.example.docsheba.databinding.ActivitySignInBinding
import com.example.docsheba.ui.booking.BookAppointmentActivity
import kotlinx.coroutines.launch

class SignInActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySignInBinding
    private lateinit var session: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySignInBinding.inflate(layoutInflater)
        setContentView(binding.root)
        session = SessionManager(this)

        val callbackUrl = intent.getStringExtra("callbackUrl")

        binding.btnSignIn.setOnClickListener {
            val email = binding.etEmail.text?.toString()?.trim().orEmpty()
            val password = binding.etPassword.text?.toString().orEmpty()
            val selectedRole = when (binding.rgRole.checkedRadioButtonId) {
                binding.rbDoctor.id -> "doctor"
                binding.rbAdmin.id -> "admin"
                else -> "patient"
            }

            if (email.isBlank() || password.isBlank()) {
                Toast.makeText(this, "Email and password required", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            binding.btnSignIn.isEnabled = false

            lifecycleScope.launch {
                try {
                    val response = RetrofitClient.getApi(this@SignInActivity).signInEmail(
                        SignInEmailRequest(email = email, password = password)
                    )

                    val token = response.token
                    if (token.isNullOrBlank()) {
                        Toast.makeText(
                            this@SignInActivity,
                            "Sign in failed: No auth token received",
                            Toast.LENGTH_SHORT
                        ).show()
                        binding.btnSignIn.isEnabled = true
                        return@launch
                    }

                    val user = response.user
                    val userId = user?.id?.takeIf { it.isNotBlank() } ?: email
                    val userEmail = user?.email?.takeIf { it.isNotBlank() } ?: email
                    val userName = user?.name?.takeIf { it.isNotBlank() } ?: email.substringBefore("@")
                    val role = user?.role?.takeIf { it.isNotBlank() } ?: selectedRole

                    session.saveSession(
                        token = token,
                        userId = userId,
                        email = userEmail,
                        name = userName,
                        role = role
                    )

                    if (!callbackUrl.isNullOrBlank() && callbackUrl.startsWith("/book-appointment")) {
                        val doctorId = callbackUrl.substringAfter("doctor=", "")
                        startActivity(
                            Intent(this@SignInActivity, BookAppointmentActivity::class.java)
                                .putExtra("doctor_id", doctorId)
                        )
                    } else {
                        startActivity(RoleRouter.dashboardIntent(this@SignInActivity, role))
                    }
                    finish()
                } catch (e: Exception) {
                    Toast.makeText(
                        this@SignInActivity,
                        e.localizedMessage ?: "Sign in failed",
                        Toast.LENGTH_SHORT
                    ).show()
                    binding.btnSignIn.isEnabled = true
                }
            }
        }
    }
}
