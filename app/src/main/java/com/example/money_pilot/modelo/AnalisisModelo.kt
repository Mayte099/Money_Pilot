package com.example.money_pilot.modelo

// Clase modelo para guardar el subtotal y porcentaje ocupado por una categoría específica
data class CategoriaTotal(
    // Nombre de la categoría (ejemplo: "Comida", "Hogar")
    val categoria: String,

    // Suma monetaria total gastada en esta categoría
    val total: Double,

    // Porcentaje que representa este gasto respecto al gasto total general (ejemplo: 45.0%)
    val porcentaje: Float
)

// Clase modelo general para almacenar el resultado consolidado del análisis financiero
data class AnalisisModelo(
    // Suma total general de todos los gastos acumulados en el periodo
    val totalGeneral: Double = 0.0,

    // Lista de subtotales agrupados por cada categoría existente
    val categorias: List<CategoriaTotal> = emptyList(),

    // Promedio de dinero gastado por día dentro del periodo activo
    val promedioDiario: Double = 0.0,

    // Nombre de la categoría en la que más dinero se ha gastado
    val categoriaMayor: String = ""
)