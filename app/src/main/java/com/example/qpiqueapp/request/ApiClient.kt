package com.example.qpiqueapp.request

import android.content.Context
import com.example.qpiqueapp.modelo.categoria.Categorias
import com.example.qpiqueapp.modelo.clientes.Clientes
import com.example.qpiqueapp.modelo.clientes.ClientesCrearRequest
import com.example.qpiqueapp.modelo.clientes.ClientesResponse
import com.example.qpiqueapp.modelo.login.LoginRequest
import com.example.qpiqueapp.modelo.login.LoginResponse
import com.example.qpiqueapp.modelo.perfil.PerfilDto
import com.example.qpiqueapp.modelo.productos.Productos
import com.example.qpiqueapp.modelo.productos.ProductosResponse
import com.example.qpiqueapp.modelo.registro.RegisterRequest
import com.example.qpiqueapp.modelo.usuarios.UsuarioUpdateRequest
import com.example.qpiqueapp.modelo.usuarios.UsuariosResponse
import com.example.qpiqueapp.modelo.venta.VentaActualizada
import com.example.qpiqueapp.modelo.venta.VentaCrearRequest
import com.example.qpiqueapp.modelo.venta.VentaResponse
import com.example.qpiqueapp.modelo.venta.VentasPaginadasResponse
import com.google.gson.GsonBuilder
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

object ApiClient {
    // IP de la PC que corre el backend (dispositivo físico en la misma Wi-Fi).
    const val DEFAULT_BASE_URL = "http://192.168.100.125:5210/"

    // En el emulador, 10.0.2.2 apunta al localhost de la PC.
    const val EMULATOR_BASE_URL = "http://10.0.2.2:5210/"

    private const val PREFS_NAME = "auth"
    private const val KEY_BASE_URL = "base_url"
    private const val KEY_BASE_URL_VERSION = "base_url_version"
    private const val BASE_URL_VERSION = 1

    @Volatile
    var baseUrl: String = DEFAULT_BASE_URL
        private set

    // Compatible con los lugares que arman URLs de imágenes con esta constante.
    val BASE_URL: String get() = baseUrl

    fun configurarBaseUrl(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val version = prefs.getInt(KEY_BASE_URL_VERSION, 0)

        // Migración única: descarta la URL vieja (p. ej. puerto 5205) una sola vez.
        // Después respeta lo que el usuario elija, incluso 127.0.0.1 con `adb reverse`.
        if (version < BASE_URL_VERSION) {
            guardarBaseUrl(context, DEFAULT_BASE_URL)
            return
        }

        baseUrl = normalizarUrl(prefs.getString(KEY_BASE_URL, null) ?: DEFAULT_BASE_URL)
    }

