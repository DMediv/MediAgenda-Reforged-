package com.example.mediagendareforged.vista

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import android.widget.ViewFlipper
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.ImageViewCompat
import androidx.core.widget.NestedScrollView
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.mediagendareforged.R
import com.example.mediagendareforged.adaptador.clsCalendarioAdaptador
import com.example.mediagendareforged.adaptador.clsHorariosAdaptador
import com.example.mediagendareforged.adaptador.clsMedicosAdaptador
import com.example.mediagendareforged.modelo.dataDiaCalendario
import com.example.mediagendareforged.modelo.dataEspecialidad
import com.example.mediagendareforged.modelo.dataMedico
import com.example.mediagendareforged.presentador.clsAgendarCitaPresentador
import com.google.android.material.textfield.TextInputEditText

class AgendarCitaActivity : AppCompatActivity() {

    private lateinit var presentador: clsAgendarCitaPresentador
    private lateinit var adaptadorMedicos: clsMedicosAdaptador
    private lateinit var adaptadorCalendario: clsCalendarioAdaptador
    private lateinit var adaptadorHorarios: clsHorariosAdaptador

    // Comunes
    private lateinit var btnRegresar: ImageButton
    private lateinit var txtTituloBarra: TextView
    private lateinit var circulosPaso: List<TextView>
    private lateinit var txtPasoActual: TextView
    private lateinit var scrPasos: NestedScrollView
    private lateinit var vfPasos: ViewFlipper
    private lateinit var lytBotones: LinearLayout
    private lateinit var btnAnterior: AppCompatButton
    private lateinit var btnSiguiente: AppCompatButton
    private lateinit var prgCargando: ProgressBar

    // Paso 1
    private lateinit var txtBuscarMedico: TextInputEditText
    private lateinit var lytFichas: LinearLayout
    private lateinit var rcvMedicos: RecyclerView
    private lateinit var txtSinMedicos: TextView

    // Paso 2
    private lateinit var txtMedicoElegido: TextView
    private lateinit var txtDetalleMedico: TextView
    private lateinit var btnMesAnterior: ImageButton
    private lateinit var btnMesSiguiente: ImageButton
    private lateinit var txtMes: TextView
    private lateinit var rcvCalendario: RecyclerView
    private lateinit var txtTituloHorarios: TextView
    private lateinit var rcvHorarios: RecyclerView
    private lateinit var txtSinHorarios: TextView
    private lateinit var prgHorarios: ProgressBar

    // Paso 3
    private lateinit var lytResumen: LinearLayout
    private lateinit var txtAvisoConfirmacion: TextView

