package com.ejemplo.confin.models

import org.json.JSONObject

data class Presupuesto(
    var id: String,
    var categoriaId: String,
    var mes: Int,
    var anio: Int,
    var sumaLimite: Double
) {
    override fun toString() = "Mes: $mes/$anio - Límite: \$${sumaLimite}"

    fun toJSON(): String = JSONObject().apply {
        put("id", id)
        put("categoriaId", categoriaId)
        put("mes", mes)
        put("anio", anio)
        put("sumaLimite", sumaLimite)
    }.toString()

    companion object {
        fun fromJSON(json: JSONObject): Presupuesto = Presupuesto(
            json.optString("id"), json.optString("categoriaId"), json.optInt("mes"),
            json.optInt("anio"), json.optDouble("sumaLimite")
        )
    }
}
