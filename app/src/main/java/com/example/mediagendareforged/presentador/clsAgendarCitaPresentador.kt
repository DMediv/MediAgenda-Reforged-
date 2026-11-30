package com.example.mediagendareforged.presentador

import com.example.mediagendareforged.conexion.retrofitCliente
import com.example.mediagendareforged.modelo.clsPacienteModelo
import com.example.mediagendareforged.modelo.dataDiaCalendario
import com.example.mediagendareforged.modelo.dataEspecialidad
import com.example.mediagendareforged.modelo.dataMedico
import com.example.mediagendareforged.vista.AgendarCitaActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.Normalizer
import java.util.Calendar
import java.util.Locale

class clsAgendarCitaPresentador(private val vista: AgendarCitaActivity) {

    private val modelo = clsPacienteModelo()

    // ---------- Datos de la cita que se está armando ----------
    private var pasoActual = 0                 // 0 = médico, 1 = horario, 2 = confirmación
    private var idCitaReprogramar = 0          // 0 = cita nueva; otro valor = se reprograma esa cita
    private var medico: dataMedico? = null
    private var fecha = ""                     // "2026-12-01"
    private var hora = ""                      // "09:30"

    // ---------- Paso 1: médicos ----------
    private var medicos: List<dataMedico> = emptyList()
    private var especialidades: List<dataEspecialidad> = emptyList()
    private var idEspecialidadFiltro = 0       // 0 = todas
    private var busqueda = ""

    // ---------- Paso 2: calendario ----------
    private val hoy = clsFechas.hoy()
    private val anioActual = hoy.substring(0, 4).toInt()
    private val mesActual = hoy.substring(5, 7).toInt() - 1
    private var anio = anioActual
    private var mes = mesActual                // 0 = enero
    private var diasDisponibles: Set<String> = emptySet()
    private var mesPedido = ""
    private var fechaPedida = ""

    private val esReprogramacion: Boolean
        get() = idCitaReprogramar != 0

    // =====================================================================
    //  Inicio
    // =====================================================================

    fun iniciarAgendar() {
        irAPaso(0)
        cargarMedicos()
    }

    // Reprogramar: el médico ya está decidido, se empieza en el paso 2
    fun iniciarReprogramar(idCita: Int, idMedico: Int, nombreMedico: String,
                           especialidad: String, consultorio: String, ubicacion: String) {
        idCitaReprogramar = idCita
        medico = dataMedico(id = idMedico, nombre = nombreMedico, especialidad = especialidad,
            consultorio = consultorio, ubicacion = ubicacion)
        vista.mostrarModoReprogramar()
        abrirPaso2()
    }

    // Se llama al volver de "Sin conexión": repite lo que falló en el paso actual
    fun reintentar() {
        when (pasoActual) {
            0 -> cargarMedicos()
            1 -> {
                cargarMes()
                if (fecha.isNotEmpty()) cargarHorarios(fecha)
            }
        }
    }

    // Botón "Anterior", flecha y botón Atrás del teléfono
    fun anterior() {
        when {
            pasoActual == 2 -> irAPaso(1)
            pasoActual == 1 && !esReprogramacion -> irAPaso(0)
            else -> vista.cerrar()       // paso 1, o paso 2 cuando se reprograma
        }
    }

    // Botón "Siguiente" / "Confirmar"
    fun siguiente() {
        when (pasoActual) {
            1 -> abrirPaso3()
            2 -> confirmar()
        }
    }

    private fun irAPaso(paso: Int) {
        pasoActual = paso
        vista.mostrarPaso(paso, hora.isNotEmpty())
    }

    // =====================================================================
    //  Paso 1 · Elegir médico (P7)
    // =====================================================================

    private fun cargarMedicos() {
        vista.mostrarCargando(true)
        CoroutineScope(Dispatchers.IO).launch {
            val resEspecialidades = modelo.obtenerEspecialidades()
            val resMedicos = modelo.obtenerMedicos()

            withContext(Dispatchers.Main) {
                vista.mostrarCargando(false)

                when (resMedicos.status) {
                    retrofitCliente.SESION_EXPIRADA -> { vista.abrirSesionExpirada(); return@withContext }
                    retrofitCliente.SIN_CONEXION -> { vista.abrirSinConexion(); return@withContext }
                }

                val listaEspecialidades = resEspecialidades.data
                if (resEspecialidades.status == retrofitCliente.EXITO && listaEspecialidades != null) {
                    especialidades = listaEspecialidades
                    vista.mostrarFichas(especialidades, idEspecialidadFiltro)
                }

                val listaMedicos = resMedicos.data
                if (resMedicos.status == retrofitCliente.EXITO && listaMedicos != null) {
                    medicos = listaMedicos
                    aplicarFiltros()
                } else {
                    vista.mostrarAviso(resMedicos.message)
                }
            }
        }
    }

