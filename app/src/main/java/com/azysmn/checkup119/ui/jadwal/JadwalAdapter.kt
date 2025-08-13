package com.azysmn.checkup119.ui.jadwal

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.azysmn.checkup119.R
import com.azysmn.checkup119.data.model.Booking
import com.azysmn.checkup119.databinding.ItemJadwalCancelBinding
import com.azysmn.checkup119.databinding.ItemJadwalCheckupBinding
import com.azysmn.checkup119.databinding.ItemJadwalPendingBinding
import java.text.SimpleDateFormat
import java.util.*

class JadwalAdapter(
    private val listener: OnItemActionListener
) : ListAdapter<Booking, RecyclerView.ViewHolder>(BookingDiffCallback()) {

    interface OnItemActionListener {
        fun onEditClicked(booking: Booking)
        fun onCancelClicked(booking: Booking)
    }

    // Definisikan tipe view untuk membedakan layout
    companion object {
        private const val VIEW_TYPE_PENDING = 1
        private const val VIEW_TYPE_COMPLETED = 2
        private const val VIEW_TYPE_CANCELLED = 3
    }

    override fun getItemViewType(position: Int): Int {
        val booking = getItem(position)
        // Cek status "Dibatalkan" terlebih dahulu
        if (booking.status == "Dibatalkan") {
            return VIEW_TYPE_CANCELLED
        }

        // Logika untuk Menunggu vs Selesai tetap sama
        val dateFormat = SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID"))
        return try {
            val bookingDate = dateFormat.parse(booking.tanggalMcu ?: "")
            val today = Calendar.getInstance().apply { /* ... */ }.time
            if (bookingDate != null && bookingDate.before(today)) {
                VIEW_TYPE_COMPLETED
            } else {
                VIEW_TYPE_PENDING
            }
        } catch (e: Exception) {
            VIEW_TYPE_PENDING
        }
    }

    /**
     * Fungsi ini membuat ViewHolder yang sesuai berdasarkan viewType.
     */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            VIEW_TYPE_PENDING -> {
                val binding = ItemJadwalPendingBinding.inflate(inflater, parent, false)
                PendingViewHolder(binding)
            }
            VIEW_TYPE_COMPLETED -> {
                val binding = ItemJadwalCheckupBinding.inflate(inflater, parent, false)
                CompletedViewHolder(binding)
            }

            VIEW_TYPE_CANCELLED -> {
                val binding = ItemJadwalCancelBinding.inflate(inflater, parent, false)
                CancelledViewHolder(binding)
            }
            else -> throw IllegalArgumentException("Invalid view type")
        }
    }

    /**
     * Fungsi ini mengikat data ke ViewHolder yang benar.
     */
    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val booking = getItem(position)
        when (holder) {
            is PendingViewHolder -> holder.bind(booking)
            is CompletedViewHolder -> holder.bind(booking)
            is CancelledViewHolder -> holder.bind(booking)
        }
    }

    // --- ViewHolder untuk Jadwal Menunggu (Pending) ---
    inner class PendingViewHolder(private val binding: ItemJadwalPendingBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(booking: Booking) {
            binding.tvPatientName.text = booking.namaPasien
            binding.tvDate.text = booking.tanggalMcu
            binding.tvTime.text = booking.waktuMcu
            binding.tvStatus.text = itemView.context.getString(R.string.status_menunggu)
            binding.btnUbahJadwal.setOnClickListener {
                listener.onEditClicked(booking)
            }
            binding.btnBatalkanJadwal.setOnClickListener {
                listener.onCancelClicked(booking)
            }
        }
    }

    // --- ViewHolder untuk Jadwal Selesai (Completed) ---
    inner class CompletedViewHolder(private val binding: ItemJadwalCheckupBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(booking: Booking) {
            binding.tvPatientName.text = booking.namaPasien
            binding.tvDate.text = booking.tanggalMcu
            binding.tvTime.text = booking.waktuMcu
            binding.tvStatus.text = itemView.context.getString(R.string.status_selesai)
        }
    }

    inner class CancelledViewHolder(private val binding: ItemJadwalCancelBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(booking: Booking) {
            binding.tvPatientName.text = booking.namaPasien
            binding.tvDate.text = booking.tanggalMcu
            binding.tvTime.text = booking.waktuMcu
            binding.tvStatus.text = itemView.context.getString(R.string.status_dibatalkan)
        }
    }

    // --- DiffUtil untuk efisiensi RecyclerView ---
    class BookingDiffCallback : DiffUtil.ItemCallback<Booking>() {
        override fun areItemsTheSame(oldItem: Booking, newItem: Booking): Boolean {
            return oldItem.id == newItem.id
        }
        override fun areContentsTheSame(oldItem: Booking, newItem: Booking): Boolean {
            return oldItem == newItem
        }
    }
}