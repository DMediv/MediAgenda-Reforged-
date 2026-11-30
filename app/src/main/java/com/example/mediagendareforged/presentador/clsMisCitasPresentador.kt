package com.example.mediagendareforged.presentador

import com.example.mediagendareforged.conexion.retrofitCliente
import com.example.mediagendareforged.modelo.clsPacienteModelo
import com.example.mediagendareforged.vista.MisCitasActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class clsMisCitasPresentador(private val vista: MisCitasActivity) {

    private val modelo = clsPacienteModelo()

    // Citas activas (Programada y Reprogramada), de la más cercana a la más lejana
    fun cargarCitas() {
        vista.mostrarCargando(true)
        CoroutineScope(Dispatchers.IO).launch {
            val resultado = modelo.obtenerMisCitas("proximas")

            withContext(Dispatchers.Main) {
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
