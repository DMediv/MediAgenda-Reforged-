package com.example.mediagendareforged.presentador

import com.example.mediagendareforged.conexion.retrofitCliente
import com.example.mediagendareforged.modelo.clsPacienteModelo
import com.example.mediagendareforged.vista.HistorialCitasActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class clsHistorialCitasPresentador(private val vista: HistorialCitasActivity) {

    companion object {
        const val TODAS = ""
        const val ATENDIDAS = "Atendida"
        const val CANCELADAS = "Cancelada"
    }

    private val modelo = clsPacienteModelo()
    private var filtroPedido = TODAS

    // filtro: TODAS, ATENDIDAS o CANCELADAS
    fun cargarCitas(filtro: String) {
        filtroPedido = filtro
        vista.mostrarCargando(true)
        CoroutineScope(Dispatchers.IO).launch {
            // "Todas" no manda el parámetro estado (null)
            val estado = if (filtro == TODAS) null else filtro
            val resultado = modelo.obtenerMisCitas("historial", estado)

            withContext(Dispatchers.Main) {
                // Si mientras tanto se eligió otra ficha, esta respuesta ya no sirve
                if (filtro != filtroPedido) return@withContext

                vista.mostrarCargando(false)
                val citas = resultado.data

                when {
                    resultado.status == retrofitCliente.EXITO && citas != null -> {
                        if (citas.isEmpty()) vista.mostrarVacio(resultado.message)
                        else vista.mostrarCitas(citas)
                    }
                    resultado.status == retrofitCliente.SESION_EXPIRADA -> vista.abrirSesionExpirada()
                    resultado.status == retrofitCliente.SIN_CONEXION -> vista.abrirSinConexion()
                    else -> vista.mostrarAviso(resultado.message)
                }
            }
        }
    }
}
