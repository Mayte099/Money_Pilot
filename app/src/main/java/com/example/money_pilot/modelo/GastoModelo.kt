package com.example.money_pilot.modelo

// Clase modelo de datos (data class) para almacenar cada registro individual de gasto
data class GastoModelo(
    // Valor monetario de la compra o egreso realizado
    val monto: Double,

    // Fecha en la que se realizó el gasto en formato estándar "dd/MM/yyyy"
    val fecha: String,

    // Categoría a la que pertenece el gasto (ejemplo: "Transporte")
    val categoria: String,

    // Método de pago seleccionado (ejemplo: "Tarjeta de crédito", "Efectivo")
    val metodo: String,

    // Nota o descripción opcional escrita por el usuario
    val descripcion: String
)