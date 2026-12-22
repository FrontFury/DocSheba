package com.example.docsheba.ui.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.docsheba.R
import com.example.docsheba.data.model.AppointmentDto
import com.example.docsheba.databinding.ItemAppointmentCardBinding

class AppointmentAdapter(
    private val appointments: List<AppointmentDto>,
    private val isDoctorView: Boolean = false,
    private val onItemClick: ((AppointmentDto) -> Unit)? = null
) : RecyclerView.Adapter<AppointmentAdapter.AppointmentViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AppointmentViewHolder {
        val binding = ItemAppointmentCardBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return AppointmentViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AppointmentViewHolder, position: Int) {
        holder.bind(appointments[position])
    }

    override fun getItemCount(): Int = appointments.size

    inner class AppointmentViewHolder(private val binding: ItemAppointmentCardBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(appointment: AppointmentDto) {
            val context = binding.root.context
            
            val displayName = if (isDoctorView) {
                appointment.patientName ?: appointment.patientId
            } else {
                appointment.doctorName ?: appointment.doctorId
            }
            binding.tvTitle.text = displayName.ifBlank { "Appointment" }

            val time = appointment.timeSlot.ifBlank { "" }
            binding.tvDateTime.text = if (time.isNotBlank()) "${appointment.date} • $time" else appointment.date

            val type = appointment.consultationType.ifBlank { "In-Person" }
            binding.tvType.text = type
            if (type.equals("Online", ignoreCase = true)) {
                binding.tvType.setBackgroundResource(R.drawable.bg_badge_online)
                binding.tvType.setTextColor(ContextCompat.getColor(context, R.color.doc_badge_online_text))
            } else {
                binding.tvType.setBackgroundResource(R.drawable.bg_badge_inperson)
                binding.tvType.setTextColor(ContextCompat.getColor(context, R.color.doc_badge_inperson_text))
            }

            val status = appointment.status.ifBlank { "pending" }
            binding.tvStatus.text = status.uppercase()
            if (status.equals("done", ignoreCase = true) || status.equals("completed", ignoreCase = true)) {
                binding.tvStatus.setBackgroundResource(R.drawable.bg_badge_done)
                binding.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.doc_status_done_text))
            } else {
                binding.tvStatus.setBackgroundResource(R.drawable.bg_badge_pending)
                binding.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.doc_status_pending_text))
            }

            if (!appointment.symptoms.isNullOrBlank()) {
                binding.tvSymptoms.visibility = View.VISIBLE
                binding.tvSymptoms.text = "Symptoms: ${appointment.symptoms}"
            } else {
                binding.tvSymptoms.visibility = View.GONE
            }

            binding.root.setOnClickListener {
                onItemClick?.invoke(appointment)
            }
        }
    }
}