package com.example.docsheba.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.docsheba.databinding.ItemMedicineEntryBinding

data class MedicineItem(
    val name: String,
    val schedule: String,
    val instructions: String
)

class MedicineAdapter(
    private val medicines: List<MedicineItem>
) : RecyclerView.Adapter<MedicineAdapter.MedicineViewHolder>() {

    class MedicineViewHolder(val binding: ItemMedicineEntryBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MedicineViewHolder {
        val binding = ItemMedicineEntryBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return MedicineViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MedicineViewHolder, position: Int) {
        val item = medicines[position]
        holder.binding.tvMedicineName.text = "${position + 1}. ${item.name}"
        holder.binding.tvMedicineSchedule.text = item.schedule.ifBlank { "1+0+1" }
        holder.binding.tvMedicineInstructions.text = item.instructions.ifBlank { "After meal • 5 days" }
    }

    override fun getItemCount(): Int = medicines.size
}