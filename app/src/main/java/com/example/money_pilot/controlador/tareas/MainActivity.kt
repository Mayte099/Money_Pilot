package com.example.money_pilot.controlador.tareas

import android.app.Activity
import android.app.AlertDialog
import android.app.DatePickerDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.util.Patterns
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import android.window.OnBackInvokedCallback
import android.window.OnBackInvokedDispatcher
import com.example.money_pilot.R
import com.example.money_pilot.bd.DatabaseHelper
import com.example.money_pilot.modelo.AppDatosCompartidos
import com.example.money_pilot.modelo.entity.Ingreso
import com.example.money_pilot.modelo.entity.Usuario
import com.example.money_pilot.util.ajustarTeclado
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class MainActivity : Activity() {

    private lateinit var dbHelper: DatabaseHelper

    private var correoUsuarioActual: String = ""
    private var nombreUsuarioActual: String = "Usuario"

    private var enDashboard = false
    private var enCrearCuenta = false
    private var callbackAtras: OnBackInvokedCallback? = null
    private var mesSeleccionado = Calendar.getInstance().get(Calendar.MONTH)
    private val anioSeleccionado = Calendar.getInstance().get(Calendar.YEAR)

    private val localeEs = Locale.forLanguageTag("es-ES")

    private val nombresMeses = arrayOf(
        "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
        "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
    )

    private val coloresDona = listOf(
        Color.parseColor("#8B263E"),
        Color.parseColor("#E57373"),
        Color.parseColor("#FFB74D"),
        Color.parseColor("#D88C9A"),
        Color.parseColor("#F9D8DE")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ajustarTeclado()
        Locale.setDefault(localeEs)
        val config = resources.configuration
        config.setLocale(localeEs)
        createConfigurationContext(config)

        dbHelper = DatabaseHelper(this)
        AppDatosCompartidos.iniciar(this)

        val usuarioActivo = dbHelper.obtenerUsuarioConSesionActiva()
        if (usuarioActivo != null && establecerSesion(usuarioActivo.correo)) {
            cargarVistaDashboard(nombreUsuarioActual)
        } else {
            cargarVistaLogin()
        }
    }

    override fun onResume() {
        super.onResume()
        if (correoUsuarioActual.isBlank()) return

        val usuarioActivo = dbHelper.obtenerUsuarioConSesionActiva()
        if (usuarioActivo == null) {
            correoUsuarioActual = ""
            nombreUsuarioActual = "Usuario"
            cargarVistaLogin()
            return
        }

        correoUsuarioActual = usuarioActivo.correo.lowercase().trim()
        nombreUsuarioActual = usuarioActivo.nombre.ifBlank {
            correoUsuarioActual.substringBefore("@")
        }

        if (enDashboard) {
            actualizarDashboard()
        }
    }

    private fun irAtrasDesdeCrearCuenta(): Boolean {
        if (enCrearCuenta) {
            cargarVistaLogin()
            return true
        }
        return false
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_BACK && irAtrasDesdeCrearCuenta()) {
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onStart() {
        super.onStart()
        if (Build.VERSION.SDK_INT >= 33 && callbackAtras == null) {
            val callback = OnBackInvokedCallback {
                if (!irAtrasDesdeCrearCuenta()) {
                    callbackAtras?.let { onBackInvokedDispatcher.unregisterOnBackInvokedCallback(it) }
                    callbackAtras = null
                    finish()
                }
            }
            callbackAtras = callback
            onBackInvokedDispatcher.registerOnBackInvokedCallback(
                OnBackInvokedDispatcher.PRIORITY_DEFAULT,
                callback
            )
        }
    }

    override fun onStop() {
        super.onStop()
        if (Build.VERSION.SDK_INT >= 33) {
            callbackAtras?.let { onBackInvokedDispatcher.unregisterOnBackInvokedCallback(it) }
            callbackAtras = null
        }
    }

    private fun generarHash(texto: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(texto.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun contrasenaValida(usuario: Usuario, ingresada: String): Boolean {
        if (usuario.contrasenaHash.isNotEmpty()) {
            return usuario.contrasenaHash == generarHash(ingresada)
        }
        return usuario.contrasena.isNotEmpty() && usuario.contrasena == ingresada
    }

    private fun establecerSesion(correo: String): Boolean {
        var usuario = dbHelper.obtenerUsuarioPorCorreo(correo) ?: return false

        if (usuario.contrasenaHash.isEmpty() && usuario.contrasena.isNotEmpty()) {
            dbHelper.actualizarContrasenaHash(usuario.correo, generarHash(usuario.contrasena))
            usuario = dbHelper.obtenerUsuarioPorCorreo(correo) ?: return false
        }

        correoUsuarioActual = usuario.correo.lowercase().trim()
        nombreUsuarioActual = usuario.nombre.ifBlank {
            correoUsuarioActual.substringBefore("@")
        }

        AppDatosCompartidos.actualizarPerfil(nombreUsuarioActual, correoUsuarioActual)
        AppDatosCompartidos.actualizarContrasena(usuario.contrasenaHash)
        return true
    }

    private fun dentroDelMes(fecha: String): Boolean {
        val formato = SimpleDateFormat("dd/MM/yyyy", localeEs)
        formato.isLenient = false
        return try {
            val date = formato.parse(fecha.trim()) ?: return false
            val cal = Calendar.getInstance()
            cal.time = date
            cal.get(Calendar.YEAR) == anioSeleccionado && cal.get(Calendar.MONTH) == mesSeleccionado
        } catch (e: Exception) {
            false
        }
    }

    private fun dinero(valor: Double): String {
        return String.format(Locale.US, "\$%,.2f", valor)
    }

    private fun dp(valor: Int): Int {
        return (valor * resources.displayMetrics.density).toInt()
    }

    // 1. PANTALLA: LOGIN (valida correo y contraseña directo en SQLite)
    private fun cargarVistaLogin() {
        enDashboard = false
        enCrearCuenta = false
        setContentView(R.layout.login)

        val etUsuario = findViewById<EditText>(R.id.etUsuario)
        val etContrasena = findViewById<EditText>(R.id.etContrasena)
        val btnIniciarSesion = findViewById<Button>(R.id.btnIniciarSesion)
        val tvCrearCuenta = findViewById<TextView>(R.id.tvCrearCuenta)

        btnIniciarSesion?.setOnClickListener {
            val correoIngresado = etUsuario?.text?.toString()?.lowercase()?.trim() ?: ""
            val contrasenaIngresada = etContrasena?.text?.toString() ?: ""

            if (correoIngresado.isBlank() || contrasenaIngresada.isBlank()) {
                Toast.makeText(this, "Ingresa tu correo y contraseña", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            val usuarioBd = dbHelper.obtenerUsuarioPorCorreo(correoIngresado)

            if (usuarioBd == null) {
                Toast.makeText(
                    this,
                    "Ese correo no está registrado en la base de datos",
                    Toast.LENGTH_LONG
                ).show()
                return@setOnClickListener
            }

            if (!contrasenaValida(usuarioBd, contrasenaIngresada)) {
                Toast.makeText(this, "Contraseña incorrecta", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            dbHelper.cerrarTodasLasSesiones()
            dbHelper.actualizarSesion(usuarioBd.correo, true)
            establecerSesion(usuarioBd.correo)

            Toast.makeText(this, "¡Bienvenido, $nombreUsuarioActual!", Toast.LENGTH_SHORT).show()
            cargarVistaDashboard(nombreUsuarioActual)
        }

        tvCrearCuenta?.setOnClickListener {
            cargarVistaCrearCuenta()
        }
    }

    // 2. PANTALLA: CREAR CUENTA (guarda el correo y datos del usuario en SQLite)
    private fun cargarVistaCrearCuenta() {
        enDashboard = false
        enCrearCuenta = true
        setContentView(R.layout.crearcuenta)

        val etNombre = findViewById<EditText>(R.id.etNombreCompleto)
        val etCorreo = findViewById<EditText>(R.id.etCorreo)
        val etPassword = findViewById<EditText>(R.id.etPasswordReg)
        val etConfirmPassword = findViewById<EditText>(R.id.etConfirmPasswordReg)
        val cbTrabaja = findViewById<CheckBox>(R.id.cbTrabaja)
        val etIngresoInicial = findViewById<EditText>(R.id.etIngresoInicial)
        val btnCrearMiCuenta = findViewById<Button>(R.id.btnCrearMiCuenta)
        val tvVolverLogin = findViewById<TextView>(R.id.tvVolverLogin)

        tvVolverLogin?.setOnClickListener {
            cargarVistaLogin()
        }

        btnCrearMiCuenta?.setOnClickListener {
            val nombre = etNombre?.text?.toString()?.trim() ?: ""
            val correo = etCorreo?.text?.toString()?.lowercase()?.trim() ?: ""
            val pass = etPassword?.text?.toString() ?: ""
            val confirmPass = etConfirmPassword?.text?.toString() ?: ""
            val trabaja = cbTrabaja?.isChecked == true
            val ingreso = etIngresoInicial?.text?.toString()?.trim()?.replace(',', '.') ?: "0"

            if (nombre.isBlank() || correo.isBlank() || pass.isBlank()) {
                Toast.makeText(this, "Completa nombre, correo y contraseña", Toast.LENGTH_LONG)
                    .show()
                return@setOnClickListener
            }

            if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
                Toast.makeText(this, "Escribe un correo electrónico válido", Toast.LENGTH_LONG)
                    .show()
                return@setOnClickListener
            }

            if (pass.length < 8) {
                Toast.makeText(
                    this,
                    "La contraseña debe tener al menos 8 caracteres",
                    Toast.LENGTH_LONG
                ).show()
                return@setOnClickListener
            }

            if (pass != confirmPass) {
                Toast.makeText(this, "Las contraseñas no coinciden", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            val ingresoInicial = if (ingreso.isBlank()) 0.0 else ingreso.toDoubleOrNull()
            if (ingresoInicial == null || ingresoInicial.isNaN() || ingresoInicial.isInfinite() || ingresoInicial < 0.0) {
                Toast.makeText(this, "El ingreso mensual estimado no es válido", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            if (dbHelper.obtenerUsuarioPorCorreo(correo) != null) {
                Toast.makeText(this, "Ese correo ya está registrado", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            dbHelper.cerrarTodasLasSesiones()

            val usuarioEntidad = Usuario(
                nombre = nombre,
                correo = correo,
                contrasena = "",
                contrasenaHash = generarHash(pass),
                trabaja = trabaja,
                ingresoInicial = ingresoInicial,
                sesionActiva = true
            )

            val resultadoBd = dbHelper.insertarUsuario(usuarioEntidad)
            if (resultadoBd == -1L) {
                Toast.makeText(
                    this,
                    "No se pudo guardar el correo en la base de datos",
                    Toast.LENGTH_LONG
                ).show()
                return@setOnClickListener
            }

            establecerSesion(correo)

            Toast.makeText(this, "Cuenta creada y guardada en la base de datos", Toast.LENGTH_SHORT)
                .show()
            cargarVistaDashboard(nombreUsuarioActual)
        }
    }

    // 3. PANTALLA: DASHBOARD
    private fun cargarVistaDashboard(nombreUsuario: String) {
        enDashboard = true
        enCrearCuenta = false
        setContentView(R.layout.dashboard)

        val btnMenuLateral = findViewById<ImageButton>(R.id.btnMenuLateral)
        val spMeses = findViewById<Spinner>(R.id.spMeses)
        val cardGastos = findViewById<LinearLayout>(R.id.cardGastos)
        val cardSaldo = findViewById<LinearLayout>(R.id.cardSaldo)
        val cardIngresos = findViewById<LinearLayout>(R.id.cardIngresos)
        val chart = findViewById<PieChart>(R.id.chartDashboard)

        chart.description.isEnabled = false
        chart.legend.isEnabled = false
        chart.setDrawEntryLabels(false)
        chart.isDrawHoleEnabled = true
        chart.holeRadius = 65f
        chart.transparentCircleRadius = 0f
        chart.setHoleColor(Color.TRANSPARENT)
        chart.setTouchEnabled(false)
        chart.setNoDataText("")

        btnMenuLateral?.setOnClickListener {
            cargarVistaMenuLateral()
        }

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, nombresMeses)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spMeses?.adapter = adapter
        spMeses?.setSelection(mesSeleccionado, false)

        spMeses?.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                mesSeleccionado = position
                actualizarDashboard()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        cardGastos?.setOnClickListener {
            startActivity(Intent(this, GastoActivity::class.java))
        }

        cardSaldo?.setOnClickListener {
            val saldo = calcularSaldo()
            Toast.makeText(
                this,
                "Saldo disponible de $nombreUsuario: ${dinero(saldo)}",
                Toast.LENGTH_SHORT
            ).show()
        }

        cardIngresos?.setOnClickListener {
            cargarVistaRegistrarIngreso()
        }

        actualizarDashboard()
    }

    private fun calcularSaldo(): Double {
        val totalIngresos = dbHelper.obtenerTotalIngresos(correoUsuarioActual)
        val totalGastos = dbHelper.obtenerGastosPorUsuario(correoUsuarioActual).sumOf { it.monto }
        return totalIngresos - totalGastos
    }

    private fun actualizarDashboard() {
        val tvSubtituloMes = findViewById<TextView>(R.id.tvSubtituloMes) ?: return
        val tvTituloGrafica = findViewById<TextView>(R.id.tvTituloGrafica) ?: return
        val tvMontoGastos = findViewById<TextView>(R.id.tvMontoGastos) ?: return
        val tvMontoSaldo = findViewById<TextView>(R.id.tvMontoSaldo) ?: return
        val tvMontoIngresos = findViewById<TextView>(R.id.tvMontoIngresos) ?: return
        val tvIngresoEstimado = findViewById<TextView>(R.id.tvIngresoEstimado)
        val tvCentroDona = findViewById<TextView>(R.id.tvCentroDona) ?: return
        val llLeyenda = findViewById<LinearLayout>(R.id.llLeyendaDashboard) ?: return
        val chart = findViewById<PieChart>(R.id.chartDashboard) ?: return

        val nombreMes = nombresMeses[mesSeleccionado]
        tvSubtituloMes.text = nombreMes
        tvTituloGrafica.text = "Gastos de ${nombreMes.lowercase(localeEs)}"

        val ingresoEstimado =
            dbHelper.obtenerUsuarioPorCorreo(correoUsuarioActual)?.ingresoInicial ?: 0.0
        tvIngresoEstimado?.text = if (ingresoEstimado > 0.0) {
            "Ingreso mensual estimado: ${dinero(ingresoEstimado)}"
        } else {
            "Sin ingreso mensual estimado"
        }

        val gastosMes =
            dbHelper.obtenerGastosPorUsuario(correoUsuarioActual).filter { dentroDelMes(it.fecha) }
        val ingresosMes = dbHelper.obtenerIngresosPorUsuario(correoUsuarioActual)
            .filter { dentroDelMes(it.fecha) }

        val totalGastosMes = gastosMes.sumOf { it.monto }
        val totalIngresosMes = ingresosMes.sumOf { it.monto }

        tvMontoGastos.text = dinero(totalGastosMes)
        tvMontoIngresos.text = dinero(totalIngresosMes)
        tvMontoSaldo.text = dinero(calcularSaldo())
        tvCentroDona.text = dinero(totalGastosMes)

        val porCategoria = gastosMes
            .groupBy { it.categoria.trim() }
            .map { (nombre, lista) -> nombre to lista.sumOf { it.monto } }
            .sortedByDescending { it.second }

        val entradas = mutableListOf<PieEntry>()
        val colores = mutableListOf<Int>()

        if (porCategoria.isEmpty()) {
            entradas.add(PieEntry(1f))
            colores.add(Color.parseColor("#E5E7EB"))
        } else {
            porCategoria.forEachIndexed { indice, par ->
                entradas.add(PieEntry(par.second.toFloat(), par.first))
                colores.add(coloresDona[indice % coloresDona.size])
            }
        }

        val conjunto = PieDataSet(entradas, "")
        conjunto.colors = colores
        conjunto.setDrawValues(false)
        conjunto.sliceSpace = if (porCategoria.size > 1) 2f else 0f

        chart.data = PieData(conjunto)
        chart.highlightValues(null)
        chart.invalidate()

        llLeyenda.removeAllViews()
        if (porCategoria.isEmpty()) {
            val vacio = TextView(this)
            vacio.text = "Sin gastos este mes"
            vacio.textSize = 13f
            vacio.setTextColor(Color.parseColor("#666666"))
            llLeyenda.addView(vacio)
        } else {
            porCategoria.forEachIndexed { indice, par ->
                val porcentaje = Math.round((par.second / totalGastosMes * 100).toFloat())
                llLeyenda.addView(
                    crearFilaLeyenda(
                        coloresDona[indice % coloresDona.size],
                        "${par.first} ($porcentaje%)"
                    )
                )
            }
        }
    }

    private fun crearFilaLeyenda(color: Int, texto: String): View {
        val fila = LinearLayout(this)
        fila.orientation = LinearLayout.HORIZONTAL
        fila.gravity = Gravity.CENTER_VERTICAL
        fila.setPadding(0, dp(4), 0, dp(4))

        val punto = View(this)
        val fondo = GradientDrawable()
        fondo.shape = GradientDrawable.OVAL
        fondo.setColor(color)
        punto.background = fondo
        fila.addView(punto, LinearLayout.LayoutParams(dp(12), dp(12)))

        val etiqueta = TextView(this)
        etiqueta.text = texto
        etiqueta.textSize = 13f
        etiqueta.setTextColor(Color.parseColor("#333333"))
        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        params.marginStart = dp(8)
        fila.addView(etiqueta, params)

        return fila
    }

    // 4. PANTALLA: MENÚ LATERAL
    private fun cargarVistaMenuLateral() {
        enDashboard = false
        enCrearCuenta = false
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
            startActivity(Intent(this, PerfilActivity::class.java))
        }

        optionCerrarSesion?.setOnClickListener {
            if (correoUsuarioActual.isNotBlank()) {
                dbHelper.actualizarSesion(correoUsuarioActual, false)
            }
            AppDatosCompartidos.cerrarSesion()
            correoUsuarioActual = ""
            nombreUsuarioActual = "Usuario"
            Toast.makeText(this, "Sesión cerrada", Toast.LENGTH_SHORT).show()
            cargarVistaLogin()
        }
    }

    private fun configurarSelectorIngreso(campo: EditText, accion: () -> Unit) {
        campo.isFocusable = false
        campo.isFocusableInTouchMode = false
        campo.isCursorVisible = false
        campo.isLongClickable = false
        campo.setOnClickListener { accion() }
    }

    private fun mostrarListaIngreso(titulo: String, opciones: List<String>, destino: EditText) {
        AlertDialog.Builder(this)
            .setTitle(titulo)
            .setItems(opciones.toTypedArray()) { _, indice ->
                destino.setText(opciones[indice])
            }
            .show()
    }

    // 5. PANTALLA: REGISTRAR INGRESO
    private fun cargarVistaRegistrarIngreso() {
        enDashboard = false
        enCrearCuenta = false
        setContentView(R.layout.ingreso)

        val btnVolver = findViewById<ImageView>(R.id.btnVolverIngreso)
        val etMonto = findViewById<EditText>(R.id.etMontoIngreso)
        val etCategoria = findViewById<EditText>(R.id.etCategoriaIngreso)
        val etFecha = findViewById<EditText>(R.id.etFechaIngreso)
        val etMetodo = findViewById<EditText>(R.id.etMetodoIngreso)
        val etDescripcion = findViewById<EditText>(R.id.etDescripcionIngreso)
        val btnLimpiar = findViewById<Button>(R.id.btnLimpiarIngreso)
        val btnGuardar = findViewById<Button>(R.id.btnGuardarIngreso)

        btnVolver?.setOnClickListener {
            cargarVistaDashboard(nombreUsuarioActual)
        }

        val categorias = listOf("Sueldo", "Ventas", "Inversiones", "Regalo", "Otros")
        val metodos = listOf("Efectivo", "Tarjeta de Débito", "Tarjeta de Crédito", "Transferencia")

        configurarSelectorIngreso(etCategoria) {
            mostrarListaIngreso(
                "Categoría",
                categorias,
                etCategoria
            )
        }
        configurarSelectorIngreso(etMetodo) { mostrarListaIngreso("Método", metodos, etMetodo) }

        val calendar = Calendar.getInstance(localeEs)
        val sdf = SimpleDateFormat("dd/MM/yyyy", localeEs)
        etFecha?.setText(sdf.format(calendar.time))

        etFecha?.setOnClickListener {
            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val day = calendar.get(Calendar.DAY_OF_MONTH)

            val dpd = DatePickerDialog(this, { _, selectedYear, selectedMonth, selectedDay ->
                val calendarSelected = Calendar.getInstance(localeEs)
                calendarSelected.set(selectedYear, selectedMonth, selectedDay)
                etFecha.setText(sdf.format(calendarSelected.time))
            }, year, month, day)

            dpd.show()
        }

        btnLimpiar?.setOnClickListener {
            etMonto?.text?.clear()
            etCategoria?.text?.clear()
            etMetodo?.text?.clear()
            etDescripcion?.text?.clear()
            etFecha?.setText(sdf.format(Calendar.getInstance(localeEs).time))
        }

        btnGuardar?.setOnClickListener {
            val montoStr = etMonto?.text?.toString()?.trim()?.replace(',', '.') ?: ""
            val categoriaSel = etCategoria?.text?.toString()?.trim() ?: ""
            val fechaSel = etFecha?.text?.toString()?.trim() ?: ""
            val metodoSel = etMetodo?.text?.toString()?.trim() ?: ""
            val descripcionStr = etDescripcion?.text?.toString()?.trim() ?: ""

            val monto = montoStr.toDoubleOrNull()

            val mensajeError = when {
                correoUsuarioActual.isBlank() -> "No hay una sesión activa"
                monto == null || monto.isNaN() || monto.isInfinite() || monto <= 0.0 -> "Ingresa un monto válido mayor a 0"
                categoriaSel.isBlank() -> "Selecciona una categoría"
                metodoSel.isBlank() -> "Selecciona un método"
                fechaSel.isBlank() -> "La fecha es obligatoria"
                else -> null
            }

            if (mensajeError != null || monto == null) {
                Toast.makeText(this, mensajeError ?: "Datos inválidos", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            val resultado = dbHelper.insertarIngreso(
                Ingreso(
                    id = "",
                    correoUsuario = correoUsuarioActual,
                    monto = monto,
                    categoria = categoriaSel,
                    fecha = fechaSel,
                    metodo = metodoSel,
                    descripcion = descripcionStr
                )
            )

            if (resultado == -1L) {
                Toast.makeText(this, "No se pudo guardar el ingreso", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            Toast.makeText(this, "¡Ingreso registrado exitosamente!", Toast.LENGTH_SHORT).show()
            cargarVistaDashboard(nombreUsuarioActual)
        }
    }
}
