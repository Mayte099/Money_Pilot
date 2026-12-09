package com.example.money_pilot.controlador

// Importamos los recursos e interfaces de la app
import com.example.money_pilot.R
import com.example.money_pilot.modelo.AppDatosCompartidos
import com.example.money_pilot.modelo.CategoriaModelo
import com.example.money_pilot.modelo.entity.Categoria

// Clase para empaquetar la respuesta si la categoría fue creada bien o devolvió un mensaje de error
data class ResultadoCategoria(
    val exito: Boolean,
    val error: String? = null
)

// Controlador para administrar las categorías del usuario y guardar nuevas
class CategoriasControlador {

    companion object {
        // Límite de caracteres permitidos para el nombre de una categoría nueva
        const val LONGITUD_MAXIMA = 25
    }

    // Devuelve el correo de la cuenta que tiene la sesión activa
    private fun correoActivo(): String =
        AppDatosCompartidos.db.obtenerUsuarioConSesionActiva()?.correo?.trim()?.lowercase().orEmpty()

    // Consulta la lista de categorías guardadas en la base de datos para este usuario
    private fun categoriasEntidad(): List<Categoria> {
        val correo = correoActivo()
        return if (correo.isNotBlank()) {
            AppDatosCompartidos.db.obtenerCategoriasPorUsuario(correo)
        } else {
            AppDatosCompartidos.db.obtenerCategorias()
        }
    }

    // Mapea y entrega la lista de categorías lista para usar en la vista
    fun obtenerCategorias(): List<CategoriaModelo> =
        categoriasEntidad().map { CategoriaModelo(it.nombre, it.iconoRes) }

    // Valida y guarda una categoría personalizada en la base de datos
    fun agregarCategoria(nombreTexto: String): ResultadoCategoria {
        val nombre = nombreTexto.trim().replaceFirstChar { it.uppercase() }
        val correo = correoActivo()

        // 1. Verificamos que exista una cuenta iniciada
        if (correo.isBlank()) {
            return ResultadoCategoria(false, "No hay una sesión activa")
        }
        // 2. Verificamos que el nombre no esté en blanco
        if (nombre.isBlank()) {
            return ResultadoCategoria(false, "El nombre es obligatorio")
        }
        // 3. Verificamos la longitud máxima
        if (nombre.length > LONGITUD_MAXIMA) {
            return ResultadoCategoria(false, "Máximo $LONGITUD_MAXIMA caracteres")
        }
        // 4. Verificamos que no exista otra categoría repetida con el mismo nombre
        if (categoriasEntidad().any { it.nombre.equals(nombre, ignoreCase = true) }) {
            return ResultadoCategoria(false, "Ya existe una categoría con ese nombre")
        }

        // Insertamos la nueva categoría en la base de datos SQLite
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