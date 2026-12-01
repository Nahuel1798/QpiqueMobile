package com.example.qpiqueapp.ui.perfil

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import com.example.qpiqueapp.R
import com.example.qpiqueapp.modelo.perfil.PerfilDto
import com.example.qpiqueapp.request.ApiClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class PerfilViewModel(application: Application) : AndroidViewModel(application) {

    val perfilLiveData = MutableLiveData<PerfilDto?>()
    val errorLiveData = MutableLiveData<String?>()
    val cargando = MutableLiveData(false)

    fun cargarPerfil(token: String? = null, forzar: Boolean = false) {
        if ((cargando.value == true) && !forzar) return

        val jwt = token ?: ApiClient.leerToken(getApplication())
        if (jwt.isNullOrBlank()) {
            errorLiveData.postValue(getApplication<Application>().getString(R.string.error_autenticacion))
            return
        }

        cargando.postValue(true)
        errorLiveData.postValue(null)

        ApiClient.getInmoServicio()
            .getProfile("Bearer $jwt")
            .enqueue(object : Callback<PerfilDto> {
                override fun onResponse(call: Call<PerfilDto>, response: Response<PerfilDto>) {
                    cargando.postValue(false)
                    if (response.isSuccessful && response.body() != null) {
                        perfilLiveData.postValue(response.body())
                    } else {
                        val ctx = getApplication<Application>()
                        errorLiveData.postValue("${ctx.getString(R.string.perfil_error)} (${response.code()})")
                    }
                }

                override fun onFailure(call: Call<PerfilDto>, t: Throwable) {
                    cargando.postValue(false)
                    errorLiveData.postValue(getApplication<Application>().getString(R.string.error_conexion))
                }
            })
    }
}
