package com.smartfridge.app.pantallas

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.smartfridge.app.MainActivity
import com.smartfridge.app.datos.EstadoSesion

/**
 * Base de las pantallas que necesitan la sesión iniciada (menú, nevera, alimento).
 * Si la sesión se cierra, vuelve a la pantalla de inicio y borra las anteriores,
 * para que con «atrás» no se pueda volver a entrar.
 */
abstract class ActividadPrivada : AppCompatActivity() {

    protected val sesion: SesionViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        observar(sesion.estadoSesion) { estado ->
            if (estado == EstadoSesion.CERRADA) {
                startActivity(
                    Intent(this, MainActivity::class.java)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                )
            }
        }
    }
}
