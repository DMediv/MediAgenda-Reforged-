package com.example.mediagendareforged.adaptador

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.mediagendareforged.R
import com.example.mediagendareforged.modelo.dataMedico
import com.example.mediagendareforged.vista.clsEstilos

// alTocar recibe el médico completo: el siguiente paso necesita su nombre, especialidad y consultorio
class clsMedicosAdaptador(private val alTocar: (dataMedico) -> Unit) :
    RecyclerView.Adapter<clsMedicosAdaptador.Fila>() {

    private var medicos: List<dataMedico> = emptyList()

    fun actualizar(lista: List<dataMedico>) {
        medicos = lista
        notifyDataSetChanged()
    }

    class Fila(vista: View) : RecyclerView.ViewHolder(vista) {
        val txtIniciales: TextView = vista.findViewById(R.id.txtInicialesMedico)
        val txtNombre: TextView = vista.findViewById(R.id.txtNombreMedico)
        val txtEspecialidad: TextView = vista.findViewById(R.id.txtEspecialidadMedico)
        val txtConsultorio: TextView = vista.findViewById(R.id.txtConsultorioMedico)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Fila {
        val vista = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_medico, parent, false)
        return Fila(vista)
    }

    override fun onBindViewHolder(fila: Fila, posicion: Int) {
        val medico = medicos[posicion]
        fila.txtIniciales.text = clsEstilos.iniciales(medico.nombre)
        fila.txtNombre.text = medico.nombre
        fila.txtEspecialidad.text = medico.especialidad
        // Ficha con el color de la especialidad, sin borde
        clsEstilos.pintarFicha(fila.txtEspecialidad, clsEstilos.colorEspecialidad(medico.especialidad), false)
        fila.txtConsultorio.text = medico.consultorio
        fila.itemView.setOnClickListener { alTocar(medico) }
    }

    override fun getItemCount(): Int = medicos.size
}
