package com.example.healthbee.data

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface MedicineDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(medicine: Medicine)

    @Query("SELECT * FROM medicines_table ORDER BY hour, minute ASC")
    fun getAllMedicines(): LiveData<List<Medicine>>

    @Delete
    suspend fun delete(medicine: Medicine)
}