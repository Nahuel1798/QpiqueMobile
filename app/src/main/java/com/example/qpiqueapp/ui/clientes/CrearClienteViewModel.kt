package com.example.qpiqueapp.ui.clientes

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import com.example.qpiqueapp.modelo.clientes.Clientes
import com.example.qpiqueapp.modelo.clientes.ClientesCrearRequest
import com.example.qpiqueapp.request.ApiClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class CrearClienteViewModel(application: Application) : AndroidViewModel(application) {

    val mensaje = MutableLiveData<String>()
    val navegarAtras = MutableLiveData<Boolean>()
    val loading = MutableLiveData(false)

    fun guardarCliente(nombre: String?, apellido: String?, telefono: String?, email: String?) {
        if (nombre == null || nombre.trim().isEmpty()) {
            mensaje.value = "Ingrese un nombre"
            return
        }
        if (apellido == null || apellido.trim().isEmpty()) {
            mensaje.value = "Ingrese un apellido"
            return
        }

        val token = ApiClient.leerToken(getApplication<Application>())
        if (token == null || token.isEmpty()) {
            mensaje.value = "No hay sesión activa"
            return
        }

        loading.value = true

        val request = ClientesCrearRequest(nombre, apellido, telefono, email)

        ApiClient.getInmoServicio()
            .crearCliente("Bearer " + token, request)
            .enqueue(object : Callback<Clientes> {
                override fun onResponse(call: Call<Clientes>, response: Response<Clientes>) {
                    loading.value = false

                    if (response.isSuccessful && response.body() != null) {
                        mensaje.value = "Cliente creado: " + response.body()!!.nombre
                        navegarAtras.value = true
                    } else {
                        mensaje.value = "Error al crear cliente (" + response.code() + ")"
                    }
                }

                override fun onFailure(call: Call<Clientes>, t: Throwable) {
                    loading.value = false
                    mensaje.value = "Error de conexión"
                }
            })
    }
}
