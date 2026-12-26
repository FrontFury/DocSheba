package com.example.docsheba.ui.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.docsheba.R
import com.example.docsheba.data.model.AppointmentDto
import com.example.docsheba.databinding.ItemPatientQueueBinding

class PatientQueueAdapter(
    private val appointments: List<AppointmentDto>,
    private val onMarkDoneClick: (AppointmentDto) -> Unit,
    private val onHoldClick: (AppointmentDto) -> Unit,
    private val onNoShowClick: (AppointmentDto) -> Unit,
    private val onCallNextClick: (AppointmentDto) -> Unit
) : RecyclerView.Adapter<PatientQueueAdapter.QueueViewHolder>() {

    class QueueViewHolder(val binding: ItemPatientQueueBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): QueueViewHolder {
        val binding = ItemPatientQueueBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return QueueViewHolder(binding)
    }

    override fun onBindViewHolder(holder: QueueViewHolder, position: Int) {
        val item = appointments[position]
        val context = holder.itemView.context
        val tokenNumber = String.format("#%02d", position + 1)
        val patientName = item.patientName ?: "Patient"

        holder.binding.tvPatientTitle.text = "$tokenNumber $patientName"
        val timeSlot = item.timeSlot.ifBlank { "04:30 PM" }
        val mode = item.consultationType.ifBlank { "In-Person" }
        holder.binding.tvPatientDetails.text = "F, 29 yrs • $mode • $timeSlot"

        val isFirstActive = (position == 0 && item.status != "done")

        if (isFirstActive) {
            holder.binding.tvQueueStatusBadge.text = "In Chamber"
            holder.binding.tvQueueStatusBadge.backgroundTintList = ContextCompat.getColorStateList(context, R.color.doc_status_done_bg)
            holder.binding.tvQueueStatusBadge.setTextColor(ContextCompat.getColor(context, R.color.doc_status_done_text))
            holder.binding.layoutActiveActions.visibility = View.VISIBLE
            holder.binding.layoutWaitingActions.visibility = View.GONE
        } else {
            holder.binding.tvQueueStatusBadge.text = if (item.status == "done") "Done" else "Waiting"
            holder.binding.tvQueueStatusBadge.backgroundTintList = ContextCompat.getColorStateList(context, R.color.doc_status_pending_bg)
            holder.binding.tvQueueStatusBadge.setTextColor(ContextCompat.getColor(context, R.color.doc_status_pending_text))
            holder.binding.layoutActiveActions.visibility = View.GONE
            holder.binding.layoutWaitingActions.visibility = View.VISIBLE
        }

        val symptoms = item.symptoms?.takeIf { it.isNotBlank() } ?: "Mild chest tightness and shortness of breath."
        holder.binding.tvSymptomsText.text = "Symptoms: $symptoms"

        holder.binding.btnMarkDone.setOnClickListener { onMarkDoneClick(item) }
        holder.binding.btnHold.setOnClickListener { onHoldClick(item) }
        holder.binding.btnNoShow.setOnClickListener { onNoShowClick(item) }
        holder.binding.btnCallNext.setOnClickListener { onCallNextClick(item) }
    }

    override fun getItemCount(): Int = appointments.size
}