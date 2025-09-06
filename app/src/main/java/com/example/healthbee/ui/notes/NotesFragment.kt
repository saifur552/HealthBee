package com.example.healthbee.ui.notes

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import com.example.healthbee.R
import com.example.healthbee.data.Note
import com.example.healthbee.databinding.FragmentNotesBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar

class NotesFragment : Fragment() {

    private var _binding: FragmentNotesBinding? = null
    private val binding get() = _binding!!

    private val notesViewModel: NotesViewModel by viewModels()

    // Initialize the adapter here, passing the click handler lambda
    private val adapter = NotesAdapter { note ->
        showNoteDetailDialog(note)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNotesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupObservers()
        setupClickListeners()
        setupSwipeToDelete() // New function call
    }

    private fun setupRecyclerView() {
        binding.notesRecyclerView.adapter = adapter
    }

    private fun setupObservers() {
        notesViewModel.allNotes.observe(viewLifecycleOwner) { notes ->
            adapter.submitList(notes)
        }
    }

    private fun setupClickListeners() {
        binding.fabAddNote.setOnClickListener {
            showAddNoteDialog()
        }
    }

    // This function shows the full note in a dialog
    private fun showNoteDetailDialog(note: Note) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(note.title)
            .setMessage(note.content)
            .setPositiveButton("Close", null)
            .show()
    }

    private fun showAddNoteDialog() {
        val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_add_note, null)
        val titleEditText = dialogView.findViewById<EditText>(R.id.editTextNoteTitle)
        val contentEditText = dialogView.findViewById<EditText>(R.id.editTextNoteContent)

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("New Health Note")
            .setView(dialogView)
            .setPositiveButton("Save") { _, _ ->
                val title = titleEditText.text.toString().trim()
                val content = contentEditText.text.toString().trim()
                if (title.isNotEmpty() && content.isNotEmpty()) {
                    notesViewModel.insert(Note(title = title, content = content))
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    // This new function sets up the swipe-to-delete functionality
    private fun setupSwipeToDelete() {
        val itemTouchHelperCallback = object : ItemTouchHelper.SimpleCallback(
            0, // We don't need drag & drop
            ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT // Swipe left or right
        ) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean {
                return false // Not used
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                val noteToDelete = adapter.currentList[position]
                notesViewModel.delete(noteToDelete)

                // Show Snackbar with Undo action
                Snackbar.make(binding.root, "Note deleted", Snackbar.LENGTH_LONG)
                    .setAction("UNDO") {
                        // If undo is clicked, re-insert the note
                        notesViewModel.insert(noteToDelete)
                    }
                    .show()
            }
        }

        val itemTouchHelper = ItemTouchHelper(itemTouchHelperCallback)
        itemTouchHelper.attachToRecyclerView(binding.notesRecyclerView)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}