package com.example.money_pilot.controlador

import com.example.money_pilot.modelo.AppDatosCompartidos
import com.example.money_pilot.modelo.MetaModelo
import com.example.money_pilot.modelo.entity.Meta

enum class CampoMeta { NOMBRE, MONTO }

data class ResultadoMeta(
    val exito: Boolean,
    val errores: Map<CampoMeta, String>
)

class MetasControlador {

    private fun correoActivo(): String =
        AppDatosCompartidos.db.obtenerUsuarioConSesionActiva()?.correo?.trim()?.lowercase().orEmpty()

    private fun cargarMetas(): List<Meta> {
        val correo = correoActivo()
        return if (correo.isNotBlank()) {
            AppDatosCompartidos.db.obtenerMetasPorUsuario(correo)
        } else {
            AppDatosCompartidos.db.obtenerMetas()
        }
    }

    fun obtenerMetas(): List<MetaModelo> =
        cargarMetas().map { MetaModelo(it.nombre, it.montoObjetivo, it.montoActual) }

    private fun parsearMonto(texto: String): Double? {
        val valor = texto.trim().replace(',', '.').toDoubleOrNull()
        if (valor == null || valor.isNaN() || valor.isInfinite() || valor <= 0.0) return null
        return valor
    }

    fun crearMeta(nombreTexto: String, montoTexto: String): ResultadoMeta {
        val errores = linkedMapOf<CampoMeta, String>()
        val nombre = nombreTexto.trim()
        val correo = correoActivo()
        val metas = cargarMetas()

        if (correo.isBlank()) {
            errores[CampoMeta.NOMBRE] = "No hay una sesión activa"
        } else if (nombre.isBlank()) {
            errores[CampoMeta.NOMBRE] = "El nombre es obligatorio"
        } else if (metas.any { it.nombre.equals(nombre, ignoreCase = true) }) {
            errores[CampoMeta.NOMBRE] = "Ya existe una meta con ese nombre"
        }

        val monto = parsearMonto(montoTexto)
        if (monto == null) {
            errores[CampoMeta.MONTO] = "Ingresa un monto válido mayor a 0"
        }

        if (errores.isNotEmpty() || monto == null) {
            return ResultadoMeta(false, errores)
        }

        val id = AppDatosCompartidos.db.insertarMeta(Meta(0, nombre, monto, 0.0), correo)
        if (id == -1L) {
            return ResultadoMeta(false, mapOf(CampoMeta.NOMBRE to "No se pudo guardar la meta"))
        }
        return ResultadoMeta(true, emptyMap())
    }

    fun agregarMonto(nombreTexto: String, montoTexto: String): ResultadoMeta {
        val errores = linkedMapOf<CampoMeta, String>()
        val nombre = nombreTexto.trim()
        val correo = correoActivo()
        var meta: Meta? = null

        if (correo.isBlank()) {
            errores[CampoMeta.NOMBRE] = "No hay una sesión activa"
        } else if (nombre.isBlank()) {
            errores[CampoMeta.NOMBRE] = "El nombre es obligatorio"
        } else {
            meta = cargarMetas().firstOrNull { it.nombre.equals(nombre, ignoreCase = true) }
            if (meta == null) {
                errores[CampoMeta.NOMBRE] = "No existe una meta con ese nombre"
            }
        }

        val monto = parsearMonto(montoTexto)
        if (monto == null) {
            errores[CampoMeta.MONTO] = "Ingresa un monto válido mayor a 0"
        }

        if (errores.isNotEmpty() || monto == null || meta == null) {
            return ResultadoMeta(false, errores)
        }

        val nuevoActual = minOf(meta.montoActual + monto, meta.montoObjetivo)
        AppDatosCompartidos.db.actualizarMeta(meta.copy(montoActual = nuevoActual))
        return ResultadoMeta(true, emptyMap())
    }
}