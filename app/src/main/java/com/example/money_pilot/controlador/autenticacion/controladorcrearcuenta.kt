package com.example.money_pilot.controlador.autenticacion

import com.example.money_pilot.modelo.Modelousuario

// Controlador encargado de registrar nuevas cuentas de usuario y validar que todo esté correcto
class controladorcrearcuenta {

    // Companion object para guardar los datos compartidos entre pantallas en memoria
    companion object {
        // Mapa o diccionario donde se guardan todos los usuarios registrados (Llave: Correo -> Valor: Objeto Usuario)
        val usuariosRegistrados = HashMap<String, Modelousuario>()

        // Función que busca y nos da la información del usuario según su correo
        fun obtenerUsuario(correo: String): Modelousuario? {
            return usuariosRegistrados[correo.lowercase().trim()]
        }
    }

    // Regla para asegurar que el correo tenga formato válido
    private val patronCorreo = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}\$")

    // Regla para asegurar que el nombre solo contenga letras (mayúsculas, minúsculas, acentos, ñ) y espacios
    private val patronNombre = Regex("^[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s]+$")

    // Función que valida todos los datos ingresados al momento de crear la cuenta
    fun registrarUsuario(
        nombre: String,
        correo: String,
        pass: String,
        confirmPass: String,
        trabaja: Boolean,
        ingresoStr: String
    ): String? {
        // 1. Revisamos que no hayan dejado ninguno de los campos obligatorios vacíos
        if (nombre.isBlank() || correo.isBlank() || pass.isBlank() || confirmPass.isBlank()) {
            return "Por favor llena todos los campos obligatorios."
        }

        // 2. Validamos que el nombre solo lleve letras y no contenga números ni símbolos
        if (!patronNombre.matches(nombre.trim())) {
            return "El nombre completo solo debe contener letras y espacios."
        }

        // Dejamos el correo limpio (minúsculas y sin espacios a los lados)
        val correoLimpio = correo.lowercase().trim()

        // 3. Validamos que el correo tenga una estructura correcta
        if (!patronCorreo.matches(correoLimpio)) {
            return "Ingresa un correo electrónico válido (ejemplo: usuario@gmail.com)."
        }

        // 4. Verificamos si ese correo ya existe registrado previamente en la aplicación
        if (usuariosRegistrados.containsKey(correoLimpio)) {
            return "Este correo electrónico ya está registrado. Inicia sesión."
        }

        // 5. Exigimos que la contraseña tenga como mínimo 8 caracteres
        if (pass.length < 8) {
            return "La contraseña debe tener al menos 8 caracteres."
        }

        // 6. Confirmamos que la contraseña y la confirmación de contraseña coincidan exactamente
        if (pass != confirmPass) {
            return "Las contraseñas no coinciden."
        }

        // Convertimos el ingreso inicial escrito en texto a un valor numérico Double (si está vacío usa 0.0)
        val ingresoInicial = ingresoStr.toDoubleOrNull() ?: 0.0

        // Creamos el nuevo objeto de usuario con todos sus datos empaquetados
        val nuevoUsuario = Modelousuario(
            nombre = nombre.trim(),
            correo = correoLimpio,
            contrasena = pass,
            trabaja = trabaja,
            ingresoInicial = ingresoInicial
        )

        // Guardamos al nuevo usuario en la lista de cuentas en memoria
        usuariosRegistrados[correoLimpio] = nuevoUsuario

        // Regresamos null indicando que todo se completó correctamente
        return null
    }
}