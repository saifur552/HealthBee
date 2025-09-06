package com.example.healthbee.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "medicines_table")
data class Medicine(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val dosage: String,
    val hour: Int,
    val minute: Int,
    // A unique ID for the notification intent
    val requestCode: Int
)