package com.example.docsheba.data.repository

import com.example.docsheba.data.model.AppointmentDto
import com.example.docsheba.data.model.PrescriptionDto
import com.example.docsheba.data.model.UserRoleDto
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class FirestoreRepository {
    private val db = FirebaseFirestore.getInstance()

    suspend fun saveUser(uid: String, name: String, email: String, role: String) {
        val userMap = mapOf(
            "uid" to uid,
            "name" to name,
            "email" to email,
            "role" to role.trim().lowercase(),
            "createdAt" to System.currentTimeMillis()
        )
        db.collection("users").document(uid).set(userMap).await()
    }

    suspend fun getUserRole(uid: String): String? {
        val snapshot = db.collection("users").document(uid).get().await()
        return snapshot.getString("role")
    }

    suspend fun getUser(uid: String): UserRoleDto? {
        val snapshot = db.collection("users").document(uid).get().await()
        if (!snapshot.exists()) return null
        return UserRoleDto(
            _id = snapshot.id,
            name = snapshot.getString("name"),
            email = snapshot.getString("email").orEmpty(),
            role = snapshot.getString("role") ?: "patient"
        )
    }

    suspend fun getAllUsers(): List<UserRoleDto> {
        val snapshot = db.collection("users").get().await()
        return snapshot.documents.map { doc ->
            UserRoleDto(
                _id = doc.id,
                name = doc.getString("name"),
                email = doc.getString("email").orEmpty(),
                role = doc.getString("role") ?: "patient"
            )
        }
    }

    suspend fun updateUserRole(uid: String, role: String) {
        db.collection("users").document(uid).update("role", role.trim().lowercase()).await()
    }

    suspend fun bookAppointment(payload: Map<String, Any>): String {
        val ref = db.collection("appointments").document()
        val docData = payload.toMutableMap()
        docData["_id"] = ref.id
        docData["status"] = payload["status"] ?: "pending"
        docData["createdAt"] = System.currentTimeMillis()
        ref.set(docData).await()
        return ref.id
    }

    suspend fun getPatientAppointments(patientId: String): List<AppointmentDto> {
        val snapshot = db.collection("appointments")
            .whereEqualTo("patientId", patientId)
            .get().await()
        return snapshot.documents.map { doc ->
            AppointmentDto(
                _id = doc.id,
                patientId = doc.getString("patientId").orEmpty(),
                doctorId = doc.getString("doctorId").orEmpty(),
                patientName = doc.getString("patientName"),
                doctorName = doc.getString("doctorName"),
                date = doc.getString("date").orEmpty(),
                timeSlot = doc.getString("timeSlot").orEmpty(),
                consultationType = doc.getString("consultationType") ?: "In-Person",
                symptoms = doc.getString("symptoms"),
                status = doc.getString("status") ?: "pending"
            )
        }
    }

    suspend fun getDoctorAppointments(doctorId: String): List<AppointmentDto> {
        val snapshot = db.collection("appointments")
            .whereEqualTo("doctorId", doctorId)
            .get().await()
        return snapshot.documents.map { doc ->
            AppointmentDto(
                _id = doc.id,
                patientId = doc.getString("patientId").orEmpty(),
                doctorId = doc.getString("doctorId").orEmpty(),
                patientName = doc.getString("patientName"),
                doctorName = doc.getString("doctorName"),
                date = doc.getString("date").orEmpty(),
                timeSlot = doc.getString("timeSlot").orEmpty(),
                consultationType = doc.getString("consultationType") ?: "In-Person",
                symptoms = doc.getString("symptoms"),
                status = doc.getString("status") ?: "pending"
            )
        }
    }

    suspend fun updateAppointmentStatus(id: String, status: String) {
        db.collection("appointments").document(id).update("status", status).await()
    }

    suspend fun savePrescription(dto: PrescriptionDto): String {
        val ref = db.collection("prescriptions").document()
        val rxMap = mapOf(
            "_id" to ref.id,
            "appointmentId" to dto.appointmentId,
            "patientId" to dto.patientId,
            "doctorId" to dto.doctorId,
            "doctorName" to dto.doctorName,
            "medicines" to dto.medicines,
            "instructions" to dto.instructions,
            "followUpNote" to dto.followUpNote,
            "createdAt" to System.currentTimeMillis()
        )
        ref.set(rxMap).await()
        return ref.id
    }

    suspend fun getPatientPrescriptions(patientId: String): List<PrescriptionDto> {
        val snapshot = db.collection("prescriptions")
            .whereEqualTo("patientId", patientId)
            .get().await()
        return snapshot.documents.map { doc ->
            @Suppress("UNCHECKED_CAST")
            val meds = doc.get("medicines") as? List<String> ?: emptyList()
            PrescriptionDto(
                _id = doc.id,
                appointmentId = doc.getString("appointmentId").orEmpty(),
                patientId = doc.getString("patientId").orEmpty(),
                doctorId = doc.getString("doctorId").orEmpty(),
                doctorName = doc.getString("doctorName").orEmpty(),
                medicines = meds,
                instructions = doc.getString("instructions").orEmpty(),
                followUpNote = doc.getString("followUpNote"),
                createdAt = doc.get("createdAt")?.toString()
            )
        }
    }
}