package com.example.healthbee.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "emergency_info_table")
data class EmergencyInfo(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String, // e.g., "Allergy", "Condition"
    val value: String  // e.g., "Penicillin", "Asthma"
)