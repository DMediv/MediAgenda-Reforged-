package com.example.mediagendareforged.vista

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.mediagendareforged.R
import com.example.mediagendareforged.presentador.clsDetalleCitaPresentador
import android.content.Intent

class DetalleCitaActivity : AppCompatActivity() {

    private lateinit var presentador: clsDetalleCitaPresentador

    private lateinit var btnRegresar: ImageButton
    private lateinit var scrContenido: ScrollView
    private lateinit var lytDatos: LinearLayout
    private lateinit var txtEstado: TextView
    private lateinit var lytAviso: LinearLayout
    private lateinit var txtAviso: TextView
    private lateinit var lytBotones: LinearLayout
    private lateinit var btnReprogramar: AppCompatButton
    private lateinit var btnCancelarCita: AppCompatButton
    private lateinit var prgCargando: ProgressBar
    private lateinit var navInicio: LinearLayout
    private lateinit var navAgendar: LinearLayout
    private lateinit var navHistorial: LinearLayout
    private lateinit var navPerfil: LinearLayout

    private var idCita = 0
    private var fechaDialogo = ""
    private var medicoDialogo = ""
    private var idMedico = 0
    private var medico = ""
    private var especialidad = ""
    private var consultorio = ""
    private var ubicacion = ""


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_detalle_cita)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(barras.left, barras.top, barras.right, barras.bottom)
            insets
        }

        idCita = intent.getIntExtra("ID_CITA", 0)

        enlazarVistas()
        presentador = clsDetalleCitaPresentador(this)
        configurarListeners()
        clsEstilos.activarDestino(findViewById(R.id.navMisCitas))
    }

    override fun onResume() {
        super.onResume()
        presentador.cargarDetalle(idCita)
    }

    private fun enlazarVistas() {
        btnRegresar = findViewById(R.id.btnRegresar)
        scrContenido = findViewById(R.id.scrContenido)
        lytDatos = findViewById(R.id.lytDatos)
        txtEstado = findViewById(R.id.txtEstado)
        lytAviso = findViewById(R.id.lytAviso)
        txtAviso = findViewById(R.id.txtAviso)
        lytBotones = findViewById(R.id.lytBotones)
        btnReprogramar = findViewById(R.id.btnReprogramar)
        btnCancelarCita = findViewById(R.id.btnCancelarCita)
        prgCargando = findViewById(R.id.prgCargando)
        navInicio = findViewById(R.id.navInicio)
        navAgendar = findViewById(R.id.navAgendar)
        navHistorial = findViewById(R.id.navHistorial)
        navPerfil = findViewById(R.id.navPerfil)
    }

    private fun configurarListeners() {
        btnRegresar.setOnClickListener { finish() }
        btnCancelarCita.setOnClickListener { mostrarDialogoCancelar() }
        navInicio.setOnClickListener { clsNavegacion.abrirPanelPaciente(this) }
        navPerfil.setOnClickListener { clsNavegacion.abrirDestinoPaciente(this, InformacionPersonalActivity::class.java) }
        // Provisional: Reprogramar abre "Agendar cita" (paso 2); se conecta en esa guía
        btnReprogramar.setOnClickListener { abrirReprogramar() }
        navAgendar.setOnClickListener { clsNavegacion.abrirDestinoPaciente(this, AgendarCitaActivity::class.java) }
        navHistorial.setOnClickListener { clsNavegacion.abrirDestinoPaciente(this, HistorialCitasActivity::class.java) }
    }

    fun mostrarCargando(cargando: Boolean) {
        prgCargando.visibility = if (cargando) View.VISIBLE else View.GONE
        if (cargando) {
            btnReprogramar.isEnabled = false
            btnCancelarCita.isEnabled = false
        }
    }

    fun mostrarCita(medico: String, especialidad: String, fecha: String, hora: String,
                    consultorio: String, ubicacion: String, estado: String) {
        lytDatos.removeAllViews()
        agregarDato(R.string.detalle_medico, medico)
        agregarDato(R.string.detalle_especialidad, especialidad)
        agregarDato(R.string.detalle_fecha, fecha)
        agregarDato(R.string.detalle_hora, hora)
        agregarDato(R.string.detalle_consultorio,
            if (ubicacion.isEmpty()) consultorio else "$consultorio · $ubicacion")
        clsEstilos.pintarEstado(txtEstado, estado)
        scrContenido.visibility = View.VISIBLE
    }

    // activa: Programada o Reprogramada. Si no lo es, no hay aviso ni botones.
    fun mostrarAcciones(activa: Boolean, puedeReprogramar: Boolean,
                        puedeCancelar: Boolean, yaReprogramada: Boolean) {
        lytAviso.visibility = if (activa) View.VISIBLE else View.GONE
        lytBotones.visibility = if (activa) View.VISIBLE else View.GONE
        txtAviso.setText(if (yaReprogramada) R.string.cita_aviso_reprogramada else R.string.cita_aviso_reglas)
        btnReprogramar.isEnabled = puedeReprogramar      // deshabilitado = gris (estilo "No disponible")
        btnCancelarCita.isEnabled = puedeCancelar
    }

    fun prepararDialogo(fecha: String, medico: String) {
        fechaDialogo = fecha
        medicoDialogo = medico
    }

    // P6: diálogo sobre la pantalla oscurecida
    private fun mostrarDialogoCancelar() {
        val vistaDialogo = layoutInflater.inflate(R.layout.dialogo_cancelar_cita, null)
        vistaDialogo.findViewById<TextView>(R.id.txtDialogoFecha).text = fechaDialogo
        vistaDialogo.findViewById<TextView>(R.id.txtDialogoMedico).text = medicoDialogo

        val dialogo = AlertDialog.Builder(this)
            .setView(vistaDialogo)
            .create()
        // Fondo transparente para que solo se vea nuestra tarjeta; el resto se oscurece al 50 %
        dialogo.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialogo.window?.setDimAmount(0.5f)

        vistaDialogo.findViewById<AppCompatButton>(R.id.btnNoVolver).setOnClickListener {
            dialogo.dismiss()
        }
        vistaDialogo.findViewById<AppCompatButton>(R.id.btnSiCancelar).setOnClickListener {
            dialogo.dismiss()
            presentador.cancelarCita(idCita)
        }
        dialogo.show()
    }

    private fun agregarDato(etiqueta: Int, valor: String) {
        val fila = layoutInflater.inflate(R.layout.fila_dato, lytDatos, false)
        fila.findViewById<TextView>(R.id.txtEtiquetaDato).setText(etiqueta)
        fila.findViewById<TextView>(R.id.txtValorDato).text = valor
        if (lytDatos.childCount == 0) {
            fila.findViewById<View>(R.id.vDivisor).visibility = View.GONE
        }
        lytDatos.addView(fila)
    }

    fun prepararReprogramar(idMedico: Int, medico: String, especialidad: String,
                            consultorio: String, ubicacion: String) {
        this.idMedico = idMedico
        this.medico = medico
        this.especialidad = especialidad
        this.consultorio = consultorio
        this.ubicacion = ubicacion
    }

    private fun abrirReprogramar() {
        val intent = Intent(this, AgendarCitaActivity::class.java)
        intent.putExtra("ID_CITA", idCita)
        intent.putExtra("ID_MEDICO", idMedico)
        intent.putExtra("MEDICO", medico)
        intent.putExtra("ESPECIALIDAD", especialidad)
        intent.putExtra("CONSULTORIO", consultorio)
        intent.putExtra("UBICACION", ubicacion)
        startActivity(intent)
    }



    fun citaCancelada(mensaje: String) {
        mostrarAviso(mensaje)          // "Cita cancelada"
        finish()                       // Mis citas se recarga sola en onResume
    }

    fun mostrarErrorYCerrar(mensaje: String) {
        mostrarAviso(mensaje)
        finish()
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
