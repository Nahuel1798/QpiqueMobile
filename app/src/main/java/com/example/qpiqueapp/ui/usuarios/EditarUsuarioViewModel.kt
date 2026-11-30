package com.example.qpiqueapp.ui.usuarios

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.qpiqueapp.modelo.perfil.PerfilDto
import com.example.qpiqueapp.modelo.usuarios.UsuarioUpdateRequest
import com.example.qpiqueapp.request.ApiClient
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class EditarUsuarioViewModel(application: Application) : AndroidViewModel(application) {

    private val _perfil = MutableLiveData<PerfilDto>()
    val perfil: LiveData<PerfilDto> get() = _perfil

    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> get() = _loading

    private val _mensaje = MutableLiveData<String?>()
    val mensaje: LiveData<String?> get() = _mensaje

    private val _volverAtras = MutableLiveData(false)
    val volverAtras: LiveData<Boolean> get() = _volverAtras

    private var usuario: UsuarioUpdateRequest? = null

    // Cargar usuario
    fun cargarUsuarioPorId(idUsuario: String) {
        _loading.value = true

        val token = ApiClient.leerToken(getApplication<Application>())
        val auth = "Bearer $token"

        ApiClient.getInmoServicio()
            .getUsuarioPorId(auth, idUsuario)
            .enqueue(object : Callback<PerfilDto> {

                override fun onResponse(call: Call<PerfilDto>, response: Response<PerfilDto>) {
                    _loading.value = false

                    val p = response.body()
                    if (response.isSuccessful && p != null) {
                        _perfil.value = p

                        val rol = p.roles?.firstOrNull() ?: "Empleado"

                        usuario = UsuarioUpdateRequest(
                            p.id ?: "",
                            p.nombre ?: "",
                            p.apellido ?: "",
                            p.email ?: "",
                            rol,
                            null
                        )
                    } else {
                        _mensaje.value = "Error al cargar usuario"
                    }
                }

                override fun onFailure(call: Call<PerfilDto>, t: Throwable) {
                    _loading.value = false
                    _mensaje.value = "Error de conexión"
                }
            })
    }

    // Guardar cambios
    fun guardarCambios(nombre: String, apellido: String, email: String, rol: String) {
        if (nombre.isEmpty() || apellido.isEmpty() || email.isEmpty()) {
            _mensaje.value = "Completa todos los campos"
            return
        }

        val usuarioActual = usuario ?: run {
            _mensaje.value = "Usuario no disponible"
            return
        }

        usuarioActual.nombre = nombre
        usuarioActual.apellido = apellido
        usuarioActual.email = email
        usuarioActual.roles = rol
        usuarioActual.avatar = null

        _loading.value = true

        val token = ApiClient.leerToken(getApplication<Application>())
        val auth = "Bearer $token"

        ApiClient.getInmoServicio()
            .editarUsuario(auth, usuarioActual.id ?: "", usuarioActual)
            .enqueue(object : Callback<ResponseBody> {

                override fun onResponse(
                    call: Call<ResponseBody>,
                    response: Response<ResponseBody>
                ) {
                    _loading.value = false

                    if (response.isSuccessful) {
                        _mensaje.value = "Usuario actualizado"
                        _volverAtras.value = true
                    } else {
                        _mensaje.value = "Error al actualizar usuario"
                        Log.e(
                            "EditarUsuarioVM",
                            "Error al actualizar usuario: ${response.code()}"
                        )
                    }
                }

                override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
                    _loading.value = false
                    _mensaje.value = "Error de conexión"
                }
            })
    }

    // Consumidores
    fun mensajeConsumido() {
        _mensaje.value = null
    }

    fun volverConsumido() {
        _volverAtras.value = false
    }
}
