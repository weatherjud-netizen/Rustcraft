package com.napolejavaon.launcher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { RustcraftApp() }
    }
}

private val Bg = Color(0xFF0E1116)
private val Card = Color(0xFF171C24)
private val Accent = Color(0xFF3DDC84)

@Composable
fun RustcraftApp(vm: LauncherViewModel = viewModel()) {
    val status by vm.status.collectAsState()
    val installed by vm.installed.collectAsState()
    val versions by vm.versions.collectAsState()
    val accounts by vm.accounts.collectAsState()
    var tab by remember { mutableStateOf(0) }
    var ram by remember { mutableStateOf(2048) }
    var loginCode by remember { mutableStateOf("") }

    LaunchedEffect(Unit) { vm.refreshManifest() }

    Column(Modifier.fillMaxSize().background(Bg)) {
        // Header
        Row(
            Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text("RUSTCRAFT", color = Accent, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text("by NapoleonJavaON", color = Color.Gray, fontSize = 12.sp)
            }
            Text("v1.0.0", color = Color.Gray, fontSize = 12.sp)
        }

        TabRow(selectedTabIndex = tab, containerColor = Card, contentColor = Accent) {
            listOf("Home", "Versions", "Accounts", "Settings").forEachIndexed { i, t ->
                Tab(selected = tab == i, onClick = { tab = i }, text = { Text(t) })
            }
        }

        Box(Modifier.weight(1f)) {
            when (tab) {
                0 -> HomeTab(installed, status, ram) { vm.launch(it, ram) }
                1 -> VersionsTab(versions, installed, status) { vm.install(it) }
                2 -> AccountsTab(accounts, loginCode, status,
                    onOffline = { vm.addOfflineAccount(it) },
                    onMicrosoft = { vm.beginMicrosoftLogin { c -> loginCode = c } })
                else -> SettingsTab(ram, status) { ram = it }
            }
        }

        if (status.isNotEmpty()) {
            Surface(color = Card) {
                Text(status, Modifier.padding(12.dp), color = Color.LightGray, fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun HomeTab(installed: List<String>, status: String, ram: Int, onPlay: (String) -> Unit) {
    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Surface(
                Modifier.fillMaxWidth().background(
                    androidx.compose.ui.graphics.Brush.horizontalGradient(
                        listOf(Accent, Color(0xFF2BB36B))
                    ), RoundedCornerShape(16.dp)
                ).padding(20.dp)
            ) {
                Column {
                    Text("RUSTCRAFT", color = Bg, fontSize = 28.sp, fontWeight = FontWeight.Black)
                    Text("Minecraft Java на твоём телефоне", color = Bg, fontSize = 13.sp)
                    Spacer(Modifier.height(6.dp))
                    Text("by NapoleonJavaON", color = Bg, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        item {
            Text("Play", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
        if (installed.isEmpty()) {
            item { Text("No versions installed. Go to Versions tab.", color = Color.Gray) }
        }
        items(installed) { id ->
            Card(
                Modifier.fillMaxWidth().background(Card, RoundedCornerShape(12.dp)).padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(id, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("${ram} MB RAM", color = Color.Gray, fontSize = 12.sp)
                    }
                    Button(
                        onClick = { onPlay(id) },
                        colors = ButtonDefaults.buttonColors(containerColor = Accent)
                    ) { Text("PLAY", color = Bg, fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}

@Composable
fun VersionsTab(versions: List<com.napolejavaon.launcher.data.VersionEntry>, installed: List<String>, status: String, onInstall: (String) -> Unit) {
    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(versions.take(120)) { v ->
            val isIn = installed.contains(v.id)
            Row(
                Modifier.fillMaxWidth().background(Card, RoundedCornerShape(10.dp)).padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(v.id, color = Color.White, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(8.dp))
                        TypeBadge(v.type)
                    }
                    Text(v.type, color = Color.Gray, fontSize = 11.sp)
                }
                if (isIn) {
                    Text("Installed", color = Accent, fontSize = 12.sp)
                } else {
                    OutlinedButton(onClick = { onInstall(v.id) }) { Text("Install") }
                }
            }
        }
    }
}

@Composable
fun AccountsTab(accounts: List<com.napolejavaon.launcher.data.Account>, loginCode: String, status: String,
                onOffline: (String) -> Unit, onMicrosoft: () -> Unit) {
    var name by remember { mutableStateOf("") }
    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { Text("Accounts", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold) }
        item {
            OutlinedTextField(
                value = name, onValueChange = { name = it },
                label = { Text("Offline username") },
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { if (name.isNotBlank()) onOffline(name.trim()) },
                    colors = ButtonDefaults.buttonColors(containerColor = Accent)) { Text("Add offline", color = Bg) }
                OutlinedButton(onClick = { onMicrosoft() }) { Text("Login Microsoft") }
            }
        }
        if (loginCode.isNotEmpty()) {
            item { Text("Open: $loginCode", color = Accent, fontSize = 13.sp) }
        }
        items(accounts) { a ->
            Row(Modifier.fillMaxWidth().background(Card, RoundedCornerShape(10.dp)).padding(12.dp)) {
                Column {
                    Text(a.name, color = Color.White, fontWeight = FontWeight.Bold)
                    Text("${a.type} · ${a.uuid.take(8)}", color = Color.Gray, fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
fun TypeBadge(type: String) {
    val color = when (type.lowercase()) {
        "release" -> Accent
        "snapshot" -> Color(0xFFFFB74D)
        "old_beta", "old_alpha" -> Color(0xFFB39DDB)
        else -> Color.Gray
    }
    Surface(color = color, shape = RoundedCornerShape(6.dp)) {
        Text(
            type.uppercase(),
            Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            color = Bg, fontSize = 9.sp, fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun SettingsTab(ram: Int, status: String, onChange: (Int) -> Unit) {
    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("Settings", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold) }
        item {
            Text("RAM allocation: ${ram} MB", color = Color.LightGray)
            Slider(value = ram.toFloat(), onValueChange = { onChange(it.toInt()) },
                valueRange = 1024f..8192f)
        }
        item {
            Text("Renderer: OpenGL (GL4ES / ANGLE)", color = Color.Gray, fontSize = 12.sp)
            Text("Java runtime: auto-downloaded OpenJDK 17 (aarch64)", color = Color.Gray, fontSize = 12.sp)
            Text("Author: NapoleonJavaON", color = Accent, fontSize = 12.sp)
        }
    }
}