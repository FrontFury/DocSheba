package com.example.docsheba.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.docsheba.databinding.ItemDepartmentChipBinding

class DepartmentAdapter(
    private val departments: List<String>,
    private val onDepartmentClick: (String) -> Unit
) : RecyclerView.Adapter<DepartmentAdapter.DepartmentViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DepartmentViewHolder {
        val binding = ItemDepartmentChipBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return DepartmentViewHolder(binding)
    }

    override fun onBindViewHolder(holder: DepartmentViewHolder, position: Int) {
        holder.bind(departments[position])
    }

    override fun getItemCount(): Int = departments.size

    inner class DepartmentViewHolder(private val binding: ItemDepartmentChipBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(department: String) {
            binding.tvDepartmentName.text = department
            binding.root.setOnClickListener { onDepartmentClick(department) }
        }
    }
}