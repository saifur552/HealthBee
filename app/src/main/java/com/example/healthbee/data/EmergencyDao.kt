package com.example.healthbee.data

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface EmergencyDao {
    // --- Emergency Info Queries ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInfo(info: EmergencyInfo)

    @Delete
    suspend fun deleteInfo(info: EmergencyInfo)

    @Query("SELECT * FROM emergency_info_table ORDER BY id DESC")
    fun getAllInfo(): LiveData<List<EmergencyInfo>>

    // --- Emergency Contact Queries ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContact(contact: EmergencyContact)

    @Delete
    suspend fun deleteContact(contact: EmergencyContact)

    @Query("SELECT * FROM emergency_contact_table ORDER BY id DESC")
    fun getAllContacts(): LiveData<List<EmergencyContact>>
}