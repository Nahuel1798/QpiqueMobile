package com.example.qpiqueapp.ui.productos

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import com.example.qpiqueapp.R
import com.example.qpiqueapp.modelo.productos.Productos

class CarritoViewModel(application: Application) : AndroidViewModel(application) {

    val carrito = MutableLiveData<List<Productos>>(emptyList())
    val total = MutableLiveData(0.0)
    val mensaje = MutableLiveData<String?>()

    // Agregar producto
    fun agregarProducto(producto: Productos) {
        val lista = carrito.value.orEmpty().toMutableList()

        for (p in lista) {
            if (p.id == producto.id) {
                if (p.cantidad < p.stock) {
                    p.cantidad = p.cantidad + 1
                    actualizar(lista)
                } else {
                    mensaje.value = getApplication<Application>()
                        .getString(R.string.error_sin_stock)
                }
                return
            }
        }

        producto.cantidad = 1
        lista.add(producto)
        actualizar(lista)
    }

    // Quitar producto
    fun quitarProducto(producto: Productos) {
        val lista = carrito.value.orEmpty().toMutableList()
        lista.removeAll { it.id == producto.id }
        actualizar(lista)
    }

    // Actualizar cantidad (desde Adapter)
    fun actualizarCantidad() {
        // Reemitimos la lista para que los badges del carrito se actualicen al cambiar unidades.
        carrito.value = carrito.value?.toList()
        calcularTotal()
    }

    // Limpiar carrito
    fun limpiarCarrito() {
        carrito.value = emptyList()
        total.value = 0.0
    }

    // Unidades totales (no productos distintos)
    fun getCantidadItems(): Int = carrito.value.orEmpty().sumOf { it.cantidad }

    // Consumir mensaje
    fun mensajeConsumido() {
        mensaje.value = null
    }

    // Helpers
    private fun actualizar(lista: MutableList<Productos>) {
        lista.sortWith { a, b ->
            String.CASE_INSENSITIVE_ORDER.compare(a.nombre.orEmpty(), b.nombre.orEmpty())
        }
        carrito.value = lista
        calcularTotal()
    }

    private fun calcularTotal() {
        var suma = 0.0
        for (p in carrito.value.orEmpty()) {
            suma += p.precio * p.cantidad
        }
        total.value = suma
    }
}
