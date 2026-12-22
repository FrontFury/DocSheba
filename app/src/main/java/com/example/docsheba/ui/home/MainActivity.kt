package com.example.docsheba.ui.home

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.example.docsheba.R
import com.example.docsheba.core.session.SessionManager
import com.example.docsheba.core.utils.RoleRouter
import com.example.docsheba.databinding.ActivityMainBinding
import com.example.docsheba.ui.auth.SignInActivity
import com.example.docsheba.ui.doctors.DoctorDirectoryActivity

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var session: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        session = SessionManager(this)

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.symptomContainer, SymptomSelectorFragment())
                .commit()
        }

        binding.btnDoctors.setOnClickListener {
            startActivity(Intent(this, DoctorDirectoryActivity::class.java))
        }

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

        binding.bottomNavigation.selectedItemId = R.id.nav_home
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> true
                R.id.nav_doctors -> {
                    startActivity(Intent(this, DoctorDirectoryActivity::class.java))
                    true
                }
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
    }

    override fun onResume() {
        super.onResume()
        binding.btnAccount.text = if (session.isLoggedIn()) {
            getString(R.string.dashboard)
        } else {
            getString(R.string.login)
        }
        binding.btnLangToggle.text = if (session.getLanguage() == "bn") "EN" else "EN / বাং"
        binding.bottomNavigation.selectedItemId = R.id.nav_home
    }
}