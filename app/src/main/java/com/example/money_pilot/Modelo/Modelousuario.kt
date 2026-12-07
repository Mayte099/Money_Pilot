package com.example.money_pilot.modelo

// Esta clase data (data class) sirve como molde o plantilla para guardar los datos de cada usuario
data class Modelousuario(
    // Guardamos el nombre completo del usuario que se registró
    val nombre: String,

    // Guardamos el correo electrónico con el que inicia sesión
    val correo: String,

    // Guardamos la contraseña de la cuenta del usuario
    val contrasena: String,

    // Indica si el usuario actualmente trabaja (por defecto es falso)
    val trabaja: Boolean = false,

    // Guarda el ingreso mensual inicial con el que empezó el usuario
    val ingresoInicial: Double = 0.0,

    // Lista donde se van guardando todos los ingresos que registra este usuario
    val listaIngresos: MutableList<ModeloIngreso> = mutableListOf()
)