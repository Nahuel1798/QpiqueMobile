package com.example.qpiqueapp.ui.clientes

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import com.example.qpiqueapp.request.ApiClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class BorrarClienteViewModel(application: Application) : AndroidViewModel(application) {

    val loading = MutableLiveData(false)
    val mensaje = MutableLiveData<String>()
    val navegarAtras = MutableLiveData<Boolean>()

    fun eliminarCliente(id: Int?) {
        if (id == null || id <= 0) {
            mensaje.value = "Cliente inválido"
            navegarAtras.value = true
            return
        }

        val token = ApiClient.leerToken(getApplication<Application>())
        if (token == null || token.isEmpty()) {
            mensaje.value = "Sesión no válida"
            navegarAtras.value = true
            return
        }

        loading.value = true

        ApiClient.getInmoServicio()
            .eliminarCliente("Bearer " + token, id)
            .enqueue(object : Callback<Void> {
                override fun onResponse(call: Call<Void>, response: Response<Void>) {
                    loading.value = false

                    if (response.isSuccessful) {
                        mensaje.value = "Cliente eliminado correctamente"
                        navegarAtras.value = true
                    } else {
                        mensaje.value = "Error al eliminar cliente (" + response.code() + ")"
                    }
                }

                override fun onFailure(call: Call<Void>, t: Throwable) {
                    loading.value = false
                    mensaje.value = "Error de conexión con el servidor"
                }
            })
    }
}
