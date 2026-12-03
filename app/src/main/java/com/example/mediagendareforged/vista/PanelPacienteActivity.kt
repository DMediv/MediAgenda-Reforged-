package com.example.mediagendareforged.vista

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.mediagendareforged.R
import com.example.mediagendareforged.presentador.clsPanelPacientePresentador

class PanelPacienteActivity : AppCompatActivity() {

    private val permisoNotificaciones =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    private lateinit var presentador: clsPanelPacientePresentador

    private lateinit var btnCerrarSesion: ImageButton
    private lateinit var btnNotificaciones: ImageButton
    private lateinit var txtNoLeidas: TextView
    private lateinit var txtSaludo: TextView
    private lateinit var lytProximaCita: LinearLayout
    private lateinit var txtCitaMes: TextView
    private lateinit var txtCitaDia: TextView
    private lateinit var txtCitaHora: TextView
    private lateinit var txtCitaPersona: TextView
    private lateinit var txtCitaDetalle: TextView
    private lateinit var txtCitaEstado: TextView
    private lateinit var txtSinCitas: TextView
    private lateinit var lytAccesoInfo: LinearLayout
    private lateinit var lytAccesoMisCitas: LinearLayout
    private lateinit var lytAccesoAgendar: LinearLayout
    private lateinit var lytAccesoHistorial: LinearLayout
    private lateinit var navMisCitas: LinearLayout
    private lateinit var navAgendar: LinearLayout
    private lateinit var navHistorial: LinearLayout
    private lateinit var navPerfil: LinearLayout
    private lateinit var prgCargando: ProgressBar

    private var idProximaCita = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_panel_paciente)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(barras.left, barras.top, barras.right, barras.bottom)
            insets
        }

        enlazarVistas()
        presentador = clsPanelPacientePresentador(this)
        configurarListeners()
        clsEstilos.activarDestino(findViewById(R.id.navInicio))

        if (savedInstanceState == null) {
            pedirPermisoNotificaciones()
            presentador.registrarDispositivo()
        }

        val nombre = intent.getStringExtra("NOMBRE") ?: ""
        if (nombre.isNotEmpty()) mostrarSaludo(nombre.split(" ").first())
    }

    override fun onResume() {
        super.onResume()
        presentador.cargarPanel()
    }

    private fun enlazarVistas() {
        btnCerrarSesion = findViewById(R.id.btnCerrarSesion)
        btnNotificaciones = findViewById(R.id.btnNotificaciones)
        txtNoLeidas = findViewById(R.id.txtNoLeidas)
        txtSaludo = findViewById(R.id.txtSaludo)
        lytProximaCita = findViewById(R.id.lytProximaCita)
        txtCitaMes = findViewById(R.id.txtCitaMes)
        txtCitaDia = findViewById(R.id.txtCitaDia)
        txtCitaHora = findViewById(R.id.txtCitaHora)
        txtCitaPersona = findViewById(R.id.txtCitaPersona)
        txtCitaDetalle = findViewById(R.id.txtCitaDetalle)
        txtCitaEstado = findViewById(R.id.txtCitaEstado)
        txtSinCitas = findViewById(R.id.txtSinCitas)
        lytAccesoInfo = findViewById(R.id.lytAccesoInfo)
        lytAccesoMisCitas = findViewById(R.id.lytAccesoMisCitas)
        lytAccesoAgendar = findViewById(R.id.lytAccesoAgendar)
        lytAccesoHistorial = findViewById(R.id.lytAccesoHistorial)
        navMisCitas = findViewById(R.id.navMisCitas)
        navAgendar = findViewById(R.id.navAgendar)
        navHistorial = findViewById(R.id.navHistorial)
        navPerfil = findViewById(R.id.navPerfil)
        prgCargando = findViewById(R.id.prgCargando)
    }

    private fun configurarListeners() {
        btnCerrarSesion.setOnClickListener { presentador.cerrarSesion() }
        btnNotificaciones.setOnClickListener {
            startActivity(Intent(this, NotificacionesActivity::class.java))
        }

        lytProximaCita.setOnClickListener {
            if (idProximaCita != 0) {
                val intent = Intent(this, DetalleCitaActivity::class.java)
                intent.putExtra("ID_CITA", idProximaCita)
                startActivity(intent)
            }
        }
        txtSinCitas.setOnClickListener { presentador.cargarPanel() }
        lytAccesoMisCitas.setOnClickListener { clsNavegacion.abrirDestinoPaciente(this, MisCitasActivity::class.java) }
        navMisCitas.setOnClickListener { clsNavegacion.abrirDestinoPaciente(this, MisCitasActivity::class.java) }
        lytAccesoInfo.setOnClickListener { clsNavegacion.abrirDestinoPaciente(this, InformacionPersonalActivity::class.java) }
        navPerfil.setOnClickListener { clsNavegacion.abrirDestinoPaciente(this, InformacionPersonalActivity::class.java) }
        lytAccesoAgendar.setOnClickListener { clsNavegacion.abrirDestinoPaciente(this, AgendarCitaActivity::class.java) }
        navAgendar.setOnClickListener { clsNavegacion.abrirDestinoPaciente(this, AgendarCitaActivity::class.java) }
        lytAccesoHistorial.setOnClickListener { clsNavegacion.abrirDestinoPaciente(this, HistorialCitasActivity::class.java) }
        navHistorial.setOnClickListener { clsNavegacion.abrirDestinoPaciente(this, HistorialCitasActivity::class.java) }

    }

    fun mostrarCargando(cargando: Boolean) {
        prgCargando.visibility = if (cargando) View.VISIBLE else View.GONE
        btnCerrarSesion.isEnabled = !cargando
    }

    fun mostrarSaludo(nombre: String) {
        txtSaludo.text = getString(R.string.panel_saludo, nombre)
    }

    fun mostrarProximaCita(idCita: Int, mes: String, dia: String, hora: String,
                           medico: String, detalle: String, estado: String) {
        idProximaCita = idCita
        txtCitaMes.text = mes
        txtCitaDia.text = dia
        txtCitaHora.text = hora
        txtCitaPersona.text = medico
        txtCitaDetalle.text = detalle
        clsEstilos.pintarEstado(txtCitaEstado, estado)
        lytProximaCita.visibility = View.VISIBLE
        txtSinCitas.visibility = View.GONE
    }

    fun mostrarSinCitas() {
        idProximaCita = 0
        lytProximaCita.visibility = View.GONE
        txtSinCitas.text = getString(R.string.panel_sin_citas)
        txtSinCitas.visibility = View.VISIBLE
    }

    fun mostrarErrorCitas(mensaje: String) {
        idProximaCita = 0
        lytProximaCita.visibility = View.GONE
        txtSinCitas.text = getString(R.string.panel_error_citas, mensaje)
        txtSinCitas.visibility = View.VISIBLE
    }


    fun mostrarNoLeidas(total: Int) {
        txtNoLeidas.text = if (total > 99) "99+" else total.toString()
        txtNoLeidas.visibility = if (total > 0) View.VISIBLE else View.GONE
    }

    private fun pedirPermisoNotificaciones() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            permisoNotificaciones.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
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
    fun abrirLogin() {
        clsNavegacion.abrirLogin(this)
    }
}
