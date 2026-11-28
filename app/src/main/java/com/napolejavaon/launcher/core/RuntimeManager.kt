package com.napolejavaon.launcher.core

import com.google.gson.JsonParser
import com.napolejavaon.launcher.net.Http
import java.io.File
import java.util.zip.ZipInputStream

/**
 * Runtime provisioning: downloads an Android-compatible Java runtime + native
 * libraries described by a JSON manifest, extracts them, and exposes paths for
 * launching the game via ProcessBuilder.
 *
 * The manifest URL and contents are configurable so you can point at a working
 * Android (aarch64/bionic) JRE build and OpenGL (ANGLE/GL4ES) natives.
 *
 * Author: NapoleonJavaON
 */
object RuntimeConfig {
    /** Set this to a hosted runtime.json. Format:
     *  { "files": [ { "url": "...", "sha1": "...", "dest": "jre.tar.gz" } ] }
     *  Leave empty to use the default below.
     */
    var MANIFEST_URL: String = ""

    const val DEFAULT_JRE_URL =
        "https://api.adoptium.net/v3/binary/latest/17/ga/linux/aarch64/jre/hotspot/normal/eclipse"
}

data class RuntimeFile(val url: String, val sha1: String?, val dest: String)

class RuntimeManager(private val root: File) {

    val runtimeDir = File(root, "runtime").apply { mkdirs() }
    val jreDir = File(runtimeDir, "jre")
    val libsDir = File(runtimeDir, "libs").apply { mkdirs() }

    fun isInstalled(): Boolean = javaBinary().exists()

    fun javaBinary(): File {
        // Android aarch64 JRE layout: <jre>/bin/java
        return File(jreDir, "bin/java")
    }

    private fun manifestFiles(): List<RuntimeFile> {
        val url = RuntimeConfig.MANIFEST_URL
        if (url.isBlank()) {
            // Fallback: single JRE archive, no natives (renderer still required).
            return listOf(RuntimeFile(RuntimeConfig.DEFAULT_JRE_URL, null, "jre.tar.gz"))
        }
        val json = Http.getString(url)
        val arr = JsonParser.parseString(json).asJsonObject.get("files").asJsonArray
        return arr.map {
            val o = it.asJsonObject
            RuntimeFile(
                url = o.get("url").asString,
                sha1 = o.get("sha1")?.takeIf { e -> !e.isJsonNull }?.asString,
                dest = o.get("dest").asString
            )
        }
    }

    /** Download + extract the runtime. onProgress gets a human-readable line. */
    fun install(onProgress: (String) -> Unit) {
        for (f in manifestFiles()) {
            onProgress("Downloading ${f.dest}…")
            val archive = File(runtimeDir, f.dest)
            Http.download(f.url, archive, f.sha1)
            onProgress("Extracting ${f.dest}…")
            when {
                f.dest.endsWith(".tar.gz") || f.dest.endsWith(".tgz") -> extractTarGz(archive, runtimeDir)
                f.dest.endsWith(".zip") -> extractZip(archive, runtimeDir)
                else -> { /* raw file (e.g. a single .so) */ }
            }
        }
        // Flatten: if the archive produced a single top dir, treat it as the JRE.
        if (!javaBinary().exists()) {
            val candidate = runtimeDir.listFiles()?.firstOrNull { File(it, "bin/java").exists() }
            if (candidate != null) {
                jreDir.deleteRecursively()
                candidate.renameTo(jreDir)
            }
        }
        onProgress(if (isInstalled()) "Runtime ready." else "Runtime installed (renderer still required).")
    }

    /** Environment for launching the JVM with bundled natives on the library path. */
    fun launchEnvironment(): Map<String, String> = mapOf(
        "LD_LIBRARY_PATH" to libsDir.absolutePath,
        "PATH" to "${File(jreDir, "bin").absolutePath}:${System.getenv("PATH") ?: ""}"
    )

    private fun extractZip(zip: File, dest: File) {
        ZipInputStream(zip.inputStream()).use { zis ->
            var e = zis.nextEntry
            while (e != null) {
                val out = File(dest, e.name)
                if (e.isDirectory) out.mkdirs() else {
                    out.parentFile?.mkdirs()
                    out.outputStream().use { zis.copyTo(it) }
                }
                e = zis.nextEntry
            }
        }
    }

    private fun extractTarGz(tar: File, dest: File) {
        val pb = ProcessBuilder("tar", "-xzf", tar.absolutePath, "-C", dest.absolutePath)
        pb.redirectErrorStream(true).start().waitFor()
    }
}