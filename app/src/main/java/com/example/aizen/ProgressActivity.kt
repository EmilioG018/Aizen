package com.example.aizen

import android.animation.ObjectAnimator
import android.os.Bundle
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.*

class ProgressActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private val userId = FirebaseAuth.getInstance().currentUser?.uid
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_progress)

        val percent = findViewById<TextView>(R.id.progressPercent)
        val bar = findViewById<ProgressBar>(R.id.progressBar)
        val list = findViewById<TextView>(R.id.daysList)
        val btnMarcar = findViewById<TextView>(R.id.btnMarcarDia)
        val btnReiniciar = findViewById<TextView>(R.id.btnReiniciar)

        val nombre = findViewById<TextView>(R.id.retoNombre)
        val descripcion = findViewById<TextView>(R.id.retoDescripcion)
        val faltan = findViewById<TextView>(R.id.retoFaltan)
        val mensaje = findViewById<TextView>(R.id.retoMensaje)

        if (userId == null) {
            Toast.makeText(this, "Error: usuario no autenticado", Toast.LENGTH_SHORT).show()
            return
        }

        cargarProgreso(percent, bar, list, nombre, descripcion, faltan, mensaje, btnMarcar, btnReiniciar)

        btnMarcar.setOnClickListener {
            marcarDia(percent, bar, list, nombre, descripcion, faltan, mensaje, btnMarcar, btnReiniciar)
        }

        btnReiniciar.setOnClickListener {
            reiniciarReto()
        }
    }

    private fun cargarProgreso(
        percent: TextView,
        bar: ProgressBar,
        list: TextView,
        nombre: TextView,
        descripcion: TextView,
        faltan: TextView,
        mensaje: TextView,
        btnMarcar: TextView,
        btnReiniciar: TextView
    ) {
        db.collection("retosActivos").document(userId!!)
            .get()
            .addOnSuccessListener { doc ->

                if (!doc.exists()) return@addOnSuccessListener

                val diasTotales = doc.getLong("diasTotales") ?: 10
                val diasCompletados = doc.getLong("diasCompletados") ?: 0
                val ultimoDia = doc.getString("ultimoDiaMarcado")
                val historial = doc.get("historial") as? Map<String, String> ?: emptyMap()

                val nombreReto = doc.getString("nombreReto") ?: ""
                val descripcionReto = doc.getString("descripcion") ?: ""

                nombre.text = nombreReto
                descripcion.text = descripcionReto

                val porcentaje = ((diasCompletados.toDouble() / diasTotales) * 100).toInt()

                percent.text = "$porcentaje%"
                animarBarra(bar, porcentaje)

                val faltanDias = diasTotales - diasCompletados
                faltan.text = "Faltan $faltanDias días"

                mensaje.text = generarMensaje(porcentaje)

                val builder = StringBuilder()
                for (i in 1..diasTotales) {
                    builder.append("Día $i: ")
                    if (i <= diasCompletados) {
                        val fecha = historial[i.toString()] ?: "✅"
                        builder.append("✅ ($fecha)")
                    } else {
                        builder.append("❌")
                    }
                    builder.append("\n")
                }
                list.text = builder.toString()

                val hoy = dateFormat.format(Date())
                btnMarcar.isEnabled = hoy != ultimoDia

                if (diasCompletados == diasTotales) {
                    btnMarcar.isEnabled = false
                    btnReiniciar.visibility = TextView.VISIBLE
                } else {
                    btnReiniciar.visibility = TextView.GONE
                }
            }
    }

    private fun marcarDia(
        percent: TextView,
        bar: ProgressBar,
        list: TextView,
        nombre: TextView,
        descripcion: TextView,
        faltan: TextView,
        mensaje: TextView,
        btnMarcar: TextView,
        btnReiniciar: TextView
    ) {
        val hoy = dateFormat.format(Date())

        db.collection("retosActivos").document(userId!!)
            .get()
            .addOnSuccessListener { doc ->

                val diasTotales = doc.getLong("diasTotales") ?: 10
                var diasCompletados = doc.getLong("diasCompletados") ?: 0

                if (diasCompletados >= diasTotales) return@addOnSuccessListener

                diasCompletados++

                val historial = (doc.get("historial") as? Map<String, String>)?.toMutableMap()
                    ?: mutableMapOf()

                historial[diasCompletados.toString()] = hoy

                db.collection("retosActivos").document(userId!!)
                    .update(
                        mapOf(
                            "diasCompletados" to diasCompletados,
                            "ultimoDiaMarcado" to hoy,
                            "historial" to historial
                        )
                    )
                    .addOnSuccessListener {
                        cargarProgreso(percent, bar, list, nombre, descripcion, faltan, mensaje, btnMarcar, btnReiniciar)
                    }
            }
    }

    private fun reiniciarReto() {
        db.collection("retosActivos").document(userId!!)
            .update(
                mapOf(
                    "diasCompletados" to 0,
                    "ultimoDiaMarcado" to "",
                    "historial" to emptyMap<String, String>()
                )
            )
            .addOnSuccessListener {
                Toast.makeText(this, "Reto reiniciado", Toast.LENGTH_SHORT).show()
                recreate()
            }
    }

    private fun animarBarra(bar: ProgressBar, porcentaje: Int) {
        ObjectAnimator.ofInt(bar, "progress", porcentaje).apply {
            duration = 600
            start()
        }
    }

    private fun generarMensaje(porcentaje: Int): String {
        return when {
            porcentaje == 0 -> "Hoy es un gran día para empezar."
            porcentaje < 30 -> "Buen inicio, sigue así."
            porcentaje < 60 -> "Vas muy bien, no te detengas."
            porcentaje < 90 -> "¡Ya casi lo logras!"
            porcentaje < 100 -> "Estás a un paso de completar tu reto."
            else -> "¡Reto completado! Eres increíble."
        }
    }
}
