package com.example.qpiqueapp.ui.common

import android.util.Patterns
import android.widget.EditText
import com.example.qpiqueapp.R
import com.google.android.material.textfield.TextInputLayout

/**
 * Valida los campos de un formulario, muestra los errores en el TextInputLayout
 * correspondiente y enfoca el primer campo inválido.
 */
class FormValidator {

    private val campos = LinkedHashMap<TextInputLayout, EditText>()
    private val errores = LinkedHashMap<TextInputLayout, String?>()

    private fun registrar(layout: TextInputLayout, campo: EditText, error: String?) {
        campos[layout] = campo
        // Varias reglas pueden aplicar al mismo campo: un error concreto no debe ser
        // borrado por una regla posterior que pasa. Cada validación usa un validator nuevo.
        if (error != null || !errores.containsKey(layout)) {
            errores[layout] = error
        }
    }

    fun requerido(layout: TextInputLayout, campo: EditText, valor: String, etiqueta: String): FormValidator {
        val error = if (valor.isBlank()) {
            layout.resources.getString(R.string.error_campo_requerido, etiqueta)
        } else {
            null
        }
        registrar(layout, campo, error)
        return this
    }

    fun email(layout: TextInputLayout, campo: EditText, valor: String): FormValidator {
        val error = if (valor.isNotBlank() && !Patterns.EMAIL_ADDRESS.matcher(valor).matches()) {
            layout.resources.getString(R.string.error_email_invalido)
        } else {
            null
        }
        registrar(layout, campo, error)
        return this
    }

    fun telefono(layout: TextInputLayout, campo: EditText, valor: String): FormValidator {
        val error = if (valor.isNotBlank() && !valor.matches(Regex("[+()\\-\\s\\d]{7,}"))) {
            layout.resources.getString(R.string.error_telefono_invalido)
        } else {
            null
        }
        registrar(layout, campo, error)
        return this
    }

    fun numero(
        layout: TextInputLayout,
        campo: EditText,
        valor: String,
        etiqueta: String,
        decimales: Boolean = false
    ): FormValidator {
        val numero = if (decimales) valor.toDoubleOrNull() else valor.toIntOrNull()?.toDouble()
        val error = when {
            valor.isBlank() -> layout.resources.getString(R.string.error_campo_requerido, etiqueta)
            numero == null -> layout.resources.getString(R.string.error_numero_invalido)
            numero < 0 -> layout.resources.getString(R.string.error_valor_negativo)
            else -> null
        }
        registrar(layout, campo, error)
        return this
    }

    /** Aplica los errores y devuelve true cuando el formulario es válido. */
    fun validar(): Boolean {
        errores.forEach { (layout, error) -> layout.error = error }
        val primerError = campos.entries.firstOrNull { errores[it.key] != null }
        primerError?.value?.requestFocus()
        return primerError == null
    }

    /** Limpia los errores mostrados (útil al volver a abrir la pantalla). */
    fun limpiar() {
        campos.keys.forEach { it.error = null }
    }
}
