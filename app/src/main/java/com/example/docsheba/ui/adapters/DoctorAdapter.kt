package com.example.docsheba.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.docsheba.data.model.DoctorDto
import com.example.docsheba.databinding.ItemDoctorCardBinding

class DoctorAdapter(
    private var doctors: List<DoctorDto>,
    private val onDoctorClick: (DoctorDto) -> Unit
) : RecyclerView.Adapter<DoctorAdapter.DoctorViewHolder>() {

    fun updateData(newDoctors: List<DoctorDto>) {
        doctors = newDoctors
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DoctorViewHolder {
        val binding = ItemDoctorCardBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return DoctorViewHolder(binding)
    }

    override fun onBindViewHolder(holder: DoctorViewHolder, position: Int) {
        holder.bind(doctors[position])
    }

    override fun getItemCount(): Int = doctors.size

    inner class DoctorViewHolder(private val binding: ItemDoctorCardBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(doctor: DoctorDto) {
            binding.tvDoctorName.text = doctor.name.ifBlank { "Doctor" }
            binding.tvDoctorDept.text = doctor.resolvedDept.ifBlank { "General Medicine" }
            binding.tvDoctorFee.text = "৳${doctor.chamberFee ?: "N/A"}"
            binding.tvDoctorRating.text = if (doctor.rating != null) "★ ${doctor.rating}" else "★ 4.8"

            val clickListener = { onDoctorClick(doctor) }
            binding.root.setOnClickListener { clickListener() }
            binding.btnBookDoctor.setOnClickListener { clickListener() }
        }
    }
}