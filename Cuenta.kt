package com.ejemplo.confin.models

import org.json.JSONObject

data class Cuenta(
    var id: String,
    var nombre: String,
    var tipo: String,
    var balance: Double,
    var usuarioPropietario: String
) {
    override fun toString() = "$nombre ($tipo) - \$${balance}"

    fun toJSON(): String = JSONObject().apply {
        put("id", id)
        put("nombre", nombre)
        put("tipo", tipo)
        put("balance", balance)
        put("usuarioPropietario", usuarioPropietario)
    }.toString()

    companion object {
        fun fromJSON(json: JSONObject): Cuenta = Cuenta(
            json.optString("id"), json.optString("nombre"), json.optString("tipo"),
            json.optDouble("balance"), json.optString("usuarioPropietario")
        )
    }
}