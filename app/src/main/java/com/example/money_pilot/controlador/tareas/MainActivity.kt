package com.example.money_pilot.controlador.tareas

// Importamos todas las librerías necesarias de Android para botones, textos, calendarios e intenciones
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

// Actividad principal del proyecto que gestiona las vistas de Login, Registro, Dashboard, Menú Lateral e Ingresos
class MainActivity : Activity() {

    // Creamos las instancias de los controladores para usar sus funciones de validaciones e ingresos
    private val controladorLogin = ControladorLogin()
    private val controladorCrearCuenta = controladorcrearcuenta()
    private val controladorIngreso = ControladorIngreso()

    // Variables globales para recordar el correo y nombre del usuario que inició sesión activa
    private var correoUsuarioActual: String = ""
    private var nombreUsuarioActual: String = "Usuario"

    // Bandera para saber si actualmente se está mostrando el Dashboard en pantalla
    private var esVistaDashboard: Boolean = false

    // Idioma regional en español para formatear fechas y monedas correctamente
    private val localeEs = Locale.forLanguageTag("es-ES")

    // Método onCreate que se ejecuta primero al abrir la aplicación
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Forzamos la configuración regional predeterminada en español
        Locale.setDefault(localeEs)
        val config = resources.configuration
        config.setLocale(localeEs)

        // Inicializamos los datos compartidos de la app (categorías y perfil)
        AppDatosCompartidos.iniciar(this)

