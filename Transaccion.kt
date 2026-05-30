package com.ejemplo.confin.models

import org.json.JSONObject

data class Transaccion(
    var id: String,
    var cuentaId: String,
    var categoriaId: String,
    var monto: Double,
    var tipo: String,
    var fecha: String,
    var observaciones: String,
    var ticketUrl: String = ""
) {
    override fun toString() = "[$tipo] \$${monto} - $fecha ($observaciones)"

    fun toJSON(): String = JSONObject().apply {
        put("id", id)
        put("cuentaId", cuentaId)
        put("categoriaId", categoriaId)
        put("monto", monto)
        put("tipo", tipo)
        put("fecha", fecha)
        put("observaciones", observaciones)
        put("ticketUrl", ticketUrl)
    }.toString()

    companion object {
        fun fromJSON(json: JSONObject): Transaccion = Transaccion(
            json.optString("id"), json.optString("cuentaId"), json.optString("categoriaId"),
            json.optDouble("monto"), json.optString("tipo"), json.optString("fecha"),
            json.optString("observaciones"), json.optString("ticketUrl")
        )
    }
}
