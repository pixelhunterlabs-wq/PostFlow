package com.pixelhunter.calorietracker

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import java.util.Locale

class VoiceLogActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { KaloriDarkTheme { VoiceLogScreen() } }
    }
}

@Composable
private fun VoiceLogScreen(vm: TrackerViewModel = viewModel()) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var transcript by remember { mutableStateOf("") }
    var parsed by remember { mutableStateOf<List<ParsedVoiceFood>>(emptyList()) }
    var editing by remember { mutableStateOf<ParsedVoiceFood?>(null) }
    var mealType by remember { mutableStateOf("Öğün") }
    var status by remember { mutableStateOf("Mikrofona dokun ve yediğini söyle") }
    var saving by remember { mutableStateOf(false) }

    val speechLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val text = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull().orEmpty()
        if (text.isBlank()) {
            status = "Ses algılanamadı veya işlem iptal edildi. Tekrar deneyebilirsin."
        } else {
            transcript = text
            parsed = parseVoiceFoods(text)
            status = if (parsed.isEmpty()) "Tanıdığım bir yiyecek bulunamadı; daha kısa ve gram belirterek tekrar dene" else "${parsed.size} yiyecek bulundu"
        }
    }

    fun startListening() {
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            status = "Bu cihazda konuşma tanıma hizmeti kullanılamıyor"
            return
        }
        runCatching {
            speechLauncher.launch(
                Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.forLanguageTag("tr-TR").toLanguageTag())
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "tr-TR")
                    putExtra(RecognizerIntent.EXTRA_PROMPT, "Örn: 2 yemek kaşığı pilav ve 1 bardak ayran")
                }
            )
        }.onFailure {
            status = "Konuşma tanıma açılamadı. Google ses tanıma hizmetini kontrol et."
        }
    }

    val micPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) startListening() else status = "Mikrofon izni verilmedi"
    }

    Scaffold(
        containerColor = KaloriBackground,
        topBar = {
            TopAppBar(
                title = { Text("Sesle Yemek Ekle", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = KaloriBackground, titleContentColor = KaloriText)
            )
        }
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 40.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = KaloriSurface), shape = RoundedCornerShape(20.dp)) {
                    Column(Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Filled.Mic, null, tint = KaloriGreen, modifier = Modifier.size(48.dp))
                        Spacer(Modifier.height(10.dp))
                        Text("“150 gram tavuk, 2 yemek kaşığı pilav ve 1 bardak ayran”", color = KaloriMuted)
                        Spacer(Modifier.height(14.dp))
                        Button(onClick = {
                            if (context.checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) startListening()
                            else micPermission.launch(Manifest.permission.RECORD_AUDIO)
                        }, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Filled.Mic, null)
                            Spacer(Modifier.width(8.dp))
                            Text("Konuşmaya başla")
                        }
                        Text(status, color = KaloriMuted, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            item {
                Card(colors = CardDefaults.cardColors(containerColor = KaloriSurfaceAlt)) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Duyulan metin • düzenleyebilirsin", color = KaloriMuted, style = MaterialTheme.typography.labelMedium)
                        OutlinedTextField(
                            value = transcript,
                            onValueChange = { transcript = it },
                            label = { Text("Yemeklerini söyle veya yaz") },
                            placeholder = { Text("Örnek: 2 yemek kaşığı pilav ve 1 bardak ayran") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2,
                            maxLines = 4
                        )
                        OutlinedButton(
                            enabled = transcript.isNotBlank(),
                            onClick = {
                                parsed = parseVoiceFoods(transcript)
                                status = if (parsed.isEmpty()) "Tanıdığım yiyecek bulunamadı. Yiyecek adını ve miktarını kontrol et." else "${parsed.size} yiyecek bulundu; kaydetmeden önce porsiyonları kontrol et."
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Metni çözümle")
                        }
                    }
                }
            }

            if (parsed.isNotEmpty()) {
                item {
                    Text("Öğün", fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Kahvaltı", "Öğle", "Akşam", "Atıştırmalık").forEach { option ->
                            FilterChip(selected = mealType == option, onClick = { mealType = option }, label = { Text(option) })
                        }
                    }
                }
                items(parsed, key = { it.originalSegment }) { item ->
                    Card(onClick = { editing = item }, colors = CardDefaults.cardColors(containerColor = KaloriSurface)) {
                        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Restaurant, null, tint = KaloriGreen)
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(item.food.name, fontWeight = FontWeight.Bold)
                                Text("${item.grams.toInt()} g • ${item.calories.toInt()} kcal", color = KaloriMuted)
                                item.portionNote?.let { Text(it, color = KaloriGreen, style = MaterialTheme.typography.labelSmall) }
                                if (item.needsPortionReview) Text("Porsiyon miktarı kontrol edilmeli", color = KaloriYellow, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
                item {
                    Button(
                        onClick = {
                            if (saving) return@Button
                            val foods = parsed.toList()
                            if (foods.any { !isValidVoiceFood(it) }) {
                                status = "Geçersiz porsiyon veya kalori var. Yiyecekleri düzelt."
                            } else {
                                saving = true
                                vm.addVoiceFoods(foods, mealType) { success, message ->
                                    status = message
                                    saving = false
                                    if (success) parsed = emptyList()
                                }
                            }
                        },
                        enabled = !saving && parsed.isNotEmpty() && parsed.all(::isValidVoiceFood),
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = KaloriGreen, contentColor = Color.Black)
                    ) { Text(if (saving) "Kaydediliyor..." else "Tümünü günlüğe ekle", fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
    editing?.let { item -> VoiceFoodEditDialog(item, { editing = null }, { updated -> parsed = parsed.map { if (it === item) updated else it }; editing = null }, { parsed = parsed.filterNot { it === item }; editing = null }) }
}

@Composable
private fun VoiceFoodEditDialog(item: ParsedVoiceFood, onDismiss: () -> Unit, onSave: (ParsedVoiceFood) -> Unit, onRemove: () -> Unit) {
    var value by remember(item) { mutableStateOf(item) }
    fun updateNumber(text: String, change: (Double) -> ParsedVoiceFood) {
        text.replace(',', '.').toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0 && it <= 10_000 }?.let { value = change(it) }
    }
    AlertDialog(onDismissRequest = onDismiss, containerColor = KaloriDialog, title = { Text("Ses sonucunu düzenle", color = KaloriText) }, text = { Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        OutlinedTextField(value.food.name, { name -> value = value.copy(food = value.food.copy(name = name)) }, label = { Text("Yemek adı") })
        OutlinedTextField(value.grams.toString(), { updateNumber(it) { grams -> if (grams > 0) scaleVoiceFood(value, grams) else value.copy(grams = 0.0, calories = 0.0, protein = 0.0, carbs = 0.0, fat = 0.0) } }, label = { Text("Gram") })
        OutlinedTextField(value.calories.toString(), { updateNumber(it) { n -> value.copy(calories = n) } }, label = { Text("Kalori") })
        OutlinedTextField(value.protein.toString(), { updateNumber(it) { n -> value.copy(protein = n) } }, label = { Text("Protein") })
        OutlinedTextField(value.carbs.toString(), { updateNumber(it) { n -> value.copy(carbs = n) } }, label = { Text("Karbonhidrat") })
        OutlinedTextField(value.fat.toString(), { updateNumber(it) { n -> value.copy(fat = n) } }, label = { Text("Yağ") })
    } }, confirmButton = { Button(enabled = isValidVoiceFood(value), onClick = { onSave(value) }) { Text("Kaydet") } }, dismissButton = { Row { TextButton(onClick = onRemove) { Text("Listeden çıkar", color = KaloriDanger) }; TextButton(onClick = onDismiss) { Text("Vazgeç", color = KaloriMuted) } } })
}
