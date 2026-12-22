package com.example.docsheba.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.docsheba.R
import com.example.docsheba.data.model.UserRoleDto
import com.example.docsheba.databinding.ItemUserCardBinding

class UserAdapter(
    private val users: List<UserRoleDto>,
    private val onUserClick: (UserRoleDto) -> Unit
) : RecyclerView.Adapter<UserAdapter.UserViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val binding = ItemUserCardBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return UserViewHolder(binding)
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        holder.bind(users[position])
    }

    override fun getItemCount(): Int = users.size

    inner class UserViewHolder(private val binding: ItemUserCardBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(user: UserRoleDto) {
            val context = binding.root.context
            binding.tvEmail.text = user.email
            val role = user.role.lowercase()
            binding.tvRole.text = role.uppercase()

            if (role == "doctor") {
                binding.tvRole.setBackgroundResource(R.drawable.bg_badge_inperson)
                binding.tvRole.setTextColor(ContextCompat.getColor(context, R.color.doc_badge_inperson_text))
            } else {
                binding.tvRole.setBackgroundResource(R.drawable.bg_badge_online)
                binding.tvRole.setTextColor(ContextCompat.getColor(context, R.color.doc_badge_online_text))
            }

            val nextRole = if (role == "doctor") "patient" else "doctor"
            binding.btnToggleRole.text = "Set to $nextRole"

            val clickListener = { onUserClick(user) }
            binding.root.setOnClickListener { clickListener() }
            binding.btnToggleRole.setOnClickListener { clickListener() }
        }
    }
}