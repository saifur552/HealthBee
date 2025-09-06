package com.example.healthbee.ui.emergency

// ... (Your other imports)
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.healthbee.data.EmergencyContact
import com.example.healthbee.databinding.ItemEmergencyContactBinding

class EmergencyContactAdapter(
    private var isEditMode: Boolean,
    private val onCallClicked: (String) -> Unit,
    private val onDeleteClicked: (EmergencyContact) -> Unit
) : ListAdapter<EmergencyContact, EmergencyContactAdapter.ContactViewHolder>(DiffCallback()) {

    fun setEditMode(editMode: Boolean) {
        isEditMode = editMode
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ContactViewHolder {
        val binding = ItemEmergencyContactBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ContactViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ContactViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ContactViewHolder(private val binding: ItemEmergencyContactBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(contact: EmergencyContact) {
            binding.textViewContactName.text = contact.name
            binding.textViewContactPhone.text = contact.phone

            binding.buttonCall.visibility = if (isEditMode) View.GONE else View.VISIBLE
            binding.buttonDeleteContact.visibility = if (isEditMode) View.VISIBLE else View.GONE

            binding.buttonCall.setOnClickListener { onCallClicked(contact.phone) }
            binding.buttonDeleteContact.setOnClickListener { onDeleteClicked(contact) }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<EmergencyContact>() {
        override fun areItemsTheSame(oldItem: EmergencyContact, newItem: EmergencyContact) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: EmergencyContact, newItem: EmergencyContact) = oldItem == newItem
    }
}