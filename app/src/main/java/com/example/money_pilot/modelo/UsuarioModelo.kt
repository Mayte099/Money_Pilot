package com.example.money_pilot.modelo

// Clase modelo de datos para guardar la información básica de la cuenta del usuario
data class UsuarioModelo(
    // Nombre del usuario activo
    val nombre: String = "",

    // Correo electrónico principal del usuario
    val correo: String = "",

    // Hash de la contraseña guardada en preferencias locales
    val contrasenaHash: String = "",

    // Indica si el usuario mantiene la sesión iniciada en el dispositivo
    val sesionActiva: Boolean = true
)