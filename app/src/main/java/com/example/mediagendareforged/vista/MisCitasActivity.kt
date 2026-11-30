package com.example.mediagendareforged.vista

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.mediagendareforged.R
import com.example.mediagendareforged.adaptador.clsCitasAdaptador
import com.example.mediagendareforged.modelo.dataCita
import com.example.mediagendareforged.presentador.clsMisCitasPresentador

class MisCitasActivity : AppCompatActivity() {

    private lateinit var presentador: clsMisCitasPresentador
    private lateinit var adaptador: clsCitasAdaptador

    private lateinit var btnRegresar: ImageButton
    private lateinit var rcvCitas: RecyclerView
    private lateinit var txtVacio: TextView
    private lateinit var prgCargando: ProgressBar
    private lateinit var btnAgendar: AppCompatButton
    private lateinit var navInicio: LinearLayout
    private lateinit var navAgendar: LinearLayout
    private lateinit var navHistorial: LinearLayout
    private lateinit var navPerfil: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_mis_citas)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(barras.left, barras.top, barras.right, barras.bottom)
            insets
        }

        enlazarVistas()
        presentador = clsMisCitasPresentador(this)

        // Al tocar una tarjeta se abre su detalle (P5)
        adaptador = clsCitasAdaptador { idCita -> abrirDetalle(idCita) }
        rcvCitas.layoutManager = LinearLayoutManager(this)
        rcvCitas.adapter = adaptador

        configurarListeners()
        clsEstilos.activarDestino(findViewById(R.id.navMisCitas))
    }

    // Se recarga al volver del detalle (por ejemplo, después de cancelar)
    override fun onResume() {
        super.onResume()
        presentador.cargarCitas()
    }

    private fun enlazarVistas() {
        btnRegresar = findViewById(R.id.btnRegresar)
        rcvCitas = findViewById(R.id.rcvCitas)
        txtVacio = findViewById(R.id.txtVacio)
        prgCargando = findViewById(R.id.prgCargando)
        btnAgendar = findViewById(R.id.btnAgendar)
        navInicio = findViewById(R.id.navInicio)
        navAgendar = findViewById(R.id.navAgendar)
        navHistorial = findViewById(R.id.navHistorial)
        navPerfil = findViewById(R.id.navPerfil)
    }

    private fun configurarListeners() {
        btnRegresar.setOnClickListener { finish() }
        navInicio.setOnClickListener { clsNavegacion.abrirPanelPaciente(this) }
        navPerfil.setOnClickListener { clsNavegacion.abrirDestinoPaciente(this, InformacionPersonalActivity::class.java) }
        btnAgendar.setOnClickListener { clsNavegacion.abrirDestinoPaciente(this, AgendarCitaActivity::class.java) }
        navAgendar.setOnClickListener { clsNavegacion.abrirDestinoPaciente(this, AgendarCitaActivity::class.java) }
        navHistorial.setOnClickListener { clsNavegacion.abrirDestinoPaciente(this, HistorialCitasActivity::class.java) }
    }

    private fun abrirDetalle(idCita: Int) {
        val intent = Intent(this, DetalleCitaActivity::class.java)
        intent.putExtra("ID_CITA", idCita)
        startActivity(intent)
    }

    fun mostrarCargando(cargando: Boolean) {
        prgCargando.visibility = if (cargando) View.VISIBLE else View.GONE
    }

    fun mostrarCitas(citas: List<dataCita>) {
        adaptador.actualizar(citas)
        rcvCitas.visibility = View.VISIBLE
        txtVacio.visibility = View.GONE
    }

    fun mostrarVacio(mensaje: String) {
        adaptador.actualizar(emptyList())
        rcvCitas.visibility = View.GONE
        txtVacio.text = mensaje
        txtVacio.visibility = View.VISIBLE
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
