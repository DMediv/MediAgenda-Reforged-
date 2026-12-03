package com.example.mediagendareforged.vista

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import android.widget.ViewFlipper
import androidx.activity.addCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import com.example.mediagendareforged.R
import com.example.mediagendareforged.presentador.clsCompletarRegistroPresentador
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import com.google.android.material.textfield.TextInputLayout
import java.util.Calendar
import java.util.Locale

// v12: Completar registro (3 etapas). Se abre desde el inicio de sesión
// cuando la API responde registro_completo = false.
class CompletarRegistroActivity : AppCompatActivity() {

    private lateinit var presentador: clsCompletarRegistroPresentador

    private lateinit var vfPasos: ViewFlipper
    private lateinit var scrPasos: ScrollView
    private lateinit var txtPasoActual: TextView
    private lateinit var circulosPaso: List<TextView>
    private lateinit var btnAnterior: AppCompatButton
    private lateinit var btnOmitir: AppCompatButton
    private lateinit var btnSiguiente: AppCompatButton
    private lateinit var prgCargando: ProgressBar

    private lateinit var tilNombres: TextInputLayout
    private lateinit var tilApellidos: TextInputLayout
    private lateinit var tilFechaNacimiento: TextInputLayout
    private lateinit var tilGenero: TextInputLayout
    private var fechaNacimiento = ""

    private lateinit var tilTelefono: TextInputLayout
    private lateinit var tilCodigoPostal: TextInputLayout
    private lateinit var tilEstado: TextInputLayout
    private lateinit var tilMunicipio: TextInputLayout
    private lateinit var tilColonia: TextInputLayout
    private lateinit var tilCalle: TextInputLayout
    private lateinit var tilNumero: TextInputLayout

