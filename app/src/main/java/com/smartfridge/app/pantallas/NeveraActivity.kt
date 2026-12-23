package com.smartfridge.app.pantallas

import android.os.Bundle
import com.smartfridge.app.R
import com.smartfridge.app.databinding.ActivityPendienteBinding

/** Pantalla de la nevera. De momento está vacía: se hará con HU-05 y HU-06. */
class NeveraActivity : ActividadPrivada() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityPendienteBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.respetarBarrasDelSistema()

        binding.titulo.setText(R.string.titulo_nevera)
        binding.botonAtras.setOnClickListener { finish() }
    }
}
