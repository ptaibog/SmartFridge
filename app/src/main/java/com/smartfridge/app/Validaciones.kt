package com.smartfridge.app

/** Mínimo de caracteres. Es el que trae Supabase por defecto: si lo cambiáis allí, cambiadlo aquí. */
const val MINIMO_CONTRASENA = 6

private val FORMATO_EMAIL = Regex("""[^\s@]+@[^\s@]+\.[^\s@]+""")

// Cada función devuelve null si el dato es correcto, o el texto de strings.xml que explica qué corregir.

fun validarEmail(email: String): Int? = when {
    email.isBlank() -> R.string.falta_email
    !FORMATO_EMAIL.matches(email.trim()) -> R.string.error_email_no_valido
    else -> null
}

fun validarContrasenaNueva(contrasena: String): Int? = when {
    contrasena.isEmpty() -> R.string.falta_contrasena
    contrasena.length < MINIMO_CONTRASENA -> R.string.contrasena_corta
    else -> null
}
