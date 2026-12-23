package com.smartfridge.app.pantallas

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartfridge.app.R
import com.smartfridge.app.datos.Autenticacion
import com.smartfridge.app.datos.Servicios
import com.smartfridge.app.validarEmail
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Lo que se ve en el formulario de inicio de sesión. Los errores son textos de strings.xml. */
data class EstadoInicio(
    val cargando: Boolean = false,
    @StringRes val errorEmail: Int? = null,
    @StringRes val errorContrasena: Int? = null,
    @StringRes val mensaje: Int? = null
)

/** Lógica de la pantalla de inicio. Al ser un ViewModel, no se pierde al girar el móvil. */
class InicioViewModel(
    private val autenticacion: Autenticacion = Servicios.autenticacion
) : ViewModel() {

    val estadoSesion = autenticacion.estadoSesion

    private val _estado = MutableStateFlow(EstadoInicio())
    val estado: StateFlow<EstadoInicio> = _estado.asStateFlow()

    fun iniciarSesion(email: String, contrasena: String) {
        if (_estado.value.cargando) return

        val errorEmail = validarEmail(email)
        val errorContrasena = if (contrasena.isEmpty()) R.string.falta_contrasena else null
        if (errorEmail != null || errorContrasena != null) {
            _estado.value = EstadoInicio(errorEmail = errorEmail, errorContrasena = errorContrasena)
            return
        }

        _estado.value = EstadoInicio(cargando = true)
        viewModelScope.launch {
            // Si va bien, estadoSesion pasa a ABIERTA y MainActivity abre el menú.
            val error = autenticacion.iniciarSesion(email.trim(), contrasena)
            _estado.value = EstadoInicio(mensaje = error?.mensaje)
        }
    }
}
