package com.example.qpiqueapp.ui.usuarios

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.qpiqueapp.modelo.perfil.PerfilDto
import com.example.qpiqueapp.modelo.usuarios.UsuariosResponse
import com.example.qpiqueapp.request.ApiClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class UsuariosViewModel(application: Application) : AndroidViewModel(application) {

    private val _usuarios = MutableLiveData<List<PerfilDto>>(ArrayList())
    val usuarios: LiveData<List<PerfilDto>> get() = _usuarios

    private val _total = MutableLiveData(0)
    val total: LiveData<Int> get() = _total

    private val _cargando = MutableLiveData(false)
    val cargando: LiveData<Boolean> get() = _cargando

    private val _mensaje = MutableLiveData<String?>()
    val mensaje: LiveData<String?> get() = _mensaje

    private val acumulados = ArrayList<PerfilDto>()

    private var page = 1
    private val pageSize = 6
    private var ultimaPagina = false
    private var search = ""
    private var inicialCargado = false

    // Inicial
    fun cargarInicial() {
        if (inicialCargado) return
        inicialCargado = true
        resetear()
        cargarUsuarios()
    }

    // Scroll infinito
    fun cargarMas() {
        if (_cargando.value == true || ultimaPagina) return
        page++
        cargarUsuarios()
    }

    // Buscar
    fun buscar(texto: String?) {
        search = texto?.trim() ?: ""
        resetear()
        cargarUsuarios()
    }

    // Helpers
    private fun resetear() {
        page = 1
        ultimaPagina = false
        acumulados.clear()
        _usuarios.value = ArrayList()
    }

    fun mensajeConsumido() {
        _mensaje.value = null
    }

    // Llamada API
    private fun cargarUsuarios() {
        _cargando.value = true

        val token = ApiClient.leerToken(getApplication<Application>())
        if (token.isNullOrEmpty()) {
            _mensaje.value = "Sesión no válida"
            _cargando.value = false
            return
        }

        ApiClient.getInmoServicio()
            .getUsuario("Bearer $token", page, pageSize, search)
            .enqueue(object : Callback<UsuariosResponse> {

                override fun onResponse(
                    call: Call<UsuariosResponse>,
                    response: Response<UsuariosResponse>
                ) {
                    _cargando.value = false

                    val body = response.body()
                    if (response.isSuccessful && body != null) {
                        val nuevos = body.usuarios

                        _total.value = body.total

                        if (nuevos == null || nuevos.isEmpty()) {
                            ultimaPagina = true
                            _usuarios.value = ArrayList(acumulados)
                            return
                        }

                        acumulados.addAll(nuevos)
                        _usuarios.value = ArrayList(acumulados)
                    } else {
                        _mensaje.value = "Error al cargar usuarios"
                    }
                }

                override fun onFailure(call: Call<UsuariosResponse>, t: Throwable) {
                    _cargando.value = false
                    _mensaje.value = "Error de conexión"
                }
            })
    }
}