    fun guardarBaseUrl(context: Context, url: String) {
        val normalizada = normalizarUrl(url)
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_BASE_URL, normalizada)
            .putInt(KEY_BASE_URL_VERSION, BASE_URL_VERSION)
            .apply()
        baseUrl = normalizada
    }

    fun normalizarUrl(url: String): String {
        var resultado = url.trim()
        if (!resultado.startsWith("http://") && !resultado.startsWith("https://")) {
            resultado = "http://$resultado"
        }
        if (!resultado.endsWith("/")) resultado += "/"
        return resultado
    }

    /**
     * Resuelve la URL de una imagen. Respeta URLs absolutas (http/https, content://, file://,
     * data:) y antepone la URL base configurada cuando el backend devuelve una ruta relativa.
     */
    @JvmStatic
    fun urlImagen(ruta: String?): String? {
        val valor = ruta?.trim().orEmpty()
        if (valor.isEmpty()) return null
        if (valor.startsWith("http://") || valor.startsWith("https://") ||
            valor.startsWith("content://") || valor.startsWith("file://") ||
            valor.startsWith("data:")
        ) return valor
        return baseUrl + valor.trimStart('/')
    }

    // Configurar retrofit
    @JvmStatic
    fun getInmoServicio(): InmoServicio {
        val gson = GsonBuilder().setLenient().create()
        val retrofit = Retrofit.Builder()
            .baseUrl(baseUrl)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
        return retrofit.create(InmoServicio::class.java)
    }

    interface InmoServicio {

        // Login
        @POST("api/auth/login")
        fun login(@Body loginRequest: LoginRequest): Call<LoginResponse>

        // Ver perfil del usuario autenticado
        @GET("api/auth/me")
        fun getProfile(@Header("Authorization") token: String?): Call<PerfilDto>

        // Registro
        @POST("api/auth/register")
        fun crearRegistro(@Body registerRequest: RegisterRequest): Call<ResponseBody>

        // Editar Perfil
        @Multipart
        @PUT("api/auth/profile")
        fun updateMyProfile(
            @Header("Authorization") token: String?,
            @Part("Nombre") nombre: RequestBody,
            @Part("Apellido") apellido: RequestBody,
            @Part("Email") email: RequestBody,
            @Part avatar: MultipartBody.Part?
        ): Call<PerfilDto>

        // Trae Categorias a productos
        @GET("api/ProductosApi/Categorias")
        fun getCategorias(): Call<List<Categorias>>

        // Trae Productos
        @GET("api/ProductosApi/Filtrados")
        fun getProductos(
            @Query("categoriaId") categoriaId: Int?,
            @Query("nombre") nombre: String?,
            @Query("page") page: Int,
            @Query("pageSize") pageSize: Int
        ): Call<ProductosResponse>

        // Crear Producto
        @Multipart
        @POST("api/ProductosApi")
        fun crearProducto(
            @Header("Authorization") token: String?,
            @Part("Nombre") nombre: RequestBody,
            @Part("Descripcion") descripcion: RequestBody,
            @Part("Precio") precio: RequestBody,
            @Part("Stock") stock: RequestBody,
            @Part("CategoriaId") categoriaId: RequestBody,
            @Part imagen: MultipartBody.Part?
        ): Call<Productos>

        // Editar Producto
        @Multipart
        @PUT("api/ProductosApi/Editar/{id}")
        fun editarProducto(
            @Header("Authorization") token: String?,
            @Path("id") id: Int,
            @Part("Nombre") nombre: RequestBody,
            @Part("Descripcion") descripcion: RequestBody,
            @Part("Precio") precio: RequestBody,
            @Part("Stock") stock: RequestBody,
            @Part("CategoriaId") categoriaId: RequestBody,
            @Part nuevaImagen: MultipartBody.Part?
        ): Call<ResponseBody>

        // Eliminar Producto
        @DELETE("api/ProductosApi/Eliminar/{id}")
        fun eliminarProducto(
            @Header("Authorization") token: String?,
            @Path("id") id: Int
        ): Call<Void>

        // Trae Clientes
        @GET("api/ClientesApi/Paginado")
        fun getClientes(
            @Header("Authorization") token: String?,
            @Query("page") page: Int,
            @Query("pageSize") pageSize: Int,
            @Query("search") search: String?
        ): Call<ClientesResponse>

        // Crear Cliente
        @POST("api/ClientesApi")
        fun crearCliente(
            @Header("Authorization") token: String?,
            @Body cliente: ClientesCrearRequest
        ): Call<Clientes>

        // Editar Cliente
        @PUT("api/ClientesApi/{id}")
        fun editarCliente(
            @Header("Authorization") token: String?,
            @Path("id") id: Int,
            @Body cliente: Clientes
        ): Call<ResponseBody>

        // Eliminar Cliente
        @DELETE("api/ClientesApi/{id}")
        fun eliminarCliente(
            @Header("Authorization") token: String?,
            @Path("id") id: Int
        ): Call<Void>

        // Trae Categorias
        @GET("api/CategoriasApi")
        fun getCategoria(@Header("Authorization") token: String?): Call<List<Categorias>>

        // Editar Categoria
        @Multipart
        @PUT("api/CategoriasApi/{id}")
        fun editarCategoria(
            @Header("Authorization") token: String?,
            @Path("id") id: Int,
            @Part("id") categoriaId: RequestBody,
            @Part("nombre") nombre: RequestBody,
            @Part imagen: MultipartBody.Part?
        ): Call<ResponseBody>

        // Eliminar Categoria
        @DELETE("api/CategoriasApi/{id}")
        fun eliminarCategoria(
            @Header("Authorization") token: String?,
            @Path("id") id: Int
        ): Call<Void>

        // Crear Categoria
        @Multipart
        @POST("api/CategoriasApi")
        fun crearCategoria(
            @Header("Authorization") token: String?,
            @Part("Nombre") nombre: RequestBody,
            @Part imagen: MultipartBody.Part?
        ): Call<Categorias>

        // Traer Usuarios (paginado)
        @GET("api/RolesApi/Usuarios")
        fun getUsuario(
            @Header("Authorization") token: String?,
            @Query("page") page: Int,
            @Query("pageSize") pageSize: Int,
            @Query("searchString") search: String?
        ): Call<UsuariosResponse>

        // Por id
        @GET("api/RolesApi/{id}")
        fun getUsuarioPorId(
            @Header("Authorization") token: String?,
            @Path("id") id: String
        ): Call<PerfilDto>

        // Editar Usuario
        @PUT("api/RolesApi/{id}")
        fun editarUsuario(
            @Header("Authorization") token: String?,
            @Path("id") id: String,
            @Body usuario: UsuarioUpdateRequest
        ): Call<ResponseBody>

        // Eliminar Usuario
        @DELETE("api/RolesApi/{id}")
        fun eliminarUsuario(
            @Header("Authorization") token: String?,
            @Path("id") id: String
        ): Call<Void>

        // Trae Ventas
        @GET("api/VentasApi/Filtradas")
        fun getVentas(
            @Header("Authorization") token: String?,
            @Query("cliente") cliente: String?,
            @Query("usuario") usuario: String?,
            @Query("producto") producto: String?,
            @Query("dia") dia: String?,
            @Query("fechaDesde") fechaDesde: String?,
            @Query("fechaHasta") fechaHasta: String?,
            @Query("page") page: Int,
            @Query("pageSize") pageSize: Int
        ): Call<VentasPaginadasResponse>

        // Crear Venta
        @POST("api/VentasApi")
        fun crearVenta(
            @Header("Authorization") token: String?,
            @Body venta: VentaCrearRequest
        ): Call<ResponseBody>

        // Editar Venta
        @PUT("api/VentasApi/{id}")
        fun editarVenta(
            @Header("Authorization") token: String?,
            @Path("id") id: Int,
            @Body venta: VentaActualizada
        ): Call<VentaResponse>

        // Eliminar Ventas
        @DELETE("api/VentasApi/{id}")
        fun eliminarVenta(
            @Header("Authorization") token: String?,
            @Path("id") id: Int
        ): Call<Void>
    }

    @JvmStatic
    fun guardarSesion(context: Context, token: String?, rol: String?) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        prefs.edit()
            .putString("jwt", token)
            .putString("rol", rol)
            .apply()
    }

    @JvmStatic
    fun leerToken(context: Context): String? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        return prefs.getString("jwt", null)
    }

    @JvmStatic
    fun leerRol(context: Context): String {
        val sp = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return sp.getString("rol", "") ?: ""
    }

    /** Borra solo la sesión; conserva la URL del servidor elegida por el usuario. */
    @JvmStatic
    fun cerrarSesion(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .remove("jwt")
            .remove("rol")
            .apply()
    }
}
