package com.smartfridge.app.datos

import android.util.Log
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.exception.AuthErrorCode
import io.github.jan.supabase.auth.exception.AuthRestException
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.io.IOException

/** Registro e inicio de sesión de verdad, usando Supabase Auth. */
class AutenticacionSupabase(private val auth: Auth) : Autenticacion {

    override val estadoSesion: Flow<EstadoSesion> = auth.sessionStatus
        .map { estado ->
            when (estado) {
                is SessionStatus.Initializing -> EstadoSesion.CARGANDO
                is SessionStatus.Authenticated -> EstadoSesion.ABIERTA
                // Hay sesión, pero sin internet no se ha podido renovar. La librería lo reintenta sola.
                is SessionStatus.RefreshFailure -> EstadoSesion.ABIERTA
                is SessionStatus.NotAuthenticated -> EstadoSesion.CERRADA
            }
        }
        .distinctUntilChanged()

    override suspend fun registrar(
        nombre: String,
        email: String,
        contrasena: String
    ): ResultadoRegistro {
        return try {
            val usuario = auth.signUpWith(Email) {
                this.email = email
                this.password = contrasena
                // La base de datos lee "nombre" al crear el perfil y la nevera (ver esquema_mvp.sql).
                // Si se deja vacío, usa la primera parte del email.
                if (nombre.isNotBlank()) {
                    data = buildJsonObject { put("nombre", nombre.trim()) }
                }
            }
            when {
                auth.currentSessionOrNull() != null -> ResultadoRegistro.SesionAbierta
                // Con la confirmación por email activada, Supabase no da un error si el email ya existe:
                // devuelve un usuario sin identidades.
                usuario?.identities?.isEmpty() == true ->
                    ResultadoRegistro.Fallo(ErrorAcceso.EMAIL_YA_REGISTRADO)
                else -> ResultadoRegistro.FaltaConfirmarEmail
            }
        } catch (e: Exception) {
            ResultadoRegistro.Fallo(traducirError(e))
        }
    }

    override suspend fun iniciarSesion(email: String, contrasena: String): ErrorAcceso? {
        return try {
            auth.signInWith(Email) {
                this.email = email
                this.password = contrasena
            }
            null
        } catch (e: Exception) {
            traducirError(e)
        }
    }

    override suspend fun cerrarSesion() {
        try {
            auth.signOut()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // Sin internet no se puede avisar a Supabase, pero la sesión se borra igualmente del móvil.
            Log.w("Autenticacion", "No se pudo avisar a Supabase del cierre de sesión", e)
            auth.clearSession()
        }
    }

    /** Convierte los errores técnicos en los que entiende la app. */
    private fun traducirError(e: Exception): ErrorAcceso = when (e) {
        // La pantalla se ha cerrado y la tarea se cancela: no es un error que mostrar.
        is CancellationException -> throw e
        is AuthRestException -> when (e.errorCode) {
            AuthErrorCode.InvalidCredentials -> ErrorAcceso.DATOS_INCORRECTOS
            AuthErrorCode.EmailNotConfirmed -> ErrorAcceso.EMAIL_SIN_CONFIRMAR
            AuthErrorCode.UserAlreadyExists, AuthErrorCode.EmailExists -> ErrorAcceso.EMAIL_YA_REGISTRADO
            AuthErrorCode.EmailAddressInvalid -> ErrorAcceso.EMAIL_NO_VALIDO
            AuthErrorCode.EmailAddressNotAuthorized -> ErrorAcceso.CORREO_NO_ENVIADO
            AuthErrorCode.WeakPassword -> ErrorAcceso.CONTRASENA_DEBIL
            AuthErrorCode.OverRequestRateLimit,
            AuthErrorCode.OverEmailSendRateLimit -> ErrorAcceso.DEMASIADOS_INTENTOS
            else -> errorDesconocido(e)
        }
        is IOException -> ErrorAcceso.SIN_CONEXION
        else -> errorDesconocido(e)
    }

    private fun errorDesconocido(e: Exception): ErrorAcceso {
        // El detalle se ve en la ventana Logcat de Android Studio.
        Log.e("Autenticacion", "Error no previsto", e)
        return ErrorAcceso.DESCONOCIDO
    }
}
