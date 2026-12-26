package com.example.docsheba.ui.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.docsheba.R
import com.example.docsheba.data.model.UserRoleDto
import com.example.docsheba.databinding.ItemAdminUserBinding

class AdminUserAdapter(
    private val users: List<UserRoleDto>,
    private val onUpdateRoleClick: (UserRoleDto, String) -> Unit
) : RecyclerView.Adapter<AdminUserAdapter.UserViewHolder>() {

    class UserViewHolder(val binding: ItemAdminUserBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val binding = ItemAdminUserBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return UserViewHolder(binding)
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        val user = users[position]
        val context = holder.itemView.context

        holder.binding.tvUserName.text = user.name?.takeIf { it.isNotBlank() } ?: user.email.substringBefore("@")
        holder.binding.tvUserEmail.text = user.email

        val currentRole = user.role.lowercase()
        holder.binding.tvUserRoleBadge.text = currentRole.replaceFirstChar { it.uppercase() }

        when (currentRole) {
            "admin" -> {
                holder.binding.tvUserRoleBadge.backgroundTintList = ContextCompat.getColorStateList(context, R.color.doc_status_pending_bg)
                holder.binding.tvUserRoleBadge.setTextColor(ContextCompat.getColor(context, R.color.doc_status_pending_text))
            }
            "doctor" -> {
                holder.binding.tvUserRoleBadge.backgroundTintList = ContextCompat.getColorStateList(context, R.color.doc_status_done_bg)
                holder.binding.tvUserRoleBadge.setTextColor(ContextCompat.getColor(context, R.color.doc_status_done_text))
            }
            else -> {
                holder.binding.tvUserRoleBadge.backgroundTintList = ContextCompat.getColorStateList(context, R.color.doc_badge_online_bg)
                holder.binding.tvUserRoleBadge.setTextColor(ContextCompat.getColor(context, R.color.doc_badge_online_text))
            }
        }

        val roles = arrayOf("Patient", "Doctor", "Admin")
        val spinnerAdapter = ArrayAdapter(context, android.R.layout.simple_spinner_item, roles).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        holder.binding.spRoleSelector.adapter = spinnerAdapter

        val selectionIndex = when (currentRole) {
            "doctor" -> 1
            "admin" -> 2
            else -> 0
        }
        holder.binding.spRoleSelector.setSelection(selectionIndex)

        var selectedNewRole = currentRole
        holder.binding.spRoleSelector.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, pos: Int, id: Long) {
                selectedNewRole = roles[pos].lowercase()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        holder.binding.btnUpdateRole.setOnClickListener {
            onUpdateRoleClick(user, selectedNewRole)
        }
    }

    override fun getItemCount(): Int = users.size
}