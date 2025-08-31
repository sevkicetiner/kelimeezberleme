package com.example.hollandaca11kelimeezberleme.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.background
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalConfiguration
import com.example.hollandaca11kelimeezberleme.data.Word
import com.example.hollandaca11kelimeezberleme.tts.TTSManager
import android.content.Context
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun ReviewWordsScreen(
    words: List<Word>,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    
    // Responsive değerler
    val screenHeight = configuration.screenHeightDp
    val screenWidth = configuration.screenWidthDp
    val topPadding = if (screenHeight < 600) 32.dp else if (screenHeight < 800) 40.dp else 48.dp
    val horizontalPadding = if (screenWidth < 360) 12.dp else if (screenWidth < 480) 16.dp else 20.dp
    val titleFontSize = if (screenWidth < 360) 18.sp else if (screenWidth < 480) 20.sp else 22.sp
    val cardSpacing = if (screenHeight < 600) 12.dp else if (screenHeight < 800) 16.dp else 20.dp
    
    // Koyu mod ayarını oku
    val isDarkMode = remember {
        context.getSharedPreferences("settings", Context.MODE_PRIVATE)
            .getBoolean("dark_mode", false)
    }
    var currentIndex by remember { mutableStateOf(0) }
    var showAnswer by remember { mutableStateOf(false) }
    var learnedWords by remember { mutableStateOf(mutableSetOf<Int>()) }
    
    // Mevcut kelime
    val currentWord = if (words.isNotEmpty() && currentIndex < words.size) words[currentIndex] else null
    
    // TTS için state
    var isTTSReady by remember { mutableStateOf(false) }
    val ttsManager = remember { TTSManager(context) }
    
    // Coroutine scope'u hatırla
    val coroutineScope = rememberCoroutineScope()
    
    // Otomatik seslendirme ayarını oku
    val autoSpeakEnabled = remember {
        context.getSharedPreferences("settings", Context.MODE_PRIVATE)
            .getBoolean("auto_speak_enabled", true)
    }
    
    // Başarı streak sistemini güncelle
    fun updateStreak() {
        val progressPrefs = context.getSharedPreferences("progress", Context.MODE_PRIVATE)
        val settingsPrefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
        
        val today = java.time.LocalDate.now().toString()
        val lastStudyDate = progressPrefs.getString("last_study_date", "") ?: ""
        val currentStreak = progressPrefs.getInt("success_streak", 0)
        val todayLearnedCount = progressPrefs.getInt("today_learned_count", 0)
        val dailyGoal = settingsPrefs.getInt("daily_goal", 0)
        
        // Bugün öğrenilen kelime sayısını artır
        val newTodayCount = todayLearnedCount + 1
        progressPrefs.edit().putInt("today_learned_count", newTodayCount).apply()
        
        // Eğer hedef tamamlandıysa streak artır
        if (newTodayCount >= dailyGoal && dailyGoal > 0) {
            if (lastStudyDate != today) {
                // İlk kez bugün hedef tamamlandı
                progressPrefs.edit()
                    .putInt("success_streak", currentStreak + 1)
                    .putString("last_study_date", today)
                    .apply()
            }
        }
    }
    
    // TTS'yi başlat
    LaunchedEffect(Unit) {
        ttsManager.initialize { success ->
            isTTSReady = success
            
            // TTS hazır olduğunda ilk kelimeyi seslendir (sadece ayar açıksa)
            if (success && currentWord != null && autoSpeakEnabled) {
                coroutineScope.launch {
                    delay(300) // Kısa gecikme
                    ttsManager.speak(currentWord.dutch)
                }
            }
        }
    }
    
    // TTS cleanup
    DisposableEffect(Unit) {
        onDispose {
            ttsManager.cleanup()
        }
    }
    
    // Kelime değiştiğinde otomatik seslendir
    LaunchedEffect(currentIndex) {
        showAnswer = false
        
        // Yeni kelime geldiğinde otomatik seslendir (sadece ayar açıksa)
        if (isTTSReady && currentWord != null && autoSpeakEnabled) {
            coroutineScope.launch {
                delay(500) // Kısa gecikme ile seslendir
                ttsManager.speak(currentWord.dutch)
            }
        }
    }
    
    if (words.isEmpty()) {
        // Kelime yoksa boş durum göster
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = if (isDarkMode) {
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF0F172A), // Çok koyu mavi-gri
                                Color(0xFF1E293B), // Koyu mavi-gri
                                Color(0xFF334155)  // Orta mavi-gri
                            )
                        )
                    } else {
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF60A5FA), // #60A5FA
                                Color(0xFFA78BFA), // #A78BFA
                                Color(0xFFF9A8D4)  // #F9A8D4
                            )
                        )
                    }
                )
                .padding(horizontalPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Tekrar edilecek kelime bulunamadı",
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Button(onClick = onBack) {
                Text("Ana Sayfaya Dön")
            }
        }
        return
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = if (isDarkMode) {
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF0F172A), // Çok koyu mavi-gri
                            Color(0xFF1E293B), // Koyu mavi-gri
                            Color(0xFF334155)  // Orta mavi-gri
                        )
                    )
                } else {
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF60A5FA), // #60A5FA
                            Color(0xFFA78BFA), // #A78BFA
                            Color(0xFFF9A8D4)  // #F9A8D4
                        )
                    )
                }
            )
                            .padding(horizontalPadding)
    ) {
        // Üst bar - Geri butonu ve ilerleme
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = "Geri",
                    modifier = Modifier.size(24.dp)
                )
            }
            
            Text(
                text = "Tekrar Çalışması",
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium
            )
            
            Text(
                text = "${currentIndex + 1}/${words.size}",
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        // Kelime kartı
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                // TTS Play tuşu - Sağ üst köşede
                if (isTTSReady) {
                    IconButton(
                        onClick = { 
                            currentWord?.let { ttsManager.speak(it.dutch) }
                        },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(16.dp)
                            .size(40.dp)
                    ) {
                        Icon(
                            Icons.Default.PlayArrow,
                            contentDescription = "Seslendir",
                            tint = if (isDarkMode) Color(0xFFFFFFFF) else Color(0xFF6366F1),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                currentWord?.let { word ->
                    if (!showAnswer) {
                        // Soru tarafı
                        Text(
                            text = "Bu kelimeyi hatırlıyor musun?",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        
                        Spacer(modifier = Modifier.height(32.dp))
                        
                        Text(
                            text = word.dutch,
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Text(
                            text = "Türkçe karşılığını düşün ve cevabı görmek için dokun",
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        // Cevap tarafı
                        Text(
                            text = word.dutch,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        Text(
                            text = word.turkish,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.primary
                        )
                        

                    }
                }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Alt butonlar
        currentWord?.let { word ->
            if (!showAnswer) {
                // Cevabı göster butonu
                Button(
                    onClick = { showAnswer = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                ) {
                    Text(
                        text = "Cevabı Göster",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            } else {
                // Cevap gösterildikten sonra Sonra Tekrar ve Öğrendim butonları
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Sonra Tekrar butonu
                    OutlinedButton(
                        onClick = {
                            // Kelimeyi tekrar listesinde tut
                            showAnswer = false
                            if (currentIndex < words.size - 1) {
                                currentIndex++
                            } else {
                                // Tüm kelimeler bitti
                                onBack()
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                        )
                    ) {
                        Text(
                            text = "Sonra Tekrar",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                    
                    // Öğrendim butonu
                    Button(
                        onClick = {
                            // Kelimeyi tekrar listesinden çıkar
                            com.example.hollandaca11kelimeezberleme.data.WordRepository.removeFromReviewList(context, word.id)
                            learnedWords.add(word.id)
                            updateStreak() // Başarı streak sistemini güncelle
                            showAnswer = false
                            if (currentIndex < words.size - 1) {
                                currentIndex++
                            } else {
                                // Tüm kelimeler bitti
                                onBack()
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Text(
                            text = "Öğrendim",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}
