package com.example.money_pilot.controlador.autenticacion

import com.example.money_pilot.modelo.AppDatosCompartidos
import com.example.money_pilot.modelo.ModeloIngreso
import com.example.money_pilot.modelo.entity.Ingreso

class ControladorIngreso {

    companion object {
        private fun correoResuelto(correoUsuario: String): String {
            val limpio = correoUsuario.lowercase().trim()
            if (limpio.isNotBlank()) return limpio
            return AppDatosCompartidos.db.obtenerUsuarioConSesionActiva()?.correo?.lowercase()?.trim().orEmpty()
        }

        fun obtenerTotalIngresos(correoUsuario: String): Double {
            val correo = correoResuelto(correoUsuario)
            if (correo.isBlank()) return 0.0

            val usuario = AppDatosCompartidos.db.obtenerUsuarioPorCorreo(correo)
            val ingresoInicial = usuario?.ingresoInicial ?: 0.0
            val totalRegistrado = AppDatosCompartidos.db.obtenerTotalIngresos(correo)
            return ingresoInicial + totalRegistrado
        }

        fun obtenerListaIngresos(correoUsuario: String): List<ModeloIngreso> {
            val correo = correoResuelto(correoUsuario)
            if (correo.isBlank()) return emptyList()

            return AppDatosCompartidos.db.obtenerIngresosPorUsuario(correo).map {
                ModeloIngreso(
                    id = it.id,
                    monto = it.monto,
                    categoria = it.categoria,
                    fecha = it.fecha,
                    metodo = it.metodo,
                    descripcion = it.descripcion
                )
            }
        }
    }

    fun registrarIngreso(
        correoUsuario: String,
        montoStr: String,
        categoria: String,
        fecha: String,
        metodo: String,
        descripcion: String
    ): String? {
        val correo = correoResuelto(correoUsuario)
        if (correo.isBlank() || AppDatosCompartidos.db.obtenerUsuarioPorCorreo(correo) == null) {
            return "Error: Usuario no encontrado. Inicia sesión de nuevo."
        }

        if (montoStr.isBlank()) {
            return "Por favor ingresa un monto válido."
        }

        val monto = montoStr.trim().replace(',', '.').toDoubleOrNull()
        if (monto == null || monto.isNaN() || monto.isInfinite() || monto <= 0.0) {
            return "El monto debe ser mayor a 0."
        }

        if (categoria.isBlank() || categoria.contains("Selecciona")) {
            return "Por favor selecciona una categoría."
        }

        if (fecha.isBlank()) {
            return "Por favor selecciona una fecha válida."
        }

        if (metodo.isBlank() || metodo.contains("Selecciona")) {
            return "Por favor selecciona un método de pago."
        }

        val idInsertado = AppDatosCompartidos.db.insertarIngreso(
            Ingreso(
                id = System.currentTimeMillis().toString(),
                correoUsuario = correo,
                monto = monto,
                categoria = categoria.trim(),
                fecha = fecha.trim(),
                metodo = metodo.trim(),
                descripcion = descripcion.trim()
            )
        )

        return if (idInsertado != -1L) null else "No se pudo guardar el ingreso en la base de datos."
    }
}