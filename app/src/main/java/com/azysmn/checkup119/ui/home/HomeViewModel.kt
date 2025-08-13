package com.azysmn.checkup119.ui.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val auth: FirebaseAuth // Inject FirebaseAuth
) : ViewModel() {

    private val _userName = MutableLiveData<String>()
    val userName: LiveData<String> = _userName

    init {
        fetchUserName()
    }

    private fun fetchUserName() {
        val currentUser = auth.currentUser
        val name = currentUser?.displayName

        _userName.value = if (!name.isNullOrBlank()) {
            name
        } else {
            "Pengguna"
        }
    }
}