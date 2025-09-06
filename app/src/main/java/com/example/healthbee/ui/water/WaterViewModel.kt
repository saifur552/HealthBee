package com.example.healthbee.ui.water

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import java.text.SimpleDateFormat
import java.util.*

class WaterViewModel(application: Application) : AndroidViewModel(application) {

    private val sharedPreferences: SharedPreferences =
        application.getSharedPreferences("WaterTrackerPrefs", Context.MODE_PRIVATE)

    private val _waterIntake = MutableLiveData<Int>()
    val waterIntake: LiveData<Int> get() = _waterIntake

    private val _dailyGoal = MutableLiveData<Int>()
    val dailyGoal: LiveData<Int> get() = _dailyGoal

    companion object {
        private const val KEY_INTAKE = "key_intake"
        private const val KEY_DATE = "key_date"
        private const val KEY_GOAL = "key_goal"
        private const val DEFAULT_GOAL = 2500 // Default goal in ml
    }

    init {
        checkDateAndReset()
        _dailyGoal.value = sharedPreferences.getInt(KEY_GOAL, DEFAULT_GOAL)
    }

    private fun checkDateAndReset() {
        val todayDate = getCurrentDate()
        val savedDate = sharedPreferences.getString(KEY_DATE, null)

        if (todayDate != savedDate) {
            _waterIntake.value = 0
            with(sharedPreferences.edit()) {
                putInt(KEY_INTAKE, 0)
                putString(KEY_DATE, todayDate)
                apply()
            }
        } else {
            _waterIntake.value = sharedPreferences.getInt(KEY_INTAKE, 0)
        }
    }

    fun addWater(amount: Int) {
        val currentIntake = _waterIntake.value ?: 0
        val newIntake = currentIntake + amount
        _waterIntake.value = newIntake

        with(sharedPreferences.edit()) {
            putInt(KEY_INTAKE, newIntake)
            apply()
        }
    }

    fun resetWaterIntake() {
        _waterIntake.value = 0
        with(sharedPreferences.edit()) {
            putInt(KEY_INTAKE, 0)
            apply()
        }
    }

    // ADD THIS NEW FUNCTION
    fun setDailyGoal(goal: Int) {
        _dailyGoal.value = goal
        with(sharedPreferences.edit()) {
            putInt(KEY_GOAL, goal)
            apply()
        }
    }

    private fun getCurrentDate(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }
}