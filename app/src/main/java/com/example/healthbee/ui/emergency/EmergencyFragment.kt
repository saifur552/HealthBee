package com.example.healthbee.ui.emergency

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.healthbee.R
import com.example.healthbee.data.EmergencyContact
import com.example.healthbee.data.EmergencyInfo
import com.example.healthbee.databinding.FragmentEmergencyBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class EmergencyFragment : Fragment() {

    private var _binding: FragmentEmergencyBinding? = null
    private val binding get() = _binding!!

    private val emergencyViewModel: EmergencyViewModel by viewModels()
    private lateinit var infoAdapter: EmergencyInfoAdapter
    private lateinit var contactAdapter: EmergencyContactAdapter

    private var isEditMode = false

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentEmergencyBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerViews()
        setupObservers()
        setupClickListeners()
        toggleEditMode(false) // Start in display mode
    }

    private fun setupRecyclerViews() {
        infoAdapter = EmergencyInfoAdapter(isEditMode) { info ->
            emergencyViewModel.deleteInfo(info)
        }
        contactAdapter = EmergencyContactAdapter(isEditMode,
            { phone -> startCallIntent(phone) },
            { contact -> emergencyViewModel.deleteContact(contact) }
        )
        binding.recyclerViewInfo.adapter = infoAdapter
        binding.recyclerViewContacts.adapter = contactAdapter
    }

    private fun setupObservers() {
        emergencyViewModel.allInfo.observe(viewLifecycleOwner) { infoAdapter.submitList(it) }
        emergencyViewModel.allContacts.observe(viewLifecycleOwner) { contactAdapter.submitList(it) }
    }

    private fun setupClickListeners() {
        binding.fabEditSave.setOnClickListener {
            isEditMode = !isEditMode
            toggleEditMode(isEditMode)
        }
        binding.buttonAddInfo.setOnClickListener { showAddInfoDialog() }
        binding.buttonAddContact.setOnClickListener { showAddContactDialog() }
    }

    private fun toggleEditMode(isEditing: Boolean) {
        if (isEditing) {
            binding.fabEditSave.setImageResource(R.drawable.ic_save)
            binding.buttonAddInfo.visibility = View.VISIBLE
            binding.buttonAddContact.visibility = View.VISIBLE
        } else {
            binding.fabEditSave.setImageResource(R.drawable.ic_edit)
            binding.buttonAddInfo.visibility = View.GONE
            binding.buttonAddContact.visibility = View.GONE
        }
        infoAdapter.setEditMode(isEditing)
        contactAdapter.setEditMode(isEditing)
    }

    private fun startCallIntent(phoneNumber: String) {
        val intent = Intent(Intent.ACTION_DIAL).apply {
            data = Uri.parse("tel:$phoneNumber")
        }
        startActivity(intent)
    }

    private fun showAddInfoDialog() {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_info, null)
        val titleEditText = dialogView.findViewById<EditText>(R.id.editTextInfoTitle)
        val valueEditText = dialogView.findViewById<EditText>(R.id.editTextInfoValue)

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Add Health Info")
            .setView(dialogView)
            .setPositiveButton("Add") { _, _ ->
                val title = titleEditText.text.toString().trim()
                val value = valueEditText.text.toString().trim()
                if (title.isNotEmpty() && value.isNotEmpty()) {
                    emergencyViewModel.insertInfo(EmergencyInfo(title = title, value = value))
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showAddContactDialog() {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_contact, null)
        val nameEditText = dialogView.findViewById<EditText>(R.id.editTextContactName)
        val phoneEditText = dialogView.findViewById<EditText>(R.id.editTextContactPhone)

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Add Emergency Contact")
            .setView(dialogView)
            .setPositiveButton("Add") { _, _ ->
                val name = nameEditText.text.toString().trim()
                val phone = phoneEditText.text.toString().trim()
                if (name.isNotEmpty() && phone.isNotEmpty()) {
                    emergencyViewModel.insertContact(EmergencyContact(name = name, phone = phone))
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    // You need to create these two dialog layout files
    // R.layout.dialog_add_info
    // R.layout.dialog_add_contact

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}