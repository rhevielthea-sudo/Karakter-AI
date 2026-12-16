package com.example.karakterai

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

private const val API_BASE = "http://10.0.2.2:8000" // Emulator -> host machine. Replace for deployed server.

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme(colorScheme = lightColorScheme(primary = Color(0xFF6655A5))) { CharacterApp() } }
    }
}

data class ChatMessage(val text: String, val fromUser: Boolean)

@Composable
fun CharacterApp() {
    var photo by remember { mutableStateOf<Uri?>(null) }
    var characterName by remember { mutableStateOf("Alya") }
    var personality by remember { mutableStateOf("Ramah, cerdas, dan santai") }
    var draft by remember { mutableStateOf("") }
    var created by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("Unggah foto untuk membuat karakter.") }
    val messages = remember { mutableStateListOf(ChatMessage("Hai! Aku Alya. Setelah karakter dibuat, kita bisa mulai ngobrol.", false)) }
    val scope = rememberCoroutineScope()
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { photo = it }

    Column(Modifier.fillMaxSize().background(Color(0xFFF7F6FA)).padding(16.dp)) {
        Text("Karakter AI", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text("Teman virtual dengan tampilan realistis", color = Color.Gray)
        Spacer(Modifier.height(14.dp))

        if (!created) {
            Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    if (photo != null) {
                        AsyncImage(model = photo, contentDescription = "Foto karakter",
                            modifier = Modifier.size(148.dp).clip(CircleShape))
                    } else {
                        Box(Modifier.size(148.dp).clip(CircleShape).background(Color(0xFFE8E3F2)),
                            contentAlignment = Alignment.Center) {
                            Text("FOTO", color = Color(0xFF6655A5), fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    OutlinedButton(onClick = { picker.launch("image/*") }) {
                        Icon(Icons.Default.Add, null); Spacer(Modifier.width(6.dp)); Text("Pilih foto")
                    }
                    OutlinedTextField(value = characterName, onValueChange = { characterName = it },
                        label = { Text("Nama karakter") }, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = personality, onValueChange = { personality = it },
                        label = { Text("Kepribadian") }, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = {
                        if (photo == null) { status = "Pilih foto terlebih dahulu."; return@Button }
                        created = true
                        status = "Karakter lokal dibuat. Sambungkan backend untuk membuat avatar AI."
                        messages.add(ChatMessage("Halo, aku $characterName. $personality", false))
                    }, modifier = Modifier.fillMaxWidth()) { Text("Buat karakter") }
                    Text(status, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
                }
            }
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (photo != null) AsyncImage(model = photo, contentDescription = null,
                    modifier = Modifier.size(52.dp).clip(CircleShape))
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(characterName, fontWeight = FontWeight.Bold)
                    Text(personality, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
                }
                Spacer(Modifier.weight(1f))
                TextButton(onClick = { created = false }) { Text("Edit") }
            }
            Spacer(Modifier.height(12.dp))
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(messages) { msg ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement =
                        if (msg.fromUser) Arrangement.End else Arrangement.Start) {
                        Surface(color = if (msg.fromUser) Color(0xFFE8E1FA) else Color.White,
                            shape = RoundedCornerShape(16.dp), modifier = Modifier.widthIn(max = 300.dp)) {
                            Text(msg.text, Modifier.padding(12.dp))
                        }
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(value = draft, onValueChange = { draft = it },
                    modifier = Modifier.weight(1f), placeholder = { Text("Tulis pesan...") },
                    shape = RoundedCornerShape(24.dp), singleLine = true)
                Spacer(Modifier.width(8.dp))
                IconButton(enabled = draft.isNotBlank() && !busy, onClick = {
                    val userText = draft.trim()
                    draft = ""
                    messages.add(ChatMessage(userText, true))
                    busy = true
                    scope.launch {
                        val answer = withContext(Dispatchers.IO) {
                            runCatching { sendChat(characterName, personality, userText) }
                                .getOrElse { "Belum terhubung ke server AI. Jalankan backend dan periksa alamat API." }
                        }
                        messages.add(ChatMessage(answer, false))
                        busy = false
                    }
                }) { Icon(Icons.Default.Send, contentDescription = "Kirim") }
            }
            if (busy) Text("Karakter sedang mengetik…", color = Color.Gray)
        }
    }
}

private fun sendChat(name: String, personality: String, message: String): String {
    val json = JSONObject().put("character_name", name)
        .put("personality", personality).put("message", message)
    val body = json.toString().toRequestBody("application/json".toMediaType())
    val request = Request.Builder().url("$API_BASE/chat").post(body).build()
    OkHttpClient().newCall(request).execute().use { response ->
        if (!response.isSuccessful) error("HTTP ${response.code}")
        return JSONObject(response.body?.string().orEmpty()).optString("reply", "Tidak ada jawaban.")
    }
}
