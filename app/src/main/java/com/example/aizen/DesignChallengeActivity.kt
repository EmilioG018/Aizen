package com.example.aizen

import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

class DesignChallengeActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private val userId = FirebaseAuth.getInstance().currentUser?.uid

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_design_challenge)

        val inputNombre = findViewById<EditText>(R.id.nameInput)
        val inputDesc = findViewById<EditText>(R.id.descInput)
        val inputEtapas = findViewById<EditText>(R.id.stageInput)
        val btnGuardar = findViewById<TextView>(R.id.btnGuardarReto)

        btnGuardar.setOnClickListener {

            val nombre = inputNombre.text.toString().trim()
            val descripcion = inputDesc.text.toString().trim()
            val etapas = inputEtapas.text.toString().trim()

            if (nombre.isEmpty() || descripcion.isEmpty() || etapas.isEmpty()) {
                Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (userId == null) {
                Toast.makeText(this, "Error: usuario no autenticado", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val reto = hashMapOf(
                "nombreReto" to nombre,
                "descripcion" to descripcion,
                "etapas" to etapas,
                "diasTotales" to 10,
                "diasCompletados" to 0,
                "ultimoDiaMarcado" to "",
                "historial" to emptyMap<String, String>(),
                "tipo" to "personalizado"
            )

            db.collection("retosActivos").document(userId)
                .set(reto, SetOptions.merge())   // ✅ NO BORRA PROGRESO
                .addOnSuccessListener {
                    Toast.makeText(this, "Reto guardado correctamente", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this, ProgressActivity::class.java))
                    finish()
                }
                .addOnFailureListener { e ->
                    Toast.makeText(this, "Error al guardar: ${e.message}", Toast.LENGTH_LONG).show()
                }
        }
    }
}
