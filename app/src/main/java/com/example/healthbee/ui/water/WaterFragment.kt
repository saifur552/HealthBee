package com.example.healthbee.ui.water

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.healthbee.R
import com.example.healthbee.databinding.FragmentWaterBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class WaterFragment : Fragment() {

    private var _binding: FragmentWaterBinding? = null
    private val binding get() = _binding!!

    private val waterViewModel: WaterViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentWaterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupObservers()
        setupClickListeners()
    }

    private fun setupObservers() {
        waterViewModel.waterIntake.observe(viewLifecycleOwner) { intake ->
            val goal = waterViewModel.dailyGoal.value ?: 2500
            binding.textViewIntake.text = "$intake / $goal ml"
            binding.progressBarWater.progress = if (goal > 0) (intake * 100) / goal else 0
        }

        waterViewModel.dailyGoal.observe(viewLifecycleOwner) { goal ->
            val intake = waterViewModel.waterIntake.value ?: 0
            binding.textViewIntake.text = "$intake / $goal ml"
            binding.progressBarWater.max = 100
            binding.progressBarWater.progress = if (goal > 0) (intake * 100) / goal else 0
        }
    }

    private fun setupClickListeners() {
        binding.buttonAdd250.setOnClickListener {
            waterViewModel.addWater(250)
        }

        binding.buttonAdd500.setOnClickListener {
            waterViewModel.addWater(500)
        }



        binding.buttonReset.setOnClickListener {
            waterViewModel.resetWaterIntake()
        }

        // Add a click listener for the new edit button
        binding.buttonEditGoal.setOnClickListener {
            showSetGoalDialog()
        }
    }

    // This new function shows the dialog
    private fun showSetGoalDialog() {
        val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_set_goal, null)
        val editTextGoal = dialogView.findViewById<EditText>(R.id.editTextGoal)

        // Pre-fill the dialog with the current goal
        editTextGoal.setText(waterViewModel.dailyGoal.value.toString())

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Set Daily Goal")
            .setView(dialogView)
            .setPositiveButton("Save") { _, _ ->
                val goalText = editTextGoal.text.toString()
                if (goalText.isNotEmpty()) {
                    val newGoal = goalText.toInt()
                    waterViewModel.setDailyGoal(newGoal)
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}