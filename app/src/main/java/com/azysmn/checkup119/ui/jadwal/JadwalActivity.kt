package com.azysmn.checkup119.ui.jadwal

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.azysmn.checkup119.data.model.Booking
import com.azysmn.checkup119.databinding.ActivityJadwalBinding
import com.azysmn.checkup119.ui.daftar.DaftarActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class JadwalActivity : AppCompatActivity(), JadwalAdapter.OnItemActionListener {

    private lateinit var binding: ActivityJadwalBinding
    private val viewModel: JadwalViewModel by viewModels()
    private lateinit var jadwalAdapter: JadwalAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityJadwalBinding.inflate(layoutInflater)
        setContentView(binding.root)

        window.statusBarColor = Color.parseColor("#FFFFFF")
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR


        setupRecyclerView()
        observeViewModel()

        binding.btnBack.setOnClickListener {
            finish()
        }
    }

    private fun setupRecyclerView() {
        jadwalAdapter = JadwalAdapter(this)
        binding.rvJadwalList.apply {
            adapter = jadwalAdapter
            layoutManager = LinearLayoutManager(this@JadwalActivity)
        }
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.bookings.collect { bookingList ->
                if (bookingList.isEmpty()) {
                    binding.rvJadwalList.visibility = View.GONE
                    binding.layoutEmptyState.visibility = View.VISIBLE
                } else {
                    binding.rvJadwalList.visibility = View.VISIBLE
                    binding.layoutEmptyState.visibility = View.GONE
                    jadwalAdapter.submitList(bookingList)
                }
            }
        }
    }

    // Keyword 'override' sekarang valid karena fungsi ini
    // benar-benar meng-override fungsi dari interface
    override fun onEditClicked(booking: Booking) {
        // Buka DaftarActivity dalam mode edit
        val intent = Intent(this, DaftarActivity::class.java).apply {
            putExtra("EXTRA_BOOKING_DATA", booking)
        }
        startActivity(intent)
    }

    // Keyword 'override' sekarang valid
    override fun onCancelClicked(booking: Booking) {
        AlertDialog.Builder(this)
            .setTitle("Batalkan Jadwal")
            .setMessage("Apakah Anda yakin ingin membatalkan jadwal check-up pada ${booking.tanggalMcu}?")
            .setPositiveButton("Ya, Batalkan") { _, _ ->
                booking.id?.let { viewModel.cancelBooking(it) }
                Toast.makeText(this, "Jadwal berhasil dibatalkan", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Tidak", null)
            .show()
    }
}