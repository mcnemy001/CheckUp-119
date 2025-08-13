package com.azysmn.checkup119.ui.hasil

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.azysmn.checkup119.data.model.Booking
import com.azysmn.checkup119.databinding.ItemHasilCheckupBinding
import com.azysmn.checkup119.databinding.ItemHasilPendingBinding

// Interface untuk menangani klik tombol (tetap sama)
interface OnHasilActionListener {
    fun onLihatHasilClicked(booking: Booking)
}

class HasilAdapter(
    private val listener: OnHasilActionListener
) : ListAdapter<Booking, RecyclerView.ViewHolder>(HasilDiffCallback()) {

    // Definisikan tipe view untuk membedakan layout
    companion object {
        private const val VIEW_TYPE_TERSEDIA = 1
        private const val VIEW_TYPE_PENDING = 2
    }

    /**
     * Fungsi ini menentukan layout mana yang akan digunakan berdasarkan data.
     */
    override fun getItemViewType(position: Int): Int {
        val booking = getItem(position)
        return if (!booking.hasilUrl.isNullOrBlank()) {
            VIEW_TYPE_TERSEDIA
        } else {
            VIEW_TYPE_PENDING
        }
    }

    /**
     * Fungsi ini membuat ViewHolder yang sesuai berdasarkan viewType.
     */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            VIEW_TYPE_TERSEDIA -> {
                val binding = ItemHasilCheckupBinding.inflate(inflater, parent, false)
                HasilTersediaViewHolder(binding)
            }
            // Jika viewType bukan TERSEDIA, maka pasti PENDING
            else -> {
                val binding = ItemHasilPendingBinding.inflate(inflater, parent, false)
                HasilPendingViewHolder(binding)
            }
        }
    }

    /**
     * Fungsi ini mengikat data ke ViewHolder yang benar.
     */
    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val booking = getItem(position)
        when (holder) {
            is HasilTersediaViewHolder -> holder.bind(booking)
            is HasilPendingViewHolder -> holder.bind(booking)
        }
    }

    // ViewHolder untuk Hasil Tersedia (menggunakan item_hasil_checkup.xml)
    inner class HasilTersediaViewHolder(private val binding: ItemHasilCheckupBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(booking: Booking) {
            binding.tvPatientName.text = booking.namaPasien
            binding.tvDate.text = booking.tanggalMcu
            binding.tvTestType.text = booking.hasilRingkasan ?: "Hasil MCU"
            binding.tvPdfFileName.text = booking.hasilUrl
            binding.btnLihatHasil.setOnClickListener {
                listener.onLihatHasilClicked(booking)
            }
        }
    }

    // ViewHolder untuk Hasil Belum Tersedia (menggunakan item_hasil_pending.xml)
    inner class HasilPendingViewHolder(private val binding: ItemHasilPendingBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(booking: Booking) {
            binding.tvPatientName.text = booking.namaPasien
            binding.tvDate.text = booking.tanggalMcu
        }
    }

    // DiffUtil
    class HasilDiffCallback : DiffUtil.ItemCallback<Booking>() {
        override fun areItemsTheSame(oldItem: Booking, newItem: Booking): Boolean = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Booking, newItem: Booking): Boolean = oldItem == newItem
    }
}