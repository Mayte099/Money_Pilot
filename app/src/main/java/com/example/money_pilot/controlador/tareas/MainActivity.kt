package com.example.money_pilot.controlador.tareas

import android.app.Activity
import android.app.AlertDialog
import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.util.Patterns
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
import android.widget.ImageView
import com.example.money_pilot.R
import com.example.money_pilot.bd.DatabaseHelper
import com.example.money_pilot.modelo.AppDatosCompartidos
import com.example.money_pilot.modelo.entity.Ingreso
import com.example.money_pilot.modelo.entity.Usuario
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class MainActivity : Activity() {

    private lateinit var dbHelper: DatabaseHelper

    private var correoUsuarioActual: String = ""
    private var nombreUsuarioActual: String = "Usuario"

    private val localeEs = Locale.forLanguageTag("es-ES")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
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

    // 1. PANTALLA: LOGIN (valida correo y contraseña directo en SQLite)
    private fun cargarVistaLogin() {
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
        setContentView(R.layout.crearcuenta)

        val etNombre = findViewById<EditText>(R.id.etNombreCompleto)
        val etCorreo = findViewById<EditText>(R.id.etCorreo)
        val etPassword = findViewById<EditText>(R.id.etPasswordReg)
        val etConfirmPassword = findViewById<EditText>(R.id.etConfirmPasswordReg)
        val cbTrabaja = findViewById<CheckBox>(R.id.cbTrabaja)
        val etIngresoInicial = findViewById<EditText>(R.id.etIngresoInicial)
        val btnCrearMiCuenta = findViewById<Button>(R.id.btnCrearMiCuenta)

        btnCrearMiCuenta?.setOnClickListener {
            val nombre = etNombre?.text?.toString()?.trim() ?: ""
            val correo = etCorreo?.text?.toString()?.lowercase()?.trim() ?: ""
            val pass = etPassword?.text?.toString() ?: ""
            val confirmPass = etConfirmPassword?.text?.toString() ?: ""
            val trabaja = cbTrabaja?.isChecked == true
            val ingreso = etIngresoInicial?.text?.toString()?.trim()?.replace(',', '.') ?: "0"

            if (nombre.isBlank() || correo.isBlank() || pass.isBlank()) {
                Toast.makeText(this, "Completa nombre, correo y contraseña", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
                Toast.makeText(this, "Escribe un correo electrónico válido", Toast.LENGTH_LONG).show()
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
                Toast.makeText(this, "El ingreso inicial no es válido", Toast.LENGTH_LONG).show()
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

            Toast.makeText(this, "Cuenta creada y guardada en la base de datos", Toast.LENGTH_SHORT).show()
            cargarVistaDashboard(nombreUsuarioActual)
        }
    }

    // 3. PANTALLA: DASHBOARD
    private fun cargarVistaDashboard(nombreUsuario: String) {
        setContentView(R.layout.dashboard)

        val btnMenuLateral = findViewById<ImageButton>(R.id.btnMenuLateral)
        val spMeses = findViewById<Spinner>(R.id.spMeses)
        val tvSubtituloMes = findViewById<TextView>(R.id.tvSubtituloMes)
        val tvTituloGrafica = findViewById<TextView>(R.id.tvTituloGrafica)

        val cardGastos = findViewById<LinearLayout>(R.id.cardGastos)
        val cardSaldo = findViewById<LinearLayout>(R.id.cardSaldo)
        val cardIngresos = findViewById<LinearLayout>(R.id.cardIngresos)

        val tvMontoIngresos = findViewById<TextView>(R.id.tvMontoIngresos)
        val tvMontoSaldo = findViewById<TextView>(R.id.tvMontoSaldo)

        val ingresoInicial = dbHelper.obtenerUsuarioPorCorreo(correoUsuarioActual)?.ingresoInicial ?: 0.0
        val totalIngresos = ingresoInicial + dbHelper.obtenerTotalIngresos(correoUsuarioActual)
        tvMontoIngresos?.text = String.format(localeEs, "$%.2f", totalIngresos)
        tvMontoSaldo?.text = String.format(localeEs, "$%.2f", totalIngresos)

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
        spMeses?.setSelection(5)

        spMeses?.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val mesSeleccionado = meses[position]
                tvSubtituloMes?.text = mesSeleccionado
                tvTituloGrafica?.text = "Gastos de ${mesSeleccionado.lowercase(localeEs)}"
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        cardGastos?.setOnClickListener {
            startActivity(Intent(this, GastoActivity::class.java))
        }

        cardSaldo?.setOnClickListener {
            Toast.makeText(
                this,
                "Saldo Disponible de $nombreUsuario: $" + String.format(localeEs, "%.2f", totalIngresos),
                Toast.LENGTH_SHORT
            ).show()
        }

        cardIngresos?.setOnClickListener {
            cargarVistaRegistrarIngreso()
        }
    }

    // 4. PANTALLA: MENÚ LATERAL
    private fun cargarVistaMenuLateral() {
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
        setContentView(R.layout.ingreso)

        val btnVolver = findViewById<ImageView>(R.id.btnVolverIngreso)
        val btnPerfil = findViewById<ImageView>(R.id.btnPerfilIngreso)
        val btnCategorias = findViewById<ImageView>(R.id.btnCategoriasIngreso)
        val btnAnalisis = findViewById<ImageView>(R.id.btnAnalisisIngreso)
        val btnMetas = findViewById<ImageView>(R.id.btnMetasIngreso)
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

        btnPerfil?.setOnClickListener {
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

        val categorias = listOf("Sueldo", "Ventas", "Inversiones", "Regalo", "Otros")
        val metodos = listOf("Efectivo", "Tarjeta de Débito", "Tarjeta de Crédito", "Transferencia")

        configurarSelectorIngreso(etCategoria) { mostrarListaIngreso("Categoría", categorias, etCategoria) }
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