    private var esReprogramacion = false
    private var recargarAlVolver = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_agendar_cita)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(barras.left, barras.top, barras.right, barras.bottom)
            insets
        }

        enlazarVistas()
        presentador = clsAgendarCitaPresentador(this)
        configurarListas()
        configurarListeners()

        // Si llega ID_CITA, se reprograma esa cita; si no, se agenda una nueva
        val idCita = intent.getIntExtra("ID_CITA", 0)
        if (idCita != 0) {
            presentador.iniciarReprogramar(
                idCita,
                intent.getIntExtra("ID_MEDICO", 0),
                intent.getStringExtra("MEDICO") ?: "",
                intent.getStringExtra("ESPECIALIDAD") ?: "",
                intent.getStringExtra("CONSULTORIO") ?: "",
                intent.getStringExtra("UBICACION") ?: ""
            )
        } else {
            presentador.iniciarAgendar()
        }
    }

    // Solo se recarga al volver de "Sin conexión": así no se pierde lo ya elegido
    override fun onResume() {
        super.onResume()
        if (recargarAlVolver) {
            recargarAlVolver = false
            presentador.reintentar()
        }
    }

    private fun enlazarVistas() {
        btnRegresar = findViewById(R.id.btnRegresar)
        txtTituloBarra = findViewById(R.id.txtTituloBarra)
        circulosPaso = listOf(findViewById(R.id.txtPaso1), findViewById(R.id.txtPaso2), findViewById(R.id.txtPaso3))
        txtPasoActual = findViewById(R.id.txtPasoActual)
        scrPasos = findViewById(R.id.scrPasos)
        vfPasos = findViewById(R.id.vfPasos)
        lytBotones = findViewById(R.id.lytBotones)
        btnAnterior = findViewById(R.id.btnAnterior)
        btnSiguiente = findViewById(R.id.btnSiguiente)
        prgCargando = findViewById(R.id.prgCargando)

        txtBuscarMedico = findViewById(R.id.txtBuscarMedico)
        lytFichas = findViewById(R.id.lytFichas)
        rcvMedicos = findViewById(R.id.rcvMedicos)
        txtSinMedicos = findViewById(R.id.txtSinMedicos)

        txtMedicoElegido = findViewById(R.id.txtMedicoElegido)
        txtDetalleMedico = findViewById(R.id.txtDetalleMedico)
        btnMesAnterior = findViewById(R.id.btnMesAnterior)
        btnMesSiguiente = findViewById(R.id.btnMesSiguiente)
        txtMes = findViewById(R.id.txtMes)
        rcvCalendario = findViewById(R.id.rcvCalendario)
        txtTituloHorarios = findViewById(R.id.txtTituloHorarios)
        rcvHorarios = findViewById(R.id.rcvHorarios)
        txtSinHorarios = findViewById(R.id.txtSinHorarios)
        prgHorarios = findViewById(R.id.prgHorarios)

        lytResumen = findViewById(R.id.lytResumen)
        txtAvisoConfirmacion = findViewById(R.id.txtAvisoConfirmacion)
    }

    private fun configurarListas() {
        adaptadorMedicos = clsMedicosAdaptador { medico -> presentador.elegirMedico(medico) }
        rcvMedicos.layoutManager = LinearLayoutManager(this)
        rcvMedicos.adapter = adaptadorMedicos

        adaptadorCalendario = clsCalendarioAdaptador { fecha -> presentador.seleccionarDia(fecha) }
        rcvCalendario.layoutManager = GridLayoutManager(this, 7)     // 7 columnas: L a D
        rcvCalendario.adapter = adaptadorCalendario

        adaptadorHorarios = clsHorariosAdaptador { hora -> presentador.elegirHora(hora) }
        rcvHorarios.layoutManager = GridLayoutManager(this, 3)       // 3 bloques por fila
        rcvHorarios.adapter = adaptadorHorarios
    }

    private fun configurarListeners() {
        btnRegresar.setOnClickListener { presentador.anterior() }
        btnAnterior.setOnClickListener { presentador.anterior() }
        btnSiguiente.setOnClickListener { presentador.siguiente() }
        btnMesAnterior.setOnClickListener { presentador.mesAnterior() }
        btnMesSiguiente.setOnClickListener { presentador.mesSiguiente() }
        txtBuscarMedico.doAfterTextChanged { texto -> presentador.buscar(texto?.toString() ?: "") }

        // El botón Atrás del teléfono hace lo mismo que "Anterior"
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                presentador.anterior()
            }
        })
    }

    // =====================================================================
    //  Comunes
    // =====================================================================

    fun mostrarModoReprogramar() {
        esReprogramacion = true
        txtTituloBarra.setText(R.string.reprogramar_titulo)
        txtAvisoConfirmacion.setText(R.string.reprogramar_aviso)
    }

    // paso: 0, 1 o 2 · horaElegida: si ya hay hora, "Siguiente" se habilita
    fun mostrarPaso(paso: Int, horaElegida: Boolean) {
        vfPasos.displayedChild = paso
        scrPasos.scrollTo(0, 0)
        txtPasoActual.text = getString(R.string.agendar_paso_n, paso + 1)
        actualizarIndicador(paso)

        // Paso 1: sin botones (al tocar un médico se avanza solo)
        lytBotones.visibility = if (paso == 0) View.GONE else View.VISIBLE

        // Al reprogramar, en el paso 2 "Anterior" significa salir
        btnAnterior.setText(
            if (esReprogramacion && paso == 1) R.string.editar_cancelar else R.string.registro_anterior
        )
        when (paso) {
            1 -> {
                btnSiguiente.setText(R.string.registro_siguiente)
                btnSiguiente.isEnabled = horaElegida
            }
            2 -> {
                btnSiguiente.setText(
                    if (esReprogramacion) R.string.reprogramar_confirmar else R.string.agendar_confirmar
                )
                btnSiguiente.isEnabled = true
            }
        }
    }

    // Mismo indicador que el registro: completado = ✓, activo = número blanco, pendiente = número negro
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

    fun habilitarSiguiente(habilitado: Boolean) {
        btnSiguiente.isEnabled = habilitado
    }

    fun mostrarCargando(cargando: Boolean) {
        prgCargando.visibility = if (cargando) View.VISIBLE else View.GONE
        btnAnterior.isEnabled = !cargando
        if (cargando) btnSiguiente.isEnabled = false
    }

    // =====================================================================
    //  Paso 1
    // =====================================================================

    fun mostrarFichas(especialidades: List<dataEspecialidad>, idSeleccionada: Int) {
        lytFichas.removeAllViews()
        for (especialidad in especialidades) {
            val ficha = layoutInflater.inflate(R.layout.item_ficha, lytFichas, false) as TextView
            ficha.setTextAppearance(R.style.Texto_Nota)          // 12 sp, como pide la guía
            ficha.setTextColor(getColor(R.color.negro))
            ficha.text = clsEstilos.nombreCortoEspecialidad(especialidad.nombre)
            val elegida = especialidad.id == idSeleccionada
            clsEstilos.pintarFicha(ficha, clsEstilos.colorEspecialidad(especialidad.nombre), elegida)
            ficha.isSelected = elegida
            ficha.setOnClickListener { presentador.filtrarEspecialidad(especialidad.id) }
            lytFichas.addView(ficha)
        }
    }

    fun mostrarMedicos(medicos: List<dataMedico>) {
        adaptadorMedicos.actualizar(medicos)
        rcvMedicos.visibility = View.VISIBLE
        txtSinMedicos.visibility = View.GONE
    }

    fun mostrarSinMedicos(mensaje: String) {
        adaptadorMedicos.actualizar(emptyList())
        rcvMedicos.visibility = View.GONE
        txtSinMedicos.text = mensaje
        txtSinMedicos.visibility = View.VISIBLE
    }

    // =====================================================================
    //  Paso 2
    // =====================================================================

    fun mostrarMedicoElegido(nombre: String, detalle: String) {
        txtMedicoElegido.text = nombre
        txtDetalleMedico.text = detalle
    }

    fun mostrarMes(titulo: String, puedeRetroceder: Boolean) {
        txtMes.text = titulo
        btnMesAnterior.isEnabled = puedeRetroceder
        val color = if (puedeRetroceder) R.color.negro else R.color.gris_inactivo
        ImageViewCompat.setImageTintList(btnMesAnterior, ColorStateList.valueOf(getColor(color)))
    }

    fun mostrarCalendario(dias: List<dataDiaCalendario>) {
        adaptadorCalendario.actualizar(dias)
    }

    fun mostrarSinDiaElegido() {
        txtTituloHorarios.visibility = View.GONE
        rcvHorarios.visibility = View.GONE
        txtSinHorarios.setText(R.string.agendar_elige_dia)
        txtSinHorarios.visibility = View.VISIBLE
    }

    fun mostrarCargandoHorarios(cargando: Boolean) {
        prgHorarios.visibility = if (cargando) View.VISIBLE else View.GONE
        if (cargando) {
            rcvHorarios.visibility = View.GONE
            txtSinHorarios.visibility = View.GONE
        }
    }

    fun mostrarHorarios(fechaLarga: String, horarios: List<String>, horaElegida: String) {
        txtTituloHorarios.text = getString(R.string.agendar_horarios_del, fechaLarga)
        txtTituloHorarios.visibility = View.VISIBLE
        adaptadorHorarios.actualizar(horarios, horaElegida)
        rcvHorarios.visibility = View.VISIBLE
        txtSinHorarios.visibility = View.GONE
    }

    fun mostrarSinHorarios(fechaLarga: String, mensaje: String) {
        txtTituloHorarios.text = getString(R.string.agendar_horarios_del, fechaLarga)
        txtTituloHorarios.visibility = View.VISIBLE
        adaptadorHorarios.actualizar(emptyList(), "")
        rcvHorarios.visibility = View.GONE
        txtSinHorarios.text = mensaje
        txtSinHorarios.visibility = View.VISIBLE
    }

    // =====================================================================
    //  Paso 3
    // =====================================================================

    fun mostrarResumen(medico: String, especialidad: String, consultorio: String,
                       fecha: String, hora: String) {
        lytResumen.removeAllViews()
        agregarDato(R.string.detalle_medico, medico)
        agregarDato(R.string.detalle_especialidad, especialidad)
        agregarDato(R.string.detalle_consultorio, consultorio)
        agregarDato(R.string.detalle_fecha, fecha)
        agregarDato(R.string.detalle_hora, hora)
    }

    private fun agregarDato(etiqueta: Int, valor: String) {
        val fila = layoutInflater.inflate(R.layout.fila_dato, lytResumen, false)
        fila.findViewById<TextView>(R.id.txtEtiquetaDato).setText(etiqueta)
        fila.findViewById<TextView>(R.id.txtValorDato).text = valor
        if (lytResumen.childCount == 0) {
            fila.findViewById<View>(R.id.vDivisor).visibility = View.GONE
        }
        lytResumen.addView(fila)
    }

    // Cita nueva: se va a "Mis citas" (con el panel debajo)
    fun citaAgendada(mensaje: String) {
        mostrarAviso(mensaje)                                  // "Cita agendada"
        clsNavegacion.abrirDestinoPaciente(this, MisCitasActivity::class.java)
        finish()
    }

    // Reprogramación: se regresa al detalle, que se recarga solo y ya muestra "Reprogramada"
    fun citaReprogramada(mensaje: String) {
        mostrarAviso(mensaje)                                  // "Cita reprogramada"
        finish()
    }

    fun cerrar() {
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
        recargarAlVolver = true
        clsNavegacion.abrirSinConexion(this)
    }

    fun abrirSesionExpirada() {
        clsNavegacion.abrirSesionExpirada(this)
    }
}
