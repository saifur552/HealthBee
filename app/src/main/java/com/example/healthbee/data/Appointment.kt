package com.example.healthbee.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "appointments_table")
data class Appointment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val doctorName: String,
    val description: String,
    val appointmentTimestamp: Long, // Stores both date and time
    val requestCodeDayOf: Int,    // Unique ID for the appointment day alarm
    val requestCodeDayBefore: Int // Unique ID for the day before alarm
)