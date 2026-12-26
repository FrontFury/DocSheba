package com.example.docsheba.data.repository

import com.example.docsheba.core.network.ApiService
import com.example.docsheba.data.model.AppointmentDto

class AppointmentRepository(private val api: ApiService) {
    private val firestoreRepo = FirestoreRepository()
    private val realtimeManager = FirebaseRealtimeManager()

    suspend fun bookAppointment(payload: Map<String, Any>): Map<String, Any> {
        val apptId = try {
            val id = firestoreRepo.bookAppointment(payload)
            realtimeManager.updateAppointmentStatus(id, payload["status"]?.toString() ?: "pending")
            id
        } catch (_: Exception) {
            ""
        }

        return try {
            api.createAppointment(payload)
        } catch (_: Exception) {
            mapOf("id" to apptId, "status" to "booked")
        }
    }

    suspend fun patientAppointments(patientId: String): List<AppointmentDto> {
        val firestoreList = try {
            firestoreRepo.getPatientAppointments(patientId)
        } catch (_: Exception) {
            emptyList()
        }

        if (firestoreList.isNotEmpty()) return firestoreList

        return try {
            api.getPatientAppointments(patientId)
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun doctorAppointments(doctorId: String): List<AppointmentDto> {
        val firestoreList = try {
            firestoreRepo.getDoctorAppointments(doctorId)
        } catch (_: Exception) {
            emptyList()
        }

        if (firestoreList.isNotEmpty()) return firestoreList

        return try {
            api.getDoctorAppointments(doctorId)
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun updateStatus(id: String, status: String) {
        try {
            firestoreRepo.updateAppointmentStatus(id, status)
            realtimeManager.updateAppointmentStatus(id, status)
        } catch (_: Exception) {}

        try {
            api.updateAppointmentStatus(id, mapOf("status" to status))
        } catch (_: Exception) {}
    }
}