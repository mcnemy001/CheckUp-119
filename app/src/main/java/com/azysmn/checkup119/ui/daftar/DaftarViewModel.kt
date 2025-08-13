package com.azysmn.checkup119.ui.daftar

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.azysmn.checkup119.data.local.UserPreferencesRepository
import com.azysmn.checkup119.data.model.Booking
import com.azysmn.checkup119.data.repository.AppRepository
import com.azysmn.checkup119.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class BookingState {
    object Loading : BookingState()
    object Success : BookingState()
    data class Error(val message: String) : BookingState()
}

@HiltViewModel
class DaftarViewModel @Inject constructor(
    private val appRepository: AppRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _bookingState = MutableLiveData<BookingState>()
    val bookingState: LiveData<BookingState> = _bookingState

    private val _bookedSlots = MutableStateFlow<List<String>>(emptyList())
    val bookedSlots = _bookedSlots.asStateFlow()

    fun submitBooking(booking: Booking) {
        _bookingState.value = BookingState.Loading
        viewModelScope.launch {
            // 1. Ambil UID pengguna yang sedang login dari AuthRepository
            val currentUserId = authRepository.getCurrentUserId()

            if (currentUserId == null) {
                _bookingState.value = BookingState.Error("Sesi pengguna tidak valid. Silakan login ulang.")
                return@launch
            }

            // 2. Buat objek booking final dengan UID pengguna
            val finalBooking = booking.copy(userId = currentUserId)

            // 3. Simpan objek final ke repository
            val result = appRepository.createBooking(finalBooking)
            result.onSuccess {
                _bookingState.value = BookingState.Success
            }.onFailure {
                _bookingState.value = BookingState.Error(it.message ?: "Unknown error")
            }
        }
    }

    fun checkSlotAvailability(date: String) {
        viewModelScope.launch {
            // Panggil repository untuk mendapatkan data
            val result = appRepository.getBookedSlotsForDate(date)
            result.onSuccess { bookedTimes ->
                // Jika berhasil, update state dengan daftar waktu yang sudah dibooking
                _bookedSlots.value = bookedTimes
            }.onFailure {
            }
        }
    }

    fun updateBooking(booking: Booking) {
        _bookingState.value = BookingState.Loading
        viewModelScope.launch {
            val result = appRepository.updateBooking(booking)
            result.onSuccess {
                _bookingState.value = BookingState.Success
            }.onFailure {
                // ...
            }
        }
    }
}