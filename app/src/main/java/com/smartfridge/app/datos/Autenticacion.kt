package com.smartfridge.app.datos

import androidx.annotation.StringRes
import com.smartfridge.app.R
import kotlinx.coroutines.flow.Flow

/**
 * Todo lo que la app necesita saber hacer con las cuentas de usuario.
 *
 * Es una interfaz para que las pantallas no dependan de Supabase directamente:
 * la app usa [AutenticacionSupabase] y las pruebas usan una versión falsa sin internet.
 */
interface Autenticacion {

    /** Avisa cada vez que cambia la sesión (se abre, se cierra...). */
    val estadoSesion: Flow<EstadoSesion>

    suspend fun registrar(nombre: String, email: String, contrasena: String): ResultadoRegistro

    /** Devuelve null si ha ido bien, o el error que hay que mostrar. */
    suspend fun iniciarSesion(email: String, contrasena: String): ErrorAcceso?

    suspend fun cerrarSesion()
}

enum class EstadoSesion {
    /** La app acaba de abrirse y está mirando si había una sesión guardada. */
    CARGANDO,
    ABIERTA,
    CERRADA
}

sealed interface ResultadoRegistro {
    /** Cuenta creada y sesión abierta: se puede entrar en el menú. */
    data object SesionAbierta : ResultadoRegistro

    /** Cuenta creada, pero Supabase pide confirmar el email antes de entrar. */
    data object FaltaConfirmarEmail : ResultadoRegistro

    data class Fallo(val error: ErrorAcceso) : ResultadoRegistro
}

/** Errores posibles, cada uno con el texto que ve el usuario (están en strings.xml). */
enum class ErrorAcceso(@StringRes val mensaje: Int) {
    DATOS_INCORRECTOS(R.string.error_datos_incorrectos),
    EMAIL_SIN_CONFIRMAR(R.string.error_email_sin_confirmar),
    EMAIL_YA_REGISTRADO(R.string.error_email_ya_registrado),
    EMAIL_NO_VALIDO(R.string.error_email_no_valido),
    CONTRASENA_DEBIL(R.string.error_contrasena_debil),
    CORREO_NO_ENVIADO(R.string.error_correo_no_enviado),
    DEMASIADOS_INTENTOS(R.string.error_demasiados_intentos),
    SIN_CONEXION(R.string.error_sin_conexion),
    DESCONOCIDO(R.string.error_desconocido)
}
