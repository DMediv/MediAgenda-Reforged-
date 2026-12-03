package com.example.mediagendareforged.vista

import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.ProgressBar
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.mediagendareforged.R
import com.example.mediagendareforged.presentador.clsRegistroPresentador
import com.google.android.material.textfield.TextInputLayout


class RegistroActivity : AppCompatActivity() {

    private lateinit var presentador: clsRegistroPresentador

    private lateinit var tilCorreo: TextInputLayout
    private lateinit var tilUsuario: TextInputLayout
    private lateinit var tilContrasena: TextInputLayout
    private lateinit var tilConfirmacion: TextInputLayout
    private lateinit var btnCrearCuenta: AppCompatButton
    private lateinit var prgCargando: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_registro)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(barras.left, barras.top, barras.right, barras.bottom)
            insets
        }

        tilCorreo = findViewById(R.id.tilCorreo)
        tilUsuario = findViewById(R.id.tilUsuario)
        tilContrasena = findViewById(R.id.tilContrasena)
        tilConfirmacion = findViewById(R.id.tilConfirmacion)
        btnCrearCuenta = findViewById(R.id.btnCrearCuenta)
        prgCargando = findViewById(R.id.prgCargando)

        presentador = clsRegistroPresentador(this)

        findViewById<ImageButton>(R.id.btnRegresar).setOnClickListener { finish() }
        btnCrearCuenta.setOnClickListener {
            presentador.crearCuenta(
                tilCorreo.texto(), tilUsuario.texto(), tilContrasena.texto(), tilConfirmacion.texto()
            )
        }
    }

    fun mostrarErrores(correo: String?, usuario: String?, contrasena: String?, confirmacion: String?) {
        tilCorreo.error = correo
        tilUsuario.error = usuario
        tilContrasena.error = contrasena
        tilConfirmacion.error = confirmacion
    }

    fun mostrarErrorCorreo(mensaje: String) {
        tilCorreo.error = mensaje
    }

    fun mostrarErrorUsuario(mensaje: String) {
        tilUsuario.error = mensaje
    }

    fun mostrarCargando(cargando: Boolean) {
        prgCargando.visibility = if (cargando) View.VISIBLE else View.GONE
        btnCrearCuenta.isEnabled = !cargando
    }

    fun mostrarAviso(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
    }

    // "Cuenta creada. Inicia sesión para completar tu registro."
    fun cuentaCreada(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
        finish()   // regresa al inicio de sesión
    }

    fun abrirSinConexion() {
        clsNavegacion.abrirSinConexion(this)
    }

    private fun TextInputLayout.texto(): String = editText?.text?.toString() ?: ""
}
