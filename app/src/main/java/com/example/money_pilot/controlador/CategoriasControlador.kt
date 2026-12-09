package com.example.money_pilot.controlador

import com.example.money_pilot.R
import com.example.money_pilot.modelo.AppDatosCompartidos
import com.example.money_pilot.modelo.CategoriaModelo
import com.example.money_pilot.modelo.entity.Categoria

data class ResultadoCategoria(
    val exito: Boolean,
    val error: String? = null
)

class CategoriasControlador {

    companion object {
        const val LONGITUD_MAXIMA = 25
    }

    private fun correoActivo(): String =
        AppDatosCompartidos.db.obtenerUsuarioConSesionActiva()?.correo?.trim()?.lowercase().orEmpty()

    private fun categoriasEntidad(): List<Categoria> {
        val correo = correoActivo()
        return if (correo.isNotBlank()) {
            AppDatosCompartidos.db.obtenerCategoriasPorUsuario(correo)
        } else {
            AppDatosCompartidos.db.obtenerCategorias()
        }
    }

    fun obtenerCategorias(): List<CategoriaModelo> =
        categoriasEntidad().map { CategoriaModelo(it.nombre, it.iconoRes) }

    fun agregarCategoria(nombreTexto: String): ResultadoCategoria {
        val nombre = nombreTexto.trim().replaceFirstChar { it.uppercase() }
        val correo = correoActivo()

        if (correo.isBlank()) {
            return ResultadoCategoria(false, "No hay una sesión activa")
        }
        if (nombre.isBlank()) {
            return ResultadoCategoria(false, "El nombre es obligatorio")
        }
        if (nombre.length > LONGITUD_MAXIMA) {
            return ResultadoCategoria(false, "Máximo $LONGITUD_MAXIMA caracteres")
        }
        if (categoriasEntidad().any { it.nombre.equals(nombre, ignoreCase = true) }) {
            return ResultadoCategoria(false, "Ya existe una categoría con ese nombre")
        }

        val id = AppDatosCompartidos.db.insertarCategoria(
            Categoria(nombre = nombre, iconoRes = R.drawable.ic_cp_ocio),
            correo
        )
        if (id == -1L) {
            return ResultadoCategoria(false, "No se pudo guardar la categoría")
        }
        return ResultadoCategoria(true)
    }
}