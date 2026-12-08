package com.example.mediagendareforged.vista

import android.content.res.ColorStateList
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.res.ResourcesCompat
import androidx.core.widget.ImageViewCompat
import com.example.mediagendareforged.R
import android.graphics.drawable.GradientDrawable

object clsEstilos {

    fun activarDestino(destino: LinearLayout) {
        val contexto = destino.context
        val indicador = destino.getChildAt(0) as FrameLayout
        val icono = indicador.getChildAt(0) as ImageView
        val texto = destino.getChildAt(1) as TextView
        val dosDp = (2 * contexto.resources.displayMetrics.density).toInt()

        indicador.setBackgroundResource(R.drawable.indicador_navegacion)
        icono.setPadding(dosDp, dosDp, dosDp, dosDp)
        ImageViewCompat.setImageTintList(icono,
            ColorStateList.valueOf(contexto.getColor(R.color.azul_navegacion)))
        texto.setTextColor(contexto.getColor(R.color.azul_primario))
        texto.typeface = ResourcesCompat.getFont(contexto, R.font.inter_semibold)
        destino.isClickable = false
    }

    fun pintarEstado(etiqueta: TextView, estado: String) {
        val color = when (estado.lowercase()) {
            "agendada" -> R.color.estado_programada
            "reprogramada" -> R.color.estado_reprogramada
            "atendida" -> R.color.estado_atendida
            "cancelada" -> R.color.estado_cancelada
            "no asistió" -> R.color.divisor
            else -> R.color.fondo
        }
        etiqueta.text = estado
        etiqueta.backgroundTintList = ColorStateList.valueOf(etiqueta.context.getColor(color))
    }

    fun iniciales(nombre: String): String {
        return nombre.split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
    }

    // Color de cada especialidad (solo se usa en "Agendar cita: médico")
    fun colorEspecialidad(especialidad: String): Int {
        return when (especialidad.lowercase()) {
            "medicina interna" -> R.color.estado_programada
            "pediatría", "pediatria" -> R.color.estado_atendida
            "cirugía", "cirugia" -> R.color.estado_cancelada
            "traumatología", "traumatologia" -> R.color.especialidad_traumatologia
            else -> R.color.fondo
        }
    }

    // "Medicina interna" se abrevia para que las 4 fichas quepan en una fila
    fun nombreCortoEspecialidad(especialidad: String): String {
        return if (especialidad.lowercase() == "medicina interna") "Med. interna" else especialidad
    }

    // Ficha de filtro: fondo de color, esquinas de 12dp y borde negro de 2dp si se pide
    fun pintarFicha(ficha: TextView, colorFondo: Int, conBorde: Boolean) {
        val contexto = ficha.context
        val densidad = contexto.resources.displayMetrics.density
        val fondo = GradientDrawable()
        fondo.cornerRadius = 12 * densidad
        fondo.setColor(contexto.getColor(colorFondo))
        if (conBorde) {
            fondo.setStroke((2 * densidad).toInt(), contexto.getColor(R.color.negro))
        }
        ficha.background = fondo
    }

}