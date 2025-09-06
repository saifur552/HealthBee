package com.example.healthbee.ui.emergency

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.example.healthbee.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class EmergencyViewModel(application: Application) : AndroidViewModel(application) {

    private val emergencyDao: EmergencyDao

    val allInfo: LiveData<List<EmergencyInfo>>
    val allContacts: LiveData<List<EmergencyContact>>

    init {
        val database = AppDatabase.getDatabase(application)
        emergencyDao = database.emergencyDao()
        allInfo = emergencyDao.getAllInfo()
        allContacts = emergencyDao.getAllContacts()
    }

    // --- Info Functions ---
    fun insertInfo(info: EmergencyInfo) = viewModelScope.launch(Dispatchers.IO) {
        emergencyDao.insertInfo(info)
    }

    fun deleteInfo(info: EmergencyInfo) = viewModelScope.launch(Dispatchers.IO) {
        emergencyDao.deleteInfo(info)
    }

    // --- Contact Functions ---
    fun insertContact(contact: EmergencyContact) = viewModelScope.launch(Dispatchers.IO) {
        emergencyDao.insertContact(contact)
    }

    fun deleteContact(contact: EmergencyContact) = viewModelScope.launch(Dispatchers.IO) {
        emergencyDao.deleteContact(contact)
    }
}