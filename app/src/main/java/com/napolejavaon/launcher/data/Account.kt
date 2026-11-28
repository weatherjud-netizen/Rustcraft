package com.napolejavaon.launcher.data

import java.io.File

data class Account(
    val name: String,
    val uuid: String,
    val type: AccountType = AccountType.OFFLINE,
    val accessToken: String? = null,
    val refreshToken: String? = null
)

enum class AccountType { OFFLINE, MICROSOFT }

object AccountStore {
    private val file = File(System.getProperty("user.home", "."), ".rustcraft_accounts.json")

    fun load(): MutableList<Account> {
        if (!file.exists()) return mutableListOf()
        return try {
            val arr = com.google.gson.JsonParser.parseString(file.readText()).asJsonArray
            val list = mutableListOf<Account>()
            arr.forEach {
                val o = it.asJsonObject
                list.add(
                    Account(
                        name = o.get("name").asString,
                        uuid = o.get("uuid").asString,
                        type = runCatching { AccountType.valueOf(o.get("type").asString) }.getOrDefault(AccountType.OFFLINE),
                        accessToken = o.get("accessToken")?.takeIf { !it.isJsonNull }?.asString,
                        refreshToken = o.get("refreshToken")?.takeIf { !it.isJsonNull }?.asString
                    )
                )
            }
            list
        } catch (e: Exception) {
            mutableListOf()
        }
    }

    fun save(accounts: List<Account>) {
        val arr = com.google.gson.JsonArray()
        accounts.forEach { a ->
            val o = com.google.gson.JsonObject()
            o.addProperty("name", a.name)
            o.addProperty("uuid", a.uuid)
            o.addProperty("type", a.type.name)
            a.accessToken?.let { o.addProperty("accessToken", it) }
            a.refreshToken?.let { o.addProperty("refreshToken", it) }
            arr.add(o)
        }
        file.writeText(arr.toString())
    }
}