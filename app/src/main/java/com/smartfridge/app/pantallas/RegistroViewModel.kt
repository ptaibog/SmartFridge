package com.smartfridge.app.pantallas

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartfridge.app.datos.Autenticacion
import com.smartfridge.app.datos.ErrorAcceso
import com.smartfridge.app.datos.ResultadoRegistro
import com.smartfridge.app.datos.Servicios
import com.smartfridge.app.validarContrasenaNueva
import com.smartfridge.app.validarEmail
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class EstadoRegistro(
    val cargando: Boolean = false,
    @StringRes val errorEmail: Int? = null,
    @StringRes val errorContrasena: Int? = null,
    @StringRes val mensaje: Int? = null,
    /** El email ya tiene cuenta: se ofrece ir a iniciar sesión. */
    val proponerInicioSesion: Boolean = false,
    /** Cuenta creada, pero hay que confirmar el email antes de entrar. */
    val confirmarEmail: Boolean = false,
    /** Cuenta creada y sesión abierta: toca abrir el menú. */
    val sesionAbierta: Boolean = false
)

class RegistroViewModel(
    private val autenticacion: Autenticacion = Servicios.autenticacion
) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoRegistro())
    val estado: StateFlow<EstadoRegistro> = _estado.asStateFlow()

    fun registrar(nombre: String, email: String, contrasena: String) {
        if (_estado.value.cargando) return

        val errorEmail = validarEmail(email)
        val errorContrasena = validarContrasenaNueva(contrasena)
        if (errorEmail != null || errorContrasena != null) {
            _estado.value = EstadoRegistro(errorEmail = errorEmail, errorContrasena = errorContrasena)
            return
        }

        _estado.value = EstadoRegistro(cargando = true)
        viewModelScope.launch {
            _estado.value = when (val resultado = autenticacion.registrar(nombre, email.trim(), contrasena)) {
                ResultadoRegistro.SesionAbierta -> EstadoRegistro(sesionAbierta = true)
                ResultadoRegistro.FaltaConfirmarEmail -> EstadoRegistro(confirmarEmail = true)
                is ResultadoRegistro.Fallo -> EstadoRegistro(
                    mensaje = resultado.error.mensaje,
                    proponerInicioSesion = resultado.error == ErrorAcceso.EMAIL_YA_REGISTRADO
                )
            }
        }
    }
}
