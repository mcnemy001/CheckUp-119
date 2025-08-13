package com.azysmn.checkup119.ui.daftar

import android.app.DatePickerDialog
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.RadioButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.azysmn.checkup119.R
import com.azysmn.checkup119.data.model.Booking
import com.azysmn.checkup119.databinding.ActivityDaftarBinding
import com.azysmn.checkup119.workers.ReminderWorker
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

@AndroidEntryPoint
class DaftarActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDaftarBinding
    private val viewModel: DaftarViewModel by viewModels()
    private var selectedTime: String? = null

    private var isEditMode = false
    private var existingBooking: Booking? = null

    private lateinit var timeSlotViews: Map<String, TextView>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDaftarBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Inisialisasi map
        timeSlotViews = mapOf(
            "10:00" to binding.tvTime1000, "10:30" to binding.tvTime1030,
            "11:00" to binding.tvTime1100, "11:30" to binding.tvTime1130,
            "12:00" to binding.tvTime1200, "12:30" to binding.tvTime1230
        )

        existingBooking = intent.getParcelableExtra("EXTRA_BOOKING_DATA")
        if (existingBooking != null) {
            isEditMode = true
            setupEditMode()
        }

        window.statusBarColor = Color.parseColor("#FFFFFF")
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR

        setupInputListeners()
        observeViewModel()

        checkFormCompletion()
    }

    private fun setupEditMode() {
        binding.tvPageTitle.text = "Ubah Jadwal Check-Up"
        binding.btnDaftarSekarang.text = "Simpan Perubahan"

        // Isi form dengan data yang ada
        binding.etNamaLengkap.setText(existingBooking?.namaPasien)
        binding.etTanggalLahir.setText(existingBooking?.tanggalLahir)
        binding.etTanggalCheckUp.setText(existingBooking?.tanggalMcu)
        binding.etCatatan.setText(existingBooking?.keluhan)

        if (existingBooking?.jenisKelamin == "Laki-laki") {
            binding.rbLakiLaki.isChecked = true
        } else {
            binding.rbPerempuan.isChecked = true
        }

        // Tandai slot waktu yang sudah dipilih
        selectedTime = existingBooking?.waktuMcu
        viewModel.checkSlotAvailability(existingBooking?.tanggalMcu ?: "")
    }

    private fun setupInputListeners() {
        binding.btnBack.setOnClickListener { finish() }
        binding.btnDaftarSekarang.setOnClickListener { submitForm() }

        // --- PERBAIKAN DI SINI ---
        // Listener untuk Tanggal Lahir
        binding.etTanggalLahir.setOnClickListener {
            showDatePickerDialog { date ->
                binding.etTanggalLahir.setText(date)
            }
        }

        // Listener untuk Tanggal Check-Up
        binding.etTanggalCheckUp.setOnClickListener {
            showDatePickerDialog { date ->
                binding.etTanggalCheckUp.setText(date)
                // Pengecekan ketersediaan HANYA dipanggil di sini
                viewModel.checkSlotAvailability(date)
            }
        }

        // Listener untuk validasi real-time
        binding.etNamaLengkap.doAfterTextChanged { checkFormCompletion() }
        binding.etTanggalLahir.doAfterTextChanged { checkFormCompletion() }
        binding.etTanggalCheckUp.doAfterTextChanged { checkFormCompletion() }
        binding.rgJenisKelamin.setOnCheckedChangeListener { _, _ -> checkFormCompletion() }

        setupTimeSlotListeners()
    }

    private fun setupTimeSlotListeners() {
        timeSlotViews.forEach { (time, textView) ->
            textView.setOnClickListener {
                if (it.isClickable) {
                    selectedTime = time
                    updateSlotAvailability(viewModel.bookedSlots.value)
                    checkFormCompletion()
                }
            }
        }
    }

    private fun checkFormCompletion() {
        val isNamaFilled = binding.etNamaLengkap.text.toString().isNotBlank()
        val isTglLahirFilled = binding.etTanggalLahir.text.toString().isNotBlank()
        val isJenisKelaminSelected = binding.rgJenisKelamin.checkedRadioButtonId != -1
        val isTglCheckUpFilled = binding.etTanggalCheckUp.text.toString().isNotBlank()
        val isTimeSelected = selectedTime != null

        // Tombol akan aktif HANYA jika semua kondisi terpenuhi
        binding.btnDaftarSekarang.isEnabled = isNamaFilled && isTglLahirFilled &&
                isJenisKelaminSelected && isTglCheckUpFilled &&
                isTimeSelected
    }

    private fun observeViewModel() {
        viewModel.bookingState.observe(this) { state ->
            when (state) {
                is BookingState.Loading -> {
                    binding.btnDaftarSekarang.isEnabled = false
                }
                is BookingState.Success -> {
                    binding.btnDaftarSekarang.isEnabled = true
                    // PERBAIKAN DI SINI:
                    val successMessage = if (isEditMode) {
                        "Jadwal berhasil diperbarui!"
                    } else {
                        "Booking berhasil didaftarkan!"
                    }
                    Toast.makeText(this, successMessage, Toast.LENGTH_LONG).show()

                    scheduleAnnualReminder()

                    finish()
                }
                is BookingState.Error -> {
                    binding.btnDaftarSekarang.isEnabled = true
                    Toast.makeText(this, "Error: ${state.message}", Toast.LENGTH_LONG).show()
                }
            }
        }

        lifecycleScope.launch {
            viewModel.bookedSlots.collect { bookedTimes ->
                updateSlotAvailability(bookedTimes)
            }
        }

    }

    private fun updateSlotAvailability(bookedTimes: List<String>) {
        if (selectedTime != null && bookedTimes.contains(selectedTime)) {
            selectedTime = null
        }

        timeSlotViews.forEach { (time, textView) ->
            if (bookedTimes.contains(time)) {
                // --- Slot sudah dibooking ---
                textView.setBackgroundResource(R.drawable.time_slot_unavailable)
                textView.isClickable = false
                textView.setTextColor(Color.parseColor("#BDBDBD"))
            } else {
                // --- Slot tersedia ---
                textView.isClickable = true
                textView.setTextColor(Color.parseColor("#00B7B5"))

                if (time == selectedTime) {
                    textView.setBackgroundResource(R.drawable.time_slot_selected)
                } else {
                    textView.setBackgroundResource(R.drawable.time_slot_available)
                }
            }
        }
    }

    private fun showDatePickerDialog(onDateSelected: (String) -> Unit) {
        val calendar = Calendar.getInstance()
        DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                val selectedDate = Calendar.getInstance()
                selectedDate.set(year, month, dayOfMonth)
                val dateFormat = SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID"))
                val dateString = dateFormat.format(selectedDate.time)
                onDateSelected(dateString)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun submitForm() {
        if (validateInput()) {
            val namaLengkap = binding.etNamaLengkap.text.toString().trim()
            val tanggalLahir = binding.etTanggalLahir.text.toString().trim()
            val tanggalCheckUp = binding.etTanggalCheckUp.text.toString().trim()
            val keluhan = binding.etCatatan.text.toString().trim()
            val selectedRadioButtonId = binding.rgJenisKelamin.checkedRadioButtonId
            val jenisKelamin = findViewById<RadioButton>(selectedRadioButtonId).text.toString()

            // PERBAIKAN DI SINI:
            if (isEditMode) {
                // Jika ini mode EDIT, buat objek baru dengan ID dan userId dari data lama
                val updatedBooking = existingBooking!!.copy(
                    namaPasien = namaLengkap,
                    tanggalLahir = tanggalLahir,
                    jenisKelamin = jenisKelamin,
                    tanggalMcu = tanggalCheckUp,
                    waktuMcu = selectedTime,
                    keluhan = keluhan
                    // status dan timestamp tidak perlu diubah, akan diambil dari data lama
                )
                viewModel.updateBooking(updatedBooking)
            } else {
                // Jika ini mode BUAT BARU, buat objek baru tanpa ID
                val newBooking = Booking(
                    namaPasien = namaLengkap,
                    tanggalLahir = tanggalLahir,
                    jenisKelamin = jenisKelamin,
                    tanggalMcu = tanggalCheckUp,
                    waktuMcu = selectedTime,
                    keluhan = keluhan
                )
                viewModel.submitBooking(newBooking)
            }
        }
    }

    private fun validateInput(): Boolean {
        binding.tilNamaLengkap.error = null
        binding.tilTanggalLahir.error = null
        binding.tilTanggalCheckUp.error = null

        var isValid = true

        if (binding.etNamaLengkap.text.toString().isBlank()) {
            binding.tilNamaLengkap.error = "Nama lengkap tidak boleh kosong"
            isValid = false
        }

        if (binding.etTanggalLahir.text.toString().isBlank()) {
            binding.tilTanggalLahir.error = "Tanggal lahir tidak boleh kosong"
            isValid = false
        }

        if (binding.rgJenisKelamin.checkedRadioButtonId == -1) {
            Toast.makeText(this, "Jenis kelamin harus dipilih", Toast.LENGTH_SHORT).show()
            isValid = false
        }

        if (binding.etTanggalCheckUp.text.toString().isBlank()) {
            binding.tilTanggalCheckUp.error = "Tanggal check-up tidak boleh kosong"
            isValid = false
        }

        if (selectedTime == null) {
            Toast.makeText(this, "Waktu check-up harus dipilih", Toast.LENGTH_SHORT).show()
            isValid = false
        }

         if (binding.etCatatan.text.toString().isBlank()) {
             binding.tilCatatan.error = "Keluhan/Catatan tidak boleh kosong"
             isValid = false
         }

        return isValid
    }

    private fun scheduleAnnualReminder() {
        val reminderRequest = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(365, TimeUnit.DAYS)
            .addTag(ReminderWorker.REMINDER_WORK_TAG)
            .build()

        WorkManager.getInstance(this).enqueue(reminderRequest)
        Toast.makeText(this, "Pengingat tahunan telah diaktifkan", Toast.LENGTH_SHORT).show()
    }


}