    private lateinit var camposMedicos: List<TextInputLayout>
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_completar_registro)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(barras.left, barras.top, barras.right, barras.bottom)
            insets
        }

        enlazarVistas()
        presentador = clsCompletarRegistroPresentador(this)
        configurarListeners()
        mostrarEtapa(0)
    }

    private fun enlazarVistas() {
        vfPasos = findViewById(R.id.vfPasos)
        scrPasos = findViewById(R.id.scrPasos)
        txtPasoActual = findViewById(R.id.txtPasoActual)
        circulosPaso = listOf(findViewById(R.id.txtPaso1), findViewById(R.id.txtPaso2), findViewById(R.id.txtPaso3))
        btnAnterior = findViewById(R.id.btnAnterior)
        btnOmitir = findViewById(R.id.btnOmitir)
        btnSiguiente = findViewById(R.id.btnSiguiente)
        prgCargando = findViewById(R.id.prgCargando)

        tilNombres = findViewById(R.id.tilNombres)
        tilApellidos = findViewById(R.id.tilApellidos)
        tilFechaNacimiento = findViewById(R.id.tilFechaNacimiento)
        tilGenero = findViewById(R.id.tilGenero)

        tilTelefono = findViewById(R.id.tilTelefono)
        tilCodigoPostal = findViewById(R.id.tilCodigoPostal)
        tilEstado = findViewById(R.id.tilEstado)
        tilMunicipio = findViewById(R.id.tilMunicipio)
        tilColonia = findViewById(R.id.tilColonia)
        tilCalle = findViewById(R.id.tilCalle)
        tilNumero = findViewById(R.id.tilNumero)

        camposMedicos = listOf(
            findViewById(R.id.tilTipoSangre), findViewById(R.id.tilPeso), findViewById(R.id.tilEstatura),
            findViewById(R.id.tilAlergias), findViewById(R.id.tilEnfermedades), findViewById(R.id.tilMedicamentos),
            findViewById(R.id.tilCirugias), findViewById(R.id.tilAntecedentes),
            findViewById(R.id.tilTabaquismo), findViewById(R.id.tilAlcohol)
        )
    }

    private fun configurarListeners() {
        btnSiguiente.setOnClickListener { enviarEtapaActual() }
        btnAnterior.setOnClickListener { presentador.anterior(vfPasos.displayedChild) }
        btnOmitir.setOnClickListener { presentador.omitirDatosMedicos() }
        findViewById<android.widget.ImageButton>(R.id.btnRegresar).setOnClickListener {
            presentador.anterior(vfPasos.displayedChild)
        }
        onBackPressedDispatcher.addCallback(this) { presentador.anterior(vfPasos.displayedChild) }

        tilFechaNacimiento.editText?.setOnClickListener { abrirCalendario() }
        // Al escribir el 5.º dígito del C.P. se llenan estado, municipio y colonias
        tilCodigoPostal.editText?.doAfterTextChanged { texto ->
            tilCodigoPostal.error = null
            presentador.buscarCodigoPostal(texto?.toString() ?: "")
        }
    }

    private fun enviarEtapaActual() {
        when (vfPasos.displayedChild) {
            0 -> presentador.validarEtapa1(
                tilNombres.texto(), tilApellidos.texto(), fechaNacimiento, tilGenero.texto()
            )
            1 -> presentador.validarEtapa2(
                tilTelefono.texto(), tilCodigoPostal.texto(), tilColonia.texto(),
                tilCalle.texto(), tilNumero.texto()
            )
            2 -> {
                val v = camposMedicos.map { it.texto() }
                presentador.terminar(v[0], v[1], v[2], v[3], v[4], v[5], v[6], v[7], v[8], v[9])
            }
        }
    }

    private fun abrirCalendario() {
        val hoy = Calendar.getInstance()
        val dialogo = DatePickerDialog(
            this,
            { _, anio, mes, dia ->
                fechaNacimiento = String.format(Locale.ROOT, "%04d-%02d-%02d", anio, mes + 1, dia)
                tilFechaNacimiento.editText?.setText(String.format(Locale.ROOT, "%02d/%02d/%04d", dia, mes + 1, anio))
                tilFechaNacimiento.error = null
            },
            hoy.get(Calendar.YEAR) - 18, hoy.get(Calendar.MONTH), hoy.get(Calendar.DAY_OF_MONTH)
        )
        dialogo.datePicker.maxDate = hoy.timeInMillis - 24L * 60 * 60 * 1000
        dialogo.show()
    }

    fun mostrarEtapa(etapa: Int) {
        vfPasos.displayedChild = etapa
        scrPasos.scrollTo(0, 0)
        txtPasoActual.text = getString(R.string.completar_paso_n, etapa + 1)
        btnAnterior.visibility = if (etapa == 0) View.GONE else View.VISIBLE
        btnOmitir.visibility = if (etapa == 2) View.VISIBLE else View.GONE
        btnSiguiente.text = getString(if (etapa == 2) R.string.completar_terminar else R.string.registro_siguiente)
        actualizarIndicador(etapa)
    }

    fun mostrarErroresEtapa1(nombres: String?, apellidos: String?, fecha: String?, genero: String?) {
        tilNombres.error = nombres
        tilApellidos.error = apellidos
        tilFechaNacimiento.error = fecha
        tilGenero.error = genero
    }

    fun mostrarErroresEtapa2(telefono: String?, codigoPostal: String?, colonia: String?, calle: String?, numero: String?) {
        tilTelefono.error = telefono
        tilCodigoPostal.error = codigoPostal
        tilColonia.error = colonia
        tilCalle.error = calle
        tilNumero.error = numero
    }

    fun mostrarErroresEtapa3(errores: List<String?>) {
        camposMedicos.forEachIndexed { i, campo -> campo.error = errores[i] }
    }

    fun mostrarCodigoPostal(municipio: String, estado: String, colonias: List<String>) {
        tilMunicipio.editText?.setText(municipio)
        tilEstado.editText?.setText(estado)
        val lista = tilColonia.editText as MaterialAutoCompleteTextView
        lista.setSimpleItems(colonias.toTypedArray())
        // Si solo hay una colonia se elige sola
        lista.setText(if (colonias.size == 1) colonias[0] else "", false)
        tilCodigoPostal.error = null
    }

    fun limpiarCodigoPostal() {
        tilMunicipio.editText?.setText("")
        tilEstado.editText?.setText("")
        val lista = tilColonia.editText as MaterialAutoCompleteTextView
        lista.setSimpleItems(arrayOf())
        lista.setText("", false)
    }

    fun mostrarErrorCodigoPostal(mensaje: String) {
        limpiarCodigoPostal()
        tilCodigoPostal.error = mensaje
    }

    fun mostrarCargando(cargando: Boolean) {
        prgCargando.visibility = if (cargando) View.VISIBLE else View.GONE
        btnSiguiente.isEnabled = !cargando
        btnAnterior.isEnabled = !cargando
        btnOmitir.isEnabled = !cargando
    }

    // Registro guardado: se abre el panel y ya no se puede regresar a esta pantalla
    fun abrirPanel(nombre: String) {
        val intent = Intent(this, PanelPacienteActivity::class.java)
        intent.putExtra("NOMBRE", nombre)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }

    fun mostrarAviso(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
    }

    fun abrirSinConexion() {
        clsNavegacion.abrirSinConexion(this)
    }

    fun abrirSesionExpirada() {
        clsNavegacion.abrirSesionExpirada(this)
    }

    fun cerrar() {
        finish()
    }

    private fun actualizarIndicador(etapaActual: Int) {
        circulosPaso.forEachIndexed { indice, circulo ->
            val hecho = indice < etapaActual
            circulo.setBackgroundResource(if (indice <= etapaActual) R.drawable.paso_activo else R.drawable.paso_pendiente)
            circulo.text = if (hecho) "✓" else (indice + 1).toString()
            circulo.setTextColor(getColor(if (indice <= etapaActual) R.color.blanco else R.color.negro))
        }
    }

    private fun TextInputLayout.texto(): String = editText?.text?.toString() ?: ""
}
