package com.smartfridge.app

import com.smartfridge.app.datos.AutenticacionSupabase
import com.smartfridge.app.datos.ErrorAcceso
import com.smartfridge.app.datos.ResultadoRegistro
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.minimalConfig
import io.github.jan.supabase.createSupabaseClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

/** Comprueba cómo se interpretan las respuestas de Supabase, simulándolas sin internet. */
class AutenticacionSupabaseTest {

    private var ultimaPeticion = ""

    private fun conRespuesta(codigo: Int, json: String): AutenticacionSupabase = crear(
        MockEngine { peticion ->
            ultimaPeticion = peticion.body.toByteArray().decodeToString()
            respond(json, HttpStatusCode.fromValue(codigo), headersOf(HttpHeaders.ContentType, "application/json"))
        }
    )

    private fun crear(motor: MockEngine): AutenticacionSupabase {
        val cliente = createSupabaseClient("https://prueba.supabase.co", "clave") {
            httpEngine = motor
            install(Auth) { minimalConfig() }
        }
        return AutenticacionSupabase(cliente.auth)
    }

    private val usuario = """{"id":"1","aud":"authenticated","email":"ana@correo.es","identities":[]}"""
    private val sesion =
        """{"access_token":"a","refresh_token":"r","expires_in":3600,"token_type":"bearer","user":$usuario}"""

    @Test
    fun `inicio de sesion correcto no devuelve error`() = runBlocking {
        assertNull(conRespuesta(200, sesion).iniciarSesion("ana@correo.es", "secreta"))
    }

    @Test
    fun `credenciales incorrectas`() = runBlocking {
        val supabase = conRespuesta(400, """{"code":400,"error_code":"invalid_credentials","msg":"Invalid login credentials"}""")
        assertEquals(ErrorAcceso.DATOS_INCORRECTOS, supabase.iniciarSesion("ana@correo.es", "mala"))
    }

    @Test
    fun `sin internet`() = runBlocking {
        val supabase = crear(MockEngine { throw IOException("sin red") })
        assertEquals(ErrorAcceso.SIN_CONEXION, supabase.iniciarSesion("ana@correo.es", "secreta"))
    }

    @Test
    fun `registro envia el nombre y abre la sesion`() = runBlocking {
        val resultado = conRespuesta(200, sesion).registrar(" Ana ", "ana@correo.es", "secreta")
        assertEquals(ResultadoRegistro.SesionAbierta, resultado)
        assertTrue(ultimaPeticion, ultimaPeticion.contains(""""data":{"nombre":"Ana"}"""))
    }

    @Test
    fun `registro con un email que ya existe`() = runBlocking {
        val fallo = ResultadoRegistro.Fallo(ErrorAcceso.EMAIL_YA_REGISTRADO)
        val conError = conRespuesta(422, """{"code":422,"error_code":"user_already_exists","msg":"User already registered"}""")
        assertEquals(fallo, conError.registrar("", "ana@correo.es", "secreta"))
        // Con la confirmación por email activada, Supabase responde así en vez de dar un error
        assertEquals(fallo, conRespuesta(200, usuario).registrar("", "ana@correo.es", "secreta"))
    }

    @Test
    fun `registro pendiente de confirmar el email`() = runBlocking {
        val nuevo = usuario.replace("[]", """[{"id":"1","identity_id":"1","user_id":"1","provider":"email","identity_data":{}}]""")
        assertEquals(
            ResultadoRegistro.FaltaConfirmarEmail,
            conRespuesta(200, nuevo).registrar("", "ana@correo.es", "secreta")
        )
    }
}
