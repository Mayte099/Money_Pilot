package com.example.money_pilot.controlador.tareas

import android.app.Activity
import android.app.AlertDialog
import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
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
import com.example.money_pilot.controlador.AnalisisControlador
import com.example.money_pilot.controlador.autenticacion.ControladorIngreso
import com.example.money_pilot.controlador.autenticacion.ControladorLogin
import com.example.money_pilot.controlador.autenticacion.controladorcrearcuenta
import com.example.money_pilot.modelo.AppDatosCompartidos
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

    private val localeEs = Locale.forLanguageTag("es-ES")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Locale.setDefault(localeEs)
        val config = resources.configuration
        config.setLocale(localeEs)

        AppDatosCompartidos.iniciar(this)

        cargarVistaLogin()
    }

    override fun onResume() {
        super.onResume()
        if (esVistaDashboard && correoUsuarioActual.isNotBlank()) {
            cargarVistaDashboard(nombreUsuarioActual)
        }
    }

    // 1. PANTALLA: LOGIN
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
                nombreUsuarioActual = usuarioObj?.nombre ?: if (correoUsuarioActual.contains("@")) correoUsuarioActual.substringBefore("@") else correoUsuarioActual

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

    // 2. PANTALLA: CREAR CUENTA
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

                Toast.makeText(this, "Cuenta creada exitosamente", Toast.LENGTH_SHORT).show()
                cargarVistaDashboard(nombreUsuarioActual)
            } else {
                Toast.makeText(this, mensajeError, Toast.LENGTH_LONG).show()
            }
        }
    }

    // 3. PANTALLA: DASHBOARD
    private fun cargarVistaDashboard(nombreUsuario: String) {
        esVistaDashboard = true
        setContentView(R.layout.dashboard)

        val btnMenuLateral = findViewById<ImageButton>(R.id.btnMenuLateral)
        val spMeses = findViewById<Spinner>(R.id.spMeses)
        val tvSubtituloMes = findViewById<TextView>(R.id.tvSubtituloMes)
        val tvTituloGrafica = findViewById<TextView>(R.id.tvTituloGrafica)

        val cardGastos = findViewById<LinearLayout>(R.id.cardGastos)
        val cardSaldo = findViewById<LinearLayout>(R.id.cardSaldo)
        val cardIngresos = findViewById<LinearLayout>(R.id.cardIngresos)

        val tvMontoGastos = findViewById<TextView>(R.id.tvMontoGastos)
        val tvMontoIngresos = findViewById<TextView>(R.id.tvMontoIngresos)
        val tvMontoSaldo = findViewById<TextView>(R.id.tvMontoSaldo)

        val totalIngresos = ControladorIngreso.obtenerTotalIngresos(correoUsuarioActual)
        val totalGastos = AnalisisControlador.instancia.obtenerTotalGeneralGastos()
        val saldoDisponible = totalIngresos - totalGastos

        tvMontoIngresos?.text = String.format(localeEs, "$%.2f", totalIngresos)
        tvMontoGastos?.text = String.format(localeEs, "$%.2f", totalGastos)
        tvMontoSaldo?.text = String.format(localeEs, "$%.2f", saldoDisponible)

        // Abrir Menú Lateral
        btnMenuLateral?.setOnClickListener {
            cargarVistaMenuLateral()
        }

        // Configurar Spinner de Meses con el MES ACTUAL dinámicamente
        val meses = arrayOf(
            "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
            "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
        )
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, meses)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spMeses?.adapter = adapter

        val mesActualIndex = Calendar.getInstance().get(Calendar.MONTH)
        spMeses?.setSelection(mesActualIndex)
        tvSubtituloMes?.text = meses[mesActualIndex]
        tvTituloGrafica?.text = "Gastos de ${meses[mesActualIndex].lowercase(localeEs)}"

        spMeses?.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val mesSeleccionado = meses[position]
                tvSubtituloMes?.text = mesSeleccionado
                tvTituloGrafica?.text = "Gastos de ${mesSeleccionado.lowercase(localeEs)}"
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        // Acciones en Tarjetas
        cardGastos?.setOnClickListener {
            startActivity(Intent(this, GastoActivity::class.java))
        }

        cardSaldo?.setOnClickListener {
            Toast.makeText(this, "Saldo Disponible de $nombreUsuario: $" + String.format(localeEs, "%.2f", saldoDisponible), Toast.LENGTH_SHORT).show()
        }

        cardIngresos?.setOnClickListener {
            cargarVistaRegistrarIngreso()
        }
    }

    // 4. PANTALLA: MENÚ LATERAL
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
            correoUsuarioActual = ""
            nombreUsuarioActual = "Usuario"
            Toast.makeText(this, "Sesión cerrada", Toast.LENGTH_SHORT).show()
            cargarVistaLogin()
        }
    }

    // 5. PANTALLA: REGISTRAR INGRESO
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

        // Categorías con AlertDialog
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

        // Métodos de pago con AlertDialog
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

        // Fecha con DatePicker en formato dd/MM/yyyy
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

        // Botón Limpiar
        btnLimpiar?.setOnClickListener {
            etMonto?.setText("")
            etCategoria?.setText("")
            etMetodo?.setText("")
            etDescripcion?.setText("")
            etFecha?.setText(sdf.format(calendar.time))
            Toast.makeText(this, "Campos limpiados", Toast.LENGTH_SHORT).show()
        }

        // Botón Guardar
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