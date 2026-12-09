package com.example.money_pilot.modelo

// Clase modelo para representar una categoría con su nombre e icono drawable asociado
data class CategoriaModelo(
    // Nombre de la categoría (ejemplo: "Comida", "Salud")
    val nombre: String,

    // Identificador de recurso del icono en la carpeta drawable (R.drawable.ic_...)
    val iconoRes: Int
)