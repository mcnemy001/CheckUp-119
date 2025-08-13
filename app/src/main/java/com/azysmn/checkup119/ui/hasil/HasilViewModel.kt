package com.azysmn.checkup119.ui.hasil

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.azysmn.checkup119.data.model.Booking
import com.azysmn.checkup119.data.repository.AppRepository
import com.azysmn.checkup119.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest // <-- Pastikan import ini ada
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

@HiltViewModel
class HasilViewModel @Inject constructor(
    private val appRepository: AppRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _hasilList = MutableStateFlow<List<Booking>>(emptyList())
    val hasilList = _hasilList.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading = _isLoading.asStateFlow()

    init {
        // Panggil fungsi yang mendengarkan status login
        observeAuthState()
    }

    /**
     * FUNGSI DIPERBARUI: Menggunakan getAuthState untuk mendengarkan status login.
     * Ini akan memperbaiki bug "data hilang" dan membuat data real-time.
     */
    private fun observeAuthState() {
        viewModelScope.launch {
            authRepository.getAuthState().collectLatest { user ->
                _isLoading.value = true
                if (user != null) {
                    // Jika pengguna login, ambil semua datanya
                    appRepository.getAllBookings(user.uid).collect { allBookings ->
                        // Saring dan urutkan sesuai logika halaman Hasil
                        _hasilList.value = filterAndSortForHasil(allBookings)
                        _isLoading.value = false
                    }
                } else {
                    // Jika tidak ada pengguna, kosongkan daftar
                    _hasilList.value = emptyList()
                    _isLoading.value = false
                }
            }
        }
    }

    /**
     * FUNGSI DIPERBARUI: Logika filter dan urutan yang benar untuk halaman Hasil.
     */
    private fun filterAndSortForHasil(bookings: List<Booking>): List<Booking> {
        val dateFormat = SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID"))
        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }.time

        // 1. Saring dulu: HANYA buang yang statusnya "Dibatalkan"
        val filteredList = bookings.filter { it.status != "Dibatalkan" }

        // 2. Urutkan hasil saringan
        return filteredList.sortedWith(
            // Aturan #1: Prioritaskan berdasarkan status "Selesai" vs "Menunggu"
            compareBy<Booking> { booking ->
                // Cek apakah tanggalnya sudah lewat
                val isCompleted = try {
                    val bookingDate = dateFormat.parse(booking.tanggalMcu ?: "")
                    bookingDate != null && bookingDate.before(today)
                } catch (e: Exception) { false }

                // Prioritas 0 untuk Menunggu, 1 untuk Selesai
                if (isCompleted) 1 else 0
            }
                // Aturan #2: Jika status sama, urutkan berdasarkan yang terbaru
                .thenByDescending { it.timestamp }
        )
    }
}