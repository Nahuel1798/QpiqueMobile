package com.example.qpiqueapp.ui.perfil

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import com.example.qpiqueapp.modelo.perfil.PerfilDto
import com.example.qpiqueapp.request.ApiClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class PerfilViewModel(application: Application) : AndroidViewModel(application) {

    val perfilLiveData = MutableLiveData<PerfilDto>()
    val errorLiveData = MutableLiveData<String?>()

    fun cargarPerfil(token: String) {
        ApiClient.getInmoServicio()
            .getProfile("Bearer $token")
            .enqueue(object : Callback<PerfilDto> {
                override fun onResponse(call: Call<PerfilDto>, response: Response<PerfilDto>) {
                    if (response.isSuccessful && response.body() != null) {
                        perfilLiveData.postValue(response.body())
                    } else {
                        errorLiveData.postValue("Error al cargar perfil (" + response.code() + ")")
                    }
                }

                override fun onFailure(call: Call<PerfilDto>, t: Throwable) {
                    errorLiveData.postValue("Error de conexión")
                }
            })
    }
}
