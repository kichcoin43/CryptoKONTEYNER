package com.crypto.container.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.crypto.container.R
import com.crypto.container.db.Note
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class NotesAdapter(
    private val onDelete: (Long) -> Unit,
    private val onClick: (Long) -> Unit
) : RecyclerView.Adapter<NotesAdapter.Holder>() {

    private val data = mutableListOf<Note>()
    private val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())

    class Holder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTitle: TextView = view.findViewById(R.id.tvNoteTitle)
        val tvText: TextView = view.findViewById(R.id.tvNoteText)
        val tvDate: TextView = view.findViewById(R.id.tvNoteDate)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_note, parent, false)
        return Holder(view)
    }

    override fun getItemCount(): Int = data.size

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val note = data[position]
        
        holder.tvTitle.text = note.title.ifEmpty { "Без названия" }
        holder.tvText.text = note.text
        holder.tvDate.text = dateFormat.format(Date(note.ts))
        
        holder.itemView.setOnClickListener {
            onClick(note.id)
        }
        
        holder.itemView.setOnLongClickListener {
            onDelete(note.id)
            Toast.makeText(holder.itemView.context, "Заметка удалена", Toast.LENGTH_SHORT).show()
            true
        }
    }

    fun submit(list: List<Note>) {
        data.clear()
        data.addAll(list)
        notifyDataSetChanged()
    }
}