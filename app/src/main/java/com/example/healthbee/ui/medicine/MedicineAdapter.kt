package com.example.healthbee.ui.medicine

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.healthbee.data.Medicine
import com.example.healthbee.databinding.ItemMedicineBinding
import java.text.SimpleDateFormat
import java.util.*

class MedicineAdapter : ListAdapter<Medicine, MedicineAdapter.MedicineViewHolder>(MedicineDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MedicineViewHolder {
        val binding = ItemMedicineBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MedicineViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MedicineViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class MedicineViewHolder(private val binding: ItemMedicineBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(medicine: Medicine) {
            binding.textViewMedicineName.text = medicine.name
            binding.textViewDosage.text = medicine.dosage
            // This function formats the saved hour and minute into a readable time like "08:30 AM"
            binding.textViewTime.text = formatTime(medicine.hour, medicine.minute)
        }

        private fun formatTime(hour: Int, minute: Int): String {
            val calendar = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
            }
            // Use a format that shows hours, minutes, and AM/PM
            return SimpleDateFormat("hh:mm a", Locale.getDefault()).format(calendar.time)
        }
    }

    class MedicineDiffCallback : DiffUtil.ItemCallback<Medicine>() {
        override fun areItemsTheSame(oldItem: Medicine, newItem: Medicine): Boolean = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Medicine, newItem: Medicine): Boolean = oldItem == newItem
    }
}