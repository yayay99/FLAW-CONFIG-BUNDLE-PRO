package com.flaw.configbundlepro

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF0B1020)
private val Panel = Color(0xFF151D31)
private val Accent = Color(0xFF35D0B0)
private val Muted = Color(0xFF9AA8BF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("flaw_sets", MODE_PRIVATE)
        setContent {
            var tab by remember { mutableStateOf("Beranda") }
            var selectedGame by remember { mutableStateOf("Free Fire") }
            var sets by remember { mutableStateOf<List<String>>(prefs.getStringSet("sets", setOf("Rush MP40", "Ranked M1887"))?.toList()?.sorted() ?: listOf("Rush MP40", "Ranked M1887")) }
            var renameTarget by remember { mutableStateOf<String?>(null) }
            var renameValue by remember { mutableStateOf("") }
            fun persist(next: List<String>) {
                sets = next.distinct().sorted()
                prefs.edit().putStringSet("sets", sets.toSet()).apply()
            }
            MaterialTheme(colorScheme = darkColorScheme(
                background = Ink, surface = Panel, primary = Accent,
                onBackground = Color.White, onSurface = Color.White
            )) {
                Surface(Modifier.fillMaxSize(), color = Ink) {
                    Column(Modifier.fillMaxSize().padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("FLAW", color = Accent, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 4.sp)
                                Text("CONFIG BUNDLE PRO", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black)
                            }
                            Surface(color = Color(0xFF193A3A), shape = RoundedCornerShape(50)) {
                                Text("LOCAL SET", color = Accent, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(Modifier.height(18.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Free Fire", "FF MAX").forEach { game ->
                                FilterChip(selected = selectedGame == game, onClick = { selectedGame = game }, label = { Text(game) })
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            StatCard("GAME", selectedGame, Modifier.weight(1f))
                            StatCard("TOTAL SET", sets.size.toString(), Modifier.weight(1f))
                            StatCard("STATUS", "OFFLINE", Modifier.weight(1f))
                        }
                        Spacer(Modifier.height(16.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("Beranda", "Senjata", "Bundle", "Emote", "Set Saya").forEach { item ->
                                val short = when(item) { "Beranda" -> "Home"; "Senjata" -> "Weapon"; "Bundle" -> "Bundle"; "Emote" -> "Emote"; else -> "My Set" }
                                Surface(
                                    color = if (tab == item) Accent else Panel,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f).clickable { tab = item }
                                ) {
                                    Text(short, color = if (tab == item) Ink else Muted, modifier = Modifier.padding(vertical = 11.dp), fontSize = 10.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                                }
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        when(tab) {
                            "Beranda" -> {
                                Text("PILIH & SIMPAN PRESET", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                                Spacer(Modifier.height(10.dp))
                                Text("Atur koleksi set kamu.", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(8.dp))
                                Text("Kelola preset senjata, bundle karakter, dan emote secara lokal.", color = Muted, fontSize = 13.sp)
                                Spacer(Modifier.height(18.dp))
                                listOf("Weapon Skin", "Character Bundle", "Emote Collection").forEachIndexed { index, title ->
                                    FeatureCard(title, listOf("MP40 • M1887 • AK • SCAR • XM8 • UMP", "Kombinasi bundle karakter favorit", "Daftar emote dan susunan pilihan")[index], listOf(Icons.Default.Shield, Icons.Default.Person, Icons.Default.EmojiEmotions)[index]) { tab = listOf("Senjata", "Bundle", "Emote")[index] }
                                    Spacer(Modifier.height(10.dp))
                                }
                                FeatureCard("Set Saya", "Lihat, ubah nama, dan hapus preset tersimpan", Icons.Default.Collections) { tab = "Set Saya" }
                            }
                            "Senjata" -> Catalog("PILIH KATEGORI SENJATA", listOf("MP40", "M1887", "AK", "SCAR", "XM8", "UMP", "AWM", "M1014"), "Tambah") { name -> persist(sets + name) }
                            "Bundle" -> Catalog("BUNDLE KARAKTER", listOf("Streetwear", "Cyber", "Warrior", "Classic", "Ranked Mix"), "Simpan") { name -> persist(sets + name) }
                            "Emote" -> Catalog("KOLEKSI EMOTE", listOf("Victory", "Dance", "Celebration", "Taunt", "Funny"), "Simpan") { name -> persist(sets + name) }
                            else -> {
                                Text("SET TERSIMPAN", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                                Spacer(Modifier.height(10.dp))
                                if (sets.isEmpty()) Text("Belum ada set. Tambahkan dari menu Senjata, Bundle, atau Emote.", color = Muted)
                                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(sets, key = { it }) { name ->
                                        Surface(color = Panel, shape = RoundedCornerShape(14.dp)) {
                                            Row(Modifier.fillMaxWidth().padding(start = 14.dp, end = 4.dp, top = 6.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                                Text(name, Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                                                IconButton(onClick = { renameTarget = name; renameValue = name }) { Icon(Icons.Default.Edit, "Ubah nama", tint = Accent) }
                                                IconButton(onClick = { persist(sets - name) }) { Icon(Icons.Default.Delete, "Hapus", tint = Color(0xFFFF7777)) }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text("Preset disimpan lokal • Tidak mengubah file game", color = Muted, fontSize = 10.sp)
                    }
                }
                if (renameTarget != null) {
                    AlertDialog(
                        onDismissRequest = { renameTarget = null },
                        title = { Text("Ubah nama set") },
                        text = {
                            OutlinedTextField(
                                value = renameValue,
                                onValueChange = { renameValue = it },
                                singleLine = true,
                                label = { Text("Nama baru") }
                            )
                        },
                        confirmButton = {
                            TextButton(onClick = {
                                val old = renameTarget
                                val newName = renameValue.trim()
                                if (old != null && newName.isNotEmpty()) persist((sets - old) + newName)
                                renameTarget = null
                            }) { Text("Simpan", color = Accent) }
                        },
                        dismissButton = { TextButton(onClick = { renameTarget = null }) { Text("Batal") } }
                    )
                }
            }
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(modifier, color = Panel, shape = RoundedCornerShape(14.dp)) {
        Column(Modifier.padding(11.dp)) {
            Text(label, color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(5.dp))
            Text(value, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun FeatureCard(title: String, detail: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Surface(color = Panel, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = Accent, modifier = Modifier.size(28.dp))
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = Color.White, fontWeight = FontWeight.Bold)
                Text(detail, color = Muted, fontSize = 11.sp)
            }
            Icon(Icons.Default.ChevronRight, null, tint = Muted)
        }
    }
}

@Composable
private fun Catalog(title: String, entries: List<String>, action: String, onAdd: (String) -> Unit) {
    var search by remember { mutableStateOf("") }
    val filtered = entries.filter { it.contains(search.trim(), ignoreCase = true) }
    Text(title, color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
    Spacer(Modifier.height(8.dp))
    OutlinedTextField(
        value = search,
        onValueChange = { search = it },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        placeholder = { Text("Cari item...", color = Muted) },
        leadingIcon = { Icon(Icons.Default.Search, null, tint = Muted) }
    )
    Spacer(Modifier.height(8.dp))
    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(filtered, key = { it }) { entry ->
            Surface(color = Panel, shape = RoundedCornerShape(14.dp)) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(entry, Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                    TextButton(onClick = { onAdd(entry) }) { Text(action, color = Accent, fontSize = 11.sp) }
                }
            }
        }
        if (filtered.isEmpty()) item { Text("Item tidak ditemukan.", color = Muted, modifier = Modifier.padding(12.dp)) }
    }
}
