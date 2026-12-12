package com.example.doki_doki.repository

object ValidadorFormulario {

    private val REGEX_CORREO = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun validarCorreo(correo: String): String? = when {
        correo.isBlank() -> "Ingresa tu correo"
        !REGEX_CORREO.matches(correo.trim()) -> "Ingresa un correo válido"
        else -> null
    }

    fun validarContrasenaLogin(contrasena: String): String? =
        if (contrasena.isBlank()) "Ingresa tu contraseña" else null

    // el nombre no puede estar vacío y debe tener al menos 3 letras
    fun validarNombre(nombre: String): String? = when {
        nombre.isBlank() -> "Ingresa tu nombre"
        nombre.trim().length < 3 -> "El nombre debe tener al menos 3 letras"
        else -> null
    }

    // en el registro la contraseña debe tener mínimo 8 caracteres y al menos un número
    fun validarContrasenaRegistro(contrasena: String): String? = when {
        contrasena.isBlank() -> "Ingresa una contraseña"
        contrasena.length < 8 -> "La contraseña debe tener al menos 8 caracteres"
        !contrasena.any { it.isDigit() } -> "La contraseña debe tener al menos un número"
        else -> null
    }

    // las dos contraseñas tienen que ser iguales
    fun validarConfirmacion(contrasena: String, confirmacion: String): String? = when {
        confirmacion.isBlank() -> "Repite la contraseña"
        confirmacion != contrasena -> "Las contraseñas no coinciden"
        else -> null
    }

    fun validarTerminos(acepta: Boolean): String? =
        if (!acepta) "Debes aceptar los términos y condiciones" else null

    // validaciones para la bitácora de terreno
    fun validarTituloTerreno(titulo: String): String? = when {
        titulo.isBlank() -> "Ingresa un título para el registro"
        titulo.trim().length < 4 -> "El título debe tener al menos 4 caracteres"
        else -> null
    }

    fun validarUbicacionTerreno(ubicacion: String): String? =
        if (ubicacion.isBlank()) "Ingresa el sector o captura el GPS" else null

    fun validarObservacionTerreno(observacion: String): String? = when {
        observacion.isBlank() -> "Describe el hallazgo o medición en terreno"
        observacion.trim().length < 10 -> "Agrega un poco más de detalle (mínimo 10 caracteres)"
        else -> null
    }

    // validación de superficie para la calculadora de carbono en madera
    fun validarMetrosCuadrados(texto: String): String? {
        val valor = texto.replace(",", ".").toDoubleOrNull()
        return when {
            texto.isBlank() -> "Ingresa los m² a simular"
            valor == null || valor <= 0.0 -> "Ingresa una superficie mayor a 0"
            valor > 50000.0 -> "Ingresa un valor menor o igual a 50.000 m²"
            else -> null
        }
    }
}