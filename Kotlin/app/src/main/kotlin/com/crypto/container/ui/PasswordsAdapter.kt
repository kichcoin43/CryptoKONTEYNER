package com.crypto.container.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.crypto.container.R
import com.crypto.container.db.Password

class PasswordsAdapter(
    private val onDelete: (Long) -> Unit,
    private val onClick: (Long) -> Unit,
    private val onCopyPassword: (String) -> Unit,
    private val onCopyUsername: (String) -> Unit
) : RecyclerView.Adapter<PasswordsAdapter.Holder>() {

    private val data = mutableListOf<Password>()

    class Holder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTitle: TextView = view.findViewById(R.id.tvPasswordTitle)
        val tvUsername: TextView = view.findViewById(R.id.tvUsername)
        val tvPassword: TextView = view.findViewById(R.id.tvPassword)
        val btnCopyPassword: ImageButton = view.findViewById(R.id.btnCopyPassword)
        val btnCopyUsername: ImageButton = view.findViewById(R.id.btnCopyUsername)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_password, parent, false)
        return Holder(view)
    }

    override fun getItemCount(): Int = data.size

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val password = data[position]
        
        holder.tvTitle.text = password.title
        holder.tvUsername.text = password.username
        holder.tvPassword.text = "•".repeat(password.password.length)
        
        holder.itemView.setOnClickListener {
            onClick(password.id)
        }
        
        holder.itemView.setOnLongClickListener {
            onDelete(password.id)
            true
        }
        
        holder.btnCopyPassword.setOnClickListener {
            onCopyPassword(password.password)
        }
        
        holder.btnCopyUsername.setOnClickListener {
            onCopyUsername(password.username)
        }
    }

    fun submit(list: List<Password>) {
        data.clear()
        data.addAll(list)
        notifyDataSetChanged()
    }
}

