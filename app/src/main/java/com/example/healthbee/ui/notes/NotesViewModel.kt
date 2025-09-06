package com.example.healthbee.ui.notes

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.example.healthbee.data.AppDatabase
import com.example.healthbee.data.Note
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class NotesViewModel(application: Application) : AndroidViewModel(application) {

    private val noteDao = AppDatabase.getDatabase(application).noteDao()
    val allNotes: LiveData<List<Note>> = noteDao.getAllNotes()

    fun insert(note: Note) = viewModelScope.launch(Dispatchers.IO) {
        noteDao.insert(note)
    }

    // Add this new function to delete a note
    fun delete(note: Note) = viewModelScope.launch(Dispatchers.IO) {
        noteDao.delete(note)
    }
}