package com.example.healthbee.ui.appointment

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.healthbee.data.Appointment
import com.example.healthbee.databinding.DialogAddAppointmentBinding
import com.example.healthbee.databinding.FragmentAppointmentBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import java.text.SimpleDateFormat
import java.util.*

class AppointmentFragment : Fragment() {

    private var _binding: FragmentAppointmentBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AppointmentViewModel by viewModels()
    private lateinit var adapter: AppointmentAdapter

    private val calendar = Calendar.getInstance()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAppointmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = AppointmentAdapter { appointment -> showAppointmentDetailsDialog(appointment) }
        binding.recyclerViewAppointments.layoutManager = LinearLayoutManager(context)
        binding.recyclerViewAppointments.adapter = adapter

        viewModel.allAppointments.observe(viewLifecycleOwner) { appointments ->
            adapter.submitList(appointments)
        }

        binding.fabAddAppointment.setOnClickListener { showAddAppointmentDialog() }
        setupSwipeToDelete()
    }

    private fun showAddAppointmentDialog() {
        val dialogBinding = DialogAddAppointmentBinding.inflate(LayoutInflater.from(requireContext()))
        val dialogCalendar = Calendar.getInstance()

        dialogBinding.textViewSelectDate.setOnClickListener {
            val datePicker = DatePickerDialog(requireContext(), { _, year, month, dayOfMonth ->
                dialogCalendar.set(Calendar.YEAR, year)
                dialogCalendar.set(Calendar.MONTH, month)
                dialogCalendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)
                dialogBinding.textViewSelectDate.text = SimpleDateFormat("EEEE, MMMM dd, yyyy", Locale.getDefault()).format(dialogCalendar.time)
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH))
            datePicker.datePicker.minDate = System.currentTimeMillis() - 1000
            datePicker.show()
        }

        dialogBinding.textViewSelectTime.setOnClickListener {
            TimePickerDialog(requireContext(), { _, hourOfDay, minute ->
                dialogCalendar.set(Calendar.HOUR_OF_DAY, hourOfDay)
                dialogCalendar.set(Calendar.MINUTE, minute)
                dialogBinding.textViewSelectTime.text = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(dialogCalendar.time)
            }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), false).show()
        }

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Add Appointment")
            .setView(dialogBinding.root)
            .setPositiveButton("Save") { _, _ ->
                val doctorName = dialogBinding.editTextDoctorName.text.toString().trim()
                val description = dialogBinding.editTextDescription.text.toString().trim()
                if (doctorName.isNotEmpty() && description.isNotEmpty()) {
                    val timestamp = dialogCalendar.timeInMillis
                    // Create two unique request codes for the two alarms
                    val requestCode1 = timestamp.toInt()
                    val requestCode2 = timestamp.toInt() + 1

                    val appointment = Appointment(
                        doctorName = doctorName,
                        description = description,
                        appointmentTimestamp = timestamp,
                        requestCodeDayOf = requestCode1,
                        requestCodeDayBefore = requestCode2
                    )
                    viewModel.insert(appointment)
                } else {
                    Snackbar.make(binding.root, "Please fill all fields.", Snackbar.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showAppointmentDetailsDialog(appointment: Appointment) {
        val date = Date(appointment.appointmentTimestamp)
        val dateStr = SimpleDateFormat("EEEE, MMMM dd, yyyy", Locale.getDefault()).format(date)
        val timeStr = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(date)

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Dr. ${appointment.doctorName}")
            .setMessage("Date: $dateStr\nTime: $timeStr\n\nDescription:\n${appointment.description}")
            .setPositiveButton("Close", null)
            .show()
    }

    private fun setupSwipeToDelete() {
        ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
            override fun onMove(recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder, target: RecyclerView.ViewHolder) = false
            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val appointment = adapter.currentList[viewHolder.adapterPosition]
                viewModel.delete(appointment)
                Snackbar.make(binding.root, "Appointment deleted", Snackbar.LENGTH_LONG)
                    .setAction("UNDO") { viewModel.insert(appointment) }
                    .show()
            }
        }).attachToRecyclerView(binding.recyclerViewAppointments)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}