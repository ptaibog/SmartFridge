package com.smartfridge.app.pantallas

import android.os.Bundle
import com.smartfridge.app.R
import com.smartfridge.app.databinding.ActivityPendienteBinding

/** Pantalla para añadir un alimento. De momento está vacía: se hará con HU-04. */
class AlimentoActivity : ActividadPrivada() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityPendienteBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.respetarBarrasDelSistema()

        binding.titulo.setText(R.string.titulo_alimento)
        binding.botonAtras.setOnClickListener { finish() }
    }
}