        // Cargamos por defecto la pantalla de inicio de sesión (Login)
        cargarVistaLogin()
    }

    // Método onResume que se ejecuta automáticamente al regresar a esta pantalla desde otra actividad
    override fun onResume() {
        super.onResume()
        // Si estábamos en el Dashboard, lo recargamos para actualizar al instante saldos o gastos nuevos
        if (esVistaDashboard && correoUsuarioActual.isNotBlank()) {
            cargarVistaDashboard(nombreUsuarioActual)
        }
    }

    // ==========================================
    // 1. PANTALLA: LOGIN (INICIO DE SESIÓN)
    // ==========================================
    private fun cargarVistaLogin() {
        esVistaDashboard = false
        // Asignamos la vista del archivo XML login.xml
        setContentView(R.layout.login)

        // Buscamos los elementos interactivos del XML por su ID
        val etUsuario = findViewById<EditText>(R.id.etUsuario)
        val etContrasena = findViewById<EditText>(R.id.etContrasena)
        val btnIniciarSesion = findViewById<Button>(R.id.btnIniciarSesion)
        val tvCrearCuenta = findViewById<TextView>(R.id.tvCrearCuenta)

        // Evento cuando el usuario presiona el botón "Iniciar Sesión"
        btnIniciarSesion?.setOnClickListener {
            val usuario = etUsuario?.text?.toString() ?: ""
            val contrasena = etContrasena?.text?.toString() ?: ""

            // Llamamos al controlador para verificar si los datos son correctos
            val mensajeError = controladorLogin.validarCampos(usuario, contrasena)

            if (mensajeError == null) {
                // Si la validación pasa sin errores, guardamos el correo y nombre activo
                correoUsuarioActual = usuario.lowercase().trim()
                val usuarioObj = controladorcrearcuenta.obtenerUsuario(correoUsuarioActual)
                nombreUsuarioActual = usuarioObj?.nombre ?: if (correoUsuarioActual.contains("@")) correoUsuarioActual.substringBefore("@") else correoUsuarioActual

                // Mostramos mensaje de bienvenida y pasamos a la vista del Dashboard
                Toast.makeText(this, "¡Bienvenido, $nombreUsuarioActual!", Toast.LENGTH_SHORT).show()
                cargarVistaDashboard(nombreUsuarioActual)
            } else {
                // Si hubo un error en los datos, mostramos una alerta flotante (Toast)
                Toast.makeText(this, mensajeError, Toast.LENGTH_LONG).show()
            }
        }

        // Evento cuando presiona el texto "¿No tienes cuenta? Regístrate aquí"
        tvCrearCuenta?.setOnClickListener {
            cargarVistaCrearCuenta()
        }
    }

    // ==========================================
    // 2. PANTALLA: CREAR CUENTA (REGISTRO)
    // ==========================================
    private fun cargarVistaCrearCuenta() {
        esVistaDashboard = false
        // Asignamos el diseño XML crearcuenta.xml
        setContentView(R.layout.crearcuenta)

        // Enlazamos los controles del formulario con las variables
        val etNombre = findViewById<EditText>(R.id.etNombreCompleto)
        val etCorreo = findViewById<EditText>(R.id.etCorreo)
        val etPassword = findViewById<EditText>(R.id.etPasswordReg)
        val etConfirmPassword = findViewById<EditText>(R.id.etConfirmPasswordReg)
        val cbTrabaja = findViewById<CheckBox>(R.id.cbTrabaja)
        val etIngresoInicial = findViewById<EditText>(R.id.etIngresoInicial)
        val btnCrearMiCuenta = findViewById<Button>(R.id.btnCrearMiCuenta)

        // Evento al presionar el botón "Crear Mi Cuenta"
        btnCrearMiCuenta?.setOnClickListener {
            val nombre = etNombre?.text?.toString() ?: ""
            val correo = etCorreo?.text?.toString() ?: ""
            val pass = etPassword?.text?.toString() ?: ""
            val confirmPass = etConfirmPassword?.text?.toString() ?: ""
            val trabaja = cbTrabaja?.isChecked == true
            val ingreso = etIngresoInicial?.text?.toString() ?: "0"

            // Validamos que el nombre solo lleve letras, correo válido, contraseña >= 8 caracteres, etc.
            val mensajeError = controladorCrearCuenta.registrarUsuario(
                nombre, correo, pass, confirmPass, trabaja, ingreso
            )

            if (mensajeError == null) {
                // Guardamos los datos recién creados en la sesión activa
                correoUsuarioActual = correo.lowercase().trim()
                nombreUsuarioActual = nombre.trim()

                Toast.makeText(this, "Cuenta creada exitosamente", Toast.LENGTH_SHORT).show()
                cargarVistaDashboard(nombreUsuarioActual)
            } else {
                Toast.makeText(this, mensajeError, Toast.LENGTH_LONG).show()
            }
        }
    }

    // ==========================================
    // 3. PANTALLA: DASHBOARD (INICIO PRINCIPAL)
    // ==========================================
    private fun cargarVistaDashboard(nombreUsuario: String) {
        esVistaDashboard = true
        // Cargamos la vista del menú de inicio
        setContentView(R.layout.dashboard)

        // Obtenemos los componentes visuales del Dashboard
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

        // Obtenemos los totales acumulados de ingresos y gastos calculados en los controladores
        val totalIngresos = ControladorIngreso.obtenerTotalIngresos(correoUsuarioActual)
        val totalGastos = AnalisisControlador.instancia.obtenerTotalGeneralGastos()
        val saldoDisponible = totalIngresos - totalGastos

        // Formateamos y mostramos los valores en las tarjetas correspondientes
        tvMontoIngresos?.text = String.format(localeEs, "$%.2f", totalIngresos)
        tvMontoGastos?.text = String.format(localeEs, "$%.2f", totalGastos)
        tvMontoSaldo?.text = String.format(localeEs, "$%.2f", saldoDisponible)

        // Botón superior para abrir el menú lateral desplegable
        btnMenuLateral?.setOnClickListener {
            cargarVistaMenuLateral()
        }

        // Llenamos el menú desplegable (Spinner) de meses del año
        val meses = arrayOf(
            "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
            "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
        )
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, meses)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spMeses?.adapter = adapter

        // Seleccionamos automáticamente el mes actual del sistema
        val mesActualIndex = Calendar.getInstance().get(Calendar.MONTH)
        spMeses?.setSelection(mesActualIndex)
        tvSubtituloMes?.text = meses[mesActualIndex]
        tvTituloGrafica?.text = "Gastos de ${meses[mesActualIndex].lowercase(localeEs)}"

        // Escuchador para actualizar las etiquetas cuando el usuario cambie manualmente de mes
        spMeses?.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val mesSeleccionado = meses[position]
                tvSubtituloMes?.text = mesSeleccionado
                tvTituloGrafica?.text = "Gastos de ${mesSeleccionado.lowercase(localeEs)}"
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        // Acciones al hacer clic sobre las tarjetas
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

    // ==========================================
    // 4. PANTALLA: MENÚ LATERAL DE NAVEGACIÓN
    // ==========================================
    private fun cargarVistaMenuLateral() {
        esVistaDashboard = false
        // Cargamos el diseño del menú lateral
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

        // Botón X para cerrar el menú lateral y volver al inicio
        btnCerrarMenu?.setOnClickListener {
            cargarVistaDashboard(nombreUsuarioActual)
        }

        // Opción Inicio
        optionInicio?.setOnClickListener {
            cargarVistaDashboard(nombreUsuarioActual)
        }

        // Opción Gastos (Abre la pantalla GastoActivity)
        optionGastos?.setOnClickListener {
            startActivity(Intent(this, GastoActivity::class.java))
        }

        // Opción Ingresos (Abre el formulario de registrar ingreso)
        optionIngresos?.setOnClickListener {
            cargarVistaRegistrarIngreso()
        }

        // Opción Categoría
        optionCategoria?.setOnClickListener {
            startActivity(Intent(this, CategoriasActivity::class.java))
        }

        // Opción Metas
        optionMetas?.setOnClickListener {
            startActivity(Intent(this, MetasActivity::class.java))
        }

        // Opción Análisis
        optionAnalisis?.setOnClickListener {
            startActivity(Intent(this, AnalisisActivity::class.java))
        }

        // Opción Cuenta (Perfil)
        optionCuenta?.setOnClickListener {
            AppDatosCompartidos.actualizarPerfil(nombreUsuarioActual, correoUsuarioActual)
            startActivity(Intent(this, PerfilActivity::class.java))
        }

        // Opción Cerrar Sesión (Limpia los datos del usuario actual y regresa al Login)
        optionCerrarSesion?.setOnClickListener {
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
        // Cargamos el diseño idéntico al de gastos
        setContentView(R.layout.ingreso)

        // Obtenemos las referencias de los botones y cajas de texto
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

        // Botón de retorno al inicio
        btnVolver?.setOnClickListener {
            cargarVistaDashboard(nombreUsuarioActual)
        }

        // Accesos rápidos superiores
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

        // Selector emergente (AlertDialog) para elegir la categoría del ingreso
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

        // Selector emergente para elegir el método de pago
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

        // Configuración de la fecha por defecto de hoy en formato dd/MM/yyyy
        etFecha?.isFocusable = false
        etFecha?.isClickable = true
        val calendar = Calendar.getInstance()
        val sdf = SimpleDateFormat("dd/MM/yyyy", localeEs)
        etFecha?.setText(sdf.format(calendar.time))

        // Al tocar el campo de fecha se abre el calendario emergente (DatePickerDialog)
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

        // Botón "Limpiar" para borrar el contenido digitado
        btnLimpiar?.setOnClickListener {
            etMonto?.setText("")
            etCategoria?.setText("")
            etMetodo?.setText("")
            etDescripcion?.setText("")
            etFecha?.setText(sdf.format(calendar.time))
            Toast.makeText(this, "Campos limpiados", Toast.LENGTH_SHORT).show()
        }

        // Botón "Guardar" para validar y registrar el ingreso
        btnGuardar?.setOnClickListener {
            val montoStr = etMonto?.text?.toString() ?: ""
            val categoriaSel = etCategoria?.text?.toString() ?: ""
            val fechaSel = etFecha?.text?.toString() ?: ""
            val metodoSel = etMetodo?.text?.toString() ?: ""
            val descripcionStr = etDescripcion?.text?.toString() ?: ""

            // Guardamos el registro a través del controlador
            val mensajeError = controladorIngreso.registrarIngreso(
                correoUsuarioActual, montoStr, categoriaSel, fechaSel, metodoSel, descripcionStr
            )

            if (mensajeError == null) {
                // Si fue exitoso, notificamos y regresamos al inicio
                Toast.makeText(this, "¡Ingreso registrado exitosamente!", Toast.LENGTH_SHORT).show()
                cargarVistaDashboard(nombreUsuarioActual)
            } else {
                Toast.makeText(this, mensajeError, Toast.LENGTH_LONG).show()
            }
        }
    }
}