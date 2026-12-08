package com.example.mediagendareforged.vista

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.View
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.ImageViewCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.mediagendareforged.R
import com.example.mediagendareforged.adaptador.clsCalendarioAdaptador
import com.example.mediagendareforged.modelo.dataCita
import com.example.mediagendareforged.modelo.dataDiaCalendario
import com.example.mediagendareforged.presentador.clsAgendaPresentador
import com.google.android.material.textfield.TextInputEditText

class AgendaActivity : AppCompatActivity() {

    private lateinit var presentador: clsAgendaPresentador
    private lateinit var adaptador: clsCalendarioAdaptador

    private lateinit var btnRegresar: ImageButton
    private lateinit var btnMesAnterior: ImageButton
    private lateinit var btnMesSiguiente: ImageButton
    private lateinit var txtMes: TextView
    private lateinit var rcvCalendario: RecyclerView
    private lateinit var txtTituloCitas: TextView
    private lateinit var lytCitasDia: LinearLayout
    private lateinit var txtSinCitasDia: TextView
    private lateinit var prgCitas: ProgressBar
    private lateinit var btnCancelarCitas: AppCompatButton
    private lateinit var navInicio: LinearLayout
    private lateinit var navPacientes: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_agenda)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(barras.left, barras.top, barras.right, barras.bottom)
            insets
        }

        enlazarVistas()
        presentador = clsAgendaPresentador(this)

        adaptador = clsCalendarioAdaptador { fecha -> presentador.seleccionarDia(fecha) }
        rcvCalendario.layoutManager = GridLayoutManager(this, 7)   // 7 columnas
        rcvCalendario.adapter = adaptador

        configurarListeners()
        clsEstilos.activarDestino(findViewById(R.id.navAgenda))
    }

    override fun onResume() {
        super.onResume()
        presentador.recargar()
    }

    private fun enlazarVistas() {
        btnRegresar = findViewById(R.id.btnRegresar)
        btnMesAnterior = findViewById(R.id.btnMesAnterior)
        btnMesSiguiente = findViewById(R.id.btnMesSiguiente)
        txtMes = findViewById(R.id.txtMes)
        rcvCalendario = findViewById(R.id.rcvCalendario)
        txtTituloCitas = findViewById(R.id.txtTituloCitas)
        lytCitasDia = findViewById(R.id.lytCitasDia)
        txtSinCitasDia = findViewById(R.id.txtSinCitasDia)
        prgCitas = findViewById(R.id.prgCitas)
        btnCancelarCitas = findViewById(R.id.btnCancelarCitas)
        navInicio = findViewById(R.id.navInicio)
        navPacientes = findViewById(R.id.navPacientes)
    }

    private fun configurarListeners() {
        btnRegresar.setOnClickListener { finish() }
        btnMesAnterior.setOnClickListener { presentador.mesAnterior() }
        btnMesSiguiente.setOnClickListener { presentador.mesSiguiente() }
        btnCancelarCitas.setOnClickListener { presentador.pedirCancelacion() }
        navInicio.setOnClickListener { clsNavegacion.abrirPanelMedico(this) }
        navPacientes.setOnClickListener { clsNavegacion.abrirDestinoMedico(this, MisPacientesActivity::class.java) }
    }

    fun mostrarMes(titulo: String, puedeRetroceder: Boolean) {
        txtMes.text = titulo
        btnMesAnterior.isEnabled = puedeRetroceder
        val color = if (puedeRetroceder) R.color.negro else R.color.gris_inactivo
        ImageViewCompat.setImageTintList(btnMesAnterior, ColorStateList.valueOf(getColor(color)))
    }

    fun mostrarCalendario(dias: List<dataDiaCalendario>) {
        adaptador.actualizar(dias)
    }

    fun mostrarCargandoCitas(cargando: Boolean) {
        prgCitas.visibility = if (cargando) View.VISIBLE else View.GONE
        if (cargando) {
            lytCitasDia.visibility = View.GONE
            txtSinCitasDia.visibility = View.GONE
            btnCancelarCitas.isEnabled = false
        }
    }

    fun habilitarCancelacion(habilitar: Boolean) {
        btnCancelarCitas.isEnabled = habilitar
    }

    fun mostrarSinCancelables() {
        mostrarAviso(getString(R.string.agenda_cancelar_sin_citas))
    }

    fun mostrarDialogoCancelarCitas(fechaLarga: String, citas: List<dataCita>) {
        val vistaDialogo = layoutInflater.inflate(R.layout.dialogo_cancelar_citas, null)
        vistaDialogo.findViewById<TextView>(R.id.txtCancelarFecha).text = fechaLarga
        val chkTodas = vistaDialogo.findViewById<CheckBox>(R.id.chkCancelarTodas)
        val lytCitas = vistaDialogo.findViewById<LinearLayout>(R.id.lytCancelarCitas)
        val edtMotivo = vistaDialogo.findViewById<TextInputEditText>(R.id.edtMotivoCancelar)
        val txtError = vistaDialogo.findViewById<TextView>(R.id.txtErrorCancelar)

        val casillas = citas.map { cita ->
            CheckBox(this).apply {
                text = getString(R.string.agenda_cancelar_fila, cita.hora, cita.paciente)
                tag = cita.id
                minHeight = (48 * resources.displayMetrics.density).toInt()
                setTextColor(getColor(R.color.negro))
                lytCitas.addView(this)
            }
        }

        var sincronizando = false
        chkTodas.setOnCheckedChangeListener { _, marcado ->
            if (sincronizando) return@setOnCheckedChangeListener
            sincronizando = true
            casillas.forEach { it.isChecked = marcado }
            sincronizando = false
            txtError.visibility = View.GONE
        }
        casillas.forEach { casilla ->
            casilla.setOnCheckedChangeListener { _, _ ->
                if (sincronizando) return@setOnCheckedChangeListener
                sincronizando = true
                chkTodas.isChecked = casillas.all { it.isChecked }
                sincronizando = false
                txtError.visibility = View.GONE
            }
        }

        val dialogo = AlertDialog.Builder(this)
            .setView(vistaDialogo)
            .create()
        dialogo.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialogo.window?.setDimAmount(0.5f)

        vistaDialogo.findViewById<AppCompatButton>(R.id.btnCancelarVolver).setOnClickListener {
            dialogo.dismiss()
        }
        vistaDialogo.findViewById<AppCompatButton>(R.id.btnCancelarContinuar).setOnClickListener {
            val ids = casillas.filter { it.isChecked }.map { it.tag as Int }
            val motivo = edtMotivo.text?.toString()?.trim().orEmpty()
            val error = when {
                ids.isEmpty() -> getString(R.string.agenda_cancelar_error_seleccion)
                motivo.length < 5 || motivo.length > 255 -> getString(R.string.agenda_cancelar_error_motivo)
                else -> ""
            }
            if (error.isNotEmpty()) {
                txtError.text = error
                txtError.visibility = View.VISIBLE
                return@setOnClickListener
            }
            txtError.visibility = View.GONE
            AlertDialog.Builder(this)
                .setTitle(R.string.agenda_cancelar_confirmar_titulo)
                .setMessage(getString(R.string.agenda_cancelar_confirmar_texto, ids.size, fechaLarga))
                .setNegativeButton(R.string.cancelar_no, null)
                .setPositiveButton(R.string.agenda_cancelar_si) { _, _ ->
                    dialogo.dismiss()
                    presentador.cancelarCitas(ids, motivo)
                }
                .show()
        }
        dialogo.show()
    }

    fun mostrarCitasDia(fechaLarga: String, citas: List<dataCita>) {
        txtTituloCitas.text = getString(R.string.agenda_citas_del, fechaLarga)
        lytCitasDia.removeAllViews()

        for (cita in citas) {
            val fila = layoutInflater.inflate(R.layout.item_agenda, lytCitasDia, false)
            fila.findViewById<TextView>(R.id.txtAgendaHora).text = cita.hora
            fila.findViewById<TextView>(R.id.txtAgendaPaciente).text = cita.paciente
            clsEstilos.pintarEstado(fila.findViewById(R.id.txtAgendaEstado), cita.estadoVisible())
            if (lytCitasDia.childCount == 0) {
                fila.findViewById<View>(R.id.vDivisor).visibility = View.GONE
            }
            fila.findViewById<View>(R.id.lytFilaCita).setOnClickListener { abrirDetalle(cita.id) }
            lytCitasDia.addView(fila)
        }

        lytCitasDia.visibility = View.VISIBLE
        txtSinCitasDia.visibility = View.GONE
    }

    fun mostrarSinCitasDia(fechaLarga: String, mensaje: String) {
        txtTituloCitas.text = getString(R.string.agenda_citas_del, fechaLarga)
        lytCitasDia.removeAllViews()
        lytCitasDia.visibility = View.GONE
        txtSinCitasDia.text = mensaje
        txtSinCitasDia.visibility = View.VISIBLE
    }

    private fun abrirDetalle(idCita: Int) {
        val intent = Intent(this, DetalleCitaMedicoActivity::class.java)
        intent.putExtra("ID_CITA", idCita)
        startActivity(intent)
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