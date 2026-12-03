package com.example.mediagendareforged.vista

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import com.example.mediagendareforged.R
import com.example.mediagendareforged.modelo.dataPerfil
import com.example.mediagendareforged.presentador.clsEditarInformacionPresentador
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import com.google.android.material.textfield.TextInputLayout
import java.util.Calendar
import java.util.Locale

class EditarInformacionActivity : AppCompatActivity() {

    private lateinit var presentador: clsEditarInformacionPresentador

    private lateinit var btnRegresar: ImageButton
    private lateinit var scrFormulario: ScrollView
    private lateinit var tilNombres: TextInputLayout
    private lateinit var tilApellidos: TextInputLayout
    private lateinit var tilFechaNacimiento: TextInputLayout
    private lateinit var tilGenero: TextInputLayout
    private lateinit var tilTelefono: TextInputLayout
    private lateinit var tilCodigoPostal: TextInputLayout
    private lateinit var tilEstado: TextInputLayout
    private lateinit var tilMunicipio: TextInputLayout
    private lateinit var tilColonia: TextInputLayout
    private lateinit var tilCalle: TextInputLayout
    private lateinit var tilNumero: TextInputLayout
    private lateinit var tilCorreo: TextInputLayout
    private lateinit var btnCancelar: AppCompatButton
    private lateinit var btnGuardar: AppCompatButton
    private lateinit var prgCargando: ProgressBar

    private var fechaNacimiento = ""
    private var formularioCargado = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_editar_informacion)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(barras.left, barras.top, barras.right, barras.bottom)
            insets
        }

        enlazarVistas()
        presentador = clsEditarInformacionPresentador(this)
        configurarListeners()
    }


    override fun onResume() {
        super.onResume()
        if (!formularioCargado) presentador.cargarPerfil()
    }

    private fun enlazarVistas() {
        btnRegresar = findViewById(R.id.btnRegresar)
        scrFormulario = findViewById(R.id.scrFormulario)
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
        tilCorreo = findViewById(R.id.tilCorreo)
        btnCancelar = findViewById(R.id.btnCancelar)
        btnGuardar = findViewById(R.id.btnGuardar)
        prgCargando = findViewById(R.id.prgCargando)
    }

    private fun configurarListeners() {
        btnRegresar.setOnClickListener { finish() }
        btnCancelar.setOnClickListener { finish() }
        tilFechaNacimiento.editText?.setOnClickListener { abrirCalendario() }
        btnGuardar.setOnClickListener {
            presentador.guardar(
                tilNombres.texto(), tilApellidos.texto(), fechaNacimiento, tilGenero.texto(),
                tilTelefono.texto(), tilCodigoPostal.texto(), tilColonia.texto(),
                tilCalle.texto(), tilNumero.texto(), tilCorreo.texto()
            )
        }
        // v12: al cambiar el C.P. se vuelven a llenar estado, municipio y colonias
        tilCodigoPostal.editText?.doAfterTextChanged { texto ->
            if (!formularioCargado) return@doAfterTextChanged
            tilCodigoPostal.error = null
            presentador.buscarCodigoPostal(texto?.toString() ?: "")
        }
    }

    fun llenarFormulario(perfil: dataPerfil, fechaVisible: String) {
        fechaNacimiento = perfil.fechaNacimiento
        tilNombres.editText?.setText(perfil.nombres)
        tilApellidos.editText?.setText(perfil.apellidos)
        tilFechaNacimiento.editText?.setText(fechaVisible)
        (tilGenero.editText as? MaterialAutoCompleteTextView)?.setText(perfil.genero, false)
        tilTelefono.editText?.setText(perfil.telefono)
        tilCodigoPostal.editText?.setText(perfil.codigoPostal)
        tilEstado.editText?.setText(perfil.estado)
        tilMunicipio.editText?.setText(perfil.ciudad)
        tilCalle.editText?.setText(perfil.calle)
        tilNumero.editText?.setText(perfil.numero)
        tilCorreo.editText?.setText(perfil.correo)

        formularioCargado = true
        scrFormulario.visibility = View.VISIBLE
    }

    private fun abrirCalendario() {
        val hoy = Calendar.getInstance()
        var anio = hoy.get(Calendar.YEAR) - 18
        var mes = hoy.get(Calendar.MONTH)
        var dia = hoy.get(Calendar.DAY_OF_MONTH)
        if (fechaNacimiento.length == 10) {
            anio = fechaNacimiento.substring(0, 4).toInt()
            mes = fechaNacimiento.substring(5, 7).toInt() - 1
            dia = fechaNacimiento.substring(8, 10).toInt()
        }

        val dialogo = DatePickerDialog(
            this,
            { _, a, m, d ->
                fechaNacimiento = String.format(Locale.ROOT, "%04d-%02d-%02d", a, m + 1, d)
                tilFechaNacimiento.editText?.setText(String.format(Locale.ROOT, "%02d/%02d/%04d", d, m + 1, a))
                tilFechaNacimiento.error = null
            },
            anio, mes, dia
        )
        dialogo.datePicker.maxDate = hoy.timeInMillis - 24L * 60 * 60 * 1000
        dialogo.show()
    }

    fun mostrarErrores(
        nombres: String?, apellidos: String?, fecha: String?, genero: String?, telefono: String?,
        codigoPostal: String?, colonia: String?, calle: String?, numero: String?, correo: String?
    ) {
        tilNombres.error = nombres
        tilApellidos.error = apellidos
        tilFechaNacimiento.error = fecha
        tilGenero.error = genero
        tilTelefono.error = telefono
        tilCodigoPostal.error = codigoPostal
        tilColonia.error = colonia
        tilCalle.error = calle
        tilNumero.error = numero
        tilCorreo.error = correo
    }

    fun mostrarCodigoPostal(municipio: String, estado: String, colonias: List<String>, coloniaElegida: String) {
        tilMunicipio.editText?.setText(municipio)
        tilEstado.editText?.setText(estado)
        val lista = tilColonia.editText as MaterialAutoCompleteTextView
        lista.setSimpleItems(colonias.toTypedArray())
        val seleccion = when {
            coloniaElegida in colonias -> coloniaElegida
            colonias.size == 1 -> colonias[0]
            else -> ""
        }
        lista.setText(seleccion, false)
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

    fun mostrarErrorCorreo(mensaje: String) {
        tilCorreo.error = mensaje
        tilCorreo.requestFocus()
    }

    fun mostrarCargando(cargando: Boolean) {
        prgCargando.visibility = if (cargando) View.VISIBLE else View.GONE
        btnGuardar.isEnabled = !cargando
        btnCancelar.isEnabled = !cargando
    }

    fun cambiosGuardados(mensaje: String) {
        mostrarAviso(mensaje)
        finish()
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

    private fun TextInputLayout.texto() = editText?.text?.toString() ?: ""
}
