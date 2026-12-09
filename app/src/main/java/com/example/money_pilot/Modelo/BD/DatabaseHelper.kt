package com.example.money_pilot.bd

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.money_pilot.R
import com.example.money_pilot.modelo.entity.Categoria
import com.example.money_pilot.modelo.entity.Gasto
import com.example.money_pilot.modelo.entity.Ingreso
import com.example.money_pilot.modelo.entity.Meta
import com.example.money_pilot.modelo.entity.Usuario

// Helper de SQLiteOpenHelper para crear, actualizar y consultar las tablas de la base de datos local del celular
class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context.applicationContext, NOMBRE_BD, null, VERSION_BD) {

    companion object {
        // Nombre del archivo de base de datos SQLite guardado localmente en el dispositivo
        private const val NOMBRE_BD = "moneypilot.db"
        // Versión interna de la estructura de la base de datos
        private const val VERSION_BD = 4

        // Tabla usuarios
        private const val TABLA_USUARIOS = "usuarios"
        private const val COL_USR_ID = "id"
        private const val COL_USR_NOMBRE = "nombre"
        private const val COL_USR_CORREO = "correo"
        private const val COL_USR_CONTRASENA = "contrasena"
        private const val COL_USR_HASH = "contrasena_hash"
        private const val COL_USR_TRABAJA = "trabaja"
        private const val COL_USR_INGRESO_INICIAL = "ingreso_inicial"
        private const val COL_USR_SESION_ACTIVA = "sesion_activa"

        // Tabla ingresos
        private const val TABLA_INGRESOS = "ingresos"
        private const val COL_ING_ID = "id"
        private const val COL_ING_CORREO_USR = "correo_usuario"
        private const val COL_ING_MONTO = "monto"
        private const val COL_ING_CATEGORIA = "categoria"
        private const val COL_ING_FECHA = "fecha"
        private const val COL_ING_METODO = "metodo"
        private const val COL_ING_DESCRIPCION = "descripcion"

        // Tabla gastos
        private const val TABLA_GASTOS = "gastos"
        private const val COL_GAS_ID = "id"
        private const val COL_GAS_CORREO_USR = "correo_usuario"
        private const val COL_GAS_MONTO = "monto"
        private const val COL_GAS_FECHA = "fecha"
        private const val COL_GAS_CATEGORIA = "categoria"
        private const val COL_GAS_METODO = "metodo"
        private const val COL_GAS_DESCRIPCION = "descripcion"

        // Tabla categorias
        private const val TABLA_CATEGORIAS = "categorias"
        private const val COL_CAT_ID = "id"
        private const val COL_CAT_CORREO_USR = "correo_usuario"
        private const val COL_CAT_NOMBRE = "nombre"
        private const val COL_CAT_ICONO_RES = "icono_res"

        // Tabla metas
        private const val TABLA_METAS = "metas"
        private const val COL_MET_ID = "id"
        private const val COL_MET_CORREO_USR = "correo_usuario"
        private const val COL_MET_NOMBRE = "nombre"
        private const val COL_MET_OBJETIVO = "monto_objetivo"
        private const val COL_MET_ACTUAL = "monto_actual"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val crearUsuarios = """
            CREATE TABLE $TABLA_USUARIOS (
                $COL_USR_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_USR_NOMBRE TEXT NOT NULL,
                $COL_USR_CORREO TEXT NOT NULL UNIQUE,
                $COL_USR_CONTRASENA TEXT DEFAULT '',
                $COL_USR_HASH TEXT DEFAULT '',
                $COL_USR_TRABAJA INTEGER DEFAULT 0,
                $COL_USR_INGRESO_INICIAL REAL DEFAULT 0.0,
                $COL_USR_SESION_ACTIVA INTEGER DEFAULT 1
            )
        """.trimIndent()

        val crearIngresos = """
            CREATE TABLE $TABLA_INGRESOS (
                $COL_ING_ID TEXT PRIMARY KEY,
                $COL_ING_CORREO_USR TEXT DEFAULT '',
                $COL_ING_MONTO REAL NOT NULL,
                $COL_ING_CATEGORIA TEXT NOT NULL,
                $COL_ING_FECHA TEXT NOT NULL,
                $COL_ING_METODO TEXT NOT NULL,
                $COL_ING_DESCRIPCION TEXT DEFAULT ''
            )
        """.trimIndent()

        val crearGastos = """
            CREATE TABLE $TABLA_GASTOS (
                $COL_GAS_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_GAS_CORREO_USR TEXT DEFAULT '',
                $COL_GAS_MONTO REAL NOT NULL,
                $COL_GAS_FECHA TEXT NOT NULL,
                $COL_GAS_CATEGORIA TEXT NOT NULL,
                $COL_GAS_METODO TEXT NOT NULL,
                $COL_GAS_DESCRIPCION TEXT NOT NULL
            )
        """.trimIndent()

        val crearCategorias = """
            CREATE TABLE $TABLA_CATEGORIAS (
                $COL_CAT_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_CAT_CORREO_USR TEXT NOT NULL DEFAULT '',
                $COL_CAT_NOMBRE TEXT NOT NULL,
                $COL_CAT_ICONO_RES INTEGER NOT NULL,
                UNIQUE($COL_CAT_NOMBRE, $COL_CAT_CORREO_USR)
            )
        """.trimIndent()

        val crearMetas = """
            CREATE TABLE $TABLA_METAS (
                $COL_MET_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_MET_CORREO_USR TEXT NOT NULL DEFAULT '',
                $COL_MET_NOMBRE TEXT NOT NULL,
                $COL_MET_OBJETIVO REAL NOT NULL,
                $COL_MET_ACTUAL REAL DEFAULT 0.0,
                UNIQUE($COL_MET_NOMBRE, $COL_MET_CORREO_USR)
            )
        """.trimIndent()

        db.execSQL(crearUsuarios)
        db.execSQL(crearIngresos)
        db.execSQL(crearGastos)
        db.execSQL(crearCategorias)
        db.execSQL(crearMetas)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLA_INGRESOS")
        db.execSQL("DROP TABLE IF EXISTS $TABLA_GASTOS")
        db.execSQL("DROP TABLE IF EXISTS $TABLA_CATEGORIAS")
        db.execSQL("DROP TABLE IF EXISTS $TABLA_METAS")
        db.execSQL("DROP TABLE IF EXISTS $TABLA_USUARIOS")
        onCreate(db)
    }

