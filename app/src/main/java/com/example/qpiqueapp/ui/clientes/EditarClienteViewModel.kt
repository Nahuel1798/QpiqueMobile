package com.example.qpiqueapp.ui.clientes

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import com.example.qpiqueapp.modelo.clientes.Clientes
import com.example.qpiqueapp.request.ApiClient
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class EditarClienteViewModel(application: Application) : AndroidViewModel(application) {

    val cliente = MutableLiveData<Clientes>()
    val loading = MutableLiveData(false)
    val mensaje = MutableLiveData<String>()
    val navegarAtras = MutableLiveData<Boolean>()

    fun inicializar(c: Clientes?) {
        if (c == null) {
            mensaje.value = "Cliente no encontrado"
            navegarAtras.value = true
            return
        }
        cliente.value = c
    }

    fun guardarCambios(
        nombre: String,
        apellido: String,
        telefono: String,
        email: String
    ) {
        if (nombre.isEmpty() || apellido.isEmpty()) {
            mensaje.value = "Completa nombre y apellido"
            return
        }

        val c = cliente.value
        if (c == null) {
            mensaje.value = "Cliente no disponible"
            navegarAtras.value = true
            return
        }

        val token = ApiClient.leerToken(getApplication<Application>())
        if (token == null || token.isEmpty()) {
            mensaje.value = "Sesión no válida"
            navegarAtras.value = true
            return
        }

        c.nombre = nombre
        c.apellido = apellido
        c.telefono = telefono
        c.email = email

        loading.value = true

        ApiClient.getInmoServicio()
            .editarCliente("Bearer " + token, c.id, c)
            .enqueue(object : Callback<ResponseBody> {
                override fun onResponse(
                    call: Call<ResponseBody>,
                    response: Response<ResponseBody>
                ) {
                    loading.value = false

                    if (response.isSuccessful) {
                        mensaje.value = "Cliente actualizado"
                        navegarAtras.value = true
                    } else {
                        mensaje.value = "Error al actualizar (" + response.code() + ")"
                        Log.e("EDITAR_CLIENTE", "Código: " + response.code())
                    }
                }

                override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
                    loading.value = false
                    mensaje.value = "Error de conexión"
                }
            })
    }
}
