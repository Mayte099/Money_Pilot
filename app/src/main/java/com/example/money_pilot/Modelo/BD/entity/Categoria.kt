package com.example.money_pilot.modelo.entity

import com.example.money_pilot.R

// Entidad SQLite para mapear la tabla de categorías
data class Categoria(
    val nombre: String,
    val iconoRes: Int = R.drawable.ic_cp_ticket
)