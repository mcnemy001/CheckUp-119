package com.azysmn.checkup119.ui.home

import android.Manifest
import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.PopupMenu
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.azysmn.checkup119.R
import com.azysmn.checkup119.databinding.ActivityHomeBinding
import com.azysmn.checkup119.ui.auth.LoginActivity
import com.azysmn.checkup119.ui.daftar.DaftarActivity
import com.azysmn.checkup119.ui.hasil.HasilActivity
import com.azysmn.checkup119.ui.jadwal.JadwalActivity
import com.azysmn.checkup119.ui.reminder.ReminderActivity
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding
    private val viewModel: HomeViewModel by viewModels()

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            //do nothing
        } else {
            Toast.makeText(this, "Izin notifikasi ditolak", Toast.LENGTH_SHORT).show()
        }
    }

    private fun askNotificationPermission() {
        // Hanya dijalankan untuk Android 13 (Tiramisu) atau lebih baru
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        window.statusBarColor = Color.parseColor("#FFFFFF")
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR

        askNotificationPermission()

        setupNavigationListeners()
        observeViewModel()

        setupProfileMenu()
    }

    private fun setupProfileMenu() {
        binding.ivProfile.setOnClickListener { view ->
            // Buat PopupMenu
            val popup = PopupMenu(this, view)
            popup.menuInflater.inflate(R.menu.home_menu, popup.menu)

            // Listener untuk item menu
            popup.setOnMenuItemClickListener { menuItem ->
                when (menuItem.itemId) {
                    R.id.action_logout -> {
                        FirebaseAuth.getInstance().signOut()

                        val intent = Intent(this, LoginActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        startActivity(intent)
                        Toast.makeText(this, "Anda telah keluar", Toast.LENGTH_SHORT).show()
                        true
                    }
                    else -> false
                }
            }
            popup.show()
        }
    }

    private fun observeViewModel() {
        viewModel.userName.observe(this) { name ->
            binding.tvGreeting.text = "Selamat Datang 👋, $name"
        }
    }

    private fun setupNavigationListeners() {
        // Navigasi ke Halaman Daftar Check-Up
        binding.cardDaftarCheckUp.setOnClickListener {
            val intent = Intent(this, DaftarActivity::class.java)
            startActivity(intent)
        }

        // Navigasi ke Halaman Jadwal Saya
        binding.cardJadwalSaya.setOnClickListener {
            val intent = Intent(this, JadwalActivity::class.java)
            startActivity(intent)
        }

        // Navigasi ke Halaman Hasil Check-Up
        binding.cardHasilCheckUp.setOnClickListener {
            val intent = Intent(this, HasilActivity::class.java)
            startActivity(intent)
        }

        // Navigasi ke Halaman Pengingat
        binding.cardPengingat.setOnClickListener {
            val intent = Intent(this, ReminderActivity::class.java)
            startActivity(intent)
        }
    }
}