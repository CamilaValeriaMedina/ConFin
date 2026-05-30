package com.ejemplo.confin.models

import org.json.JSONObject

data class Usuario(
    var usuario: String,
    var contrasena: String,
    var nombreCompleto: String,
    var calle: String,
    var ciudad: String,
    var estado: String,
    var pais: String,
    var cp: String,
    var telefono: String,
    var rfc: String,
    var mail: String,
    var genero: String,
    var fotoUrl: String = ""
) {
    override fun toString() = nombreCompleto

    fun toJSON(): String = JSONObject().apply {
        put("usuario", usuario)
        put("contrasena", contrasena)
        put("nombreCompleto", nombreCompleto)
        put("calle", calle)
        put("ciudad", ciudad)
        put("estado", estado)
        put("pais", pais)
        put("cp", cp)
        put("telefono", telefono)
        put("rfc", rfc)
        put("mail", mail)
        put("genero", genero)
        put("fotoUrl", fotoUrl)
    }.toString()

    companion object {
        fun fromJSON(json: JSONObject): Usuario = Usuario(
            json.optString("usuario"), json.optString("contrasena"), json.optString("nombreCompleto"),
            json.optString("calle"), json.optString("ciudad"), json.optString("estado"),
            json.optString("pais"), json.optString("cp"), json.optString("telefono"),
            json.optString("rfc"), json.optString("mail"), json.optString("genero"), json.optString("fotoUrl")
        )
    }
}
