package com.example.healthbee.data

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface AppointmentDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(appointment: Appointment)

    @Delete
    suspend fun delete(appointment: Appointment)

    @Query("SELECT * FROM appointments_table ORDER BY appointmentTimestamp ASC")
    fun getAllAppointments(): LiveData<List<Appointment>>
}