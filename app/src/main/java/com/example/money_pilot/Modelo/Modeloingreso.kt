package com.example.money_pilot.modelo

// Esta clase sirve como plantilla para crear cada registro individual de ingreso de dinero
data class ModeloIngreso(
    // Identificador único de cada ingreso para diferenciarlo
    var id: String = "",

    // La cantidad o valor monetario del ingreso guardado (ejemplo: 500.0)
    var monto: Double = 0.0,

    // La categoría que eligió el usuario (ejemplo: "Sueldo", "Ventas")
    var categoria: String = "",

    // La fecha en que se registró el ingreso (ejemplo: "27/11/2026")
    var fecha: String = "",

    // El método de pago utilizado (ejemplo: "Efectivo", "Transferencia")
    var metodo: String = "",

    // Una nota o descripción opcional sobre el ingreso
    var descripcion: String = ""
)