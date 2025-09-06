package com.example.healthbee.ui.medicine

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.healthbee.R
import com.example.healthbee.data.Medicine
import java.util.*

class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        // Retrieve data from the intent
        val medicineName = intent.getStringExtra(EXTRA_MEDICINE_NAME) ?: "Medicine"
        val dosage = intent.getStringExtra(EXTRA_DOSAGE) ?: ""
        val requestCode = intent.getIntExtra(EXTRA_REQUEST_CODE, 0)

        // Show the notification
        showNotification(context, medicineName, dosage, requestCode)

        // Reschedule the alarm for the next day
        val hour = intent.getIntExtra(EXTRA_HOUR, 0)
        val minute = intent.getIntExtra(EXTRA_MINUTE, 0)
        val medicine = Medicine(
            name = medicineName,
            dosage = dosage,
            hour = hour,
            minute = minute,
            requestCode = requestCode
        )
        schedule(context, medicine)
    }

    private fun showNotification(context: Context, medicineName: String, dosage: String, requestCode: Int) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Medicine Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Channel for medicine reminder notifications"
            }
            notificationManager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_medicine)
            .setContentTitle("Time for your medicine: $medicineName")
            .setContentText("Dosage: $dosage. Please take your medication.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(requestCode, notification)
    }

    companion object {
        private const val CHANNEL_ID = "medicine_reminder_channel"
        const val EXTRA_MEDICINE_NAME = "EXTRA_MEDICINE_NAME"
        const val EXTRA_DOSAGE = "EXTRA_DOSAGE"
        const val EXTRA_REQUEST_CODE = "EXTRA_REQUEST_CODE"
        const val EXTRA_HOUR = "EXTRA_HOUR"
        const val EXTRA_MINUTE = "EXTRA_MINUTE"

        fun schedule(context: Context, medicine: Medicine) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val intent = Intent(context, AlarmReceiver::class.java).apply {
                putExtra(EXTRA_MEDICINE_NAME, medicine.name)
                putExtra(EXTRA_DOSAGE, medicine.dosage)
                putExtra(EXTRA_REQUEST_CODE, medicine.requestCode)
                putExtra(EXTRA_HOUR, medicine.hour)
                putExtra(EXTRA_MINUTE, medicine.minute)
            }

            val pendingIntent = PendingIntent.getBroadcast(
                context,
                medicine.requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val calendar = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, medicine.hour)
                set(Calendar.MINUTE, medicine.minute)
                set(Calendar.SECOND, 0)
                if (before(Calendar.getInstance())) {
                    add(Calendar.DATE, 1)
                }
            }

            // Use setAlarmClock for a high-priority, user-visible alarm
            val alarmClockInfo = AlarmManager.AlarmClockInfo(calendar.timeInMillis, null)
            alarmManager.setAlarmClock(alarmClockInfo, pendingIntent)
        }

        fun cancel(context: Context, medicine: Medicine) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val intent = Intent(context, AlarmReceiver::class.java)
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                medicine.requestCode,
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (pendingIntent != null) {
                alarmManager.cancel(pendingIntent)
            }
        }
    }
}