package com.example.qpiqueapp.ui.perfil

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import com.example.qpiqueapp.request.ApiClient

class LogoutViewModel(application: Application) : AndroidViewModel(application) {

    val mostrarDialogo = MutableLiveData<Boolean>()
    val redirigirLogin = MutableLiveData<Boolean>()

    fun solicitarLogout() {
        mostrarDialogo.value = true
    }

    fun cerrarSesion() {
        ApiClient.cerrarSesion(getApplication())
        redirigirLogin.value = true
    }
}
