package com.example.healthbee.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [Note::class, Medicine::class, EmergencyInfo::class, EmergencyContact::class, Appointment::class], version = 4, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun noteDao(): NoteDao
    abstract fun medicineDao(): MedicineDao
    abstract fun emergencyDao(): EmergencyDao
    abstract fun appointmentDao(): AppointmentDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        // Define a migration from version 3 to 4
        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Since we just added the appointments_table, Room can handle this automatically.
                // If we were changing an existing table, we would write SQL commands here.
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "healthbee_database"
                )
                    .addMigrations(MIGRATION_3_4) // Add the migration plan
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}