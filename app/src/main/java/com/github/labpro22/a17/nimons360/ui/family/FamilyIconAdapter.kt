package com.github.labpro22.a17.nimons360.ui.family

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.github.labpro22.a17.nimons360.databinding.ItemFamilyIconBinding

class FamilyIconAdapter(
    private val icons: List<String>,
    private val onIconSelected: (String) -> Unit
) : RecyclerView.Adapter<FamilyIconAdapter.IconViewHolder>() {

    // Menyimpan indeks ikon yang sedang dipilih. Nilai -1 berarti belum ada yang dipilih.
    private var selectedPosition = -1

    inner class IconViewHolder(val binding: ItemFamilyIconBinding) : RecyclerView.ViewHolder(binding.root) {

        fun bind(iconUrl: String, position: Int) {
            // 1. Mengunduh dan menampilkan gambar menggunakan Coil
            binding.ivFamilyIcon.load(iconUrl) {
                crossfade(true)
            }

            // 2. Mengatur state visual (Dipilih vs Tidak Dipilih)
            if (position == selectedPosition) {
                // State Dipilih: Outline biru tebal, background biru muda
                binding.cvIconContainer.strokeWidth = 6 // dalam satuan piksel
                binding.cvIconContainer.setCardBackgroundColor(Color.parseColor("#E3F2FD"))
            } else {
                // State Default: Tanpa outline, background abu-abu terang
                binding.cvIconContainer.strokeWidth = 0
                binding.cvIconContainer.setCardBackgroundColor(Color.parseColor("#F8F9FA"))
            }

            // 3. Menangani kejadian saat ikon diklik
            binding.root.setOnClickListener {
                // Simpan posisi lama untuk menghapus efek outline biru di ikon sebelumnya
                val previousPosition = selectedPosition
                selectedPosition = adapterPosition

                // Perintahkan adapter untuk menggambar ulang HANYA pada 2 kotak yang berubah
                // Ini jauh lebih efisien secara komputasi daripada me-refresh seluruh grid
                notifyItemChanged(previousPosition)
                notifyItemChanged(selectedPosition)

                // Kirimkan URL ikon yang baru dipilih ke Fragment utama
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