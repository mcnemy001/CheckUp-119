package com.azysmn.checkup119.ui.jadwal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.azysmn.checkup119.data.model.Booking
import com.azysmn.checkup119.data.repository.AppRepository
import com.azysmn.checkup119.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

@HiltViewModel
class JadwalViewModel @Inject constructor(
    private val appRepository: AppRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _bookings = MutableStateFlow<List<Booking>>(emptyList())
    val bookings = _bookings.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading = _isLoading.asStateFlow()

    init {
        observeAuthState()
    }

    private fun observeAuthState() {
        viewModelScope.launch {
            authRepository.getAuthState().collectLatest { user ->
                _isLoading.value = true
                if (user != null) {
                    appRepository.getAllBookings(user.uid).collect { bookingList ->
                        // PERBAIKAN DI SINI:
                        // Hapus filter dan langsung urutkan daftar lengkapnya
                        _bookings.value = sortBookingsForJadwal(bookingList)
                        _isLoading.value = false
                    }
                } else {
                    _bookings.value = emptyList()
                    _isLoading.value = false
                }
            }
        }
    }

    fun cancelBooking(bookingId: String) {
        viewModelScope.launch {
            appRepository.cancelBooking(bookingId)
        }
    }

    // Fungsi sortBookingsForJadwal Anda sudah benar, tidak perlu diubah.
    private fun sortBookingsForJadwal(bookings: List<Booking>): List<Booking> {
        val dateFormat = SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID"))
        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }.time

        return bookings.sortedWith(
            compareBy<Booking> { booking ->
                when (booking.status) {
                    "Menunggu" -> {
                        val bookingDate = try { dateFormat.parse(booking.tanggalMcu ?: "") } catch (e: Exception) { null }
                        if (bookingDate != null && bookingDate.before(today)) 1 else 0
                    }
                    "Dibatalkan" -> 2 // <-- Logika ini sudah benar, akan menaruhnya di bawah
                    else -> 1
                }
            }
                .thenBy { booking ->
                    try {
                        dateFormat.parse(booking.tanggalMcu ?: "")
                    } catch (e: Exception) { Date(Long.MAX_VALUE) }
                }
                .thenByDescending { booking ->
                    try {
                        dateFormat.parse(booking.tanggalMcu ?: "")
                    } catch (e: Exception) { Date(0) }
                }
        )
    }
}