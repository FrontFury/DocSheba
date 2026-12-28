package com.example.docsheba.ui.auth

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.util.Patterns
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.example.docsheba.R
import com.example.docsheba.core.network.RetrofitClient
import com.example.docsheba.core.session.SessionManager
import com.example.docsheba.data.repository.FirestoreRepository
import com.example.docsheba.databinding.ActivitySignUpBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.userProfileChangeRequest
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class SignUpActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySignUpBinding
    private lateinit var session: SessionManager
    private val firestoreRepo = FirestoreRepository()
    private val firebaseAuth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    private var selectedRole = "patient"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySignUpBinding.inflate(layoutInflater)
        setContentView(binding.root)
        session = SessionManager(this)

        val callbackUrl = intent.getStringExtra("callbackUrl")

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

        binding.tvSignInLink.setOnClickListener {
            finish()
        }

        setupRoleSegmentedControl()

        binding.btnSignUp.setOnClickListener {
            val fullName = binding.etFullName.text?.toString()?.trim().orEmpty()
            val email = binding.etEmail.text?.toString()?.trim().orEmpty()
            val password = binding.etPassword.text?.toString().orEmpty()
            val confirmPassword = binding.etConfirmPassword.text?.toString().orEmpty()

            if (fullName.isBlank()) {
                Toast.makeText(this, getString(R.string.full_name_required), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (email.isBlank() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Toast.makeText(this, getString(R.string.invalid_email), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password.length < 6) {
                Toast.makeText(this, getString(R.string.password_too_short), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password != confirmPassword) {
                Toast.makeText(this, getString(R.string.passwords_do_not_match), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            binding.btnSignUp.isEnabled = false

            lifecycleScope.launch {
                try {
                    // 1. Create account in Firebase Auth
                    val authResult = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
                    val firebaseUser = authResult.user

                    if (firebaseUser != null) {
                        try {
                            val profileUpdates = userProfileChangeRequest {
                                displayName = fullName
                            }
                            firebaseUser.updateProfile(profileUpdates).await()
                        } catch (_: Exception) {}

                        // 2. Write user profile & role document to Firestore (users/{uid})
                        firestoreRepo.saveUser(
                            uid = firebaseUser.uid,
                            name = fullName,
                            email = email,
                            role = selectedRole
                        )

                        // 3. Sync with backend API (POST /user) if enabled
                        try {
                            RetrofitClient.getApi(this@SignUpActivity).createUser(
                                mapOf(
                                    "id" to firebaseUser.uid,
                                    "email" to email,
                                    "name" to fullName,
                                    "role" to selectedRole
                                )
                            )
                        } catch (_: Exception) {}
                    }

                    // 4. Sign out so user is not auto-logged in
                    firebaseAuth.signOut()

                    Toast.makeText(
                        this@SignUpActivity,
                        getString(R.string.account_created_success),
                        Toast.LENGTH_LONG
                    ).show()

                    // 5. Navigate to SignInActivity with pre-filled registered email & callbackUrl
                    val intent = Intent(this@SignUpActivity, SignInActivity::class.java).apply {
                        putExtra("registered_email", email)
                        if (!callbackUrl.isNullOrBlank()) {
                            putExtra("callbackUrl", callbackUrl)
                        }
                        flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    }
                    startActivity(intent)
                    finish()
                } catch (e: Exception) {
                    Toast.makeText(
                        this@SignUpActivity,
                        e.localizedMessage ?: getString(R.string.sign_up_failed),
                        Toast.LENGTH_SHORT
                    ).show()
                    binding.btnSignUp.isEnabled = true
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