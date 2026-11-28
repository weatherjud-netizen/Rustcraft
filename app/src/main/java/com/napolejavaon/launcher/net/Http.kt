package com.napolejavaon.launcher.net

import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

object Http {
    private const val USER_AGENT = "Rustcraft/1.0 (NapoleJavaON)"

    fun download(url: String, dest: File, expectedSha1: String? = null, onProgress: ((Long) -> Unit)? = null) {
        dest.parentFile?.mkdirs()
        if (dest.exists() && expectedSha1 != null && sha1(dest) == expectedSha1) {
            onProgress?.invoke(dest.length())
            return
        }
        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 15000
            readTimeout = 20000
            setRequestProperty("User-Agent", USER_AGENT)
        }
        conn.inputStream.use { input ->
            FileOutputStream(dest).use { output ->
                val buf = ByteArray(64 * 1024)
                var read: Int
                var total = 0L
                while (input.read(buf).also { read = it } != -1) {
                    output.write(buf, 0, read)
                    total += read
                    onProgress?.invoke(total)
                }
            }
        }
        if (expectedSha1 != null) {
            val actual = sha1(dest)
            check(actual == expectedSha1) { "SHA1 mismatch for $url: $actual != $expectedSha1" }
        }
    }

    fun getString(url: String): String {
        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 15000
            readTimeout = 20000
            setRequestProperty("User-Agent", USER_AGENT)
        }
        return conn.inputStream.bufferedReader().use { it.readText() }
    }

    fun sha1(file: File): String {
        val md = MessageDigest.getInstance("SHA-1")
        file.inputStream().use { input ->
            val buf = ByteArray(64 * 1024)
            var read: Int
            while (input.read(buf).also { read = it } != -1) md.update(buf, 0, read)
        }
        return md.digest().joinToString("") { "%02x".format(it) }
    }
}