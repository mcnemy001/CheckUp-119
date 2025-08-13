package com.azysmn.checkup119.ui.splash

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.azysmn.checkup119.ui.auth.LoginActivity
import com.azysmn.checkup119.ui.home.HomeActivity
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
@SuppressLint("CustomSplashScreen")
class SplashActivity : AppCompatActivity() {


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Cek status login pengguna saat ini dari Firebase
        val firebaseUser = FirebaseAuth.getInstance().currentUser

        if (firebaseUser != null) {
            // Jika tidak null, berarti pengguna sudah login
            // Langsung arahkan ke Halaman Utama
            startActivity(Intent(this, HomeActivity::class.java))
        } else {
            // Jika null, berarti belum ada yang login
            // Arahkan ke Halaman Login
            startActivity(Intent(this, LoginActivity::class.java))
        }

        finish()
    }
}