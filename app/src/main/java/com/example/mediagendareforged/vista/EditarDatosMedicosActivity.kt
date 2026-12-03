package com.example.mediagendareforged.vista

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
import com.example.mediagendareforged.modelo.dataHistorialMedico
import com.example.mediagendareforged.presentador.clsEditarDatosMedicosPresentador
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import com.google.android.material.textfield.TextInputLayout
import java.util.Locale

class EditarDatosMedicosActivity : AppCompatActivity() {

    private lateinit var presentador: clsEditarDatosMedicosPresentador

    private lateinit var scrFormulario: ScrollView
    private lateinit var btnCancelar: AppCompatButton
    private lateinit var btnGuardar: AppCompatButton
    private lateinit var prgCargando: ProgressBar
    private lateinit var campos: List<TextInputLayout>

    private var formularioCargado = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_editar_datos_medicos)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(barras.left, barras.top, barras.right, barras.bottom)
            insets
        }

        scrFormulario = findViewById(R.id.scrFormulario)
        btnCancelar = findViewById(R.id.btnCancelar)
        btnGuardar = findViewById(R.id.btnGuardar)
        prgCargando = findViewById(R.id.prgCargando)
        campos = listOf(
            findViewById(R.id.tilTipoSangre), findViewById(R.id.tilPeso), findViewById(R.id.tilEstatura),
            findViewById(R.id.tilAlergias), findViewById(R.id.tilEnfermedades), findViewById(R.id.tilMedicamentos),
            findViewById(R.id.tilCirugias), findViewById(R.id.tilAntecedentes),
            findViewById(R.id.tilTabaquismo), findViewById(R.id.tilAlcohol)
        )

        presentador = clsEditarDatosMedicosPresentador(this)

        findViewById<ImageButton>(R.id.btnRegresar).setOnClickListener { finish() }
        btnCancelar.setOnClickListener { finish() }
        btnGuardar.setOnClickListener {
            val v = campos.map { it.editText?.text?.toString() ?: "" }
            presentador.guardar(v[0], v[1], v[2], v[3], v[4], v[5], v[6], v[7], v[8], v[9])
        }
    }

    override fun onResume() {
        super.onResume()
        if (!formularioCargado) presentador.cargarDatos()
    }

    fun llenarFormulario(datos: dataHistorialMedico?) {
        if (datos != null) {
            (campos[0].editText as? MaterialAutoCompleteTextView)?.setText(datos.tipoSangre, false)
            campos[1].editText?.setText(String.format(Locale.ROOT, "%.1f", datos.peso))
            campos[2].editText?.setText(String.format(Locale.ROOT, "%.2f", datos.estatura))
            campos[3].editText?.setText(datos.alergias)
            campos[4].editText?.setText(datos.enfermedadesCronicas)
            campos[5].editText?.setText(datos.medicamentosActuales)
            campos[6].editText?.setText(datos.cirugiasPrevias)
            campos[7].editText?.setText(datos.antecedentesFamiliares)
            (campos[8].editText as? MaterialAutoCompleteTextView)?.setText(datos.tabaquismo, false)
            (campos[9].editText as? MaterialAutoCompleteTextView)?.setText(datos.consumoAlcohol, false)
        }
        formularioCargado = true
        scrFormulario.visibility = View.VISIBLE
    }

    fun mostrarErrores(errores: List<String?>) {
        campos.forEachIndexed { i, campo -> campo.error = errores[i] }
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
}
