package com.smartfridge.app.pantallas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartfridge.app.datos.Autenticacion
import com.smartfridge.app.datos.Servicios
import kotlinx.coroutines.launch

/** Lo comparten todas las pantallas que solo se pueden ver con la sesión iniciada. */
class SesionViewModel(
    private val autenticacion: Autenticacion = Servicios.autenticacion
) : ViewModel() {

    val estadoSesion = autenticacion.estadoSesion

    fun cerrarSesion() {
        viewModelScope.launch { autenticacion.cerrarSesion() }
    }
}
