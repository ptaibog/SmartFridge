# Smart Fridge

App Android (Kotlin) para controlar lo que hay en la nevera y cuándo caduca. Trabajo de fin de curso de 2º de DAM.

Hecho hasta ahora: pantalla de inicio, registro (HU-01), inicio de sesión (HU-02) y menú (HU-03).
«Ver nevera» e «Introducir alimento» abren pantallas vacías, que se harán con HU-04, HU-05 y HU-06.

## Ponerla en marcha

1. En Android Studio: **File > Open** y elegid la carpeta `SmartFridge`. Esperad a que termine la sincronización de Gradle.
2. Rellenad `supabase.properties`, en la carpeta principal del proyecto. Si no existe, copiad `supabase.properties.example` y cambiadle el nombre.
   - Los dos valores están en Supabase, dentro de vuestro proyecto: la URL y la clave **publishable** (o la antigua `anon`).
   - No uséis nunca la clave `secret` ni la `service_role`: dan acceso a los datos de todos los usuarios.
   - Este archivo no se sube a GitHub. Cada miembro del equipo tiene que crear el suyo.
3. En Supabase, ejecutad una sola vez `esquema_mvp.sql` en el SQL Editor. Es lo que crea el perfil y la nevera de cada usuario al registrarse.
4. Para las pruebas, desactivad la confirmación por email en Supabase (Authentication > proveedores > Email > «Confirm email»). El correo que trae Supabase por defecto solo llega a los miembros de vuestra organización y envía 2 mensajes por hora.
5. Elegid un emulador o un móvil con Android 8 o superior y pulsad **Run**.

## Cómo está organizado

Todo está en `app/src/main/java/com/smartfridge/app`:

| Archivo | Para qué sirve |
|---|---|
| `MainActivity` | Pantalla de inicio de sesión. Si la sesión sigue abierta, pasa directamente al menú. |
| `Validaciones` | Comprueba el email y la contraseña antes de llamar a Supabase. |
| `datos/Autenticacion` | Lista de lo que se puede hacer con las cuentas y de los errores posibles. |
| `datos/AutenticacionSupabase` | Lo hace de verdad, llamando a Supabase Auth. |
| `datos/Servicios` | Crea la conexión con Supabase una sola vez para toda la app. |
| `pantallas/...Activity` | Lo que se ve: cada una usa un diseño XML de `res/layout`. |
| `pantallas/...ViewModel` | La lógica de cada pantalla. No se pierde al girar el móvil. |
| `pantallas/ActividadPrivada` | Base de las pantallas que exigen sesión: si se cierra, vuelve al inicio. |

Los textos están en `res/values/strings.xml`. Las pruebas están en `app/src/test` y se ejecutan con clic derecho en esa carpeta > **Run Tests**. No necesitan internet ni Supabase.

## Decisiones que podéis cambiar

- Nombre del paquete: `com.smartfridge.app`.
- Android mínimo: 8.0 (API 26).
- Contraseña mínima: 6 caracteres, el valor por defecto de Supabase. Si lo cambiáis allí, cambiad también `MINIMO_CONTRASENA` y el texto `contrasena_corta`.
- Pantallas con XML, no con Jetpack Compose.
