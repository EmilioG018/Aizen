package com.example.aizen

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

class ExploreChallengesActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private val userId = FirebaseAuth.getInstance().currentUser?.uid

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_explore_challenges)

        val btnLectura = findViewById<Button>(R.id.btnLectura)
        val btnMeditacion = findViewById<Button>(R.id.btnMeditacion)
        val btnEjercicio = findViewById<Button>(R.id.btnEjercicio)
        val btnGratitud = findViewById<Button>(R.id.btnGratitud)
        val btnAgua = findViewById<Button>(R.id.btnAgua)
        val btnPalabra = findViewById<Button>(R.id.btnPalabra)
        val btnEstiramientos = findViewById<Button>(R.id.btnEstiramientos)
        val btnDigital = findViewById<Button>(R.id.btnDigital)
        val btnDibujo = findViewById<Button>(R.id.btnDibujo)
        val btnEscritura = findViewById<Button>(R.id.btnEscritura)
        val btnInstrumento = findViewById<Button>(R.id.btnInstrumento)

        btnLectura.setOnClickListener {
            guardarReto("Hábito de lectura diaria", "Lee un poco cada día.", 10)
        }

        btnMeditacion.setOnClickListener {
            guardarReto("Meditación diaria", "Medita para mejorar tu bienestar.", 10)
        }

        btnEjercicio.setOnClickListener {
            guardarReto("Ejercicio ligero", "Muévete un poco cada día.", 12)
        }

        btnGratitud.setOnClickListener {
            guardarReto("Diario de gratitud", "Escribe algo por lo que agradeces.", 14)
        }

        btnAgua.setOnClickListener {
            guardarReto("Beber agua suficiente", "Mantente hidratado todos los días.", 7)
        }

        btnPalabra.setOnClickListener {
            guardarReto("Aprender una nueva palabra", "Expande tu vocabulario.", 15)
        }

        btnEstiramientos.setOnClickListener {
            guardarReto("Rutina de estiramientos", "Estira tu cuerpo diariamente.", 10)
        }

        btnDigital.setOnClickListener {
            guardarReto("Desconexión digital", "Reduce tu uso del celular.", 5)
        }

        btnDibujo.setOnClickListener {
            guardarReto("Practicar dibujo diario", "Dibuja algo cada día.", 20)
        }

        btnEscritura.setOnClickListener {
            guardarReto("Desafío de escritura creativa", "Escribe algo nuevo cada día.", 14)
        }

        btnInstrumento.setOnClickListener {
            guardarReto("Aprender a tocar un instrumento", "Practica tu instrumento favorito.", 21)
        }
    }

    private fun guardarReto(nombre: String, descripcion: String, diasTotales: Int) {
        if (userId == null) return

        val reto = hashMapOf(
            "nombreReto" to nombre,
            "descripcion" to descripcion,
            "diasTotales" to diasTotales,
            "diasCompletados" to 0,
            "ultimoDiaMarcado" to "",
            "historial" to emptyMap<String, String>(),
            "tipo" to "predefinido"
        )

        db.collection("retosActivos").document(userId!!)
            .set(reto, SetOptions.merge())   // ✅ NO BORRA PROGRESO
            .addOnSuccessListener {
                startActivity(Intent(this, ProgressActivity::class.java))
                finish()
            }
    }
}
