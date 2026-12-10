package com.example.money_pilot.controlador

// Importamos los modelos y utilidades necesarias de la aplicación
import com.example.money_pilot.modelo.AppDatosCompartidos
import com.example.money_pilot.modelo.GastoModelo
import com.example.money_pilot.modelo.entity.Gasto
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Lista de los nombres de los campos de un gasto para marcar en qué campo ocurrió un error
enum class CampoGasto { MONTO, FECHA, CATEGORIA, METODO, DESCRIPCION }

// Clase de resultado que guarda si el registro fue un éxito o trae la lista de errores encontrados
data class ResultadoRegistro(
    val exito: Boolean,
    val errores: Map<CampoGasto, String>
)

// Controlador encargado de la lógica y validación al registrar un nuevo gasto
class GastoControlador {

    companion object {
        // Límite máximo permitido para registrar en un solo gasto ($1,000,000)
        const val MONTO_MAXIMO = 1_000_000.0
        // Formato estándar de fecha utilizado en la aplicación (día/mes/año)
        const val FORMATO_FECHA = "dd/MM/yyyy"
    }

    // Obtenemos la lista dinámica de categorías registradas en los datos compartidos
    val categorias: List<String>
        get() = AppDatosCompartidos.nombresCategorias()

    // Lista fija de métodos de pago disponibles para seleccionar
    val metodos = listOf(
        "Efectivo",
        "Tarjeta de débito",
        "Tarjeta de crédito",
        "Transferencia",
        "Vales",
        "Otro"
    )

    // Función que devuelve la fecha actual del sistema con el formato dd/MM/yyyy
    fun fechaHoy(): String {
        return SimpleDateFormat(FORMATO_FECHA, Locale("es", "MX")).format(Date())
    }

    // Función privada que comprueba si la fecha escrita es real y tiene formato correcto
    private fun fechaValida(fecha: String): Boolean {
        val formato = SimpleDateFormat(FORMATO_FECHA, Locale("es", "MX"))
        formato.isLenient = false
        return try {
            formato.parse(fecha.trim())
            true
        } catch (e: ParseException) {
            false
        }
    }

    // Función principal que evalúa cada campo del formulario de gasto antes de guardarlo
    fun validarYRegistrar(
        montoTexto: String,
        fecha: String,
        categoria: String,
        metodo: String,
        descripcion: String
    ): ResultadoRegistro {
        val errores = linkedMapOf<CampoGasto, String>()

        // 1. Validamos que el monto sea un número válido y mayor a cero
        val monto = montoTexto.trim().replace(',', '.').toDoubleOrNull()
        if (monto == null || monto.isNaN() || monto.isInfinite() || monto <= 0.0) {
            errores[CampoGasto.MONTO] = "Ingresa un monto válido mayor a 0"
        } else if (monto > MONTO_MAXIMO) {
            errores[CampoGasto.MONTO] = "El monto no puede superar $1,000,000"
        }

        // 2. Validamos la fecha introducida
        if (fecha.isBlank()) {
            errores[CampoGasto.FECHA] = "La fecha es obligatoria"
        } else if (!fechaValida(fecha)) {
            errores[CampoGasto.FECHA] = "Fecha inválida, usa dd/MM/yyyy"
        }

        // 3. Validamos la categoría elegida
        if (categoria.isBlank()) {
            errores[CampoGasto.CATEGORIA] = "La categoría es obligatoria"
        } else if (categoria.trim() !in categorias) {
            errores[CampoGasto.CATEGORIA] = "Selecciona una categoría de la lista"
        }

        // 4. Validamos el método de pago seleccionado
        if (metodo.isBlank()) {
            errores[CampoGasto.METODO] = "El método es obligatorio"
        } else if (metodo.trim() !in metodos) {
            errores[CampoGasto.METODO] = "Selecciona un método de la lista"
        }

        // 5. Validamos la descripción opcional o requerida
        if (descripcion.isBlank()) errores[CampoGasto.DESCRIPCION] = "La descripción es obligatoria"

        // Si encontramos algún error, devolvemos exito = false junto con la lista de errores
        if (errores.isNotEmpty() || monto == null) {
            return ResultadoRegistro(false, errores)
        }

        // Si todo está correcto, creamos el objeto con la información del gasto
        val gasto = GastoModelo(
            monto = monto,
            fecha = fecha.trim(),
            categoria = categoria.trim(),
            metodo = metodo.trim(),
            descripcion = descripcion.trim()
        )

        // Guardamos el gasto en la base de datos y retornamos el resultado exitoso
        return ResultadoRegistro(registrarNuevoGasto(gasto), emptyMap())
    }

    // Función que almacena el nuevo gasto en la base de datos del usuario activo
    fun registrarNuevoGasto(gasto: GastoModelo): Boolean {
        if (gasto.monto <= 0.0 || gasto.monto > MONTO_MAXIMO || gasto.fecha.isBlank() || gasto.categoria.isBlank()) {
            return false
        }

        // Obtenemos el correo de la cuenta que tiene la sesión activa actualmente
        val correoActivo = AppDatosCompartidos.db.obtenerUsuarioConSesionActiva()?.correo ?: ""

        // Almacenamos el registro del gasto en la base de datos SQLite
        AppDatosCompartidos.db.insertarGasto(
            Gasto(
                monto = gasto.monto,
                fecha = gasto.fecha,
                categoria = gasto.categoria,
                metodo = gasto.metodo,
                descripcion = gasto.descripcion
            ),
            correoActivo
        )

        return true
    }
}