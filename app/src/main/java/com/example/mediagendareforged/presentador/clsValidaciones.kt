package com.example.mediagendareforged.presentador

import java.util.Calendar

object clsValidaciones {

    const val MENSAJE_OBLIGATORIO = "Este campo es obligatorio."

    private val REGEX_CORREO = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private val REGEX_USUARIO = Regex("^[A-Za-z0-9._-]{4,50}$")
    private val REGEX_TELEFONO = Regex("^[0-9]{10}$")
    private val REGEX_CODIGO_POSTAL = Regex("^[0-9]{5}$")

    private val REGEX_FECHA = Regex("^[0-9]{4}-[0-9]{2}-[0-9]{2}$")
    private val REGEX_NUMERO_DOMICILIO = Regex("^[A-Za-z0-9 #/.-]+$")

    fun validarObligatorio(valor: String): String? {
        return if (valor.isBlank()) MENSAJE_OBLIGATORIO else null
    }

    fun validarTexto(valor: String, maximo: Int): String? {
        validarObligatorio(valor)?.let { return it }
        return if (valor.trim().length > maximo) "Admite como máximo $maximo caracteres." else null
    }

    fun validarTelefono(telefono: String): String? {
        validarObligatorio(telefono)?.let { return it }
        return if (!REGEX_TELEFONO.matches(telefono.trim())) "El teléfono debe tener 10 dígitos, solo números." else null
    }

    fun validarCodigoPostal(codigo: String): String? {
        validarObligatorio(codigo)?.let { return it }
        return if (!REGEX_CODIGO_POSTAL.matches(codigo.trim())) "El código postal debe tener 5 dígitos, solo números." else null
    }

    fun validarCorreo(correo: String): String? {
        validarTexto(correo, 100)?.let { return it }
        return if (!REGEX_CORREO.matches(correo.trim())) "El correo electrónico no tiene un formato válido." else null
    }


    fun validarFechaNacimiento(fecha: String, hoy: String = clsFechas.hoy()): String? {
        validarObligatorio(fecha)?.let { return it }
        if (!REGEX_FECHA.matches(fecha) || !esFechaReal(fecha)) return "La fecha de nacimiento no es válida."
        return when {
            fecha >= hoy -> "La fecha de nacimiento debe ser anterior a hoy."
            fecha < "1900-01-01" -> "La fecha de nacimiento no es válida."
            else -> null
        }
    }

    private fun esFechaReal(fecha: String): Boolean {
        val calendario = Calendar.getInstance()
        calendario.isLenient = false
        calendario.clear()
        calendario.set(fecha.substring(0, 4).toInt(), fecha.substring(5, 7).toInt() - 1, fecha.substring(8, 10).toInt())
        return try {
            calendario.timeInMillis
            true
        } catch (e: IllegalArgumentException) {
            false
        }
    }

    // v12: campo opcional (los 5 textos médicos). Vacío = válido.
    fun validarOpcional(valor: String, maximo: Int): String? {
        return if (valor.trim().length > maximo) "Admite como máximo $maximo caracteres." else null
    }

    // v12: número exterior del domicilio: 12, 45-B, S/N
    fun validarNumeroDomicilio(numero: String): String? {
        validarTexto(numero, 15)?.let { return it }
        return if (!REGEX_NUMERO_DOMICILIO.matches(numero.trim()))
            "Usa números, letras, «#», «/» o «-» (por ejemplo 12, 45-B o S/N)."
        else null
    }

    fun validarPeso(peso: String): String? =
        validarDecimal(peso, 1.0, 500.0, "El peso debe estar entre 1 y 500 kg.")

    fun validarEstatura(estatura: String): String? =
        validarDecimal(estatura, 0.30, 2.50, "La estatura debe estar entre 0.30 y 2.50 m.")

    // v12: los 10 datos médicos en este orden: tipo de sangre, peso, estatura,
    // alergias, enfermedades, medicamentos, cirugías, antecedentes, tabaquismo y alcohol.
    // Los 5 textos son opcionales; los demás, obligatorios.
    fun validarDatosMedicos(
        tipoSangre: String, peso: String, estatura: String,
        alergias: String, enfermedades: String, medicamentos: String,
        cirugias: String, antecedentes: String, tabaquismo: String, alcohol: String
    ): List<String?> = listOf(
        validarObligatorio(tipoSangre),
        validarPeso(peso),
        validarEstatura(estatura),
        validarOpcional(alergias, 255),
        validarOpcional(enfermedades, 255),
        validarOpcional(medicamentos, 255),
        validarOpcional(cirugias, 255),
        validarOpcional(antecedentes, 255),
        validarObligatorio(tabaquismo),
        validarObligatorio(alcohol)
    )

    // "72,5" → 72.5 (solo se llama después de validar)
    fun aDecimal(valor: String): Double = valor.trim().replace(',', '.').toDouble()

    fun validarUsuario(usuario: String): String? {
        validarObligatorio(usuario)?.let { return it }
        return if (!REGEX_USUARIO.matches(usuario.trim()))
            "El usuario debe tener de 4 a 50 caracteres: letras sin acento, números, punto, guion o guion bajo."
        else null
    }

    fun validarContrasena(contrasena: String): String? {
        return when {
            contrasena.isEmpty() -> MENSAJE_OBLIGATORIO
            contrasena.length < 8 -> "La contraseña debe tener al menos 8 caracteres."
            contrasena.length > 72 -> "La contraseña admite como máximo 72 caracteres."
            else -> null
        }
    }

    fun validarConfirmacion(contrasena: String, confirmacion: String): String? {
        return when {
            confirmacion.isEmpty() -> MENSAJE_OBLIGATORIO
            contrasena != confirmacion -> "La contraseña y su confirmación no coinciden."
            else -> null
        }
    }

    private fun validarDecimal(valor: String, minimo: Double, maximo: Double, mensajeRango: String): String? {
        validarObligatorio(valor)?.let { return it }
        val numero = valor.trim().replace(',', '.').toDoubleOrNull()
            ?: return "Escribe solo números."
        return if (numero < minimo || numero > maximo) mensajeRango else null
    }
}
