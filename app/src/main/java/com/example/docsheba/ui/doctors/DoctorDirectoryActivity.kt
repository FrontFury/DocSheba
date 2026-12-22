package com.example.docsheba.ui.doctors

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.docsheba.R
import com.example.docsheba.core.network.RetrofitClient
import com.example.docsheba.core.session.SessionManager
import com.example.docsheba.core.utils.RoleRouter
import com.example.docsheba.data.model.DoctorDto
import com.example.docsheba.data.repository.DoctorRepository
import com.example.docsheba.databinding.ActivityDoctorDirectoryBinding
import com.example.docsheba.ui.adapters.DoctorAdapter
import com.example.docsheba.ui.auth.SignInActivity
import com.example.docsheba.ui.booking.BookAppointmentActivity
import com.example.docsheba.ui.home.MainActivity
import kotlinx.coroutines.launch

class DoctorDirectoryActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDoctorDirectoryBinding
    private var allDoctors: List<DoctorDto> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDoctorDirectoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val repo = DoctorRepository(RetrofitClient.getApi(this))
        val session = SessionManager(this)

        binding.lvDirectory.layoutManager = LinearLayoutManager(this)

        binding.btnAccount.setOnClickListener {
            if (session.isLoggedIn()) {
                startActivity(RoleRouter.dashboardIntent(this, session.getRole()))
            } else {
                startActivity(Intent(this, SignInActivity::class.java))
            }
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

        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterDoctors(s?.toString().orEmpty())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        binding.btnFilterAll.setOnClickListener { filterDoctors("") }
        binding.btnFilterToday.setOnClickListener { filterDoctors("today") }
        binding.btnFilterOnline.setOnClickListener { filterDoctors("online") }
        binding.btnFilterUnder1000.setOnClickListener { filterDoctors("1000") }

        binding.cardSpecialtyCardiology.setOnClickListener { filterDoctors("cardio") }
        binding.cardSpecialtyMedicine.setOnClickListener { filterDoctors("medicine") }
        binding.cardSpecialtyOrthopedics.setOnClickListener { filterDoctors("ortho") }
        binding.cardSpecialtyNeurology.setOnClickListener { filterDoctors("neuro") }

        binding.bottomNavigation.selectedItemId = R.id.nav_doctors
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                    true
                }
                R.id.nav_doctors -> true
                R.id.nav_dashboard -> {
                    if (session.isLoggedIn()) {
                        startActivity(RoleRouter.dashboardIntent(this, session.getRole()))
                    } else {
                        startActivity(Intent(this, SignInActivity::class.java))
                    }
                    true
                }
                else -> false
            }
        }

        lifecycleScope.launch {
            try {
                allDoctors = repo.fetchDoctors()
                showDoctors(allDoctors)
            } catch (_: Exception) {
                Toast.makeText(this@DoctorDirectoryActivity, "Unable to fetch doctors", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun filterDoctors(query: String) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) {
            showDoctors(allDoctors)
            return
        }

        val filtered = allDoctors.filter { doc ->
            doc.name.lowercase().contains(q) ||
            doc.resolvedDept.lowercase().contains(q) ||
            doc.hospital.orEmpty().lowercase().contains(q) ||
            (q == "1000" && (doc.chamberFee?.toIntOrNull() ?: 0) <= 1000)
        }
        showDoctors(if (filtered.isEmpty()) allDoctors else filtered)
    }

    private fun showDoctors(list: List<DoctorDto>) {
        val session = SessionManager(this)
        binding.lvDirectory.adapter = DoctorAdapter(list) { doc ->
            val bookingIntent = Intent(this@DoctorDirectoryActivity, BookAppointmentActivity::class.java)
                .putExtra("doctor_id", doc.resolvedId)
                .putExtra("doctor_name", doc.name)
                .putExtra("doctor_dept", doc.resolvedDept)
                .putExtra("chamber_fee", doc.chamberFee ?: "0")

            if (session.isLoggedIn()) {
                startActivity(bookingIntent)
            } else {
                startActivity(
                    Intent(this@DoctorDirectoryActivity, SignInActivity::class.java)
                        .putExtra("callbackUrl", "/book-appointment?doctor=${doc.resolvedId}")
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        val session = SessionManager(this)
        binding.btnAccount.text = if (session.isLoggedIn()) {
            getString(R.string.dashboard)
        } else {
            getString(R.string.login)
        }
        binding.btnLangToggle.text = if (session.getLanguage() == "bn") "EN" else "EN / বাং"
        binding.bottomNavigation.selectedItemId = R.id.nav_doctors
    }
}