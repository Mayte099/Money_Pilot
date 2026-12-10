package com.example.money_pilot.controlador.tareas

import android.app.Activity
import android.app.AlertDialog
import android.app.DatePickerDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import com.example.money_pilot.R
import com.example.money_pilot.controlador.autenticacion.ControladorIngreso
import com.example.money_pilot.controlador.autenticacion.ControladorLogin
import com.example.money_pilot.controlador.autenticacion.controladorcrearcuenta
import com.example.money_pilot.modelo.AppDatosCompartidos
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class MainActivity : Activity() {

    private val controladorLogin = ControladorLogin()
    private val controladorCrearCuenta = controladorcrearcuenta()
    private val controladorIngreso = ControladorIngreso()

    private var correoUsuarioActual: String = ""
    private var nombreUsuarioActual: String = "Usuario"
    private var esVistaDashboard: Boolean = false
    private var mesSeleccionadoIndex: Int = Calendar.getInstance().get(Calendar.MONTH)
    private var anioSeleccionado: Int = Calendar.getInstance().get(Calendar.YEAR)

    private val localeEs = Locale.forLanguageTag("es-ES")
    private val formatoFecha = SimpleDateFormat("dd/MM/yyyy", Locale("es", "MX")).apply {
        isLenient = false
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Locale.setDefault(localeEs)
        val config = resources.configuration
        config.setLocale(localeEs)

        AppDatosCompartidos.iniciar(this)

        val usuarioActivo = AppDatosCompartidos.db.obtenerUsuarioConSesionActiva()
        if (usuarioActivo != null) {
            correoUsuarioActual = usuarioActivo.correo.lowercase().trim()
            nombreUsuarioActual = usuarioActivo.nombre.ifBlank { "Usuario" }
            AppDatosCompartidos.actualizarPerfil(nombreUsuarioActual, correoUsuarioActual)
            AppDatosCompartidos.actualizarContrasena(usuarioActivo.contrasenaHash)
            cargarVistaDashboard(nombreUsuarioActual)
        } else {
            cargarVistaLogin()
        }
    }

    override fun onResume() {
        super.onResume()
        val usuarioActivo = AppDatosCompartidos.db.obtenerUsuarioConSesionActiva()
        if (usuarioActivo != null) {
            correoUsuarioActual = usuarioActivo.correo.lowercase().trim()
            nombreUsuarioActual = usuarioActivo.nombre.ifBlank { "Usuario" }
        }
        if (esVistaDashboard && correoUsuarioActual.isNotBlank()) {
            cargarVistaDashboard(nombreUsuarioActual)
        }
    }

    // ==========================================
    // 1. PANTALLA: LOGIN (INICIO DE SESIÓN)
    // ==========================================
    private fun cargarVistaLogin() {
        esVistaDashboard = false
        setContentView(R.layout.login)

        val etUsuario = findViewById<EditText>(R.id.etUsuario)
        val etContrasena = findViewById<EditText>(R.id.etContrasena)
        val btnIniciarSesion = findViewById<Button>(R.id.btnIniciarSesion)
        val tvCrearCuenta = findViewById<TextView>(R.id.tvCrearCuenta)

        btnIniciarSesion?.setOnClickListener {
            val usuario = etUsuario?.text?.toString() ?: ""
            val contrasena = etContrasena?.text?.toString() ?: ""

            val mensajeError = controladorLogin.validarCampos(usuario, contrasena)

            if (mensajeError == null) {
                correoUsuarioActual = usuario.lowercase().trim()
                val usuarioObj = controladorcrearcuenta.obtenerUsuario(correoUsuarioActual)
                nombreUsuarioActual = usuarioObj?.nombre?.takeIf { it.isNotBlank() }
                    ?: if (correoUsuarioActual.contains("@")) correoUsuarioActual.substringBefore("@")
                    else correoUsuarioActual

                mesSeleccionadoIndex = Calendar.getInstance().get(Calendar.MONTH)
                anioSeleccionado = Calendar.getInstance().get(Calendar.YEAR)

                Toast.makeText(this, "¡Bienvenido, $nombreUsuarioActual!", Toast.LENGTH_SHORT).show()
                cargarVistaDashboard(nombreUsuarioActual)
            } else {
                Toast.makeText(this, mensajeError, Toast.LENGTH_LONG).show()
            }
        }

        tvCrearCuenta?.setOnClickListener {
            cargarVistaCrearCuenta()
        }
    }

    // ==========================================
    // 2. PANTALLA: CREAR CUENTA (REGISTRO)
    // ==========================================
    private fun cargarVistaCrearCuenta() {
        esVistaDashboard = false
        setContentView(R.layout.crearcuenta)

        val etNombre = findViewById<EditText>(R.id.etNombreCompleto)
        val etCorreo = findViewById<EditText>(R.id.etCorreo)
        val etPassword = findViewById<EditText>(R.id.etPasswordReg)
        val etConfirmPassword = findViewById<EditText>(R.id.etConfirmPasswordReg)
        val cbTrabaja = findViewById<CheckBox>(R.id.cbTrabaja)
        val etIngresoInicial = findViewById<EditText>(R.id.etIngresoInicial)
        val btnCrearMiCuenta = findViewById<Button>(R.id.btnCrearMiCuenta)
        val tvVolverLogin = findViewById<TextView>(R.id.tvVolverLogin)

        btnCrearMiCuenta?.setOnClickListener {
            val nombre = etNombre?.text?.toString() ?: ""
            val correo = etCorreo?.text?.toString() ?: ""
            val pass = etPassword?.text?.toString() ?: ""
            val confirmPass = etConfirmPassword?.text?.toString() ?: ""
            val trabaja = cbTrabaja?.isChecked == true
            val ingreso = etIngresoInicial?.text?.toString() ?: "0"

            val mensajeError = controladorCrearCuenta.registrarUsuario(
                nombre, correo, pass, confirmPass, trabaja, ingreso
            )

            if (mensajeError == null) {
                correoUsuarioActual = correo.lowercase().trim()
                nombreUsuarioActual = nombre.trim()
                mesSeleccionadoIndex = Calendar.getInstance().get(Calendar.MONTH)
                anioSeleccionado = Calendar.getInstance().get(Calendar.YEAR)

                Toast.makeText(this, "Cuenta creada exitosamente", Toast.LENGTH_SHORT).show()
                cargarVistaDashboard(nombreUsuarioActual)
            } else {
                Toast.makeText(this, mensajeError, Toast.LENGTH_LONG).show()
            }
        }

        tvVolverLogin?.setOnClickListener {
            cargarVistaLogin()
        }
    }

    // ==========================================
    // 3. PANTALLA: DASHBOARD (INICIO PRINCIPAL)
    // ==========================================
    private fun cargarVistaDashboard(nombreUsuario: String) {
        esVistaDashboard = true
        setContentView(R.layout.dashboard)

        val btnMenuLateral = findViewById<ImageButton>(R.id.btnMenuLateral)
        val spMeses = findViewById<Spinner>(R.id.spMeses)
        val tvSubtituloMes = findViewById<TextView>(R.id.tvSubtituloMes)
        val tvTituloGrafica = findViewById<TextView>(R.id.tvTituloGrafica)
        val tvIngresoEstimado = findViewById<TextView>(R.id.tvIngresoEstimado)

        val cardGastos = findViewById<LinearLayout>(R.id.cardGastos)
        val cardSaldo = findViewById<LinearLayout>(R.id.cardSaldo)
        val cardIngresos = findViewById<LinearLayout>(R.id.cardIngresos)

        val tvMontoGastos = findViewById<TextView>(R.id.tvMontoGastos)
        val tvMontoIngresos = findViewById<TextView>(R.id.tvMontoIngresos)
        val tvMontoSaldo = findViewById<TextView>(R.id.tvMontoSaldo)

        val chartDashboard = findViewById<PieChart>(R.id.chartDashboard)
        val tvCentroDona = findViewById<TextView>(R.id.tvCentroDona)
        val llLeyendaDashboard = findViewById<LinearLayout>(R.id.llLeyendaDashboard)

        configurarGraficaDashboard(chartDashboard)

        val usuarioBd = if (correoUsuarioActual.isNotBlank()) {
            AppDatosCompartidos.db.obtenerUsuarioPorCorreo(correoUsuarioActual)
        } else {
            AppDatosCompartidos.db.obtenerUsuarioConSesionActiva()
        }
        val ingresoEstimado = usuarioBd?.ingresoInicial ?: 0.0
        tvIngresoEstimado?.text = if (ingresoEstimado > 0.0) {
            "Ingreso mensual estimado: " + String.format(localeEs, "$%.2f", ingresoEstimado)
        } else {
            "Sin ingreso mensual estimado"
        }

        btnMenuLateral?.setOnClickListener {
            cargarVistaMenuLateral()
        }

        val meses = arrayOf(
            "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
            "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
        )
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, meses)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spMeses?.adapter = adapter

        if (mesSeleccionadoIndex !in meses.indices) {
            mesSeleccionadoIndex = Calendar.getInstance().get(Calendar.MONTH)
        }
        spMeses?.setSelection(mesSeleccionadoIndex, false)

        var saldoActualMes = 0.0

        fun refrescarMes(mesIdx: Int) {
            mesSeleccionadoIndex = mesIdx
            val mesNombre = meses[mesIdx]
            tvSubtituloMes?.text = mesNombre
            tvTituloGrafica?.text = "Gastos de ${mesNombre.lowercase(localeEs)}"

            val correoConsulta = correoUsuarioActual.ifBlank {
                usuarioBd?.correo.orEmpty()
            }

            val ingresosMes = if (correoConsulta.isNotBlank()) {
                AppDatosCompartidos.db.obtenerIngresosPorUsuario(correoConsulta).filter {
                    perteneceAlPeriodo(it.fecha, anioSeleccionado, mesIdx)
                }.sumOf { it.monto }
            } else {
                0.0
            }

            val gastosMesLista = if (correoConsulta.isNotBlank()) {
                AppDatosCompartidos.db.obtenerGastosPorUsuario(correoConsulta).filter {
                    perteneceAlPeriodo(it.fecha, anioSeleccionado, mesIdx)
                }
            } else {
                emptyList()
            }

            val totalGastosMes = gastosMesLista.sumOf { it.monto }
            val totalIngresosMes = ingresosMes + ingresoEstimado
            saldoActualMes = totalIngresosMes - totalGastosMes

            tvMontoIngresos?.text = String.format(localeEs, "$%.2f", totalIngresosMes)
            tvMontoGastos?.text = String.format(localeEs, "$%.2f", totalGastosMes)
            tvMontoSaldo?.text = String.format(localeEs, "$%.2f", saldoActualMes)
            tvCentroDona?.text = String.format(localeEs, "$%.2f", totalGastosMes)

            actualizarGraficaDashboard(chartDashboard, llLeyendaDashboard, gastosMesLista, totalGastosMes)
        }

        refrescarMes(mesSeleccionadoIndex)

        spMeses?.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                refrescarMes(position)
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        cardGastos?.setOnClickListener {
            startActivity(Intent(this, GastoActivity::class.java))
        }

        cardSaldo?.setOnClickListener {
            Toast.makeText(
                this,
                "Saldo de $nombreUsuario (${meses[mesSeleccionadoIndex]}): $" +
                        String.format(localeEs, "%.2f", saldoActualMes),
                Toast.LENGTH_SHORT
            ).show()
        }

        cardIngresos?.setOnClickListener {
            cargarVistaRegistrarIngreso()
        }
    }

    private fun perteneceAlPeriodo(fechaTexto: String, anio: Int, mesIdx: Int): Boolean {
        return try {
            val fecha = formatoFecha.parse(fechaTexto.trim()) ?: return false
            val cal = Calendar.getInstance().apply { time = fecha }
            cal.get(Calendar.YEAR) == anio && cal.get(Calendar.MONTH) == mesIdx
        } catch (_: Exception) {
            false
        }
    }

    private fun configurarGraficaDashboard(chart: PieChart?) {
        chart ?: return
        chart.description.isEnabled = false
        chart.legend.isEnabled = false
        chart.setDrawEntryLabels(false)
        chart.isDrawHoleEnabled = true
        chart.holeRadius = 68f
        chart.transparentCircleRadius = 0f
        chart.setHoleColor(Color.TRANSPARENT)
        chart.setTouchEnabled(false)
        chart.setNoDataText("")
        chart.setExtraOffsets(4f, 4f, 4f, 4f)
    }

    private fun actualizarGraficaDashboard(
        chart: PieChart?,
        leyenda: LinearLayout?,
        gastosMes: List<com.example.money_pilot.modelo.entity.Gasto>,
        totalGastosMes: Double
    ) {
        chart ?: return
        val paleta = listOf(
            getColor(R.color.an_vino),
            getColor(R.color.an_cereza),
            getColor(R.color.an_rosa_medio),
            getColor(R.color.an_rosa_claro)
        )

        val agrupados = gastosMes
            .groupBy { it.categoria.trim().ifBlank { "Otros" } }
            .map { (cat, lista) -> cat to lista.sumOf { it.monto } }
            .sortedByDescending { it.second }

        val entradas = mutableListOf<PieEntry>()
        val colores = mutableListOf<Int>()

        if (agrupados.isEmpty() || totalGastosMes <= 0.0) {
            entradas.add(PieEntry(1f))
            colores.add(getColor(R.color.an_gris_vacio))
        } else {
            agrupados.forEachIndexed { idx, (cat, subtotal) ->
                entradas.add(PieEntry(subtotal.toFloat(), cat))
                colores.add(paleta[idx % paleta.size])
            }
        }

        val dataSet = PieDataSet(entradas, "")
        dataSet.colors = colores
        dataSet.setDrawValues(false)
        dataSet.sliceSpace = if (agrupados.size > 1) 2f else 0f

        chart.data = PieData(dataSet)
        chart.highlightValues(null)
        chart.invalidate()

        leyenda?.removeAllViews()
        if (leyenda != null && agrupados.isNotEmpty() && totalGastosMes > 0.0) {
            agrupados.forEachIndexed { idx, (cat, subtotal) ->
                val pct = Math.round(((subtotal / totalGastosMes) * 100.0)).toInt()
                val fila = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    setPadding(0, dp(3), 0, dp(3))
                }
                val punto = View(this).apply {
                    background = GradientDrawable().apply {
                        shape = GradientDrawable.OVAL
                        setColor(paleta[idx % paleta.size])
                    }
                }
                fila.addView(punto, LinearLayout.LayoutParams(dp(10), dp(10)))

                val etiqueta = TextView(this).apply {
                    text = "$cat ($pct%)"
                    textSize = 12f
                    setTextColor(getColor(R.color.an_vino))
                }
                val params = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { marginStart = dp(8) }
                fila.addView(etiqueta, params)
                leyenda.addView(fila)
            }
        }
    }

    private fun dp(valor: Int): Int = (valor * resources.displayMetrics.density).toInt()

    // ==========================================
    // 4. PANTALLA: MENÚ LATERAL DE NAVEGACIÓN
    // ==========================================
    private fun cargarVistaMenuLateral() {
        esVistaDashboard = false
        setContentView(R.layout.menulateral)

        val btnCerrarMenu = findViewById<ImageButton>(R.id.btnCerrarMenu)
        val optionInicio = findViewById<LinearLayout>(R.id.optionInicio)
        val optionGastos = findViewById<TextView>(R.id.optionGastos)
        val optionIngresos = findViewById<TextView>(R.id.optionIngresos)
        val optionCategoria = findViewById<TextView>(R.id.optionCategoria)
        val optionMetas = findViewById<TextView>(R.id.optionMetas)
        val optionAnalisis = findViewById<TextView>(R.id.optionAnalisis)
        val optionCuenta = findViewById<TextView>(R.id.optionCuenta)
        val optionCerrarSesion = findViewById<LinearLayout>(R.id.optionCerrarSesion)

        btnCerrarMenu?.setOnClickListener {
            cargarVistaDashboard(nombreUsuarioActual)
        }

        optionInicio?.setOnClickListener {
            cargarVistaDashboard(nombreUsuarioActual)
        }

        optionGastos?.setOnClickListener {
            startActivity(Intent(this, GastoActivity::class.java))
        }

        optionIngresos?.setOnClickListener {
            cargarVistaRegistrarIngreso()
        }

        optionCategoria?.setOnClickListener {
            startActivity(Intent(this, CategoriasActivity::class.java))
        }

        optionMetas?.setOnClickListener {
            startActivity(Intent(this, MetasActivity::class.java))
        }

        optionAnalisis?.setOnClickListener {
            startActivity(Intent(this, AnalisisActivity::class.java))
        }

        optionCuenta?.setOnClickListener {
            AppDatosCompartidos.actualizarPerfil(nombreUsuarioActual, correoUsuarioActual)
            startActivity(Intent(this, PerfilActivity::class.java))
        }

        optionCerrarSesion?.setOnClickListener {
            AppDatosCompartidos.db.cerrarTodasLasSesiones()
            AppDatosCompartidos.cerrarSesion()
            correoUsuarioActual = ""
            nombreUsuarioActual = "Usuario"
            Toast.makeText(this, "Sesión cerrada", Toast.LENGTH_SHORT).show()
            cargarVistaLogin()
        }
    }

    // ==========================================
    // 5. PANTALLA: REGISTRAR INGRESO
    // ==========================================
    private fun cargarVistaRegistrarIngreso() {
        esVistaDashboard = false
        setContentView(R.layout.ingreso)

        val btnVolver = findViewById<View>(R.id.btnVolverIngreso)
        val btnPerfil = findViewById<View>(R.id.btnPerfilIngreso)
        val btnCategorias = findViewById<View>(R.id.btnCategoriasIngreso)
        val btnAnalisis = findViewById<View>(R.id.btnAnalisisIngreso)
        val btnMetas = findViewById<View>(R.id.btnMetasIngreso)

        val etMonto = findViewById<EditText>(R.id.etMontoIngreso)
        val etFecha = findViewById<EditText>(R.id.etFechaIngreso)
        val etCategoria = findViewById<EditText>(R.id.etCategoriaIngreso)
        val etMetodo = findViewById<EditText>(R.id.etMetodoIngreso)
        val etDescripcion = findViewById<EditText>(R.id.etDescripcionIngreso)

        val btnLimpiar = findViewById<Button>(R.id.btnLimpiarIngreso)
        val btnGuardar = findViewById<Button>(R.id.btnGuardarIngreso)

        btnVolver?.setOnClickListener {
            cargarVistaDashboard(nombreUsuarioActual)
        }

        btnPerfil?.setOnClickListener {
            AppDatosCompartidos.actualizarPerfil(nombreUsuarioActual, correoUsuarioActual)
            startActivity(Intent(this, PerfilActivity::class.java))
        }

        btnCategorias?.setOnClickListener {
            startActivity(Intent(this, CategoriasActivity::class.java))
        }

        btnAnalisis?.setOnClickListener {
            startActivity(Intent(this, AnalisisActivity::class.java))
        }

        btnMetas?.setOnClickListener {
            startActivity(Intent(this, MetasActivity::class.java))
        }

        etCategoria?.isFocusable = false
        etCategoria?.isClickable = true
        etCategoria?.setOnClickListener {
            val categorias = arrayOf("Sueldo", "Ventas", "Inversiones", "Regalo", "Otros")
            AlertDialog.Builder(this)
                .setTitle("Selecciona una categoría")
                .setItems(categorias) { _, which ->
                    etCategoria.setText(categorias[which])
                }
                .show()
        }

        etMetodo?.isFocusable = false
        etMetodo?.isClickable = true
        etMetodo?.setOnClickListener {
            val metodos = arrayOf("Efectivo", "Tarjeta de Débito", "Tarjeta de Crédito", "Transferencia")
            AlertDialog.Builder(this)
                .setTitle("Selecciona un método")
                .setItems(metodos) { _, which ->
                    etMetodo.setText(metodos[which])
                }
                .show()
        }

        etFecha?.isFocusable = false
        etFecha?.isClickable = true
        val calendar = Calendar.getInstance()
        val sdf = SimpleDateFormat("dd/MM/yyyy", localeEs)
        etFecha?.setText(sdf.format(calendar.time))

        etFecha?.setOnClickListener {
            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val day = calendar.get(Calendar.DAY_OF_MONTH)

            val dpd = DatePickerDialog(this, { _, selectedYear, selectedMonth, selectedDay ->
                val calendarSelected = Calendar.getInstance()
                calendarSelected.set(selectedYear, selectedMonth, selectedDay)
                etFecha.setText(sdf.format(calendarSelected.time))
            }, year, month, day)

            dpd.show()
        }

        btnLimpiar?.setOnClickListener {
            etMonto?.setText("")
            etCategoria?.setText("")
            etMetodo?.setText("")
            etDescripcion?.setText("")
            etFecha?.setText(sdf.format(calendar.time))
            Toast.makeText(this, "Campos limpiados", Toast.LENGTH_SHORT).show()
        }

        btnGuardar?.setOnClickListener {
            val montoStr = etMonto?.text?.toString() ?: ""
            val categoriaSel = etCategoria?.text?.toString() ?: ""
            val fechaSel = etFecha?.text?.toString() ?: ""
            val metodoSel = etMetodo?.text?.toString() ?: ""
            val descripcionStr = etDescripcion?.text?.toString() ?: ""

            val mensajeError = controladorIngreso.registrarIngreso(
                correoUsuarioActual, montoStr, categoriaSel, fechaSel, metodoSel, descripcionStr
            )

            if (mensajeError == null) {
                Toast.makeText(this, "¡Ingreso registrado exitosamente!", Toast.LENGTH_SHORT).show()
                cargarVistaDashboard(nombreUsuarioActual)
            } else {
                Toast.makeText(this, mensajeError, Toast.LENGTH_LONG).show()
            }
        }
    }
}