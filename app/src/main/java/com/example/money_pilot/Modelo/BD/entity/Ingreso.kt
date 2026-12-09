package com.example.money_pilot.modelo.entity

// Entidad SQLite para representar cada fila de la tabla de ingresos
data class Ingreso(
    val id: String = "",
    val correoUsuario: String = "",
    val monto: Double = 0.0,
    val categoria: String = "",
    val fecha: String = "",
    val metodo: String = "",
    val descripcion: String = ""
)