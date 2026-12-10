package com.example.money_pilot.controlador

// Importamos librerías para procesar fechas y cálculos estadísticos de gastos
import com.example.money_pilot.modelo.AnalisisModelo
import com.example.money_pilot.modelo.AppDatosCompartidos
import com.example.money_pilot.modelo.CategoriaTotal
import com.example.money_pilot.modelo.GastoModelo
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

// Controlador encargado de procesar los gastos y calcular los totales, porcentajes y promedios
class AnalisisControlador {

    companion object {
        // Instancia única (Singleton) para acceder al controlador desde cualquier pantalla
        val instancia = AnalisisControlador()
        private const val FORMATO_FECHA = "dd/MM/yyyy"
    }

    private val localeFecha: Locale = Locale.forLanguageTag("es-MX")

    // Año y mes seleccionados para filtrar estadísticas (por defecto el actual)
    private var anioSeleccionado = Calendar.getInstance().get(Calendar.YEAR)
    private var mesSeleccionado = Calendar.getInstance().get(Calendar.MONTH)
    private var analisis = AnalisisModelo()

    // Carga los gastos registrados en la base de datos pertenecientes al usuario activo
    private fun cargarGastos(): List<GastoModelo> {
        val correoActivo = AppDatosCompartidos.db
            .obtenerUsuarioConSesionActiva()
            ?.correo
            ?.lowercase()
            ?.trim()
            .orEmpty()

        val gastosEntidad = if (correoActivo.isNotBlank()) {
            AppDatosCompartidos.db.obtenerGastosPorUsuario(correoActivo)
        } else {
            AppDatosCompartidos.db.obtenerGastos()
        }

        return gastosEntidad.map {
            GastoModelo(
                monto = it.monto,
                fecha = it.fecha,
                categoria = it.categoria,
                metodo = it.metodo,
                descripcion = it.descripcion
            )
        }
    }

    // Calcula la suma total acumulada de todos los gastos del usuario
    fun obtenerTotalGeneralGastos(): Double {
        return cargarGastos().sumOf { it.monto }
    }

    // Cambia el mes y año seleccionados y recalcula las estadísticas
    fun seleccionarMes(anio: Int, mes: Int) {
        anioSeleccionado = anio
        mesSeleccionado = mes
        recalcular()
    }

    fun anioSeleccionado(): Int = anioSeleccionado

    fun mesSeleccionado(): Int = mesSeleccionado

    // Devuelve la lista de meses que contienen registros de gastos
    fun mesesDisponibles(): List<Pair<Int, Int>> {
        val meses = linkedSetOf<Pair<Int, Int>>()
        val cal = Calendar.getInstance()
        repeat(12) {
            meses.add(Pair(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH)))
            cal.add(Calendar.MONTH, -1)
        }
        val formato = nuevoFormato()
        cargarGastos().forEach { gasto ->
            fechaDe(gasto, formato)?.let {
                meses.add(Pair(it.get(Calendar.YEAR), it.get(Calendar.MONTH)))
            }
        }
        return meses.sortedByDescending { it.first * 12 + it.second }
    }

    // Recalcula y entrega el objeto modelo de análisis con totales y porcentajes
    fun obtenerAnalisis(): AnalisisModelo {
        recalcular()
        return analisis
    }

    // Revisa si existen gastos guardados
    fun hayGastos(): Boolean = cargarGastos().isNotEmpty()

    private fun nuevoFormato(): SimpleDateFormat =
        SimpleDateFormat(FORMATO_FECHA, localeFecha).apply { isLenient = false }

    // Convierte el texto de fecha de un gasto a un objeto Calendar
    private fun fechaDe(gasto: GastoModelo, formato: SimpleDateFormat = nuevoFormato()): Calendar? {
        return try {
            val fecha = formato.parse(gasto.fecha.trim()) ?: return null
            Calendar.getInstance().apply { time = fecha }
        } catch (e: Exception) {
            null
        }
    }

    // Recalcula los subtotales por categoría, porcentajes y promedio diario
    private fun recalcular() {
        val formato = nuevoFormato()
        val delPeriodo = cargarGastos().filter {
            val cal = fechaDe(it, formato)
            cal != null &&
                    cal.get(Calendar.YEAR) == anioSeleccionado &&
                    cal.get(Calendar.MONTH) == mesSeleccionado
        }

        if (delPeriodo.isEmpty()) {
            analisis = AnalisisModelo()
            return
        }

        val total = delPeriodo.sumOf { it.monto }

        // Agrupamos los gastos por nombre de categoría y sacamos porcentajes
        val categorias = delPeriodo
            .groupBy { it.categoria.trim() }
            .map { (nombre, lista) ->
                val subtotal = lista.sumOf { it.monto }
                CategoriaTotal(
                    categoria = nombre,
                    total = subtotal,
                    porcentaje = if (total > 0.0) ((subtotal / total) * 100).toFloat() else 0f
                )
            }
            .sortedByDescending { it.total }

        // Asignamos el resultado al objeto Análisis
        analisis = AnalisisModelo(
            totalGeneral = total,
            categorias = categorias,
            promedioDiario = total / diasDelPeriodo(),
            categoriaMayor = categorias.firstOrNull()?.categoria ?: ""
        )
    }

    private fun diasDelPeriodo(): Int {
        val hoy = Calendar.getInstance()
        if (hoy.get(Calendar.YEAR) == anioSeleccionado && hoy.get(Calendar.MONTH) == mesSeleccionado) {
            return hoy.get(Calendar.DAY_OF_MONTH)
        }
        val cal = Calendar.getInstance()
        cal.clear()
        cal.set(anioSeleccionado, mesSeleccionado, 1)
        return cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    }
}