    private fun insertarCategoriasInicialesParaUsuario(db: SQLiteDatabase, correoUsuario: String) {
        val correoNormalizado = correoUsuario.lowercase().trim()
        val iniciales = listOf(
            Categoria("Comida", R.drawable.ic_cp_comida),
            Categoria("Hogar", R.drawable.ic_cp_hogar),
            Categoria("Transporte", R.drawable.ic_cp_transporte),
            Categoria("Salud", R.drawable.ic_cp_salud),
            Categoria("Ocio", R.drawable.ic_cp_ocio),
            Categoria("Eventos", R.drawable.ic_cp_ticket)
        )
        iniciales.forEach { cat ->
            val values = ContentValues().apply {
                put(COL_CAT_CORREO_USR, correoNormalizado)
                put(COL_CAT_NOMBRE, cat.nombre)
                put(COL_CAT_ICONO_RES, cat.iconoRes)
            }
            db.insertWithOnConflict(TABLA_CATEGORIAS, null, values, SQLiteDatabase.CONFLICT_IGNORE)
        }
    }

    // ---------------- USUARIOS ----------------

    fun insertarUsuario(usuario: Usuario): Long {
        val db = writableDatabase
        val correoNormalizado = usuario.correo.lowercase().trim()
        val values = ContentValues().apply {
            put(COL_USR_NOMBRE, usuario.nombre.trim())
            put(COL_USR_CORREO, correoNormalizado)
            put(COL_USR_CONTRASENA, usuario.contrasena)
            put(COL_USR_HASH, usuario.contrasenaHash)
            put(COL_USR_TRABAJA, if (usuario.trabaja) 1 else 0)
            put(COL_USR_INGRESO_INICIAL, usuario.ingresoInicial)
            put(COL_USR_SESION_ACTIVA, if (usuario.sesionActiva) 1 else 0)
        }
        val resultado = db.insertWithOnConflict(TABLA_USUARIOS, null, values, SQLiteDatabase.CONFLICT_IGNORE)
        if (resultado != -1L) {
            insertarCategoriasInicialesParaUsuario(db, correoNormalizado)
        }
        return resultado
    }

