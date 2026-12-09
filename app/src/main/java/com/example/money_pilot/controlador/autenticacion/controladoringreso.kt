package com.example.money_pilot.controlador.autenticacion

import com.example.money_pilot.modelo.ModeloIngreso

// Controlador para gestionar las operaciones de registro y suma de ingresos de cada usuario
class ControladorIngreso {

    companion object {
        // Función que calcula la suma total de ingresos que tiene acumulados un usuario específico
        fun obtenerTotalIngresos(correoUsuario: String): Double {
            // Buscamos al usuario por su correo; si no existe, regresamos 0.0
            val usuario = controladorcrearcuenta.obtenerUsuario(correoUsuario) ?: return 0.0

            // Sumamos los montos de todos los ingresos guardados en la lista de ese usuario
            val totalRegistrado = usuario.listaIngresos.sumOf { it.monto }

            // Retornamos la suma del ingreso inicial de registro más todos sus nuevos ingresos
            return usuario.ingresoInicial + totalRegistrado
        }

        // Función que devuelve la lista completa de ingresos registrados de un usuario
        fun obtenerListaIngresos(correoUsuario: String): List<ModeloIngreso> {
            val usuario = controladorcrearcuenta.obtenerUsuario(correoUsuario)
            return usuario?.listaIngresos ?: emptyList()
        }
    }

    // Función principal para registrar un nuevo ingreso a la cuenta activa
    fun registrarIngreso(
        correoUsuario: String,
        montoStr: String,
        categoria: String,
        fecha: String,
        metodo: String,
        descripcion: String
    ): String? {
        // Buscamos la cuenta del usuario actual
        val usuario = controladorcrearcuenta.obtenerUsuario(correoUsuario)
            ?: return "Error: Usuario no encontrado. Inicia sesión de nuevo."

        // 1. Validamos que hayan ingresado un monto
        if (montoStr.isBlank()) {
            return "Por favor ingresa un monto válido."
        }

        // Convertimos el texto a número y validamos que sea mayor a 0
        val monto = montoStr.toDoubleOrNull()
        if (monto == null || monto <= 0.0) {
            return "El monto debe ser mayor a 0."
        }

        // 2. Validamos que hayan elegido una categoría válida de la lista
        if (categoria.isBlank() || categoria.contains("Selecciona")) {
            return "Por favor selecciona una categoría."
        }

        // 3. Validamos que la fecha no esté vacía
        if (fecha.isBlank()) {
            return "Por favor selecciona una fecha válida."
        }

        // 4. Validamos que hayan seleccionado un método de pago de la lista
        if (metodo.isBlank() || metodo.contains("Selecciona")) {
            return "Por favor selecciona un método de pago."
        }

        // Creamos el objeto con los datos del nuevo ingreso registrado
        val nuevoIngreso = ModeloIngreso(
            id = System.currentTimeMillis().toString(),
            monto = monto,
            categoria = categoria,
            fecha = fecha,
            metodo = metodo,
            descripcion = descripcion
        )

        // Agregamos el nuevo ingreso a la lista propia de este usuario
        usuario.listaIngresos.add(nuevoIngreso)

        // Regresamos null indicando que el ingreso se guardó sin problemas
        return null
    }
}