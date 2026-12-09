package com.example.money_pilot.modelo

import kotlin.math.roundToInt

// Clase modelo para representar una meta de ahorro financiero
data class MetaModelo(
    // Nombre identificador de la meta (ejemplo: "Comprar Laptop")
    val nombre: String,

    // Cantidad total de dinero que se desea ahorrar (Monto objetivo)
    val montoObjetivo: Double,

    // Cantidad de dinero que se ha ahorrado o abonado hasta el momento
    val montoActual: Double = 0.0
) {
    // Función que calcula el porcentaje de avance de la meta entre 0% y 100%
    fun porcentaje(): Int {
        if (montoObjetivo <= 0.0) return 0
        // Dividimos lo ahorrado entre la meta, multiplicamos por 100 y redondeamos
        return ((montoActual / montoObjetivo) * 100).roundToInt().coerceIn(0, 100)
    }
}