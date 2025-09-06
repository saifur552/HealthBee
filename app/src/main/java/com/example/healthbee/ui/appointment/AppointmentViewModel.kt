package com.example.healthbee.ui.appointment

import android.app.AlarmManager
import android.app.Application
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.example.healthbee.data.AppDatabase
import com.example.healthbee.data.Appointment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

class AppointmentViewModel(application: Application) : AndroidViewModel(application) {
    private val appointmentDao = AppDatabase.getDatabase(application).appointmentDao()
    val allAppointments: LiveData<List<Appointment>> = appointmentDao.getAllAppointments()

    fun insert(appointment: Appointment) = viewModelScope.launch(Dispatchers.IO) {
        appointmentDao.insert(appointment)
        scheduleAlarms(getApplication(), appointment)
    }

    fun delete(appointment: Appointment) = viewModelScope.launch(Dispatchers.IO) {
        appointmentDao.delete(appointment)
        cancelAlarms(getApplication(), appointment)
    }

    private fun scheduleAlarms(context: Context, appointment: Appointment) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        // Schedule alarm for the day of the appointment
        val intentDayOf = createAlarmIntent(context, appointment, appointment.requestCodeDayOf)
        val pendingIntentDayOf = PendingIntent.getBroadcast(context, appointment.requestCodeDayOf, intentDayOf,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

        if (appointment.appointmentTimestamp > System.currentTimeMillis()) {
            val alarmClockInfoDayOf = AlarmManager.AlarmClockInfo(appointment.appointmentTimestamp, null)
            alarmManager.setAlarmClock(alarmClockInfoDayOf, pendingIntentDayOf)
        }

        // Schedule alarm for the day before
        val timeBefore = appointment.appointmentTimestamp - TimeUnit.DAYS.toMillis(1)
        if (timeBefore > System.currentTimeMillis()) {
            val intentDayBefore = createAlarmIntent(context, appointment, appointment.requestCodeDayBefore)
            val pendingIntentDayBefore = PendingIntent.getBroadcast(context, appointment.requestCodeDayBefore, intentDayBefore,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

            val alarmClockInfoDayBefore = AlarmManager.AlarmClockInfo(timeBefore, null)
            alarmManager.setAlarmClock(alarmClockInfoDayBefore, pendingIntentDayBefore)
        }
    }

    private fun cancelAlarms(context: Context, appointment: Appointment) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AppointmentAlarmReceiver::class.java)

        val pendingIntentDayOf = PendingIntent.getBroadcast(context, appointment.requestCodeDayOf, intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE)
        if (pendingIntentDayOf != null) alarmManager.cancel(pendingIntentDayOf)

        val pendingIntentDayBefore = PendingIntent.getBroadcast(context, appointment.requestCodeDayBefore, intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE)
        if (pendingIntentDayBefore != null) alarmManager.cancel(pendingIntentDayBefore)
    }

    private fun createAlarmIntent(context: Context, appointment: Appointment, notificationId: Int): Intent {
        return Intent(context, AppointmentAlarmReceiver::class.java).apply {
            putExtra(AppointmentAlarmReceiver.EXTRA_DOCTOR_NAME, appointment.doctorName)
            putExtra(AppointmentAlarmReceiver.EXTRA_DESCRIPTION, appointment.description)
            putExtra(AppointmentAlarmReceiver.EXTRA_NOTIFICATION_ID, notificationId)
        }
    }
}