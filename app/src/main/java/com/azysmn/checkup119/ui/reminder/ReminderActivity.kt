package com.azysmn.checkup119.ui.reminder

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.work.WorkInfo
import com.azysmn.checkup119.databinding.ActivityReminderBinding

class ReminderActivity : AppCompatActivity() {

    private lateinit var binding: ActivityReminderBinding
    private lateinit var viewModel: ReminderViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityReminderBinding.inflate(layoutInflater)
        setContentView(binding.root)

        window.statusBarColor = Color.parseColor("#FFFFFF")
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR

        // Inisialisasi ViewModel secara manual
        viewModel = ViewModelProvider(this,
            ViewModelProvider.AndroidViewModelFactory.getInstance(application)
        ).get(ReminderViewModel::class.java)

        // ... (setup UI)
        binding.btnBack.setOnClickListener { finish() }

        observeReminderStatus()

        binding.btnNonaktifkan.setOnClickListener {
            viewModel.cancelReminder()
            Toast.makeText(this, "Pengingat telah dinonaktifkan", Toast.LENGTH_SHORT).show()
        }
    }

    private fun observeReminderStatus() {
        viewModel.reminderWorkInfo.observe(this) { workInfos ->
            // Cek apakah ada worker yang sedang terjadwal (ENQUEUED atau RUNNING)
            val isScheduled = workInfos.any { it.state == WorkInfo.State.ENQUEUED || it.state == WorkInfo.State.RUNNING }

            if (isScheduled) {
                binding.tvStatusLabel.text = "Aktif"
                binding.tvReminderDate.text = "Pengingat tahunan telah diatur."
                binding.btnNonaktifkan.isEnabled = true
            } else {
                binding.tvStatusLabel.text = "Tidak Aktif"
                binding.tvReminderDate.text = "Tidak ada pengingat yang diatur."
                binding.btnNonaktifkan.isEnabled = false
            }
        }
    }
}