package com.crypto.container.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class FileListAdapter(
    private val onClick: (String) -> Unit,
    private val onFolderClick: (String) -> Unit,
    private val onLongClick: (String) -> Unit
) : RecyclerView.Adapter<FileListAdapter.FileVH>() {

    private val data = mutableListOf<String>()

    class FileVH(
        val tv: TextView,
        private val onClick: (String) -> Unit,
        private val onFolderClick: (String) -> Unit,
        private val onLongClick: (String) -> Unit
    ) : RecyclerView.ViewHolder(tv) {
        
        fun bind(name: String) {
            tv.text = if (name.endsWith("/")) {
                "📁 $name"
            } else {
                "📄 $name"
            }

            tv.setOnClickListener {
                if (name.endsWith("/")) {
                    onFolderClick(name)
                } else {
                    onClick(name)
                }
            }

            tv.setOnLongClickListener {
                onLongClick(name)
                true
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FileVH {
        val tv = LayoutInflater.from(parent.context)
            .inflate(android.R.layout.simple_list_item_1, parent, false) as TextView
        
        tv.textSize = 16f
        tv.setPadding(32, 24, 32, 24)
        
        return FileVH(tv, onClick, onFolderClick, onLongClick)
    }

    override fun getItemCount(): Int = data.size

    override fun onBindViewHolder(holder: FileVH, position: Int) {
        holder.bind(data[position])
    }

    fun submit(list: List<String>) {
        data.clear()
        data.addAll(list)
        notifyDataSetChanged()
    }
}