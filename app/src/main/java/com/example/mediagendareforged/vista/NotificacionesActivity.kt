package com.example.mediagendareforged.vista

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.mediagendareforged.R
import com.example.mediagendareforged.adaptador.clsNotificacionesAdaptador
import com.example.mediagendareforged.modelo.dataNotificacion
import com.example.mediagendareforged.presentador.clsNotificacionesPresentador

class NotificacionesActivity : AppCompatActivity() {

    private lateinit var presentador: clsNotificacionesPresentador
    private lateinit var adaptador: clsNotificacionesAdaptador

    private lateinit var btnRegresar: ImageButton
    private lateinit var rcvNotificaciones: RecyclerView
    private lateinit var txtVacio: TextView
    private lateinit var prgCargando: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_notificaciones)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(barras.left, barras.top, barras.right, barras.bottom)
            insets
        }

        btnRegresar = findViewById(R.id.btnRegresar)
        rcvNotificaciones = findViewById(R.id.rcvNotificaciones)
        txtVacio = findViewById(R.id.txtVacio)
        prgCargando = findViewById(R.id.prgCargando)

        presentador = clsNotificacionesPresentador(this)
        adaptador = clsNotificacionesAdaptador(
            { fecha -> presentador.fechaVisible(fecha) },
            { aviso -> presentador.seleccionar(aviso.idCita) }
        )
        rcvNotificaciones.layoutManager = LinearLayoutManager(this)
        rcvNotificaciones.adapter = adaptador

        btnRegresar.setOnClickListener { finish() }
    }

    override fun onResume() {
        super.onResume()
        presentador.cargarNotificaciones()
    }

    fun mostrarCargando(cargando: Boolean) {
        prgCargando.visibility = if (cargando) View.VISIBLE else View.GONE
    }

    fun mostrarNotificaciones(avisos: List<dataNotificacion>) {
        adaptador.actualizar(avisos)
        rcvNotificaciones.visibility = View.VISIBLE
        txtVacio.visibility = View.GONE
    }

    fun mostrarVacio(mensaje: String) {
        adaptador.actualizar(emptyList())
        txtVacio.text = mensaje
        txtVacio.visibility = View.VISIBLE
    }

    fun abrirDetallePaciente(idCita: Int) {
        val intent = Intent(this, DetalleCitaActivity::class.java)
        intent.putExtra("ID_CITA", idCita)
        startActivity(intent)
    }

    fun abrirDetalleMedico(idCita: Int) {
        val intent = Intent(this, DetalleCitaMedicoActivity::class.java)
        intent.putExtra("ID_CITA", idCita)
        startActivity(intent)
    }

    fun mostrarAviso(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
    }

    fun abrirSinConexion() {
        clsNavegacion.abrirSinConexion(this)
    }

    fun abrirSesionExpirada() {
        clsNavegacion.abrirSesionExpirada(this)
    }
}
