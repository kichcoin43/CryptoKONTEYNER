package com.crypto.container.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.crypto.container.db.Note
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class NotesAdapter(
    private val onDelete: (Long) -> Unit
) : RecyclerView.Adapter<NotesAdapter.Holder>() {

    private val data = mutableListOf<Note>()
    private val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())

    class Holder(view: View) : RecyclerView.ViewHolder(view) {
        val tvText: TextView = view.findViewById(android.R.id.text1)
        val tvDate: TextView = view.findViewById(android.R.id.text2)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val view = LayoutInflater.from(parent.context)
            .inflate(android.R.layout.two_line_list_item, parent, false)
        return Holder(view)
    }

    override fun getItemCount(): Int = data.size

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val note = data[position]
        
        holder.tvText.text = note.text
        holder.tvDate.text = dateFormat.format(Date(note.ts))
        
        holder.itemView.setOnLongClickListener {
            onDelete(note.id)
            true
        }
    }

    fun submit(list: List<Note>) {
        data.clear()
        data.addAll(list)
        notifyDataSetChanged()
    }
}