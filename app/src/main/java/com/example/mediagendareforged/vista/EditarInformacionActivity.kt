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
    private lateinit var tilCiudad: TextInputLayout
    private lateinit var tilEstado: TextInputLayout
    private lateinit var tilDireccion: TextInputLayout
    private lateinit var tilCorreo: TextInputLayout
    private lateinit var btnCancelar: AppCompatButton
    private lateinit var btnGuardar: AppCompatButton
    private lateinit var prgCargando: ProgressBar

    private var fechaNacimiento = ""          // AAAA-MM-DD, la que se manda a la API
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

    // Solo pide el perfil si todavía no se llenó el formulario:
    // así, al volver de "Sin conexión", no se borra lo que el paciente ya escribió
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
        tilCiudad = findViewById(R.id.tilCiudad)
        tilEstado = findViewById(R.id.tilEstado)
        tilDireccion = findViewById(R.id.tilDireccion)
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
                tilTelefono.texto(), tilCodigoPostal.texto(), tilCiudad.texto(),
                tilEstado.texto(), tilDireccion.texto(), tilCorreo.texto()
            )
        }
    }

    fun llenarFormulario(perfil: dataPerfil, fechaVisible: String) {
        fechaNacimiento = perfil.fechaNacimiento
        tilNombres.editText?.setText(perfil.nombres)
        tilApellidos.editText?.setText(perfil.apellidos)
        tilFechaNacimiento.editText?.setText(fechaVisible)
        // false = no abrir ni filtrar la lista al poner el valor
        (tilGenero.editText as? MaterialAutoCompleteTextView)?.setText(perfil.genero, false)
        tilTelefono.editText?.setText(perfil.telefono)
        tilCodigoPostal.editText?.setText(perfil.codigoPostal)
        tilCiudad.editText?.setText(perfil.ciudad)
        tilEstado.editText?.setText(perfil.estado)
        tilDireccion.editText?.setText(perfil.direccion)
        tilCorreo.editText?.setText(perfil.correo)

        formularioCargado = true
        scrFormulario.visibility = View.VISIBLE
    }

    // El calendario abre en la fecha guardada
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
        codigoPostal: String?, ciudad: String?, estado: String?, direccion: String?, correo: String?
    ) {
        tilNombres.error = nombres
        tilApellidos.error = apellidos
        tilFechaNacimiento.error = fecha
        tilGenero.error = genero
        tilTelefono.error = telefono
        tilCodigoPostal.error = codigoPostal
        tilCiudad.error = ciudad
        tilEstado.error = estado
        tilDireccion.error = direccion
        tilCorreo.error = correo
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
        mostrarAviso(mensaje)          // "Tus datos se actualizaron."
        finish()                       // P2 se recarga sola en onResume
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
