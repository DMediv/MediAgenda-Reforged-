package com.example.mediagendareforged.adaptador

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.mediagendareforged.R

class clsHorariosAdaptador(private val alElegir: (String) -> Unit) :
    RecyclerView.Adapter<clsHorariosAdaptador.Bloque>() {

    private var horarios: List<String> = emptyList()
    private var elegido = ""

    // elegido: la hora que ya estaba elegida ("" si ninguna)
    fun actualizar(lista: List<String>, horaElegida: String) {
        horarios = lista
        elegido = horaElegida
        notifyDataSetChanged()
    }

    class Bloque(vista: View) : RecyclerView.ViewHolder(vista) {
        val txtBloque: TextView = vista.findViewById(R.id.txtBloque)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Bloque {
        val vista = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_horario, parent, false)
        return Bloque(vista)
    }

    override fun onBindViewHolder(bloque: Bloque, posicion: Int) {
        val hora = horarios[posicion]
        bloque.txtBloque.text = hora
        // isSelected activa el estado "seleccionado" de pestana.xml y texto_pestana.xml
        bloque.txtBloque.isSelected = hora == elegido
        bloque.txtBloque.setOnClickListener {
            elegido = hora
            notifyDataSetChanged()           // repinta: solo el elegido queda azul
            alElegir(hora)
        }
    }

    override fun getItemCount(): Int = horarios.size
}
