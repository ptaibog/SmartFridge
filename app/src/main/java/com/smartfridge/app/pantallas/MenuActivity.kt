package com.smartfridge.app.pantallas

import android.content.Intent
import android.os.Bundle
import androidx.activity.addCallback
import com.smartfridge.app.R
import com.smartfridge.app.databinding.ActivityMenuBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

/** Menú principal (HU-03). */
class MenuActivity : ActividadPrivada() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityMenuBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.respetarBarrasDelSistema()

        binding.botonVerNevera.setOnClickListener {
            startActivity(Intent(this, NeveraActivity::class.java))
        }
        binding.botonIntroducirAlimento.setOnClickListener {
            startActivity(Intent(this, AlimentoActivity::class.java))
        }

        // El botón «Atrás» de la pantalla y el del móvil hacen lo mismo
        binding.botonAtras.setOnClickListener { confirmarCierreDeSesion() }
        onBackPressedDispatcher.addCallback(this) { confirmarCierreDeSesion() }
    }

    private fun confirmarCierreDeSesion() {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.cerrar_sesion)
            .setMessage(R.string.cerrar_sesion_pregunta)
            .setNegativeButton(R.string.cancelar, null)
            // Al cerrarse la sesión, ActividadPrivada abre la pantalla de inicio
            .setPositiveButton(R.string.cerrar_sesion) { _, _ -> sesion.cerrarSesion() }
            .show()
    }
}
