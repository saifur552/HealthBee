package com.example.healthbee.ui.medicine

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.example.healthbee.data.AppDatabase
import com.example.healthbee.data.Medicine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MedicineViewModel(application: Application) : AndroidViewModel(application) {

    private val context = getApplication<Application>().applicationContext
    private val medicineDao = AppDatabase.getDatabase(application).medicineDao()
    val allMedicines: LiveData<List<Medicine>> = medicineDao.getAllMedicines()

    fun insert(medicine: Medicine) = viewModelScope.launch(Dispatchers.IO) {
        medicineDao.insert(medicine)
        AlarmReceiver.schedule(context, medicine)
    }

    fun delete(medicine: Medicine) = viewModelScope.launch(Dispatchers.IO) {
        medicineDao.delete(medicine)
        AlarmReceiver.cancel(context, medicine)
    }
}