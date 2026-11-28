package com.napolejavaon.launcher

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.napolejavaon.launcher.auth.MicrosoftAuth
import com.napolejavaon.launcher.core.MinecraftInstaller
import com.napolejavaon.launcher.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class LauncherViewModel(app: Application) : AndroidViewModel(app) {

    private val root = File(app.filesDir, "rustcraft")
    private val installer = MinecraftInstaller(root)
    private val runtime = com.napolejavaon.launcher.core.RuntimeManager(root)

    private val _accounts = MutableStateFlow(AccountStore.load())
    val accounts: StateFlow<List<Account>> = _accounts

    private val _installed = MutableStateFlow(installer.listInstalled())
    val installed: StateFlow<List<String>> = _installed

    private val _status = MutableStateFlow("")
    val status: StateFlow<String> = _status

    private val _versions = MutableStateFlow<List<VersionEntry>>(emptyList())
    val versions: StateFlow<List<VersionEntry>> = _versions

    private val _launching = MutableStateFlow(false)
    val launching: StateFlow<Boolean> = _launching

    fun refreshManifest() {
        viewModelScope.launch {
            _status.value = "Loading version manifest…"
            try {
                val m = withContext(Dispatchers.IO) { installer.fetchManifest() }
                _versions.value = m.versions
                _status.value = "Pick a version to install."
            } catch (e: Exception) {
                _status.value = "Error: ${e.message}"
            }
        }
    }

    fun install(id: String) {
        viewModelScope.launch {
            try {
                val entry = _versions.value.firstOrNull { it.id == id }
                    ?: withContext(Dispatchers.IO) { installer.fetchManifest() }
                        .versions.first { it.id == id }
                withContext(Dispatchers.IO) {
                    installer.installVersion(entry) { _status.value = it }
                    installer.downloadDependencies(id) { _status.value = it }
                }
                _installed.value = installer.listInstalled()
                _status.value = "$id installed."
            } catch (e: Exception) {
                _status.value = "Install failed: ${e.message}"
            }
        }
    }

    fun addOfflineAccount(name: String) {
        val uuid = java.util.UUID.nameUUIDFromBytes("OfflinePlayer:$name".toByteArray()).toString()
        val list = _accounts.value.toMutableList()
        list.add(Account(name = name, uuid = uuid, type = AccountType.OFFLINE))
        AccountStore.save(list)
        _accounts.value = list
    }

    fun beginMicrosoftLogin(onCode: (String) -> Unit) {
        viewModelScope.launch {
            _status.value = "Requesting device code…"
            try {
                val dc = withContext(Dispatchers.IO) { MicrosoftAuth.requestDeviceCode() }
                onCode("${dc.verificationUri}  ·  ${dc.userCode}")
                _status.value = "Authorize in browser, then confirm here."
                val tokens = withContext(Dispatchers.IO) { MicrosoftAuth.pollToken(dc.deviceCode) }
                if (tokens != null) {
                    val (name, uuid, _) = withContext(Dispatchers.IO) {
                        MicrosoftAuth.completeFlow(tokens.first)
                    }
                    val list = _accounts.value.toMutableList()
                    list.add(Account(name, uuid, AccountType.MICROSOFT, tokens.first, tokens.second))
                    AccountStore.save(list)
                    _accounts.value = list
                    _status.value = "Logged in as $name"
                } else {
                    _status.value = "Login timed out."
                }
            } catch (e: Exception) {
                _status.value = "Login error: ${e.message}"
            }
        }
    }

    fun launch(id: String, ramMb: Int) {
        if (_launching.value) return
        val account = _accounts.value.firstOrNull()
            ?: run { _status.value = "Add an account first."; return }
        viewModelScope.launch {
            _launching.value = true
            try {
                // 1) ensure a Java runtime is present (download on first run)
                if (!runtime.isInstalled()) {
                    withContext(Dispatchers.IO) { runtime.install { _status.value = it } }
                }
                _status.value = "Building launch command…"
                val cmd = withContext(Dispatchers.IO) {
                    installer.buildLaunchCommand(id, account, runtime.javaBinary().absolutePath, ramMb)
                }
                _status.value = "Launching $id with ${account.name}…"
                // 2) spawn the JVM with the bundled runtime + natives on the path.
                withContext(Dispatchers.IO) {
                    val pb = ProcessBuilder(cmd)
                    pb.environment().putAll(runtime.launchEnvironment())
                    pb.redirectErrorStream(true)
                    val proc = pb.start()
                    // Drain output so the pipe doesn't block; surface first lines.
                    val reader = proc.inputStream.bufferedReader()
                    var lines = 0
                    while (reader.readLine() != null && lines < 20) {
                        lines++
                    }
                    _status.value = "Game process started (pid ${proc.pid()}). " +
                        "Renderer (ANGLE/GL4ES) required for on-screen output."
                }
            } catch (e: Exception) {
                _status.value = "Launch failed: ${e.message}"
            } finally {
                _launching.value = false
            }
        }
    }
}