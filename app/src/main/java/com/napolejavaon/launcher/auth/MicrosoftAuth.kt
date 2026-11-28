package com.napolejavaon.launcher.auth

import com.google.gson.JsonParser
import com.napolejavaon.launcher.net.Http
import java.net.URLEncoder

/**
 * Microsoft device code flow for Minecraft authentication.
 * Author: NapoleonJavaON
 */
object MicrosoftAuth {
    private const val CLIENT_ID = "00000000402b5328" // legacy client id used by many launchers
    private const val DEVICE_CODE_URL = "https://login.microsoftonline.com/consumers/oauth2/v2.0/devicecode"
    private const val TOKEN_URL = "https://login.microsoftonline.com/consumers/oauth2/v2.0/token"
    private const val XBL_URL = "https://user.auth.xboxlive.com/user/authenticate"
    private const val XSTS_URL = "https://xsts.auth.xboxlive.com/xsts/authorize"
    private const val MC_LOGIN = "https://api.minecraftservices.com/authentication/login_with_xbox"
    private const val PROFILE = "https://api.minecraftservices.com/minecraft/profile"

    private fun postForm(url: String, form: Map<String, String>): String {
        val conn = (java.net.URL(url).openConnection() as java.net.HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 15000
            readTimeout = 20000
            doOutput = true
            setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
            setRequestProperty("Accept", "application/json")
        }
        val body = form.entries.joinToString("&") {
            URLEncoder.encode(it.key, "UTF-8") + "=" + URLEncoder.encode(it.value, "UTF-8")
        }
        conn.outputStream.use { it.write(body.toByteArray()) }
        return conn.inputStream.bufferedReader().use { it.readText() }
    }

    private fun postJson(url: String, json: String, token: String? = null): String {
        val conn = (java.net.URL(url).openConnection() as java.net.HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 15000
            readTimeout = 20000
            doOutput = true
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("Accept", "application/json")
            if (token != null) setRequestProperty("Authorization", "Bearer $token")
        }
        conn.outputStream.use { it.write(json.toByteArray()) }
        return conn.inputStream.bufferedReader().use { it.readText() }
    }

    data class DeviceCode(val userCode: String, val verificationUri: String, val deviceCode: String, val interval: Int)

    fun requestDeviceCode(): DeviceCode {
        val resp = postForm(DEVICE_CODE_URL, mapOf(
            "client_id" to CLIENT_ID,
            "scope" to "XboxLive.signin offline_access"
        ))
        val o = JsonParser.parseString(resp).asJsonObject
        return DeviceCode(
            userCode = o.get("user_code").asString,
            verificationUri = o.get("verification_uri").asString,
            deviceCode = o.get("device_code").asString,
            interval = o.get("interval").asInt
        )
    }

    /** Poll until the user authorizes. Returns access + refresh tokens. */
    fun pollToken(deviceCode: String): Pair<String, String>? {
        repeat(60) {
            try {
                val resp = postForm(TOKEN_URL, mapOf(
                    "grant_type" to "urn:ietf:params:oauth:grant-type:device_code",
                    "client_id" to CLIENT_ID,
                    "device_code" to deviceCode
                ))
                val o = JsonParser.parseString(resp).asJsonObject
                if (o.has("access_token")) {
                    return o.get("access_token").asString to o.get("refresh_token").asString
                }
            } catch (e: Exception) {
                // authorization_pending -> keep polling
            }
            Thread.sleep(5000)
        }
        return null
    }

    /** Full chain: MSA token -> XBL -> XSTS -> Minecraft -> profile. Returns (name, uuid, mcToken). */
    fun completeFlow(msAccessToken: String): Triple<String, String, String> {
        val xbl = JsonParser.parseString(postJson(XBL_URL, """
            {"properties":{"authMethod":"RPS","siteName":"user.auth.xboxlive.com","rpsTicket":"$msAccessToken"},"relyingParty":"http://auth.xboxlive.com","forceRefresh":true}
        """.trimIndent())).asJsonObject
        val xblToken = xbl.get("Token").asString
        val uhs = xbl.get("DisplayClaims").asJsonObject.get("xui").asJsonArray[0].asJsonObject.get("uhs").asString

        val xsts = JsonParser.parseString(postJson(XSTS_URL, """
            {"properties":{"SandboxId":"RETAIL","UserTokens":["$xblToken"]},"relyingParty":"rp://api.minecraftservices.com/","forceRefresh":true}
        """.trimIndent())).asJsonObject
        val xstsToken = xsts.get("Token").asString

        val mc = JsonParser.parseString(postJson(MC_LOGIN, """
            {"identityToken":"XBL3.0 x=$uhs;$xstsToken"}
        """.trimIndent())).asJsonObject
        val mcToken = mc.get("access_token").asString

        val profile = JsonParser.parseString(
            postJson(PROFILE, "{}", mcToken)
        ).asJsonObject
        val name = profile.get("name").asString
        val uuid = profile.get("id").asString
        return Triple(name, uuid, mcToken)
    }
}