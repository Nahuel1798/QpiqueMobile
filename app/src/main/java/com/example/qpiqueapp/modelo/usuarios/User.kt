package com.example.qpiqueapp.modelo.usuarios

import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.google.gson.annotations.JsonAdapter
import java.lang.reflect.Type

/**
 * El backend puede devolver "roles" como string ("Administrador") o como
 * arreglo (["Administrador", "Empleado"]). Normalizamos ambos a string.
 */
class RolesAdapter : JsonDeserializer<String> {
    override fun deserialize(
        json: JsonElement?,
        typeOfT: Type?,
        context: JsonDeserializationContext?
    ): String? {
        if (json == null || json.isJsonNull) return null
        if (json.isJsonPrimitive) return json.asString
        if (json.isJsonArray) {
            return json.asJsonArray.joinToString(", ") { it.asString }
        }
        return null
    }
}

data class User(
    var id: String? = null,
    var nombre: String? = null,
    var apellido: String? = null,
    var email: String? = null,
    var avatar: String? = null,
    @field:JsonAdapter(RolesAdapter::class)
    var roles: String? = null
)
