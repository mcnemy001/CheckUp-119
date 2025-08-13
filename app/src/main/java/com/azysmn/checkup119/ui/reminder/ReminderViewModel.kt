package com.azysmn.checkup119.ui.reminder

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.azysmn.checkup119.workers.ReminderWorker

class ReminderViewModel(application: Application) : AndroidViewModel(application) {

    private val workManager = WorkManager.getInstance(application)
    val reminderWorkInfo: LiveData<List<WorkInfo>>

    init {
        // Ambil informasi tentang worker dengan tag spesifik
        reminderWorkInfo = workManager.getWorkInfosByTagLiveData(ReminderWorker.REMINDER_WORK_TAG)
    }

    fun cancelReminder() {
        // Batalkan semua worker dengan tag spesifik
        workManager.cancelAllWorkByTag(ReminderWorker.REMINDER_WORK_TAG)
    }
}