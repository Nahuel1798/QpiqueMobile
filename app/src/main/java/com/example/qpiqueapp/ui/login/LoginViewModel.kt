package com.example.qpiqueapp.ui.login

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.qpiqueapp.R
import com.example.qpiqueapp.modelo.login.LoginRequest
import com.example.qpiqueapp.modelo.login.LoginResponse
import com.example.qpiqueapp.request.ApiClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class LoginViewModel(application: Application) : AndroidViewModel(application) {

    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> get() = _loading

    private val _mensaje = MutableLiveData<String>()
    val mensaje: LiveData<String> get() = _mensaje

    private val _navegarMain = MutableLiveData<Boolean>()
    val navegarMain: LiveData<Boolean> get() = _navegarMain

    fun loguear(usuario: String?, clave: String?) {
        if (usuario == null || usuario.trim().isEmpty() ||
            clave == null || clave.trim().isEmpty()
        ) {
            _mensaje.value = getApplication<Application>().getString(R.string.error_campos_obligatorios)
            return
        }

        _loading.value = true

        val request = LoginRequest(usuario, clave)

        ApiClient.getInmoServicio()
            .login(request)
            .enqueue(object : Callback<LoginResponse> {

                override fun onResponse(
                    call: Call<LoginResponse>,
                    response: Response<LoginResponse>
                ) {
                    _loading.value = false

                    if (!response.isSuccessful) {
                        val error = try {
                            response.errorBody()?.string()?.take(300)
                        } catch (e: Exception) {
                            null
                        }
                        Log.e("LoginVM", "HTTP ${response.code()}: $error")
                        _mensaje.value = getApplication<Application>().getString(R.string.error_login)
                        return
                    }

                    val login = response.body()
                    if (login == null || login.token.isNullOrBlank()) {
                        Log.e("LoginVM", "Respuesta sin token: $login")
                        _mensaje.value = getApplication<Application>().getString(R.string.error_token)
                        return
                    }

                    val rol = login.user?.roles.orEmpty()
                    ApiClient.guardarSesion(
                        getApplication<Application>(),
                        login.token,
                        rol
                    )

                    Log.d("LoginVM", "Servidor: ${ApiClient.baseUrl}")
                    Log.d("LoginVM", "Token recibido correctamente")
                    Log.d("LoginVM", "Rol: $rol")

                    _mensaje.value = getApplication<Application>().getString(R.string.bienvenido)
                    _navegarMain.value = true
                }

                override fun onFailure(call: Call<LoginResponse>, t: Throwable) {
                    _loading.value = false
                    Log.e("LoginVM", "No se pudo conectar a ${ApiClient.baseUrl}", t)
                    _mensaje.value = getApplication<Application>().getString(
                        R.string.error_conexion_servidor, ApiClient.baseUrl
                    )
                }
            })
    }
}