    fun buscar(texto: String) {
        busqueda = texto.trim()
        aplicarFiltros()
    }

    // Tocar una ficha la elige; tocarla otra vez la quita (se ven todos)
    fun filtrarEspecialidad(idEspecialidad: Int) {
        idEspecialidadFiltro = if (idEspecialidadFiltro == idEspecialidad) 0 else idEspecialidad
        vista.mostrarFichas(especialidades, idEspecialidadFiltro)
        aplicarFiltros()
    }

    private fun aplicarFiltros() {
        val buscado = normalizar(busqueda)
        val filtrados = medicos.filter { m ->
            (idEspecialidadFiltro == 0 || m.idEspecialidad == idEspecialidadFiltro) &&
                    (normalizar(m.nombre).contains(buscado) || normalizar(m.especialidad).contains(buscado))
        }
        if (filtrados.isEmpty()) vista.mostrarSinMedicos("No hay médicos que coincidan con la búsqueda.")
        else vista.mostrarMedicos(filtrados)
    }

    fun elegirMedico(medicoElegido: dataMedico) {
        medico = medicoElegido
        fecha = ""
        hora = ""
        abrirPaso2()
    }

    // =====================================================================
    //  Paso 2 · Elegir día y horario (P8)
    // =====================================================================

    private fun abrirPaso2() {
        val m = medico ?: return
        vista.mostrarMedicoElegido(m.nombre, "${m.especialidad} · ${m.consultorio}")
        anio = anioActual
        mes = mesActual
        vista.mostrarSinDiaElegido()
        irAPaso(1)
        cargarMes()
    }

    fun mesAnterior() {
        if (esMesActual()) return
        if (mes == 0) { mes = 11; anio-- } else mes--
        cargarMes()
    }

    fun mesSiguiente() {
        if (mes == 11) { mes = 0; anio++ } else mes++
        cargarMes()
    }

    fun seleccionarDia(fechaElegida: String) {
        if (fechaElegida < hoy || fechaElegida == fecha) return
        fecha = fechaElegida
        hora = ""
        vista.habilitarSiguiente(false)
        vista.mostrarCalendario(construirDias())
        cargarHorarios(fechaElegida)
    }

    fun elegirHora(horaElegida: String) {
        hora = horaElegida
        vista.habilitarSiguiente(true)
    }

    private fun esMesActual() = anio == anioActual && mes == mesActual

    private fun cargarMes() {
        val m = medico ?: return
        val textoMes = String.format(Locale.ROOT, "%04d-%02d", anio, mes + 1)
        mesPedido = textoMes
        diasDisponibles = emptySet()
        vista.mostrarMes(clsFechas.nombreMes(mes, anio), !esMesActual())
        vista.mostrarCalendario(construirDias())

        CoroutineScope(Dispatchers.IO).launch {
            val resultado = modelo.obtenerDiasDisponibles(m.id, textoMes)

            withContext(Dispatchers.Main) {
                if (textoMes != mesPedido) return@withContext
                val datos = resultado.data
                when {
                    resultado.status == retrofitCliente.EXITO && datos != null -> {
                        diasDisponibles = datos.dias.toSet()
                        vista.mostrarCalendario(construirDias())
                    }
                    resultado.status == retrofitCliente.SESION_EXPIRADA -> vista.abrirSesionExpirada()
                    resultado.status == retrofitCliente.SIN_CONEXION -> vista.abrirSinConexion()
                }
            }
        }
    }

