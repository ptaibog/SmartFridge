package com.smartfridge.app.pantallas

import android.content.Intent
import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.smartfridge.app.databinding.ActivityRegistroBinding

/** Pantalla para crear una cuenta (HU-01). */
class RegistroActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegistroBinding
    private val viewModel: RegistroViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityRegistroBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.respetarBarrasDelSistema()

        binding.botonCrear.setOnClickListener {
            viewModel.registrar(
                binding.nombre.text.toString(),
                binding.email.text.toString(),
                binding.contrasena.text.toString()
            )
        }
        // finish() cierra esta pantalla, así que se vuelve a la de inicio
        binding.botonIrAInicio.setOnClickListener { finish() }
        binding.botonAtras.setOnClickListener { finish() }

        // Mientras se crea la cuenta no se puede volver atrás: la petición ya está enviada
        val bloquearAtras = object : OnBackPressedCallback(false) {
            override fun handleOnBackPressed() = Unit
        }
        onBackPressedDispatcher.addCallback(this, bloquearAtras)

        observar(viewModel.estado) { estado ->
            binding.formulario.isVisible = !estado.confirmarEmail
            binding.textoConfirmarEmail.isVisible = estado.confirmarEmail
            binding.botonIrAInicio.isVisible = estado.confirmarEmail || estado.proponerInicioSesion
            binding.campoEmail.mostrarError(estado.errorEmail)
            binding.campoContrasena.mostrarError(estado.errorContrasena)
            binding.mensaje.mostrar(estado.mensaje)
            binding.progreso.isVisible = estado.cargando
            binding.botonCrear.isEnabled = !estado.cargando
            binding.botonAtras.isEnabled = !estado.cargando
            bloquearAtras.isEnabled = estado.cargando

            if (estado.sesionAbierta) {
                startActivity(
                    Intent(this, MenuActivity::class.java)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                )
            }
        }
    }
}
