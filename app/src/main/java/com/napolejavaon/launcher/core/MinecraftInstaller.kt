package com.napolejavaon.launcher.core

import com.google.gson.Gson
import com.google.gson.JsonParser
import com.napolejavaon.launcher.data.*
import com.napolejavaon.launcher.net.Http
import java.io.File

/**
 * Core Minecraft Java launcher logic: version manifest, install, asset/library download,
 * and launch command construction.
 * Author: NapoleonJavaON
 */
class MinecraftInstaller(private val root: File) {

    val versionsDir = File(root, "versions").apply { mkdirs() }
    val librariesDir = File(root, "libraries").apply { mkdirs() }
    val assetsDir = File(root, "assets").apply { mkdirs() }
    val nativesDir = File(root, "natives").apply { mkdirs() }

    private val gson = Gson()
    private const val MANIFEST_URL =
        "https://piston-meta.mojang.com/mc/game/version_manifest_v2.json"

    fun fetchManifest(): VersionManifest =
        gson.fromJson(Http.getString(MANIFEST_URL), VersionManifest::class.java)

    fun listInstalled(): List<String> =
        versionsDir.listFiles()?.filter { it.isDirectory }?.map { it.name }?.sortedDescending() ?: emptyList()

    fun isInstalled(id: String): Boolean =
        versionJsonFile(id).exists()

    private fun versionJsonFile(id: String) = File(versionsDir, "$id/$id.json")

    fun loadVersion(id: String): VersionJson {
        val f = versionJsonFile(id)
        check(f.exists()) { "Version $id is not installed" }
        return gson.fromJson(f.readText(), VersionJson::class.java)
    }

    /** Download version json + client jar. */
    fun installVersion(entry: VersionEntry, onProgress: (String) -> Unit = {}) {
        onProgress("Downloading version metadata…")
        val vdir = File(versionsDir, entry.id).apply { mkdirs() }
        Http.download(entry.url, File(vdir, "${entry.id}.json"))

        val vjson = gson.fromJson(File(vdir, "${entry.id}.json").readText(), VersionJson::class.java)
        val client = vjson.downloads?.client
        if (client != null) {
            onProgress("Downloading client jar…")
            Http.download(client.url, File(vdir, "${entry.id}.jar"), client.sha1)
        }
    }

    private fun rulesAllow(rules: List<Rule>?): Boolean {
        if (rules == null) return true
        var allowed = false
        for (r in rules) {
            val osOk = r.os?.name == null || r.os.name == "android" || r.os.name == "linux"
            if (!osOk) continue
            if (r.action == "allow") allowed = true
            else if (r.action == "disallow") allowed = false
        }
        return allowed
    }

    private fun libraryPath(name: String): String {
        val parts = name.split(":")
        val group = parts[0].replace('.', '/')
        val artifact = parts[1]
        val version = parts[2]
        val classifier = parts.getOrNull(3)
        val file = if (classifier != null) "$artifact-$version-$classifier.jar" else "$artifact-$version.jar"
        return "$group/$artifact/$version/$file"
    }

    /** Download all libraries + natives + assets. */
    fun downloadDependencies(id: String, onProgress: (String) -> Unit = {}) {
        val vjson = loadVersion(id)
        val classpath = mutableListOf<String>()

        // client jar
        classpath.add(File(versionsDir, "$id/$id.jar").absolutePath)

        for (lib in vjson.libraries) {
            if (!rulesAllow(lib.rules)) continue
            val art = lib.downloads?.artifact
            if (art != null) {
                val rel = libraryPath(lib.name)
                val dest = File(librariesDir, rel)
                onProgress("Library: ${lib.name}")
                Http.download(art.url, dest, art.sha1)
                classpath.add(dest.absolutePath)
            }
            // natives
            lib.natives?.get("natives")?.let { classifier ->
                lib.downloads?.classifiers?.get(classifier)?.let { nat ->
                    val rel = libraryPath(lib.name.replaceAfterLast(':', "") + ":$classifier")
                        .replace(".jar", "-$classifier.jar")
                    val dest = File(librariesDir, rel)
                    onProgress("Native: $classifier")
                    Http.download(nat.url, dest, nat.sha1)
                    extractNatives(dest, nativesDir)
                }
            }
        }

        // assets
        val assetIndex = vjson.assetIndex
        if (assetIndex != null) {
            onProgress("Downloading asset index…")
            val idxFile = File(assetsDir, "indexes/${assetIndex.id}.json").apply { parentFile.mkdirs() }
            Http.download(assetIndex.url, idxFile)
            val idx = gson.fromJson(idxFile.readText(), AssetIndexJson::class.java)
            val objectsDir = File(assetsDir, "objects")
            var done = 0
            for ((name, obj) in idx.objects) {
                val sub = obj.hash.substring(0, 2)
                val dest = File(objectsDir, "$sub/${obj.hash}")
                if (!dest.exists()) Http.download(
                    "https://resources.download.minecraft.net/$sub/${obj.hash}", dest, obj.hash
                )
                done++
                if (done % 200 == 0) onProgress("Assets: $done/${idx.objects.size}")
            }
        }

        // store classpath for launch
        File(root, "classpath_$id.txt").writeText(classpath.joinToString(File.pathSeparator))
        onProgress("Ready.")
    }

