package com.example.mediagendareforged.adaptador

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.mediagendareforged.R
import com.example.mediagendareforged.modelo.dataNotificacion

class clsNotificacionesAdaptador(
    private val formatearFecha: (String) -> String,
    private val alTocar: (dataNotificacion) -> Unit
) : RecyclerView.Adapter<clsNotificacionesAdaptador.Fila>() {

    private var avisos: List<dataNotificacion> = emptyList()

    fun actualizar(lista: List<dataNotificacion>) {
        avisos = lista
        notifyDataSetChanged()
    }

    class Fila(vista: View) : RecyclerView.ViewHolder(vista) {
        val vNoLeida: View = vista.findViewById(R.id.vNoLeida)
        val txtTitulo: TextView = vista.findViewById(R.id.txtTituloAviso)
        val txtFecha: TextView = vista.findViewById(R.id.txtFechaAviso)
        val txtMensaje: TextView = vista.findViewById(R.id.txtMensajeAviso)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Fila {
        val vista = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_notificacion, parent, false)
        return Fila(vista)
    }

    override fun onBindViewHolder(fila: Fila, posicion: Int) {
        val aviso = avisos[posicion]
        val contexto = fila.itemView.context
        fila.txtTitulo.text = aviso.titulo
        fila.txtTitulo.setTextColor(
            contexto.getColor(if (aviso.tipo.startsWith("cancelacion")) R.color.rojo_alerta else R.color.azul_primario)
        )
        fila.txtFecha.text = formatearFecha(aviso.fecha)
        fila.txtMensaje.text = aviso.mensaje
        fila.vNoLeida.visibility = if (aviso.leida) View.GONE else View.VISIBLE
        fila.itemView.setOnClickListener { alTocar(aviso) }
    }

    override fun getItemCount(): Int = avisos.size
}