    fun obtenerUsuarioPorCorreo(correo: String): Usuario? {
        val db = readableDatabase
        val cursor = db.query(
            TABLA_USUARIOS,
            null,
            "$COL_USR_CORREO = ?",
            arrayOf(correo.lowercase().trim()),
            null,
            null,
            null
        )
        cursor.use {
            if (!it.moveToFirst()) return null
            return Usuario(
                id = it.getInt(it.getColumnIndexOrThrow(COL_USR_ID)),
                nombre = it.getString(it.getColumnIndexOrThrow(COL_USR_NOMBRE)),
                correo = it.getString(it.getColumnIndexOrThrow(COL_USR_CORREO)),
                contrasena = it.getString(it.getColumnIndexOrThrow(COL_USR_CONTRASENA)),
                contrasenaHash = it.getString(it.getColumnIndexOrThrow(COL_USR_HASH)),
                trabaja = it.getInt(it.getColumnIndexOrThrow(COL_USR_TRABAJA)) == 1,
                ingresoInicial = it.getDouble(it.getColumnIndexOrThrow(COL_USR_INGRESO_INICIAL)),
                sesionActiva = it.getInt(it.getColumnIndexOrThrow(COL_USR_SESION_ACTIVA)) == 1
            )
        }
    }

    fun actualizarPerfilUsuario(correo: String, nuevoNombre: String, nuevoCorreo: String): Int {
        val db = writableDatabase
        val correoActual = correo.lowercase().trim()
        val correoNuevo = nuevoCorreo.lowercase().trim()
        var filas = 0
        db.beginTransaction()
        try {
            val values = ContentValues().apply {
                put(COL_USR_NOMBRE, nuevoNombre.trim())
                put(COL_USR_CORREO, correoNuevo)
            }
            filas = db.update(
                TABLA_USUARIOS,
                values,
                "$COL_USR_CORREO = ?",
                arrayOf(correoActual)
            )
            if (filas > 0 && correoActual != correoNuevo) {
                val valoresIngresos = ContentValues().apply {
                    put(COL_ING_CORREO_USR, correoNuevo)
                }
                db.update(
                    TABLA_INGRESOS,
                    valoresIngresos,
                    "$COL_ING_CORREO_USR = ?",
                    arrayOf(correoActual)
                )
                val valoresGastos = ContentValues().apply {
                    put(COL_GAS_CORREO_USR, correoNuevo)
                }
                db.update(
                    TABLA_GASTOS,
                    valoresGastos,
                    "$COL_GAS_CORREO_USR = ?",
                    arrayOf(correoActual)
                )
                val valoresCategorias = ContentValues().apply {
                    put(COL_CAT_CORREO_USR, correoNuevo)
                }
                db.update(
                    TABLA_CATEGORIAS,
                    valoresCategorias,
                    "$COL_CAT_CORREO_USR = ?",
                    arrayOf(correoActual)
                )
                val valoresMetas = ContentValues().apply {
                    put(COL_MET_CORREO_USR, correoNuevo)
                }
                db.update(
                    TABLA_METAS,
                    valoresMetas,
                    "$COL_MET_CORREO_USR = ?",
                    arrayOf(correoActual)
                )
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
        return filas
    }

    fun actualizarContrasenaHash(correo: String, nuevoHash: String): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_USR_HASH, nuevoHash)
            put(COL_USR_CONTRASENA, "")
        }
        return db.update(
            TABLA_USUARIOS,
            values,
            "$COL_USR_CORREO = ?",
            arrayOf(correo.lowercase().trim())
        )
    }

    fun actualizarSesion(correo: String, activa: Boolean): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_USR_SESION_ACTIVA, if (activa) 1 else 0)
        }
        return db.update(
            TABLA_USUARIOS,
            values,
            "$COL_USR_CORREO = ?",
            arrayOf(correo.lowercase().trim())
        )
    }

    fun cerrarTodasLasSesiones(): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_USR_SESION_ACTIVA, 0)
        }
        return db.update(TABLA_USUARIOS, values, null, null)
    }

    fun obtenerUsuarioConSesionActiva(): Usuario? {
        val db = readableDatabase
        val cursor = db.query(
            TABLA_USUARIOS,
            null,
            "$COL_USR_SESION_ACTIVA = ?",
            arrayOf("1"),
            null,
            null,
            "$COL_USR_ID DESC",
            "1"
        )
        cursor.use {
            if (!it.moveToFirst()) return null
            return Usuario(
                id = it.getInt(it.getColumnIndexOrThrow(COL_USR_ID)),
                nombre = it.getString(it.getColumnIndexOrThrow(COL_USR_NOMBRE)),
                correo = it.getString(it.getColumnIndexOrThrow(COL_USR_CORREO)),
                contrasena = it.getString(it.getColumnIndexOrThrow(COL_USR_CONTRASENA)),
                contrasenaHash = it.getString(it.getColumnIndexOrThrow(COL_USR_HASH)),
                trabaja = it.getInt(it.getColumnIndexOrThrow(COL_USR_TRABAJA)) == 1,
                ingresoInicial = it.getDouble(it.getColumnIndexOrThrow(COL_USR_INGRESO_INICIAL)),
                sesionActiva = it.getInt(it.getColumnIndexOrThrow(COL_USR_SESION_ACTIVA)) == 1
            )
        }
    }

    fun obtenerTodosLosUsuarios(): List<Usuario> {
        val lista = mutableListOf<Usuario>()
        val db = readableDatabase
        val cursor = db.query(TABLA_USUARIOS, null, null, null, null, null, "$COL_USR_ID ASC")
        cursor.use {
            while (it.moveToNext()) {
                lista.add(
                    Usuario(
                        id = it.getInt(it.getColumnIndexOrThrow(COL_USR_ID)),
                        nombre = it.getString(it.getColumnIndexOrThrow(COL_USR_NOMBRE)),
                        correo = it.getString(it.getColumnIndexOrThrow(COL_USR_CORREO)),
                        contrasena = it.getString(it.getColumnIndexOrThrow(COL_USR_CONTRASENA)),
                        contrasenaHash = it.getString(it.getColumnIndexOrThrow(COL_USR_HASH)),
                        trabaja = it.getInt(it.getColumnIndexOrThrow(COL_USR_TRABAJA)) == 1,
                        ingresoInicial = it.getDouble(it.getColumnIndexOrThrow(COL_USR_INGRESO_INICIAL)),
                        sesionActiva = it.getInt(it.getColumnIndexOrThrow(COL_USR_SESION_ACTIVA)) == 1
                    )
                )
            }
        }
        return lista
    }

    // ---------------- INGRESOS ----------------

    fun insertarIngreso(ingreso: Ingreso): Long {
        val db = writableDatabase
        val idFinal = if (ingreso.id.isBlank()) System.currentTimeMillis().toString() else ingreso.id
        val values = ContentValues().apply {
            put(COL_ING_ID, idFinal)
            put(COL_ING_CORREO_USR, ingreso.correoUsuario.lowercase().trim())
            put(COL_ING_MONTO, ingreso.monto)
            put(COL_ING_CATEGORIA, ingreso.categoria.trim())
            put(COL_ING_FECHA, ingreso.fecha.trim())
            put(COL_ING_METODO, ingreso.metodo.trim())
            put(COL_ING_DESCRIPCION, ingreso.descripcion.trim())
        }
        return db.insertWithOnConflict(TABLA_INGRESOS, null, values, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun obtenerIngresosPorUsuario(correoUsuario: String): List<Ingreso> {
        val lista = mutableListOf<Ingreso>()
        val db = readableDatabase
        val cursor = db.query(
            TABLA_INGRESOS,
            null,
            "$COL_ING_CORREO_USR = ?",
            arrayOf(correoUsuario.lowercase().trim()),
            null,
            null,
            null
        )
        cursor.use {
            while (it.moveToNext()) {
                lista.add(
                    Ingreso(
                        id = it.getString(it.getColumnIndexOrThrow(COL_ING_ID)),
                        correoUsuario = it.getString(it.getColumnIndexOrThrow(COL_ING_CORREO_USR)),
                        monto = it.getDouble(it.getColumnIndexOrThrow(COL_ING_MONTO)),
                        categoria = it.getString(it.getColumnIndexOrThrow(COL_ING_CATEGORIA)),
                        fecha = it.getString(it.getColumnIndexOrThrow(COL_ING_FECHA)),
                        metodo = it.getString(it.getColumnIndexOrThrow(COL_ING_METODO)),
                        descripcion = it.getString(it.getColumnIndexOrThrow(COL_ING_DESCRIPCION))
                    )
                )
            }
        }
        return lista
    }

    fun obtenerTotalIngresos(correoUsuario: String): Double {
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT COALESCE(SUM($COL_ING_MONTO), 0) FROM $TABLA_INGRESOS WHERE $COL_ING_CORREO_USR = ?",
            arrayOf(correoUsuario.lowercase().trim())
        )
        cursor.use {
            return if (it.moveToFirst()) it.getDouble(0) else 0.0
        }
    }

    // ---------------- GASTOS ----------------

    fun insertarGasto(gasto: Gasto, correoUsuario: String = ""): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_GAS_CORREO_USR, correoUsuario.lowercase().trim())
            put(COL_GAS_MONTO, gasto.monto)
            put(COL_GAS_FECHA, gasto.fecha.trim())
            put(COL_GAS_CATEGORIA, gasto.categoria.trim())
            put(COL_GAS_METODO, gasto.metodo.trim())
            put(COL_GAS_DESCRIPCION, gasto.descripcion.trim())
        }
        return db.insert(TABLA_GASTOS, null, values)
    }

    fun obtenerGastosPorUsuario(correoUsuario: String): List<Gasto> {
        val lista = mutableListOf<Gasto>()
        val db = readableDatabase
        val cursor = db.query(
            TABLA_GASTOS,
            null,
            "$COL_GAS_CORREO_USR = ?",
            arrayOf(correoUsuario.lowercase().trim()),
            null,
            null,
            "$COL_GAS_ID DESC"
        )
        cursor.use {
            while (it.moveToNext()) {
                lista.add(
                    Gasto(
                        id = it.getInt(it.getColumnIndexOrThrow(COL_GAS_ID)),
                        monto = it.getDouble(it.getColumnIndexOrThrow(COL_GAS_MONTO)),
                        fecha = it.getString(it.getColumnIndexOrThrow(COL_GAS_FECHA)),
                        categoria = it.getString(it.getColumnIndexOrThrow(COL_GAS_CATEGORIA)),
                        metodo = it.getString(it.getColumnIndexOrThrow(COL_GAS_METODO)),
                        descripcion = it.getString(it.getColumnIndexOrThrow(COL_GAS_DESCRIPCION))
                    )
                )
            }
        }
        return lista
    }

    fun obtenerGastos(): List<Gasto> {
        val usuarioActivo = obtenerUsuarioConSesionActiva()
        if (usuarioActivo != null) {
            return obtenerGastosPorUsuario(usuarioActivo.correo)
        }
        val lista = mutableListOf<Gasto>()
        val db = readableDatabase
        val cursor = db.query(
            TABLA_GASTOS,
            null,
            null,
            null,
            null,
            null,
            "$COL_GAS_ID DESC"
        )
        cursor.use {
            while (it.moveToNext()) {
                lista.add(
                    Gasto(
                        id = it.getInt(it.getColumnIndexOrThrow(COL_GAS_ID)),
                        monto = it.getDouble(it.getColumnIndexOrThrow(COL_GAS_MONTO)),
                        fecha = it.getString(it.getColumnIndexOrThrow(COL_GAS_FECHA)),
                        categoria = it.getString(it.getColumnIndexOrThrow(COL_GAS_CATEGORIA)),
                        metodo = it.getString(it.getColumnIndexOrThrow(COL_GAS_METODO)),
                        descripcion = it.getString(it.getColumnIndexOrThrow(COL_GAS_DESCRIPCION))
                    )
                )
            }
        }
        return lista
    }

    // ---------------- CATEGORIAS ----------------

    fun insertarCategoria(categoria: Categoria, correoUsuario: String = ""): Long {
        val db = writableDatabase
        val correoFinal = correoUsuario.lowercase().trim().ifBlank {
            obtenerUsuarioConSesionActiva()?.correo?.lowercase()?.trim().orEmpty()
        }
        val values = ContentValues().apply {
            put(COL_CAT_CORREO_USR, correoFinal)
            put(COL_CAT_NOMBRE, categoria.nombre.trim())
            put(COL_CAT_ICONO_RES, categoria.iconoRes)
        }
        return db.insertWithOnConflict(TABLA_CATEGORIAS, null, values, SQLiteDatabase.CONFLICT_IGNORE)
    }

    fun obtenerCategoriasPorUsuario(correoUsuario: String): List<Categoria> {
        val correoNormalizado = correoUsuario.lowercase().trim()
        val lista = mutableListOf<Categoria>()
        val db = readableDatabase
        val cursor = db.query(
            TABLA_CATEGORIAS,
            null,
            "$COL_CAT_CORREO_USR = ?",
            arrayOf(correoNormalizado),
            null,
            null,
            "$COL_CAT_ID ASC"
        )
        cursor.use {
            while (it.moveToNext()) {
                lista.add(
                    Categoria(
                        nombre = it.getString(it.getColumnIndexOrThrow(COL_CAT_NOMBRE)),
                        iconoRes = it.getInt(it.getColumnIndexOrThrow(COL_CAT_ICONO_RES))
                    )
                )
            }
        }
        if (lista.isEmpty() && correoNormalizado.isNotBlank()) {
            insertarCategoriasInicialesParaUsuario(db, correoNormalizado)
            return obtenerCategoriasPorUsuario(correoNormalizado)
        }
        return lista
    }

    fun obtenerCategorias(): List<Categoria> {
        val usuarioActivo = obtenerUsuarioConSesionActiva()
        if (usuarioActivo != null) {
            return obtenerCategoriasPorUsuario(usuarioActivo.correo)
        }
        val lista = mutableListOf<Categoria>()
        val db = readableDatabase
        val cursor = db.query(
            TABLA_CATEGORIAS,
            null,
            null,
            null,
            null,
            null,
            "$COL_CAT_ID ASC"
        )
        cursor.use {
            while (it.moveToNext()) {
                lista.add(
                    Categoria(
                        nombre = it.getString(it.getColumnIndexOrThrow(COL_CAT_NOMBRE)),
                        iconoRes = it.getInt(it.getColumnIndexOrThrow(COL_CAT_ICONO_RES))
                    )
                )
            }
        }
        return lista
    }

    // ---------------- METAS ----------------

    fun insertarMeta(meta: Meta, correoUsuario: String = ""): Long {
        val db = writableDatabase
        val correoFinal = correoUsuario.lowercase().trim().ifBlank {
            obtenerUsuarioConSesionActiva()?.correo?.lowercase()?.trim().orEmpty()
        }
        val values = ContentValues().apply {
            put(COL_MET_CORREO_USR, correoFinal)
            put(COL_MET_NOMBRE, meta.nombre.trim())
            put(COL_MET_OBJETIVO, meta.montoObjetivo)
            put(COL_MET_ACTUAL, meta.montoActual)
        }
        return db.insertWithOnConflict(TABLA_METAS, null, values, SQLiteDatabase.CONFLICT_IGNORE)
    }

    fun actualizarMeta(meta: Meta): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_MET_NOMBRE, meta.nombre.trim())
            put(COL_MET_OBJETIVO, meta.montoObjetivo)
            put(COL_MET_ACTUAL, meta.montoActual)
        }
        return db.update(
            TABLA_METAS,
            values,
            "$COL_MET_ID = ?",
            arrayOf(meta.id.toString())
        )
    }

    fun obtenerMetasPorUsuario(correoUsuario: String): List<Meta> {
        val lista = mutableListOf<Meta>()
        val db = readableDatabase
        val cursor = db.query(
            TABLA_METAS,
            null,
            "$COL_MET_CORREO_USR = ?",
            arrayOf(correoUsuario.lowercase().trim()),
            null,
            null,
            "$COL_MET_ID ASC"
        )
        cursor.use {
            while (it.moveToNext()) {
                lista.add(
                    Meta(
                        id = it.getInt(it.getColumnIndexOrThrow(COL_MET_ID)),
                        nombre = it.getString(it.getColumnIndexOrThrow(COL_MET_NOMBRE)),
                        montoObjetivo = it.getDouble(it.getColumnIndexOrThrow(COL_MET_OBJETIVO)),
                        montoActual = it.getDouble(it.getColumnIndexOrThrow(COL_MET_ACTUAL))
                    )
                )
            }
        }
        return lista
    }

    fun obtenerMetas(): List<Meta> {
        val usuarioActivo = obtenerUsuarioConSesionActiva()
        if (usuarioActivo != null) {
            return obtenerMetasPorUsuario(usuarioActivo.correo)
        }
        val lista = mutableListOf<Meta>()
        val db = readableDatabase
        val cursor = db.query(
            TABLA_METAS,
            null,
            null,
            null,
            null,
            null,
            "$COL_MET_ID ASC"
        )
        cursor.use {
            while (it.moveToNext()) {
                lista.add(
                    Meta(
                        id = it.getInt(it.getColumnIndexOrThrow(COL_MET_ID)),
                        nombre = it.getString(it.getColumnIndexOrThrow(COL_MET_NOMBRE)),
                        montoObjetivo = it.getDouble(it.getColumnIndexOrThrow(COL_MET_OBJETIVO)),
                        montoActual = it.getDouble(it.getColumnIndexOrThrow(COL_MET_ACTUAL))
                    )
                )
            }
        }
        return lista
    }
}