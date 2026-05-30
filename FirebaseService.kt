package com.ejemplo.confin.network

import com.ejemplo.confin.models.*
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import org.json.JSONObject

object FirebaseService {
    private const val BASE_URL = "https://confin-7c53f-default-rtdb.firebaseio.com"
    private val client = HttpClient.newHttpClient()

    var usuarioLogueado: Usuario? = null
    val usuarios = mutableListOf<Usuario>()
    val cuentas = mutableListOf<Cuenta>()
    val categorias = mutableListOf<Categoria>()
    val transacciones = mutableListOf<Transaccion>()
    val presupuestos = mutableListOf<Presupuesto>()

    private fun put(node: String, json: String) {
        val token = FirebaseAuthToken.obtenerAccessToken()
        val url = if (token.isNotEmpty()) "$BASE_URL/$node.json?access_token=$token" else "$BASE_URL/$node.json"

        val request = HttpRequest.newBuilder()
            .uri(URI.create(url))
            .header("Content-Type", "application/json")
            .PUT(HttpRequest.BodyPublishers.ofString(json))
            .build()
        client.send(request, HttpResponse.BodyHandlers.ofString())
    }

    private fun delete(node: String) {
        val token = FirebaseAuthToken.obtenerAccessToken()
        val url = if (token.isNotEmpty()) "$BASE_URL/$node.json?access_token=$token" else "$BASE_URL/$node.json"

        val request = HttpRequest.newBuilder()
            .uri(URI.create(url))
            .DELETE()
            .build()
        client.send(request, HttpResponse.BodyHandlers.ofString())
    }

    private fun get(node: String): String {
        val token = FirebaseAuthToken.obtenerAccessToken()
        val url = if (token.isNotEmpty()) "$BASE_URL/$node.json?access_token=$token" else "$BASE_URL/$node.json"

        val request = HttpRequest.newBuilder()
            .uri(URI.create(url))
            .GET()
            .build()
        val response = client.send(request, HttpResponse.BodyHandlers.ofString())
        return response.body() ?: "{}"
    }

    fun cargarDatosIniciales() {
        try {
            val jsonUsr = get("usuarios")
            usuarios.clear()
            if (jsonUsr != "null" && jsonUsr.isNotEmpty()) {
                val obj = JSONObject(jsonUsr)
                obj.keys().forEach { usuarios.add(Usuario.fromJSON(obj.getJSONObject(it))) }
            }

            val jsonCat = get("categorias")
            categorias.clear()
            if (jsonCat != "null" && jsonCat.isNotEmpty()) {
                val obj = JSONObject(jsonCat)
                obj.keys().forEach { categorias.add(Categoria.fromJSON(obj.getJSONObject(it))) }
            }

            val jsonCue = get("cuentas")
            cuentas.clear()
            if (jsonCue != "null" && jsonCue.isNotEmpty()) {
                val obj = JSONObject(jsonCue)
                obj.keys().forEach { cuentas.add(Cuenta.fromJSON(obj.getJSONObject(it))) }
            }

            val jsonTra = get("transacciones")
            transacciones.clear()
            if (jsonTra != "null" && jsonTra.isNotEmpty()) {
                val obj = JSONObject(jsonTra)
                obj.keys().forEach { transacciones.add(Transaccion.fromJSON(obj.getJSONObject(it))) }
            }

            val jsonPre = get("presupuestos")
            presupuestos.clear()
            if (jsonPre != "null" && jsonPre.isNotEmpty()) {
                val obj = JSONObject(jsonPre)
                obj.keys().forEach { presupuestos.add(Presupuesto.fromJSON(obj.getJSONObject(it))) }
            }
        } catch (_: Exception) {}
    }

    fun guardarUsuario(u: Usuario) {
        put("usuarios/${u.usuario}", u.toJSON())
        usuarios.removeIf { it.usuario == u.usuario }
        usuarios.add(u)
    }

    fun eliminarUsuario(u: Usuario) {
        delete("usuarios/${u.usuario}")
        usuarios.remove(u)
    }

    fun guardarCuenta(c: Cuenta) {
        put("cuentas/${c.id}", c.toJSON())
        cuentas.removeIf { it.id == c.id }
        cuentas.add(c)
    }

    fun eliminarCuenta(c: Cuenta) {
        delete("cuentas/${c.id}")
        cuentas.remove(c)
    }

    fun guardarCategoria(c: Categoria) {
        put("categorias/${c.id}", c.toJSON())
        categorias.removeIf { it.id == c.id }
        categorias.add(c)
    }

    fun eliminarCategoria(c: Categoria) {
        delete("categorias/${c.id}")
        categorias.remove(c)
    }

    fun guardarTransaccion(t: Transaccion) {
        put("transacciones/${t.id}", t.toJSON())
        transacciones.removeIf { it.id == t.id }
        transacciones.add(t)
    }

    fun eliminarTransaccion(t: Transaccion) {
        delete("transacciones/${t.id}")
        transacciones.remove(t)
    }

    fun guardarPresupuesto(p: Presupuesto) {
        put("presupuestos/${p.id}", p.toJSON())
        presupuestos.removeIf { it.id == p.id }
        presupuestos.add(p)
    }
}