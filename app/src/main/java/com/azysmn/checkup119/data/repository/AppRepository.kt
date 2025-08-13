package com.azysmn.checkup119.data.repository

import com.azysmn.checkup119.data.model.Booking
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class AppRepository @Inject constructor(private val firestore: FirebaseFirestore) {

    // Fungsi untuk membuat booking baru
    suspend fun createBooking(booking: Booking): Result<Unit> {
        return try {
            firestore.collection("bookings").add(booking).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * FUNGSI: Mengambil semua slot waktu yang sudah dibooking pada tanggal tertentu.
     * Mengembalikan daftar String yang berisi waktu (misal: ["10:00", "11:30"]).
     */
    suspend fun getBookedSlotsForDate(date: String): Result<List<String>> {
        return try {
            val snapshot = firestore.collection("bookings")
                .whereEqualTo("tanggalMcu", date)
                .get()
                .await()
            val bookedTimes = snapshot.documents.mapNotNull { it.getString("waktuMcu") }
            Result.success(bookedTimes)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getAllBookings(userId: String): Flow<List<Booking>> {
        return firestore.collection("bookings")
            .whereEqualTo("userId", userId)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(Booking::class.java).mapIndexed { index, booking ->
                    booking.id = snapshot.documents[index].id
                    booking
                }
            }
    }

    suspend fun cancelBooking(bookingId: String): Result<Unit> {
        return try {
            firestore.collection("bookings").document(bookingId)
                .update("status", "Dibatalkan")
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateBooking(booking: Booking): Result<Unit> {
        return try {
            // Gunakan ID dokumen untuk menimpa data yang ada
            firestore.collection("bookings").document(booking.id!!)
                .set(booking)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }


}