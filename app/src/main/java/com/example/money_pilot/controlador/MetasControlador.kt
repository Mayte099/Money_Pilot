package com.example.money_pilot.controlador

// Importamos los modelos y entidades de la base de datos
import com.example.money_pilot.modelo.AppDatosCompartidos
import com.example.money_pilot.modelo.MetaModelo
import com.example.money_pilot.modelo.entity.Meta

// Enumerador para identificar qué campo de la meta contiene un error
enum class CampoMeta { NOMBRE, MONTO }

// Respuesta del registro o abono a la meta con su estado y lista de errores
data class ResultadoMeta(
    val exito: Boolean,
    val errores: Map<CampoMeta, String>
)

// Controlador para administrar la creación de metas de ahorro y abonos
class MetasControlador {

    // Obtiene el correo del usuario en sesión activa
    private fun correoActivo(): String =
        AppDatosCompartidos.db.obtenerUsuarioConSesionActiva()?.correo?.trim()?.lowercase().orEmpty()

    // Consulta la lista de metas pertenecientes al usuario activo desde la base de datos
    private fun cargarMetas(): List<Meta> {
        val correo = correoActivo()
        return if (correo.isNotBlank()) {
            AppDatosCompartidos.db.obtenerMetasPorUsuario(correo)
        } else {
            AppDatosCompartidos.db.obtenerMetas()
        }
    }

    // Devuelve la lista de metas formateada para mostrar en la interfaz
    fun obtenerMetas(): List<MetaModelo> =
        cargarMetas().map { MetaModelo(it.nombre, it.montoObjetivo, it.montoActual) }

    // Convierte texto a valor numérico de dinero y valida que sea positivo
    private fun parsearMonto(texto: String): Double? {
        val valor = texto.trim().replace(',', '.').toDoubleOrNull()
        if (valor == null || valor.isNaN() || valor.isInfinite() || valor <= 0.0) return null
        return valor
    }

    // Valida y crea una nueva meta de ahorro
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

        // Insertamos la meta objetivo en la base de datos local
        val id = AppDatosCompartidos.db.insertarMeta(Meta(0, nombre, monto, 0.0), correo)
        if (id == -1L) {
            return ResultadoMeta(false, mapOf(CampoMeta.NOMBRE to "No se pudo guardar la meta"))
        }
        return ResultadoMeta(true, emptyMap())
    }

    // Valida y abona dinero a una meta de ahorro existente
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

        // Sumamos el abono al dinero actual sin sobrepasar el monto objetivo
        val nuevoActual = minOf(meta.montoActual + monto, meta.montoObjetivo)
        AppDatosCompartidos.db.actualizarMeta(meta.copy(montoActual = nuevoActual))
        return ResultadoMeta(true, emptyMap())
    }
}