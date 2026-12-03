package com.example.mediagendareforged.vista

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.mediagendareforged.R
import com.example.mediagendareforged.presentador.clsInformacionPersonalPresentador

class InformacionPersonalActivity : AppCompatActivity() {

    private lateinit var presentador: clsInformacionPersonalPresentador

    private lateinit var btnRegresar: ImageButton
    private lateinit var scrContenido: ScrollView
    private lateinit var txtIniciales: TextView
    private lateinit var txtNombre: TextView
    private lateinit var txtUsuario: TextView
    private lateinit var lytDatos: LinearLayout
    private lateinit var btnEditar: AppCompatButton
    private lateinit var btnDatosMedicos: AppCompatButton
    private lateinit var prgCargando: ProgressBar
    private lateinit var navInicio: LinearLayout
    private lateinit var navMisCitas: LinearLayout
    private lateinit var navAgendar: LinearLayout
    private lateinit var navHistorial: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_informacion_personal)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(barras.left, barras.top, barras.right, barras.bottom)
            insets
        }

        enlazarVistas()
        presentador = clsInformacionPersonalPresentador(this)
        configurarListeners()
        clsEstilos.activarDestino(findViewById(R.id.navPerfil))
    }

    // Se recarga al volver de "Editar", así se ven los datos nuevos
    override fun onResume() {
        super.onResume()
        presentador.cargarPerfil()
    }

    private fun enlazarVistas() {
        btnRegresar = findViewById(R.id.btnRegresar)
        scrContenido = findViewById(R.id.scrContenido)
        txtIniciales = findViewById(R.id.txtIniciales)
        txtNombre = findViewById(R.id.txtNombre)
        txtUsuario = findViewById(R.id.txtUsuario)
        lytDatos = findViewById(R.id.lytDatos)
        btnEditar = findViewById(R.id.btnEditar)
        btnDatosMedicos = findViewById(R.id.btnDatosMedicos)
        prgCargando = findViewById(R.id.prgCargando)
        navInicio = findViewById(R.id.navInicio)
        navMisCitas = findViewById(R.id.navMisCitas)
        navAgendar = findViewById(R.id.navAgendar)
        navHistorial = findViewById(R.id.navHistorial)
    }

    private fun configurarListeners() {
        btnRegresar.setOnClickListener { finish() }
        btnEditar.setOnClickListener {
            startActivity(Intent(this, EditarInformacionActivity::class.java))
        }
        btnDatosMedicos.setOnClickListener {
            startActivity(Intent(this, EditarDatosMedicosActivity::class.java))
        }

        navInicio.setOnClickListener { clsNavegacion.abrirPanelPaciente(this) }
        navMisCitas.setOnClickListener { clsNavegacion.abrirDestinoPaciente(this, MisCitasActivity::class.java) }
        navAgendar.setOnClickListener { clsNavegacion.abrirDestinoPaciente(this, AgendarCitaActivity::class.java) }
        navHistorial.setOnClickListener { clsNavegacion.abrirDestinoPaciente(this, HistorialCitasActivity::class.java) }
    }

    fun mostrarCargando(cargando: Boolean) {
        prgCargando.visibility = if (cargando) View.VISIBLE else View.GONE
    }

    fun mostrarPerfil(nombre: String, usuario: String, fechaNacimiento: String, genero: String,
                      telefono: String, direccion: String, correo: String) {
        txtIniciales.text = clsEstilos.iniciales(nombre)
        txtNombre.text = nombre
        txtUsuario.text = getString(R.string.info_usuario, usuario)

        lytDatos.removeAllViews()
        agregarDato(R.string.info_fecha_nacimiento, fechaNacimiento)
        agregarDato(R.string.info_genero, genero)
        agregarDato(R.string.info_telefono, telefono)
        agregarDato(R.string.info_direccion, direccion)
        agregarDato(R.string.info_correo, correo)

        scrContenido.visibility = View.VISIBLE
    }

    // Crea una fila con fila_dato.xml; la primera no lleva divisor arriba
    private fun agregarDato(etiqueta: Int, valor: String) {
        val fila = layoutInflater.inflate(R.layout.fila_dato, lytDatos, false)
        fila.findViewById<TextView>(R.id.txtEtiquetaDato).setText(etiqueta)
        fila.findViewById<TextView>(R.id.txtValorDato).text = valor
        if (lytDatos.childCount == 0) {
            fila.findViewById<View>(R.id.vDivisor).visibility = View.GONE
        }
        lytDatos.addView(fila)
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