    private fun cargarHorarios(fechaElegida: String) {
        val m = medico ?: return
        fechaPedida = fechaElegida
        val titulo = clsFechas.fechaLarga(fechaElegida)
        vista.mostrarCargandoHorarios(true)

        CoroutineScope(Dispatchers.IO).launch {
            val resultado = modelo.obtenerHorariosDisponibles(m.id, fechaElegida)

            withContext(Dispatchers.Main) {
                if (fechaElegida != fechaPedida) return@withContext
                vista.mostrarCargandoHorarios(false)
                val datos = resultado.data
                when {
                    resultado.status == retrofitCliente.EXITO && datos != null -> {
                        if (datos.horarios.isEmpty()) vista.mostrarSinHorarios(titulo, resultado.message)
                        else vista.mostrarHorarios(titulo, datos.horarios, hora)
                    }
                    resultado.status == retrofitCliente.SESION_EXPIRADA -> vista.abrirSesionExpirada()
                    resultado.status == retrofitCliente.SIN_CONEXION -> vista.abrirSinConexion()
                    else -> vista.mostrarAviso(resultado.message)
                }
            }
        }
    }

    // Celdas del mes. Días pasados y fines de semana van en gris y no se pueden tocar.
    // El punto marca los días que tienen al menos un horario libre.
    private fun construirDias(): List<dataDiaCalendario> {
        val calendario = Calendar.getInstance()
        calendario.clear()
        calendario.set(anio, mes, 1)

        val diasDelMes = calendario.getActualMaximum(Calendar.DAY_OF_MONTH)
        val huecos = (calendario.get(Calendar.DAY_OF_WEEK) + 5) % 7    // lunes = 0 huecos

        val lista = mutableListOf<dataDiaCalendario>()
        repeat(huecos) { lista.add(dataDiaCalendario()) }

        for (dia in 1..diasDelMes) {
            val fechaDia = String.format(Locale.ROOT, "%04d-%02d-%02d", anio, mes + 1, dia)
            val columna = (huecos + dia - 1) % 7                         // 0 = lunes … 6 = domingo
            val finDeSemana = columna >= 5
            lista.add(
                dataDiaCalendario(
                    fecha = fechaDia,
                    numero = dia,
                    esPasado = fechaDia < hoy || finDeSemana,            // "no disponible"
                    tieneCitas = fechaDia in diasDisponibles,            // aquí: "tiene horarios"
                    seleccionado = fechaDia == fecha
                )
            )
        }
        return lista
    }

    // =====================================================================
    //  Paso 3 · Confirmación (P9)
    // =====================================================================

    private fun abrirPaso3() {
        val m = medico ?: return
        if (fecha.isEmpty() || hora.isEmpty()) {
            vista.mostrarAviso("Elige un día y un horario.")
            return
        }
        val consultorio = if (m.ubicacion.isEmpty()) m.consultorio else "${m.consultorio} · ${m.ubicacion}"
        vista.mostrarResumen(
            m.nombre, m.especialidad, consultorio,
            clsFechas.fechaLarga(fecha), clsFechas.rangoHora(hora)
        )
        irAPaso(2)
    }

    private fun confirmar() {
        val m = medico ?: return
        vista.mostrarCargando(true)
        CoroutineScope(Dispatchers.IO).launch {
            val resultado =
                if (esReprogramacion) modelo.reprogramarCita(idCitaReprogramar, fecha, hora)
                else modelo.agendarCita(m.id, fecha, hora)

            withContext(Dispatchers.Main) {
                vista.mostrarCargando(false)
                when {
                    resultado.status == retrofitCliente.EXITO -> {
                        if (esReprogramacion) vista.citaReprogramada(resultado.message)
                        else vista.citaAgendada(resultado.message)
                    }
                    resultado.status == retrofitCliente.SESION_EXPIRADA -> vista.abrirSesionExpirada()
                    resultado.status == retrofitCliente.SIN_CONEXION -> vista.abrirSinConexion()
                    // «Ese horario ya no está disponible / acaba de ocuparse. Elige otro.»
                    resultado.message.contains("Elige otro", ignoreCase = true) -> {
                        vista.mostrarAviso(resultado.message)
                        hora = ""
                        irAPaso(1)
                        cargarMes()
                        cargarHorarios(fecha)
                    }
                    // p. ej. «Ya no puedes reprogramar esta cita porque faltan menos de 24 horas.»
                    else -> vista.mostrarErrorYCerrar(resultado.message)
                }
            }
        }
    }

    // "Pérez" → "perez": para buscar sin importar acentos ni mayúsculas
    private fun normalizar(texto: String): String {
        return Normalizer.normalize(texto, Normalizer.Form.NFD)
            .replace(Regex("\\p{M}"), "")
            .lowercase()
    }
}
