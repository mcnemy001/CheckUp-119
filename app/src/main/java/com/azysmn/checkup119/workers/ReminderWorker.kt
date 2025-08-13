package com.azysmn.checkup119.workers

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.azysmn.checkup119.R
import com.azysmn.checkup119.ui.splash.SplashActivity // Arahkan ke SplashActivity agar alurnya benar

class ReminderWorker(
    private val context: Context,
    workerParams: WorkerParameters
) : Worker(context, workerParams) {

    // Anotasi @RequiresPermission bisa dihapus karena kita sudah cek manual di dalam
    override fun doWork(): Result {
        Log.d("ReminderWorker", "doWork: Worker dimulai.")

        // Buat channel notifikasi (wajib untuk Android 8.0+)
        createNotificationChannel()

        // Buat intent untuk membuka aplikasi saat notifikasi diklik
        val intent = Intent(context, SplashActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT // Flag yang lebih robust
        )

        // Buat notifikasi
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_name)
            .setContentTitle("Waktunya Check-Up Tahunan!")
            .setContentText("Sudah setahun sejak check-up terakhir Anda. Ayo jadwalkan lagi.")
            .setPriority(NotificationCompat.PRIORITY_HIGH) // Gunakan HIGH untuk membuatnya lebih terlihat
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        // Cek izin sebelum menampilkan notifikasi
        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            Log.e("ReminderWorker", "Izin notifikasi tidak diberikan. Tidak bisa menampilkan notifikasi.")
            // Meskipun notifikasi gagal, anggap worker sukses agar tidak dijadwalkan ulang terus menerus.
            return Result.success()
        }

        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        Log.d("ReminderWorker", "Notifikasi seharusnya sudah ditampilkan.")

        return Result.success()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Pengingat CheckUp" // Nama yang akan dilihat pengguna
            val descriptionText = "Channel untuk pengingat check-up tahunan"
            val importance = NotificationManager.IMPORTANCE_HIGH // Gunakan HIGH
            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                description = descriptionText
            }
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    companion object {
        const val CHANNEL_ID = "checkup_reminder_channel"
        const val NOTIFICATION_ID = 119
        const val REMINDER_WORK_TAG = "annual_checkup_reminder"
    }
}