package com.smartfridge.app

import com.smartfridge.app.datos.ErrorAcceso
import com.smartfridge.app.datos.ResultadoRegistro
import com.smartfridge.app.pantallas.InicioViewModel
import com.smartfridge.app.pantallas.RegistroViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FormulariosTest {

    @Before
    fun preparar() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun limpiar() = Dispatchers.resetMain()

    @Test
    fun `valida el email`() {
        assertEquals(R.string.falta_email, validarEmail("  "))
        assertEquals(R.string.error_email_no_valido, validarEmail("ana"))
        assertEquals(R.string.error_email_no_valido, validarEmail("ana@correo"))
        assertNull(validarEmail(" ana@correo.es "))
    }

    @Test
    fun `valida la contrasena nueva`() {
        assertEquals(R.string.falta_contrasena, validarContrasenaNueva(""))
        assertEquals(R.string.contrasena_corta, validarContrasenaNueva("12345"))
        assertNull(validarContrasenaNueva("123456"))
    }

    @Test
    fun `con datos mal escritos no se llama a Supabase`() {
        val falsa = AutenticacionFalsa()
        InicioViewModel(falsa).iniciarSesion("ana", "")
        RegistroViewModel(falsa).registrar("", "ana@correo.es", "123")
        assertTrue(falsa.emailsRecibidos.isEmpty())
    }

    @Test
    fun `inicio de sesion fallido muestra el mensaje y permite reintentar`() {
        val falsa = AutenticacionFalsa(errorAlIniciar = ErrorAcceso.SIN_CONEXION)
        val viewModel = InicioViewModel(falsa)

        viewModel.iniciarSesion(" ana@correo.es ", "secreta")
        assertEquals(R.string.error_sin_conexion, viewModel.estado.value.mensaje)
        assertFalse(viewModel.estado.value.cargando)

        viewModel.iniciarSesion("ana@correo.es", "secreta")
        assertEquals(listOf("ana@correo.es", "ana@correo.es"), falsa.emailsRecibidos)
    }

    @Test
    fun `registro correcto abre la sesion`() {
        val viewModel = RegistroViewModel(AutenticacionFalsa())
        viewModel.registrar("", "ana@correo.es", "secreta")
        assertTrue(viewModel.estado.value.sesionAbierta)
    }

    @Test
    fun `email repetido propone iniciar sesion`() {
        val fallo = ResultadoRegistro.Fallo(ErrorAcceso.EMAIL_YA_REGISTRADO)
        val viewModel = RegistroViewModel(AutenticacionFalsa(resultadoRegistro = fallo))
        viewModel.registrar("Ana", "ana@correo.es", "secreta")
        assertTrue(viewModel.estado.value.proponerInicioSesion)
        assertFalse(viewModel.estado.value.sesionAbierta)
    }

    @Test
    fun `si falta confirmar el email se avisa y no se entra`() {
        val viewModel = RegistroViewModel(
            AutenticacionFalsa(resultadoRegistro = ResultadoRegistro.FaltaConfirmarEmail)
        )
        viewModel.registrar("Ana", "ana@correo.es", "secreta")
        assertTrue(viewModel.estado.value.confirmarEmail)
        assertFalse(viewModel.estado.value.sesionAbierta)
    }
}
