package com.example.money_pilot.controlador.autenticacion

import com.example.money_pilot.modelo.AppDatosCompartidos
import com.example.money_pilot.modelo.entity.Usuario
import java.security.MessageDigest

class controladorcrearcuenta {

    companion object {
        private val patronCorreo = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}\$")
        private val patronNombre = Regex("^[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s]+$")

        fun hashContrasena(texto: String): String {
            val bytes = MessageDigest.getInstance("SHA-256").digest(texto.toByteArray(Charsets.UTF_8))
            return bytes.joinToString("") { "%02x".format(it) }
        }

        fun obtenerUsuario(correo: String): Usuario? {
            if (correo.isBlank()) return null
            return AppDatosCompartidos.db.obtenerUsuarioPorCorreo(correo.lowercase().trim())
        }
    }

    fun registrarUsuario(
        nombre: String,
        correo: String,
        pass: String,
        confirmPass: String,
        trabaja: Boolean,
        ingresoStr: String
    ): String? {
        if (nombre.isBlank() || correo.isBlank() || pass.isBlank() || confirmPass.isBlank()) {
            return "Por favor llena todos los campos obligatorios."
        }

        if (!patronNombre.matches(nombre.trim())) {
            return "El nombre completo solo debe contener letras y espacios."
        }

        val correoLimpio = correo.lowercase().trim()

        if (!patronCorreo.matches(correoLimpio)) {
            return "Ingresa un correo electrónico válido (ejemplo: usuario@gmail.com)."
        }

        if (obtenerUsuario(correoLimpio) != null) {
            return "Este correo electrónico ya está registrado. Inicia sesión."
        }

        if (pass.length < 8) {
            return "La contraseña debe tener al menos 8 caracteres."
        }

        if (pass != confirmPass) {
            return "Las contraseñas no coinciden."
        }

        val ingresoInicial = ingresoStr.trim().replace(',', '.').toDoubleOrNull() ?: 0.0
        if (ingresoInicial < 0.0 || ingresoInicial.isNaN() || ingresoInicial.isInfinite()) {
            return "Ingresa un ingreso inicial válido."
        }

        val hash = hashContrasena(pass)
        AppDatosCompartidos.db.cerrarTodasLasSesiones()

        val nuevoUsuario = Usuario(
            nombre = nombre.trim(),
            correo = correoLimpio,
            contrasena = "",
            contrasenaHash = hash,
            trabaja = trabaja,
            ingresoInicial = ingresoInicial,
            sesionActiva = true
        )

        val insertado = AppDatosCompartidos.db.insertarUsuario(nuevoUsuario)
        if (insertado == -1L) {
            return "No se pudo registrar el usuario en la base de datos."
        }

        AppDatosCompartidos.actualizarPerfil(nombre.trim(), correoLimpio)
        AppDatosCompartidos.actualizarContrasena(hash)

        return null
    }
}