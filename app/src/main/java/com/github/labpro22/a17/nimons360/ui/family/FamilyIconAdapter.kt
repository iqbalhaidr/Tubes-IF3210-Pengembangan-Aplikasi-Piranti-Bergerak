package com.github.labpro22.a17.nimons360.ui.family

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.graphics.toColorInt
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.github.labpro22.a17.nimons360.databinding.ItemFamilyIconBinding

class FamilyIconAdapter(
    private val icons: List<String>,
    private val onIconSelected: (String) -> Unit
) : RecyclerView.Adapter<FamilyIconAdapter.IconViewHolder>() {

    private var selectedPosition = -1

    inner class IconViewHolder(val binding: ItemFamilyIconBinding) : RecyclerView.ViewHolder(binding.root) {

        fun bind(iconUrl: String, position: Int) {
            // Download and show icon
            binding.ivFamilyIcon.load(iconUrl) {
                crossfade(true)
            }

            // Chosen visual state
            if (position == selectedPosition) {
                binding.cvIconContainer.strokeWidth = 4
                binding.cvIconContainer.setCardBackgroundColor("#E3EEFF".toColorInt())
            } else {
                binding.cvIconContainer.strokeWidth = 0
                binding.cvIconContainer.setCardBackgroundColor("#F8F9FA".toColorInt())
            }

            binding.root.setOnClickListener {
                val previousPosition = selectedPosition
                selectedPosition = adapterPosition

                notifyItemChanged(previousPosition)
                notifyItemChanged(selectedPosition)

                // Send newly selected icon URL to main fragment
                onIconSelected(iconUrl)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): IconViewHolder {
        val binding = ItemFamilyIconBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return IconViewHolder(binding)
    }

    override fun getItemCount(): Int = icons.size

    override fun onBindViewHolder(holder: IconViewHolder, position: Int) {
        holder.bind(icons[position], position)
    }
}