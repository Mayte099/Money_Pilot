package com.example.money_pilot.modelo.entity

// Entidad SQLite para representar cada fila de la tabla de gastos
data class Gasto(
    val id: Int = 0,
    val monto: Double = 0.0,
    val fecha: String = "",
    val categoria: String = "",
    val metodo: String = "",
    val descripcion: String = ""
)