package com.example.aizen

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class NextActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_next)

        // ✅ Botón "Diseñar mi propio reto"
        val btnRetoPropio = findViewById<TextView>(R.id.btnRetoPropio)
        btnRetoPropio.setOnClickListener {
            startActivity(Intent(this, DesignChallengeActivity::class.java))
        }

        // ✅ Botón "Explorar retos"
        val btnExplorarRetos = findViewById<TextView>(R.id.btnExplorarRetos)
        btnExplorarRetos.setOnClickListener {
            startActivity(Intent(this, ExploreChallengesActivity::class.java))
        }

        // ✅ Botón "Cerrar sesión"
        val btnCerrarSesion = findViewById<TextView>(R.id.btnCerrarSesion)
        btnCerrarSesion.setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    // ✅ Cerrar sesión automáticamente cuando la app se cierre por completo
    override fun onDestroy() {
        super.onDestroy()
        FirebaseAuth.getInstance().signOut()
    }
}
