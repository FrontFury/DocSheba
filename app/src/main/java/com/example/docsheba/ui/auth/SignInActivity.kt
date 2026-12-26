package com.example.docsheba.ui.auth

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.example.docsheba.R
import com.example.docsheba.core.network.RetrofitClient
import com.example.docsheba.core.network.SignInEmailRequest
import com.example.docsheba.core.session.SessionManager
import com.example.docsheba.core.utils.RoleRouter
import com.example.docsheba.data.repository.FirestoreRepository
import com.example.docsheba.databinding.ActivitySignInBinding
import com.example.docsheba.ui.booking.BookAppointmentActivity
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class SignInActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySignInBinding
    private lateinit var session: SessionManager
    private val firestoreRepo = FirestoreRepository()
    private val firebaseAuth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    private var selectedRole = "patient"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySignInBinding.inflate(layoutInflater)
        setContentView(binding.root)
        session = SessionManager(this)

        val callbackUrl = intent.getStringExtra("callbackUrl")
        if (!callbackUrl.isNullOrBlank()) {
            binding.cardCallbackBanner.visibility = View.VISIBLE
        } else {
            binding.cardCallbackBanner.visibility = View.GONE
        }

        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnLangToggle.setOnClickListener {
            val nextLang = if (session.getLanguage() == "bn") "en" else "bn"
            session.setLanguage(nextLang)
            recreate()
        }

        binding.btnThemeToggle.setOnClickListener {
            val currentNight = AppCompatDelegate.getDefaultNightMode() == AppCompatDelegate.MODE_NIGHT_YES
            AppCompatDelegate.setDefaultNightMode(
                if (currentNight) AppCompatDelegate.MODE_NIGHT_NO else AppCompatDelegate.MODE_NIGHT_YES
            )
        }

        setupRoleSegmentedControl()

        binding.btnSignIn.setOnClickListener {
            val email = binding.etEmail.text?.toString()?.trim().orEmpty()
            val password = binding.etPassword.text?.toString().orEmpty()

            if (email.isBlank() || password.isBlank()) {
                Toast.makeText(this, "Email and password required", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            binding.btnSignIn.isEnabled = false

            lifecycleScope.launch {
                try {
                    var uid: String? = null
                    var userEmail: String = email
                    var userName: String = email.substringBefore("@")

                    // 1. Firebase Auth Sign-In / Sign-Up
                    try {
                        val authResult = firebaseAuth.signInWithEmailAndPassword(email, password).await()
                        val firebaseUser = authResult.user
                        uid = firebaseUser?.uid
                        userEmail = firebaseUser?.email ?: email
                        userName = firebaseUser?.displayName ?: email.substringBefore("@")
                    } catch (_: Exception) {
                        // Sign-in failed; attempt registration
                        try {
                            val createResult = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
                            val newUser = createResult.user
                            uid = newUser?.uid
                            userEmail = newUser?.email ?: email
                            userName = newUser?.displayName ?: email.substringBefore("@")
                        } catch (_: Exception) {
                            // If Firebase Auth fails, fallback to server or show clean error
                        }
                    }

                    // 2. Fetch/Verify User Role in Firestore
                    var role = selectedRole
                    if (!uid.isNullOrBlank()) {
                        val firestoreRole = firestoreRepo.getUserRole(uid)
                        if (firestoreRole.isNullOrBlank()) {
                            firestoreRepo.saveUser(uid, userName, userEmail, selectedRole)
                        } else {
                            role = firestoreRole
                        }
                    }

                    // 3. Fallback / Sync with Backend API
                    var token = uid.orEmpty()
                    try {
                        val apiResponse = RetrofitClient.getApi(this@SignInActivity).signInEmail(
                            SignInEmailRequest(email = email, password = password)
                        )
                        if (!apiResponse.token.isNullOrBlank()) {
                            token = apiResponse.token
                            val user = apiResponse.user
                            if (!user?.id.isNullOrBlank()) uid = user?.id
                            if (!user?.role.isNullOrBlank()) role = user?.role.orEmpty()
                        }
                    } catch (_: Exception) {}

                    val finalUid = uid.takeIf { !it.isNullOrBlank() } ?: email
                    session.saveSession(
                        token = token.ifBlank { finalUid },
                        userId = finalUid,
                        email = userEmail,
                        name = userName,
                        role = role
                    )

                    Toast.makeText(this@SignInActivity, "Welcome, $userName", Toast.LENGTH_SHORT).show()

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
                        e.localizedMessage ?: "Authentication failed",
                        Toast.LENGTH_SHORT
                    ).show()
                    binding.btnSignIn.isEnabled = true
                }
            }
        }
    }

    private fun setupRoleSegmentedControl() {
        binding.btnRolePatient.setOnClickListener {
            selectedRole = "patient"
            updateRoleButtonsState()
        }
        binding.btnRoleDoctor.setOnClickListener {
            selectedRole = "doctor"
            updateRoleButtonsState()
        }
        binding.btnRoleAdmin.setOnClickListener {
            selectedRole = "admin"
            updateRoleButtonsState()
        }
        updateRoleButtonsState()
    }

    private fun updateRoleButtonsState() {
        val primaryColor = ContextCompat.getColor(this, R.color.doc_primary)
        val mutedTextColor = ContextCompat.getColor(this, R.color.doc_text_muted_light)

        val roles = listOf("patient", "doctor", "admin")
        val buttons = listOf(binding.btnRolePatient, binding.btnRoleDoctor, binding.btnRoleAdmin)

        roles.zip(buttons).forEach { (role, btn) ->
            if (role == selectedRole) {
                btn.backgroundTintList = ColorStateList.valueOf(primaryColor)
                btn.setTextColor(Color.WHITE)
            } else {
                btn.backgroundTintList = ColorStateList.valueOf(Color.TRANSPARENT)
                btn.setTextColor(mutedTextColor)
            }
        }
    }
}