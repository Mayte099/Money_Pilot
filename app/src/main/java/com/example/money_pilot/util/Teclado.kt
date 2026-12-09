package com.example.money_pilot.util

// Importamos librerías para detectar el teclado virtual del teléfono
import android.R
import android.app.Activity
import android.view.View
import android.view.ViewGroup
import android.widget.ScrollView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

// Función de extensión que desplaza automáticamente la pantalla para que el teclado no tape los campos de texto
fun Activity.ajustarTeclado() {
    val raiz = findViewById<View>(R.id.content)
    var tecladoVisible = false

    ViewCompat.setOnApplyWindowInsetsListener(raiz) { vista, insets ->
        val teclado = insets.getInsets(WindowInsetsCompat.Type.ime())
        vista.setPadding(vista.paddingLeft, vista.paddingTop, vista.paddingRight, teclado.bottom)
        tecladoVisible = teclado.bottom > 0
        if (tecladoVisible) {
            vista.postDelayed({
                currentFocus?.let { mostrarCampo(raiz, it) }
            }, 150)
        }
        insets
    }

    raiz.viewTreeObserver.addOnGlobalFocusChangeListener { _, nuevo ->
        if (tecladoVisible && nuevo != null) {
            nuevo.postDelayed({ mostrarCampo(raiz, nuevo) }, 100)
        }
    }
}

// Busca el ScrollView contenedor dentro de la vista
private fun buscarScroll(vista: View): ScrollView? {
    if (vista is ScrollView) return vista
    if (vista is ViewGroup) {
        for (i in 0 until vista.childCount) {
            val encontrado = buscarScroll(vista.getChildAt(i))
            if (encontrado != null) return encontrado
        }
    }
    return null
}

// Mueve suavemente el ScrollView para enfocar la caja de texto que está escribiendo el usuario
private fun mostrarCampo(raiz: View, campo: View) {
    val scroll = buscarScroll(raiz) ?: return
    val contenido = scroll.getChildAt(0) ?: return

    var arriba = 0
    var actual: View = campo
    while (actual !== contenido) {
        arriba += actual.top
        actual = actual.parent as? View ?: return
    }
    val abajo = arriba + campo.height
    val margen = (12 * scroll.resources.displayMetrics.density).toInt()

    val visibleArriba = scroll.scrollY
    val visibleAbajo = scroll.scrollY + scroll.height

    if (abajo + margen > visibleAbajo) {
        scroll.smoothScrollTo(0, abajo + margen - scroll.height)
    } else if (arriba - margen < visibleArriba) {
        scroll.smoothScrollTo(0, (arriba - margen).coerceAtLeast(0))
    }
}