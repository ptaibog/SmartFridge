package com.smartfridge.app.datos

import com.smartfridge.app.BuildConfig
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.createSupabaseClient

/** Objetos que se crean una sola vez y comparten todas las pantallas. */
object Servicios {

    /** false si falta el archivo supabase.properties o está sin rellenar. */
    val supabaseConfigurado: Boolean =
        BuildConfig.SUPABASE_URL.isNotBlank() && BuildConfig.SUPABASE_KEY.isNotBlank()

    // "by lazy": se crea la primera vez que se usa.
    private val supabase by lazy {
        createSupabaseClient(BuildConfig.SUPABASE_URL, BuildConfig.SUPABASE_KEY) {
            install(Auth)
        }
    }

    val autenticacion: Autenticacion by lazy { AutenticacionSupabase(supabase.auth) }
}