    private fun extractNatives(jar: File, dest: File) {
        java.util.zip.ZipInputStream(jar.inputStream()).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                if (!entry.isDirectory && entry.name.endsWith(".so")) {
                    val out = File(dest, entry.name.substringAfterLast('/'))
                    out.outputStream().use { zis.copyTo(it) }
                }
                entry = zis.nextEntry
            }
        }
    }

    fun buildLaunchCommand(id: String, account: Account, javaPath: String, ramMb: Int): List<String> {
        val vjson = loadVersion(id)
        val classpath = File(root, "classpath_$id.txt").readText()
        val cmd = mutableListOf(
            javaPath,
            "-Xmx${ramMb}M",
            "-Djava.library.path=${nativesDir.absolutePath}",
            "-Dorg.lwjgl.opengl.libname=${nativesDir.absolutePath}/liblwjgl.so",
            "-cp", classpath,
            vjson.mainClass
        )

        // legacy minecraftArguments
        vjson.minecraftArguments?.let { legacy ->
            val tokens = legacy.split(Regex("(?<=\\G) | (?=[^ ])")).filter { it.isNotBlank() }
            for (t in tokens) cmd.add(replaceToken(t, account, id, vjson))
            return cmd
        }

        // modern arguments
        vjson.arguments?.let { args ->
            for (a in args.jvm) addArg(a, cmd, account, id, vjson)
            cmd.add(replaceToken("__GAME_ARGS__", account, id, vjson)) // placeholder no-op
            cmd.removeAt(cmd.size - 1)
            for (a in args.game) addArg(a, cmd, account, id, vjson)
        }
        return cmd
    }

    private fun addArg(a: Any, cmd: MutableList<String>, account: Account, id: String, vjson: VersionJson) {
        when (a) {
            is String -> cmd.add(replaceToken(a, account, id, vjson))
            is Map<*, *> -> {
                @Suppress("UNCHECKED_CAST")
                val cond = a["rules"] as? List<Map<String, Any>>
                if (cond == null || rulesAllow(cond.map { r ->
                        Rule(r["action"] as String, (r["os"] as? Map<String, Any>)?.let { OsRule(it["name"] as? String) })
                    })) {
                    val value = a["value"]
                    when (value) {
                        is String -> cmd.add(replaceToken(value, account, id, vjson))
                        is List<*> -> value.forEach { if (it is String) cmd.add(replaceToken(it, account, id, vjson)) }
                    }
                }
            }
        }
    }

    private fun replaceToken(token: String, account: Account, id: String, vjson: VersionJson): String =
        token
            .replace("\${auth_player_name}", account.name)
            .replace("\${version_name}", id)
            .replace("\${game_directory}", root.absolutePath)
            .replace("\${assets_root}", assetsDir.absolutePath)
            .replace("\${assets_index_name}", vjson.assets ?: vjson.assetIndex?.id ?: id)
            .replace("\${auth_uuid}", account.uuid)
            .replace("\${auth_access_token}", account.accessToken ?: "0")
            .replace("\${user_type}", if (account.type == AccountType.MICROSOFT) "msa" else "legacy")
            .replace("\${version_type}", vjson.type ?: "release")
            .replace("\${natives_directory}", nativesDir.absolutePath)
            .replace("\${launcher_name}", "Rustcraft")
            .replace("\${launcher_version}", "1.0.0")
            .replace("\${classpath}", File(root, "classpath_$id.txt").readText())
}