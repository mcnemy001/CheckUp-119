package com.azysmn.checkup119.ui.splash

import androidx.lifecycle.ViewModel
import com.azysmn.checkup119.data.local.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    val userPreferencesRepository: UserPreferencesRepository
) : ViewModel()