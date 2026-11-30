package com.example.qpiqueapp.ui.login

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.qpiqueapp.R
import com.example.qpiqueapp.modelo.registro.RegisterRequest
import com.example.qpiqueapp.request.ApiClient
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

private const val TAG = "REGISTRO_VM"

class RegistroViewModel(application: Application) : AndroidViewModel(application) {

    private val _mensaje = MutableLiveData<String>()
    val mensaje: LiveData<String> get() = _mensaje

    private val _registroOk = MutableLiveData<Boolean>()
    val registroOk: LiveData<Boolean> get() = _registroOk

    private val _cargando = MutableLiveData(false)
    val cargando: LiveData<Boolean> get() = _cargando

    fun Registro(email: String, password: String, nombre: String, apellido: String) {
        if (_cargando.value == true) return
        if (email.isBlank() || password.isBlank() ||
            nombre.isBlank() || apellido.isBlank()
        ) {
            _mensaje.value = getApplication<Application>().getString(R.string.error_campos_obligatorios)
            return
        }

        val registerRequest = RegisterRequest(email, password, nombre, apellido)

        _cargando.value = true

        ApiClient.getInmoServicio()
            .crearRegistro(registerRequest)
            .enqueue(object : Callback<ResponseBody> {

                override fun onResponse(
                    call: Call<ResponseBody>,
                    response: Response<ResponseBody>
                ) {
                    _cargando.value = false

                    Log.d(TAG, "HTTP CODE: ${response.code()}")

                    if (response.isSuccessful) {
                        Log.d(TAG, "Registro exitoso")
                        _mensaje.value = getApplication<Application>().getString(R.string.registro_exitoso)
                        _registroOk.value = true
                    } else {
                        try {
                            val error = response.errorBody()?.string()
                            Log.e(TAG, "Error backend: $error")
                            _mensaje.value = getApplication<Application>().getString(R.string.error_registro)
                        } catch (e: Exception) {
                            Log.e(TAG, "Error leyendo errorBody", e)
                            _mensaje.value = getApplication<Application>().getString(R.string.error_registro)
                        }
                    }
                }

                override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
                    _cargando.value = false
                    _mensaje.value = getApplication<Application>().getString(R.string.error_conexion)
                }
            })
    }
}
