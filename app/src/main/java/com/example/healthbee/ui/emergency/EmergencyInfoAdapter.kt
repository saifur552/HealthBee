package com.example.healthbee.ui.emergency

// ... (Your other imports)
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.healthbee.data.EmergencyInfo
import com.example.healthbee.databinding.ItemEmergencyInfoBinding

class EmergencyInfoAdapter(
    private var isEditMode: Boolean,
    private val onDeleteClicked: (EmergencyInfo) -> Unit
) : ListAdapter<EmergencyInfo, EmergencyInfoAdapter.InfoViewHolder>(DiffCallback()) {

    fun setEditMode(editMode: Boolean) {
        isEditMode = editMode
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): InfoViewHolder {
        val binding = ItemEmergencyInfoBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return InfoViewHolder(binding)
    }

    override fun onBindViewHolder(holder: InfoViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class InfoViewHolder(private val binding: ItemEmergencyInfoBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(info: EmergencyInfo) {
            binding.textViewInfoTitle.text = "${info.title}:"
            binding.textViewInfoValue.text = info.value
            binding.buttonDeleteInfo.visibility = if (isEditMode) View.VISIBLE else View.GONE
            binding.buttonDeleteInfo.setOnClickListener { onDeleteClicked(info) }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<EmergencyInfo>() {
        override fun areItemsTheSame(oldItem: EmergencyInfo, newItem: EmergencyInfo) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: EmergencyInfo, newItem: EmergencyInfo) = oldItem == newItem
    }
}