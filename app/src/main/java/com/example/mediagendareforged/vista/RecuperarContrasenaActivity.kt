package com.example.mediagendareforged.vista

import android.os.Bundle
import android.view.KeyEvent
import android.view.View
import android.widget.EditText
import android.widget.ImageButton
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
import com.example.mediagendareforged.presentador.clsRecuperarContrasenaPresentador
import com.google.android.material.textfield.TextInputLayout

class RecuperarContrasenaActivity : AppCompatActivity() {

    private lateinit var presentador: clsRecuperarContrasenaPresentador

    private lateinit var vfPasos: ViewFlipper
    private lateinit var scrPasos: ScrollView
    private lateinit var txtPasoActual: TextView
    private lateinit var circulosPaso: List<TextView>
    private lateinit var btnAnterior: AppCompatButton
    private lateinit var btnSiguiente: AppCompatButton
    private lateinit var prgCargando: ProgressBar
    private lateinit var tilCorreoRecuperar: TextInputLayout
    private lateinit var txtDescCodigo: TextView
    private lateinit var casillas: List<EditText>
    private lateinit var txtErrorCodigo: TextView
    private lateinit var txtReenviar: TextView
    private lateinit var tilNuevaContrasena: TextInputLayout
    private lateinit var tilConfirmarContrasena: TextInputLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_recuperar_contrasena)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(barras.left, barras.top, barras.right, barras.bottom)
            insets
        }

        enlazarVistas()
        presentador = clsRecuperarContrasenaPresentador(this)
        configurarListeners()
        configurarCasillas()
        mostrarPaso(0)
    }

    private fun enlazarVistas() {
        vfPasos = findViewById(R.id.vfPasos)
        scrPasos = findViewById(R.id.scrPasos)
        txtPasoActual = findViewById(R.id.txtPasoActual)
        circulosPaso = listOf(
            findViewById(R.id.txtPaso1), findViewById(R.id.txtPaso2), findViewById(R.id.txtPaso3)
        )
        btnAnterior = findViewById(R.id.btnAnterior)
        btnSiguiente = findViewById(R.id.btnSiguiente)
        prgCargando = findViewById(R.id.prgCargando)

        tilCorreoRecuperar = findViewById(R.id.tilCorreoRecuperar)

        txtDescCodigo = findViewById(R.id.txtDescCodigo)
        casillas = listOf(
            findViewById(R.id.txtCodigo1), findViewById(R.id.txtCodigo2), findViewById(R.id.txtCodigo3),
            findViewById(R.id.txtCodigo4), findViewById(R.id.txtCodigo5), findViewById(R.id.txtCodigo6)
        )
        txtErrorCodigo = findViewById(R.id.txtErrorCodigo)
        txtReenviar = findViewById(R.id.txtReenviar)

        tilNuevaContrasena = findViewById(R.id.tilNuevaContrasena)
        tilConfirmarContrasena = findViewById(R.id.tilConfirmarContrasena)
    }

    private fun configurarListeners() {
        btnSiguiente.setOnClickListener { enviarPasoActual() }
        btnAnterior.setOnClickListener { presentador.anterior(vfPasos.displayedChild) }
        findViewById<ImageButton>(R.id.btnRegresar).setOnClickListener {
            presentador.anterior(vfPasos.displayedChild)
        }
        onBackPressedDispatcher.addCallback(this) { presentador.anterior(vfPasos.displayedChild) }
        txtReenviar.setOnClickListener { presentador.reenviarCodigo() }
    }

    // Al escribir un dígito pasa a la siguiente casilla; al borrar en una vacía regresa a la anterior
    private fun configurarCasillas() {
        casillas.forEachIndexed { indice, casilla ->
            casilla.contentDescription = getString(R.string.desc_casilla, indice + 1)

            casilla.doAfterTextChanged { texto ->
                if (texto?.length == 1 && indice < casillas.size - 1) {
                    casillas[indice + 1].requestFocus()
                }
            }

            casilla.setOnKeyListener { _, codigoTecla, evento ->
                if (codigoTecla == KeyEvent.KEYCODE_DEL && evento.action == KeyEvent.ACTION_DOWN &&
                    casilla.text.isEmpty() && indice > 0
                ) {
                    casillas[indice - 1].setText("")
                    casillas[indice - 1].requestFocus()
                    true
                } else {
                    false
                }
            }
        }
    }

    private fun enviarPasoActual() {
        when (vfPasos.displayedChild) {
            0 -> presentador.enviarCodigo(tilCorreoRecuperar.texto())
            1 -> presentador.verificarCodigo(codigoEscrito())
            2 -> presentador.guardarContrasena(tilNuevaContrasena.texto(), tilConfirmarContrasena.texto())
        }
    }

    private fun codigoEscrito(): String = casillas.joinToString("") { it.text.toString() }

    fun mostrarPaso(paso: Int) {
        vfPasos.displayedChild = paso
        scrPasos.scrollTo(0, 0)
        txtPasoActual.text = getString(R.string.recuperar_paso_n, paso + 1)
        btnAnterior.visibility = if (paso == 0) View.GONE else View.VISIBLE
        btnSiguiente.text = getString(
            when (paso) {
                0 -> R.string.recuperar_enviar
                1 -> R.string.recuperar_verificar
                else -> R.string.recuperar_guardar
            }
        )
        actualizarIndicador(paso)
    }

    fun prepararCodigo(correo: String) {
        txtDescCodigo.text = getString(R.string.recuperar_desc_codigo, correo)
        mostrarErrorCodigo(null)
        limpiarCodigo()
    }

    fun limpiarCodigo() {
        casillas.forEach { it.setText("") }
        casillas[0].requestFocus()
    }

    fun mostrarErrorCorreo(mensaje: String?) {
        tilCorreoRecuperar.error = mensaje
    }

    fun mostrarErrorCodigo(mensaje: String?) {
        txtErrorCodigo.text = mensaje
        txtErrorCodigo.visibility = if (mensaje == null) View.GONE else View.VISIBLE
    }

    fun mostrarErroresContrasena(contrasena: String?, confirmacion: String?) {
        tilNuevaContrasena.error = contrasena
        tilConfirmarContrasena.error = confirmacion
    }

    fun mostrarCargando(cargando: Boolean) {
        prgCargando.visibility = if (cargando) View.VISIBLE else View.GONE
        btnSiguiente.isEnabled = !cargando
        btnAnterior.isEnabled = !cargando
        txtReenviar.isEnabled = !cargando
    }

    fun mostrarAviso(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
    }

    fun contrasenaGuardada(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
        finish()   // regresa a Inicio de sesión
    }

    fun abrirSinConexion() {
        clsNavegacion.abrirSinConexion(this)
    }

    fun cerrar() {
        finish()
    }

    private fun actualizarIndicador(pasoActual: Int) {
        circulosPaso.forEachIndexed { indice, circulo ->
            when {
                indice < pasoActual -> {
                    circulo.setBackgroundResource(R.drawable.paso_activo)
                    circulo.text = "✓"
                    circulo.setTextColor(getColor(R.color.blanco))
                }
                indice == pasoActual -> {
                    circulo.setBackgroundResource(R.drawable.paso_activo)
                    circulo.text = (indice + 1).toString()
                    circulo.setTextColor(getColor(R.color.blanco))
                }
                else -> {
                    circulo.setBackgroundResource(R.drawable.paso_pendiente)
                    circulo.text = (indice + 1).toString()
                    circulo.setTextColor(getColor(R.color.negro))
                }
            }
        }
    }

    private fun TextInputLayout.texto(): String = editText?.text?.toString() ?: ""
}
