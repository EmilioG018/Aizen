package com.example.aizen

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import com.google.firebase.auth.FirebaseAuth

class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        Handler(Looper.getMainLooper()).postDelayed({
            val user = FirebaseAuth.getInstance().currentUser

            if (user != null) {
                // ✅ Usuario ya logueado → ir a NextActivity
                startActivity(Intent(this, NextActivity::class.java))
            } else {
                // ✅ Usuario no logueado → ir a Login
                startActivity(Intent(this, LoginActivity::class.java))
            }

            finish()
        }, 4000)
    }
}
