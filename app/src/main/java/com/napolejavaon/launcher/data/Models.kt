package com.napolejavaon.launcher.data

import com.google.gson.annotations.SerializedName

data class VersionManifest(
    @SerializedName("latest") val latest: Latest? = null,
    @SerializedName("versions") val versions: List<VersionEntry> = emptyList()
)

data class Latest(
    @SerializedName("release") val release: String? = null,
    @SerializedName("snapshot") val snapshot: String? = null
)

data class VersionEntry(
    @SerializedName("id") val id: String,
    @SerializedName("type") val type: String,
    @SerializedName("url") val url: String,
    @SerializedName("releaseTime") val releaseTime: String? = null
)

data class VersionJson(
    @SerializedName("id") val id: String,
    @SerializedName("mainClass") val mainClass: String,
    @SerializedName("assetIndex") val assetIndex: AssetIndex? = null,
    @SerializedName("assets") val assets: String? = null,
    @SerializedName("downloads") val downloads: Downloads? = null,
    @SerializedName("libraries") val libraries: List<Library> = emptyList(),
    @SerializedName("arguments") val arguments: Arguments? = null,
    @SerializedName("minecraftArguments") val minecraftArguments: String? = null,
    @SerializedName("type") val type: String? = null
)

data class AssetIndex(
    @SerializedName("id") val id: String,
    @SerializedName("url") val url: String,
    @SerializedName("totalSize") val totalSize: Long = 0
)

data class Downloads(
    @SerializedName("client") val client: Download? = null,
    @SerializedName("client_mappings") val clientMappings: Download? = null,
    @SerializedName("server") val server: Download? = null
)

data class Download(
    @SerializedName("sha1") val sha1: String,
    @SerializedName("size") val size: Long,
    @SerializedName("url") val url: String
)

data class Library(
    @SerializedName("name") val name: String,
    @SerializedName("downloads") val downloads: LibraryDownloads? = null,
    @SerializedName("rules") val rules: List<Rule>? = null,
    @SerializedName("natives") val natives: Map<String, String>? = null
)

data class LibraryDownloads(
    @SerializedName("artifact") val artifact: Download? = null,
    @SerializedName("classifiers") val classifiers: Map<String, Download>? = null
)

data class Rule(
    @SerializedName("action") val action: String,
    @SerializedName("os") val os: OsRule? = null
)

data class OsRule(@SerializedName("name") val name: String? = null)

data class Arguments(
    @SerializedName("game") val game: List<Any> = emptyList(),
    @SerializedName("jvm") val jvm: List<Any> = emptyList()
)

data class AssetIndexJson(
    @SerializedName("objects") val objects: Map<String, AssetObject> = emptyMap()
)

data class AssetObject(
    @SerializedName("hash") val hash: String,
    @SerializedName("size") val size: Long
)