package com.ejemplo.confin.models

import org.json.JSONObject

data class Categoria(
    var id: String,
    var nombre: String
) {
    override fun toString() = nombre

    fun toJSON(): String = JSONObject().apply {
        put("id", id)
        put("nombre", nombre)
    }.toString()

    companion object {
        fun fromJSON(json: JSONObject): Categoria = Categoria(
            json.optString("id"), json.optString("nombre")
        )
    }
}
