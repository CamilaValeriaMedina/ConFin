package com.ejemplo.confin.network

import java.io.File
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.security.KeyFactory
import java.security.Signature
import java.security.spec.PKCS8EncodedKeySpec
import java.time.Instant
import java.util.Base64
import org.json.JSONObject

object FirebaseAuthToken {

    private const val CREDENTIALS_FILE = "firebase-credentials.json"
    private val client = HttpClient.newHttpClient()

    fun obtenerAccessToken(): String {
        val file = File(CREDENTIALS_FILE)
        if (!file.exists()) return ""

        val json = JSONObject(file.readText())
        val privateKeyString = json.getString("private_key")
            .replace("-----BEGIN PRIVATE KEY-----", "")
            .replace("-----END PRIVATE KEY-----", "")
            .replace("\\n".toRegex(), "")
            .replace(" ", "")
            .trim()

        val clientEmail = json.getString("client_email")
        val tokenUri = json.getString("token_uri")

        val now = Instant.now().epochSecond
        val expiry = now + 3600

        val header = JSONObject().apply {
            put("alg", "RS256")
            put("typ", "JWT")
        }

        val claimSet = JSONObject().apply {
            put("iss", clientEmail)
            put("scope", "https://www.googleapis.com/auth/userinfo.email https://www.googleapis.com/auth/firebase.database")
            put("aud", tokenUri)
            put("exp", expiry)
            put("iat", now)
        }

        val base64Header = Base64.getUrlEncoder().withoutPadding().encodeToString(header.toString().toByteArray())
        val base64Claim = Base64.getUrlEncoder().withoutPadding().encodeToString(claimSet.toString().toByteArray())
        val signatureInput = "$base64Header.$base64Claim"

        val privateKeyBytes = Base64.getDecoder().decode(privateKeyString)
        val keySpec = PKCS8EncodedKeySpec(privateKeyBytes)
        val kf = KeyFactory.getInstance("RSA")
        val privateKey = kf.generatePrivate(keySpec)

        val signer = Signature.getInstance("SHA256withRSA")
        signer.initSign(privateKey)
        signer.update(signatureInput.toByteArray())
        val signatureBytes = signer.sign()
        val base64Signature = Base64.getUrlEncoder().withoutPadding().encodeToString(signatureBytes)

        val jwt = "$signatureInput.$base64Signature"

        val requestBody = "grant_type=urn:ietf:params:oauth:grant-type:jwt-bearer&assertion=$jwt"

        val request = HttpRequest.newBuilder()
            .uri(URI.create(tokenUri))
            .header("Content-Type", "application/x-www-form-urlencoded")
            .POST(HttpRequest.BodyPublishers.ofString(requestBody))
            .build()

        val response = client.send(request, HttpResponse.BodyHandlers.ofString())
        return JSONObject(response.body()).optString("access_token", "")
    }
}