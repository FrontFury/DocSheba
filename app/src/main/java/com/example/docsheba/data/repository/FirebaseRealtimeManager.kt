package com.example.docsheba.data.repository

import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class FirebaseRealtimeManager {
    private val db = FirebaseDatabase.getInstance()

    fun updateAppointmentStatus(appointmentId: String, status: String) {
        if (appointmentId.isBlank()) return
        db.getReference("appointmentStatus").child(appointmentId).setValue(status)
    }

    fun listenToAppointmentStatus(
        appointmentId: String,
        onStatusChanged: (String) -> Unit
    ): ValueEventListener {
        val ref = db.getReference("appointmentStatus").child(appointmentId)
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val status = snapshot.getValue(String::class.java).orEmpty()
                if (status.isNotBlank()) {
                    onStatusChanged(status)
                }
            }
            override fun onCancelled(error: DatabaseError) {}
        }
        ref.addValueEventListener(listener)
        return listener
    }

    fun removeStatusListener(appointmentId: String, listener: ValueEventListener) {
        if (appointmentId.isBlank()) return
        db.getReference("appointmentStatus").child(appointmentId).removeEventListener(listener)
    }

    fun updateChamberQueue(doctorId: String, currentToken: Int) {
        if (doctorId.isBlank()) return
        val map = mapOf(
            "currentToken" to currentToken,
            "updatedAt" to System.currentTimeMillis()
        )
        db.getReference("queues").child(doctorId).setValue(map)
    }

    fun sendInAppNotification(userId: String, title: String, message: String) {
        if (userId.isBlank()) return
        val ref = db.getReference("notifications").child(userId).push()
        val notif = mapOf(
            "id" to ref.key,
            "title" to title,
            "message" to message,
            "timestamp" to System.currentTimeMillis(),
            "read" to false
        )
        ref.setValue(notif)
    }
}