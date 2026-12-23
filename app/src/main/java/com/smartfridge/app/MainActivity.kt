package com.smartfridge.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.smartfridge.app.databinding.ActivityMainBinding
import com.smartfridge.app.datos.EstadoSesion
import com.smartfridge.app.datos.Servicios
import com.smartfridge.app.pantallas.InicioViewModel
import com.smartfridge.app.pantallas.MenuActivity
import com.smartfridge.app.pantallas.RegistroActivity
import com.smartfridge.app.pantallas.mostrar
import com.smartfridge.app.pantallas.mostrarError
import com.smartfridge.app.pantallas.observar
import com.smartfridge.app.pantallas.respetarBarrasDelSistema
import kotlinx.coroutines.delay

/** Pantalla de inicio: iniciar sesión o ir al registro (HU-02). */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: InicioViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.respetarBarrasDelSistema()

        if (!Servicios.supabaseConfigurado) {
            binding.cargandoSesion.isVisible = false
            binding.avisoCarga.mostrar(R.string.falta_configurar_supabase)
            return
        }

        binding.botonEntrar.setOnClickListener {
            viewModel.iniciarSesion(
                binding.email.text.toString(),
                binding.contrasena.text.toString()
            )
        }
        binding.botonRegistro.setOnClickListener {
            startActivity(Intent(this, RegistroActivity::class.java))
        }

        observar(viewModel.estadoSesion) { sesion ->
            binding.cargandoSesion.isVisible = sesion == EstadoSesion.CARGANDO
            binding.formulario.isVisible = sesion == EstadoSesion.CERRADA
            binding.avisoCarga.mostrar(null)
            when (sesion) {
                EstadoSesion.ABIERTA -> {
                    startActivity(Intent(this, MenuActivity::class.java))
                    finish()
                }
                EstadoSesion.CARGANDO -> {
                    // Si tarda, lo normal es que no haya internet. La librería sigue reintentando.
                    delay(5_000)
                    binding.avisoCarga.mostrar(R.string.carga_lenta)
                }
                EstadoSesion.CERRADA -> Unit
            }
        }

        observar(viewModel.estado) { estado ->
            binding.campoEmail.mostrarError(estado.errorEmail)
            binding.campoContrasena.mostrarError(estado.errorContrasena)
            binding.mensaje.mostrar(estado.mensaje)
            binding.progreso.isVisible = estado.cargando
            binding.botonEntrar.isEnabled = !estado.cargando
            binding.botonRegistro.isEnabled = !estado.cargando
        }
    }
}
