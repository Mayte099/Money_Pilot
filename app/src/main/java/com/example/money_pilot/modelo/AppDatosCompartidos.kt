package com.example.money_pilot.modelo

// Importamos librerías necesarias para almacenar datos en SharedPreferences y SQLite
import android.content.Context
import android.content.SharedPreferences
import com.example.money_pilot.R
import com.example.money_pilot.bd.DatabaseHelper
import com.example.money_pilot.modelo.entity.Categoria

// Objeto Singleton que comparte los datos globales de la sesión activa y base de datos en toda la app
object AppDatosCompartidos {

    // Icono por defecto para las categorías nuevas
    val ICONO_PREDETERMINADO = R.drawable.ic_cp_ticket

    // Nombre del archivo de preferencias SharedPreferences
    private const val PREFS = "moneypilot_usuario"

    private var prefs: SharedPreferences? = null
    private var baseDatos: DatabaseHelper? = null

    // Variable pública de acceso a la base de datos de SQLite
    val db: DatabaseHelper
        get() = baseDatos ?: throw IllegalStateException("Llama a AppDatosCompartidos.iniciar(context) primero")

    // Objeto que almacena los datos de la cuenta activa
    var usuario = UsuarioModelo()
        private set

    // Función de inicialización al arrancar la app
    fun iniciar(context: Context) {
        if (baseDatos == null) {
            baseDatos = DatabaseHelper(context.applicationContext)
        }
        if (prefs != null) return
        val almacen = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs = almacen
        // Cargamos los datos del usuario guardados previamente
        usuario = UsuarioModelo(
            nombre = almacen.getString("nombre", "") ?: "",
            correo = almacen.getString("correo", "") ?: "",
            contrasenaHash = almacen.getString("contrasenaHash", "") ?: "",
            sesionActiva = almacen.getBoolean("sesionActiva", true)
        )
    }

    // Guarda los cambios del usuario en SharedPreferences
    private fun guardarUsuario() {
        prefs?.edit()
            ?.putString("nombre", usuario.nombre)
            ?.putString("correo", usuario.correo)
            ?.putString("contrasenaHash", usuario.contrasenaHash)
            ?.putBoolean("sesionActiva", usuario.sesionActiva)
            ?.apply()
    }

    // Devuelve la lista de categorías registradas en la base de datos
    fun obtenerCategorias(): List<CategoriaModelo> =
        db.obtenerCategorias().map { CategoriaModelo(it.nombre, it.iconoRes) }

    // Devuelve únicamente los nombres de las categorías
    fun nombresCategorias(): List<String> = obtenerCategorias().map { it.nombre }

    // Agrega una nueva categoría a la base de datos
    fun agregarCategoria(nombre: String) {
        db.insertarCategoria(Categoria(nombre, ICONO_PREDETERMINADO))
    }

    // Actualiza el nombre y correo del perfil activo
    fun actualizarPerfil(nombre: String, correo: String) {
        usuario = usuario.copy(nombre = nombre, correo = correo)
        guardarUsuario()
    }

    // Actualiza el hash de contraseña almacenado
    fun actualizarContrasena(hash: String) {
        usuario = usuario.copy(contrasenaHash = hash)
        guardarUsuario()
    }

    // Cierra la sesión activa marcándola como falsa
    fun cerrarSesion() {
        usuario = usuario.copy(sesionActiva = false)
        guardarUsuario()
    }
}