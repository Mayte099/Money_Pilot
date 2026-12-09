package com.example.money_pilot.controlador.autenticacion

// Controlador encargado de comprobar que los datos del inicio de sesión sean correctos
class ControladorLogin {

    // Regla de expresión regular (Regex) para verificar que el correo tenga formato válido (ejemplo@dominio.com)
    private val patronCorreo = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}\$")

    // Función auxiliar para llamar a la validación de campos
    fun validarCredenciales(usuario: String, contrasena: String): String? {
        return validarCampos(usuario, contrasena)
    }

    // Función principal que revisa paso a paso que todo esté bien antes de iniciar sesión
    fun validarCampos(usuario: String, contrasena: String): String? {
        // 1. Verificamos que no hayan dejado vacíos ni el usuario/correo ni la contraseña
        if (usuario.isBlank() || contrasena.isBlank()) {
            return "Por favor ingresa tu correo y contraseña."
        }

        // Limpiamos el correo quitando espacios extras y pasándolo a minúsculas
        val correoLimpio = usuario.lowercase().trim()

        // 2. Comprobamos si el texto ingresado coincide con un formato de correo real
        if (!patronCorreo.matches(correoLimpio)) {
            return "Ingresa un correo electrónico válido (ejemplo: usuario@gmail.com)."
        }

        // 3. Revisamos que la contraseña tenga como mínimo 8 caracteres
        if (contrasena.length < 8) {
            return "La contraseña debe tener al menos 8 caracteres."
        }

        // 4. Buscamos si existe una cuenta registrada con este correo en la memoria
        val usuarioRegistrado = controladorcrearcuenta.obtenerUsuario(correoLimpio)
        if (usuarioRegistrado == null) {
            return "El correo electrónico no está registrado. Crea una cuenta primero."
        }

        // 5. Verificamos que la contraseña escrita coincida exactamente con la contraseña guardada
        if (usuarioRegistrado.contrasena != contrasena) {
            return "Contraseña incorrecta. Inténtalo de nuevo."
        }

        // Si pasó todas las pruebas sin errores, regresamos null (significa inicio de sesión exitoso)
        return null
    }
}