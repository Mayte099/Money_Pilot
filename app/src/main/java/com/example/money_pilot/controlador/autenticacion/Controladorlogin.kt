package com.example.money_pilot.controlador.autenticacion

import com.example.money_pilot.modelo.AppDatosCompartidos

class ControladorLogin {

    private val patronCorreo = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}\$")

    fun validarCredenciales(usuario: String, contrasena: String): String? {
        return validarCampos(usuario, contrasena)
    }

    fun validarCampos(usuario: String, contrasena: String): String? {
        if (usuario.isBlank() || contrasena.isBlank()) {
            return "Por favor ingresa tu correo y contraseña."
        }

        val correoLimpio = usuario.lowercase().trim()

        if (!patronCorreo.matches(correoLimpio)) {
            return "Ingresa un correo electrónico válido (ejemplo: usuario@gmail.com)."
        }

        if (contrasena.length < 8) {
            return "La contraseña debe tener al menos 8 caracteres."
        }

        val usuarioRegistrado = controladorcrearcuenta.obtenerUsuario(correoLimpio)
            ?: return "El correo electrónico no está registrado. Crea una cuenta primero."

        val hashIngresado = controladorcrearcuenta.hashContrasena(contrasena)
        val coincideHash = usuarioRegistrado.contrasenaHash.isNotBlank() &&
                usuarioRegistrado.contrasenaHash == hashIngresado
        val coincidePlano = usuarioRegistrado.contrasena.isNotBlank() &&
                usuarioRegistrado.contrasena == contrasena

        if (!coincideHash && !coincidePlano) {
            return "Contraseña incorrecta. Inténtalo de nuevo."
        }

        AppDatosCompartidos.db.cerrarTodasLasSesiones()
        AppDatosCompartidos.db.actualizarSesion(correoLimpio, true)

        val hashFinal = if (usuarioRegistrado.contrasenaHash.isNotBlank()) {
            usuarioRegistrado.contrasenaHash
        } else {
            hashIngresado
        }
        AppDatosCompartidos.actualizarPerfil(usuarioRegistrado.nombre, usuarioRegistrado.correo)
        AppDatosCompartidos.actualizarContrasena(hashFinal)

        return null
    }
}