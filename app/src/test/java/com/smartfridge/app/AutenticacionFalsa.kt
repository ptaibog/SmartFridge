package com.smartfridge.app

import com.smartfridge.app.datos.Autenticacion
import com.smartfridge.app.datos.ErrorAcceso
import com.smartfridge.app.datos.EstadoSesion
import com.smartfridge.app.datos.ResultadoRegistro
import kotlinx.coroutines.flow.MutableStateFlow

/** Hace de Supabase en las pruebas: responde lo que le digamos y apunta con qué datos se la llamó. */
class AutenticacionFalsa(
    private val errorAlIniciar: ErrorAcceso? = null,
    private val resultadoRegistro: ResultadoRegistro = ResultadoRegistro.SesionAbierta
) : Autenticacion {

    override val estadoSesion = MutableStateFlow(EstadoSesion.CERRADA)
    val emailsRecibidos = mutableListOf<String>()

    override suspend fun registrar(nombre: String, email: String, contrasena: String): ResultadoRegistro {
        emailsRecibidos += email
        return resultadoRegistro
    }

    override suspend fun iniciarSesion(email: String, contrasena: String): ErrorAcceso? {
        emailsRecibidos += email
        return errorAlIniciar
    }

    override suspend fun cerrarSesion() {
        estadoSesion.value = EstadoSesion.CERRADA
    }
}
