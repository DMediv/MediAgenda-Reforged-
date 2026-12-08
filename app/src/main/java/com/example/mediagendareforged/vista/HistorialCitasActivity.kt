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
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.mediagendareforged.R
import com.example.mediagendareforged.adaptador.clsCitasAdaptador
import com.example.mediagendareforged.modelo.dataCita
import com.example.mediagendareforged.presentador.clsHistorialCitasPresentador

class HistorialCitasActivity : AppCompatActivity() {

    private lateinit var presentador: clsHistorialCitasPresentador
    private lateinit var adaptador: clsCitasAdaptador

    private lateinit var btnRegresar: ImageButton
    private lateinit var txtFichaTodas: TextView
    private lateinit var txtFichaAtendidas: TextView
    private lateinit var txtFichaCanceladas: TextView
    private lateinit var txtFichaNoAsistio: TextView
    private lateinit var rcvCitas: RecyclerView
    private lateinit var txtVacio: TextView
    private lateinit var prgCargando: ProgressBar
    private lateinit var navInicio: LinearLayout
    private lateinit var navMisCitas: LinearLayout
    private lateinit var navAgendar: LinearLayout
    private lateinit var navPerfil: LinearLayout

    private var filtroActual = clsHistorialCitasPresentador.TODAS

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_historial_citas)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(barras.left, barras.top, barras.right, barras.bottom)
            insets
        }

        enlazarVistas()
        presentador = clsHistorialCitasPresentador(this)

        // Al tocar una cita se abre su detalle (P5); como ya no está activa, no muestra botones
        adaptador = clsCitasAdaptador { idCita -> abrirDetalle(idCita) }
        rcvCitas.layoutManager = LinearLayoutManager(this)
        rcvCitas.adapter = adaptador

        txtFichaTodas.setText(R.string.historial_todas)
        txtFichaAtendidas.setText(R.string.historial_atendidas)
        txtFichaCanceladas.setText(R.string.historial_canceladas)
        txtFichaNoAsistio.setText(R.string.historial_no_asistio)
        pintarFichas()

        configurarListeners()
        clsEstilos.activarDestino(findViewById(R.id.navHistorial))
    }

    override fun onResume() {
        super.onResume()
        presentador.cargarCitas(filtroActual)
    }

    private fun enlazarVistas() {
        btnRegresar = findViewById(R.id.btnRegresar)
        txtFichaTodas = findViewById(R.id.txtFichaTodas)
        txtFichaAtendidas = findViewById(R.id.txtFichaAtendidas)
        txtFichaCanceladas = findViewById(R.id.txtFichaCanceladas)
        txtFichaNoAsistio = findViewById(R.id.txtFichaNoAsistio)
        rcvCitas = findViewById(R.id.rcvCitas)
        txtVacio = findViewById(R.id.txtVacio)
        prgCargando = findViewById(R.id.prgCargando)
        navInicio = findViewById(R.id.navInicio)
        navMisCitas = findViewById(R.id.navMisCitas)
        navAgendar = findViewById(R.id.navAgendar)
        navPerfil = findViewById(R.id.navPerfil)
    }

    private fun configurarListeners() {
        btnRegresar.setOnClickListener { finish() }
        txtFichaTodas.setOnClickListener { elegirFiltro(clsHistorialCitasPresentador.TODAS) }
        txtFichaAtendidas.setOnClickListener { elegirFiltro(clsHistorialCitasPresentador.ATENDIDAS) }
        txtFichaCanceladas.setOnClickListener { elegirFiltro(clsHistorialCitasPresentador.CANCELADAS) }
        txtFichaNoAsistio.setOnClickListener { elegirFiltro(clsHistorialCitasPresentador.NO_ASISTIO) }

        navInicio.setOnClickListener { clsNavegacion.abrirPanelPaciente(this) }
        navMisCitas.setOnClickListener { clsNavegacion.abrirDestinoPaciente(this, MisCitasActivity::class.java) }
        navPerfil.setOnClickListener { clsNavegacion.abrirDestinoPaciente(this, InformacionPersonalActivity::class.java) }
        // Provisional: se conecta en la guía de Agendar cita (P7–P9)
        navAgendar.setOnClickListener { clsNavegacion.abrirDestinoPaciente(this, AgendarCitaActivity::class.java) }
    }

    private fun elegirFiltro(filtro: String) {
        if (filtro == filtroActual) return
        filtroActual = filtro
        pintarFichas()
        presentador.cargarCitas(filtro)
    }

    // «Todas» elegida: azul con texto blanco. Atendidas y Canceladas conservan su color;
    // la elegida lleva borde negro de 2dp.
    private fun pintarFichas() {
        val todas = filtroActual == clsHistorialCitasPresentador.TODAS
        clsEstilos.pintarFicha(txtFichaTodas, if (todas) R.color.azul_primario else R.color.blanco, !todas)
        txtFichaTodas.setTextColor(getColor(if (todas) R.color.blanco else R.color.negro))

        clsEstilos.pintarFicha(txtFichaAtendidas, R.color.estado_atendida,
            filtroActual == clsHistorialCitasPresentador.ATENDIDAS)
        clsEstilos.pintarFicha(txtFichaCanceladas, R.color.estado_cancelada,
            filtroActual == clsHistorialCitasPresentador.CANCELADAS)
        clsEstilos.pintarFicha(txtFichaNoAsistio, R.color.divisor,
            filtroActual == clsHistorialCitasPresentador.NO_ASISTIO)

        // Para el lector de pantalla
        txtFichaTodas.isSelected = todas
        txtFichaAtendidas.isSelected = filtroActual == clsHistorialCitasPresentador.ATENDIDAS
        txtFichaCanceladas.isSelected = filtroActual == clsHistorialCitasPresentador.CANCELADAS
        txtFichaNoAsistio.isSelected = filtroActual == clsHistorialCitasPresentador.NO_ASISTIO
    }

    private fun abrirDetalle(idCita: Int) {
        val intent = Intent(this, DetalleCitaActivity::class.java)
        intent.putExtra("ID_CITA", idCita)
        startActivity(intent)
    }

    fun mostrarCargando(cargando: Boolean) {
        prgCargando.visibility = if (cargando) View.VISIBLE else View.GONE
        if (cargando) {
            rcvCitas.visibility = View.GONE
            txtVacio.visibility = View.GONE
        }
    }

    fun mostrarCitas(citas: List<dataCita>) {
        adaptador.actualizar(citas)
        rcvCitas.scrollToPosition(0)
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
