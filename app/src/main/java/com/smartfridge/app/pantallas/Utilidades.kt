package com.smartfridge.app.pantallas

import android.view.View
import android.widget.TextView
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updatePadding
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/** Ejecuta [accion] con cada valor nuevo de [flujo], solo mientras la pantalla está visible. */
fun <T> AppCompatActivity.observar(flujo: Flow<T>, accion: suspend (T) -> Unit) {
    lifecycleScope.launch {
        repeatOnLifecycle(Lifecycle.State.STARTED) {
            flujo.collectLatest { accion(it) }
        }
    }
}

/** Deja hueco para las barras del sistema y el teclado, para que no tapen el contenido. */
fun View.respetarBarrasDelSistema() {
    ViewCompat.setOnApplyWindowInsetsListener(this) { vista, insets ->
        val hueco = insets.getInsets(
            WindowInsetsCompat.Type.systemBars() or
                WindowInsetsCompat.Type.displayCutout() or
                WindowInsetsCompat.Type.ime()
        )
        vista.updatePadding(hueco.left, hueco.top, hueco.right, hueco.bottom)
        insets
    }
}

/** Escribe un texto de strings.xml, u oculta la vista si es null. */
fun TextView.mostrar(@StringRes texto: Int?) {
    isVisible = texto != null
    if (texto != null) setText(texto)
}

/** Marca en rojo un campo del formulario con su error, o quita el error si es null. */
fun TextInputLayout.mostrarError(@StringRes texto: Int?) {
    error = texto?.let { context.getString(it) }
}
