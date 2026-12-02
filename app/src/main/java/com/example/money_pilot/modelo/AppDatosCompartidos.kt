package com.example.money_pilot.modelo

import android.content.Context
import android.content.SharedPreferences
import com.example.money_pilot.R
import com.example.money_pilot.bd.DatabaseHelper
import com.example.money_pilot.modelo.entity.Categoria

object AppDatosCompartidos {

    val ICONO_PREDETERMINADO = R.drawable.ic_cp_ticket

    private const val PREFS = "moneypilot_usuario"

    private var prefs: SharedPreferences? = null
    private var baseDatos: DatabaseHelper? = null

    val db: DatabaseHelper
        get() = baseDatos ?: throw IllegalStateException("Llama a AppDatosCompartidos.iniciar(context) primero")

    var usuario = UsuarioModelo()
        private set

    fun iniciar(context: Context) {
        if (baseDatos == null) {
            baseDatos = DatabaseHelper(context.applicationContext)
        }
        if (prefs != null) return
        val almacen = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs = almacen
        usuario = UsuarioModelo(
            nombre = almacen.getString("nombre", "") ?: "",
            correo = almacen.getString("correo", "") ?: "",
            contrasenaHash = almacen.getString("contrasenaHash", "") ?: "",
            sesionActiva = almacen.getBoolean("sesionActiva", true)
        )
    }

    private fun guardarUsuario() {
        prefs?.edit()
            ?.putString("nombre", usuario.nombre)
            ?.putString("correo", usuario.correo)
            ?.putString("contrasenaHash", usuario.contrasenaHash)
            ?.putBoolean("sesionActiva", usuario.sesionActiva)
            ?.apply()
    }

    fun obtenerCategorias(): List<CategoriaModelo> =
        db.obtenerCategorias().map { CategoriaModelo(it.nombre, it.iconoRes) }

    fun nombresCategorias(): List<String> = obtenerCategorias().map { it.nombre }

    fun agregarCategoria(nombre: String) {
        db.insertarCategoria(Categoria(nombre, ICONO_PREDETERMINADO))
    }

    fun actualizarPerfil(nombre: String, correo: String) {
        usuario = usuario.copy(nombre = nombre, correo = correo)
        guardarUsuario()
    }

    fun actualizarContrasena(hash: String) {
        usuario = usuario.copy(contrasenaHash = hash)
        guardarUsuario()
    }

    fun cerrarSesion() {
        usuario = usuario.copy(sesionActiva = false)
        guardarUsuario()
    }
}