package com.example.healthbee.ui.notes

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.healthbee.data.Note
import com.example.healthbee.databinding.ItemNoteBinding
import java.text.SimpleDateFormat
import java.util.*

// Add a lambda function to the constructor to handle clicks
class NotesAdapter(private val onItemClicked: (Note) -> Unit) : ListAdapter<Note, NotesAdapter.NoteViewHolder>(NoteDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val binding = ItemNoteBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return NoteViewHolder(binding)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        val currentNote = getItem(position)
        // Pass the current note to the click listener
        holder.itemView.setOnClickListener {
            onItemClicked(currentNote)
        }
        holder.bind(currentNote)
    }

    inner class NoteViewHolder(private val binding: ItemNoteBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(note: Note) {
            binding.textViewNoteTitle.text = note.title
            binding.textViewNoteContent.text = note.content
            binding.textViewNoteDate.text = SimpleDateFormat("MMM d, yyyy, h:mm a", Locale.getDefault()).format(Date(note.timestamp))
        }
    }

    class NoteDiffCallback : DiffUtil.ItemCallback<Note>() {
        override fun areItemsTheSame(oldItem: Note, newItem: Note): Boolean = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Note, newItem: Note): Boolean = oldItem == newItem
    }
}