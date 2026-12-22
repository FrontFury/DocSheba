package com.example.docsheba.core.utils

import android.content.Context
import android.content.Intent
import com.example.docsheba.ui.workspace.AdminDashboardActivity
import com.example.docsheba.ui.workspace.DoctorDashboardActivity
import com.example.docsheba.ui.workspace.PatientDashboardActivity

object RoleRouter {
    fun dashboardIntent(context: Context, role: String): Intent {
        val target = when (role.trim().lowercase()) {
            "admin" -> AdminDashboardActivity::class.java
            "doctor" -> DoctorDashboardActivity::class.java
            else -> PatientDashboardActivity::class.java
        }
        return Intent(context, target)
    }
}