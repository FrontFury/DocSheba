package com.example.docsheba.data.repository

import com.example.docsheba.core.network.ApiService
import com.example.docsheba.data.model.AppointmentDto

class AppointmentRepository(private val api: ApiService) {
    suspend fun bookAppointment(payload: Map<String, Any>) = api.createAppointment(payload)
    suspend fun patientAppointments(patientId: String): List<AppointmentDto> =
        api.getPatientAppointments(patientId)
    suspend fun doctorAppointments(doctorId: String): List<AppointmentDto> =
        api.getDoctorAppointments(doctorId)
    suspend fun updateStatus(id: String, status: String) =
        api.updateAppointmentStatus(id, mapOf("status" to status))
}