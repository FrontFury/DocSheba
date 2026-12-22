package com.example.docsheba.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.docsheba.data.model.PrescriptionDto
import com.example.docsheba.databinding.ItemPrescriptionCardBinding

class PrescriptionAdapter(
    private val prescriptions: List<PrescriptionDto>,
    private val onItemClick: (PrescriptionDto) -> Unit
) : RecyclerView.Adapter<PrescriptionAdapter.PrescriptionViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PrescriptionViewHolder {
        val binding = ItemPrescriptionCardBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return PrescriptionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PrescriptionViewHolder, position: Int) {
        holder.bind(prescriptions[position])
    }

    override fun getItemCount(): Int = prescriptions.size

    inner class PrescriptionViewHolder(private val binding: ItemPrescriptionCardBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(prescription: PrescriptionDto) {
            binding.tvDoctorName.text = prescription.doctorName.ifBlank { "Rx Prescription" }
            val count = prescription.medicines.size
            binding.tvMedsCount.text = "$count medicines prescribed"

            binding.root.setOnClickListener {
                onItemClick(prescription)
            }
        }
    }
}