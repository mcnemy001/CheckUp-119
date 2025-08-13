package com.azysmn.checkup119.data.model

import android.os.Parcelable
import com.google.firebase.firestore.ServerTimestamp
import kotlinx.parcelize.Parcelize
import java.util.Date

@Parcelize
data class Booking(
    var id: String? = null,
    val namaPasien: String? = null,
    val tanggalLahir: String? = null,
    val jenisKelamin: String? = null,
    val tanggalMcu: String? = null,
    val waktuMcu: String? = null,
    val keluhan: String? = null,
    val userId: String? = null,
    val status: String? = "Menunggu",
    val hasilUrl: String? = null,
    val hasilRingkasan: String? = null,
    @ServerTimestamp
    val timestamp: Date? = null
) : Parcelable
