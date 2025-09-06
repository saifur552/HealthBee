package com.example.healthbee.ui.medicine

import android.Manifest
import android.app.TimePickerDialog
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import com.example.healthbee.R
import com.example.healthbee.data.Medicine
import com.example.healthbee.databinding.FragmentMedicineBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import java.util.*

class MedicineFragment : Fragment() {

    private var _binding: FragmentMedicineBinding? = null
    private val binding get() = _binding!!

    private val medicineViewModel: MedicineViewModel by viewModels()
    private val adapter = MedicineAdapter()

    // Handles the result of the notification permission request (for Android 13+)
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (!isGranted) {
            Snackbar.make(binding.root, "Notification permission is required for reminders.", Snackbar.LENGTH_LONG).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMedicineBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupObservers()
        setupClickListeners()
        setupSwipeToDelete()
        askForNotificationPermission()
    }

    private fun setupRecyclerView() {
        binding.medicineRecyclerView.adapter = adapter
    }

    private fun setupObservers() {
        // When the list of medicines in the database changes, update the adapter
        medicineViewModel.allMedicines.observe(viewLifecycleOwner) { medicines ->
            adapter.submitList(medicines)
        }
    }

    private fun setupClickListeners() {
        // When the '+' button is clicked, show the dialog to add a new medicine
        binding.fabAddMedicine.setOnClickListener {
            showAddMedicineDialog()
        }
    }

    private fun showAddMedicineDialog() {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_medicine, null)
        val nameEditText = dialogView.findViewById<EditText>(R.id.editTextMedicineName)
        val dosageEditText = dialogView.findViewById<EditText>(R.id.editTextDosage)
        val timeTextView = dialogView.findViewById<TextView>(R.id.textViewSelectTime)

        var selectedHour: Int? = null
        var selectedMinute: Int? = null

        // Set up the click listener for the time selection TextView
        timeTextView.setOnClickListener {
            val calendar = Calendar.getInstance()
            val timePickerDialog = TimePickerDialog(
                requireContext(),
                { _, hourOfDay, minute ->
                    // Save the selected time
                    selectedHour = hourOfDay
                    selectedMinute = minute
                    // Format the time to display it in the TextView
                    val selectedTime = Calendar.getInstance().apply {
                        set(Calendar.HOUR_OF_DAY, hourOfDay)
                        set(Calendar.MINUTE, minute)
                    }
                    val formattedTime = android.text.format.DateFormat.getTimeFormat(context).format(selectedTime.time)
                    timeTextView.text = formattedTime
                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                false // Use 12 or 24-hour format based on system settings
            )
            timePickerDialog.show()
        }

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Add Medicine Reminder")
            .setView(dialogView)
            .setPositiveButton("Save") { _, _ ->
                val name = nameEditText.text.toString().trim()
                val dosage = dosageEditText.text.toString().trim()

                // Ensure all fields are filled before saving
                if (name.isNotEmpty() && dosage.isNotEmpty() && selectedHour != null && selectedMinute != null) {
                    val medicine = Medicine(
                        name = name,
                        dosage = dosage,
                        hour = selectedHour!!,
                        minute = selectedMinute!!,
                        // Using system time for a unique request code for the alarm
                        requestCode = System.currentTimeMillis().toInt()
                    )
                    medicineViewModel.insert(medicine)
                } else {
                    Snackbar.make(binding.root, "Please fill all fields and select a time.", Snackbar.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    // This function sets up the swipe-to-delete functionality
    private fun setupSwipeToDelete() {
        val itemTouchHelperCallback = object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
            override fun onMove(recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder, target: RecyclerView.ViewHolder): Boolean = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                val medicineToDelete = adapter.currentList[position]
                medicineViewModel.delete(medicineToDelete)

                Snackbar.make(binding.root, "Reminder deleted", Snackbar.LENGTH_LONG)
                    .setAction("UNDO") {
                        // If undo is clicked, re-insert the medicine, which also re-schedules the alarm
                        medicineViewModel.insert(medicineToDelete)
                    }
                    .show()
            }
        }
        ItemTouchHelper(itemTouchHelperCallback).attachToRecyclerView(binding.medicineRecyclerView)
    }

    // Checks if notification permission is needed (for Android 13 and above) and requests it
    private fun askForNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}