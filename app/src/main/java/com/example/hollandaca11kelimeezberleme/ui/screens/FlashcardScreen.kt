package com.example.hollandaca11kelimeezberleme.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalConfiguration
import com.example.hollandaca11kelimeezberleme.data.Word
import com.example.hollandaca11kelimeezberleme.tts.TTSManager
import android.content.Context
import androidx.compose.ui.platform.LocalContext
import android.media.AudioManager

@Composable
fun FlashcardScreen(
    words: List<Word>,
    onBack: () -> Unit,
    onWordLearned: (Word) -> Unit,
    categoryName: String = "Kelime Kartları"
) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    
    // Responsive değerler
    val screenHeight = configuration.screenHeightDp
    val screenWidth = configuration.screenWidthDp
    val topPadding = if (screenHeight < 600) 24.dp else if (screenHeight < 800) 28.dp else 32.dp
    val horizontalPadding = if (screenWidth < 360) 8.dp else if (screenWidth < 480) 12.dp else 16.dp
    val titleFontSize = if (screenWidth < 360) 16.sp else if (screenWidth < 480) 18.sp else 20.sp
    val cardSpacing = if (screenHeight < 600) 16.dp else if (screenHeight < 800) 20.dp else 24.dp
    
    // Koyu mod ayarını oku
    val isDarkMode = remember {
        context.getSharedPreferences("settings", Context.MODE_PRIVATE)
            .getBoolean("dark_mode", false)
    }
    
    // Ses seviyesi kontrolü için state
    var showLowVolumeWarning by remember { mutableStateOf(false) }
    

    
    // Öğrenilen kelimeleri SharedPreferences'dan yükle
    fun loadLearnedWords(): Set<Int> {
        val prefs = context.getSharedPreferences("learned_words", Context.MODE_PRIVATE)
        return prefs.getStringSet("learned_word_ids", emptySet())?.mapNotNull { it.toIntOrNull() }?.toSet() ?: emptySet()
    }
    
    // Favori kelimeleri SharedPreferences'dan yükle ve kaydet
    fun loadFavorites(): Set<Int> {
        val prefs = context.getSharedPreferences("favorites", Context.MODE_PRIVATE)
        return prefs.getStringSet("favorite_words", emptySet())?.mapNotNull { it.toIntOrNull() }?.toSet() ?: emptySet()
    }
    
    fun saveFavorites(favorites: Set<Int>) {
        val prefs = context.getSharedPreferences("favorites", Context.MODE_PRIVATE)
        prefs.edit().putStringSet("favorite_words", favorites.map { it.toString() }.toSet()).apply()
    }
    
    // İlerleme verisini güncelle
    fun updateProgress(word: Word) {
        val prefs = context.getSharedPreferences("learned_words", Context.MODE_PRIVATE)
        val currentLearnedIds = prefs.getStringSet("learned_word_ids", emptySet())?.toMutableSet() ?: mutableSetOf()
        
        currentLearnedIds.add(word.id.toString())
        prefs.edit().putStringSet("learned_word_ids", currentLearnedIds).apply()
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
    // Öğrenilmemiş kelimeleri filtrele
    val unlearnedWords = remember { 
        val learnedWordIds = loadLearnedWords()
        words.filter { it.id !in learnedWordIds }
    }
    
    var currentIndex by remember { mutableStateOf(0) }
    var isFlipped by remember { mutableStateOf(false) }
    var showAnswer by remember { mutableStateOf(false) }
    
    // Favori kelimeler için state - SharedPreferences ile kalıcı
    val favoriteWords = remember { mutableStateListOf<Int>().apply { addAll(loadFavorites()) } }
    
    // Mevcut kelime ve favori durumu
    val currentWord = if (unlearnedWords.isNotEmpty() && currentIndex < unlearnedWords.size) unlearnedWords[currentIndex] else null
    val isFavorite = currentWord?.let { favoriteWords.contains(it.id) } ?: false
    
    // TTS için state
    var isTTSReady by remember { mutableStateOf(false) }
    val ttsManager = remember { TTSManager(context) }
    
    // Coroutine scope'u hatırla
    val coroutineScope = rememberCoroutineScope()
    
    // Ses seviyesi kontrolü
    fun checkAudioVolume() {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val currentVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        val maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        
        // Ses seviyesi 2 tık veya daha azsa uyarı göster (yaklaşık %15)
        if (currentVolume <= maxVolume * 0.15) {
            showLowVolumeWarning = true
            // 3 saniye sonra uyarıyı gizle
            coroutineScope.launch {
                delay(3000)
                showLowVolumeWarning = false
            }
        } else {
            // Ses seviyesi yeterliyse uyarıyı gizle
            showLowVolumeWarning = false
        }
    }
    
    // Otomatik seslendirme ayarını oku
    val autoSpeakEnabled = remember {
        context.getSharedPreferences("settings", Context.MODE_PRIVATE)
            .getBoolean("auto_speak_enabled", true)
    }
    
    // TTS'yi başlat
    LaunchedEffect(Unit) {
        ttsManager.initialize { success ->
            isTTSReady = success
            
            // TTS hazır olduğunda ilk kelimeyi seslendir (sadece ayar açıksa)
            if (success && currentWord != null && autoSpeakEnabled) {
                coroutineScope.launch {
                    delay(300) // Kısa gecikme
                    checkAudioVolume() // Ses seviyesi kontrolü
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
    
    // Kelime değiştiğinde animasyonu sıfırla ve otomatik seslendir
    LaunchedEffect(currentIndex) {
        isFlipped = false
        showAnswer = false
        
        // Yeni kelime geldiğinde otomatik seslendir (sadece ayar açıksa)
        if (isTTSReady && currentWord != null && autoSpeakEnabled) {
            coroutineScope.launch {
                delay(500) // Kısa gecikme ile seslendir (kart animasyonu tamamlandıktan sonra)
                checkAudioVolume() // Ses seviyesi kontrolü
                ttsManager.speak(currentWord.dutch)
            }
        }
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
    ) {
        // Basit üst bar - Responsive
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = topPadding, start = horizontalPadding, end = horizontalPadding, bottom = horizontalPadding),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    Icons.Default.ArrowBack, 
                    contentDescription = "Geri",
                    tint = if (isDarkMode) Color(0xFFFFFFFF) else Color(0xFF1E293B), // Koyu modda beyaz
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(horizontalPadding))
            Text(
                text = "Kelime Kartları",
                fontSize = titleFontSize,
                fontWeight = FontWeight.Bold,
                color = if (isDarkMode) Color(0xFFFFFFFF) else Color(0xFF1E293B), // Koyu modda beyaz
                modifier = Modifier.weight(1f)
            )
        }
        
        if (currentWord != null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontalPadding),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                
                // Kelime kartı - Responsive
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 280.dp, max = 350.dp)
                        .clickable { isFlipped = !isFlipped }
                        .shadow(
                            elevation = 12.dp,
                            shape = RoundedCornerShape(16.dp),
                            spotColor = Color(0x1A000000) // rgba(0,0,0,0.1)
                        ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isDarkMode) Color(0x80FFFFFF) else Color(0xCCFFFFFF) // Koyu modda daha şeffaf
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        // Play tuşu - Sağ üst köşede (sadece ön yüzde görünür)
                        if (!isFlipped && isTTSReady) {
                            IconButton(
                                onClick = { 
                                    checkAudioVolume() // Ses seviyesi kontrolü
                                    ttsManager.speak(currentWord.dutch)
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
                        
                        if (!isFlipped) {
                            // Ön yüz - Hollandaca
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "Hollandaca",
                                    fontSize = 16.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(bottom = 12.dp)
                                )
                                Text(
                                    text = currentWord.dutch,
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(bottom = 12.dp),
                                    color = if (isDarkMode) Color(0xFFFFFFFF) else Color(0xFF1E293B) // Koyu modda beyaz
                                )
                                Text(
                                    text = "Çevirmek için dokun",
                                    fontSize = 12.sp,
                                    color = if (isDarkMode) Color(0xFFFFFFFF) else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            // Arka yüz - Türkçe ve okunuş
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Text(
                                    text = "Türkçe",
                                    fontSize = 16.sp,
                                    color = if (isDarkMode) Color(0xFFFFFFFF) else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(bottom = 12.dp)
                                )
                                Text(
                                    text = currentWord.turkish,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(bottom = 12.dp),
                                    color = if (isDarkMode) Color(0xFFFFFFFF) else Color(0xFF1E293B) // Koyu modda beyaz
                                )

                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(cardSpacing))
                
                // Kontrol butonları - Dikey düzen
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Öğrendim/Geri butonu (ortada)
                                Button(
                onClick = { 
                    if (currentIndex < words.size - 1) {
                        // Henüz kelimeler var
                        onWordLearned(currentWord)
                        currentWord?.let { word ->
                            updateProgress(word) // İlerleme verisini güncelle
                            updateStreak() // Başarı streak sistemini güncelle
                        }
                        currentIndex++
                        isFlipped = false
                    } else {
                        // Tüm kelimeler bitti
                        onBack()
                    }
                },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isDarkMode) Color(0xFF8B5CF6) else Color(0xFF6366F1) // Koyu modda daha açık mor
                        )
                    ) {
                        if (currentIndex < unlearnedWords.size - 1) {
                            // Henüz kelimeler var
                            Icon(Icons.Default.Check, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Öğrendim",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (isDarkMode) Color(0xFFFFFFFF) else Color(0xFFFFFFFF) // Her zaman beyaz
                            )
                        } else {
                            // Tüm kelimeler bitti
                            Icon(Icons.Default.ArrowBack, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Geri",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (isDarkMode) Color(0xFFFFFFFF) else Color(0xFFFFFFFF) // Her zaman beyaz
                            )
                        }
                    }
                    
                    // Alt butonlar - Yatay düzen
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Sonra tekrar edeceğim (solda)
                        OutlinedButton(
                            onClick = { 
                                // Kelimeyi tekrar listesine ekle
                                currentWord?.let { word ->
                                    com.example.hollandaca11kelimeezberleme.data.WordRepository.addToReviewList(context, word.id)
                                }
                                if (currentIndex < unlearnedWords.size - 1) {
                                    currentIndex++
                                    isFlipped = false
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (isDarkMode) Color(0x80FFFFFF) else Color(0xCCFFFFFF) // Koyu modda daha şeffaf
                            )
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "Sonra Tekrar", 
                                fontSize = 12.sp,
                                color = if (isDarkMode) Color(0xFFFFFFFF) else Color(0xFF1E293B) // Koyu modda beyaz
                            )
                        }
                        
                        // Favorileme (sağda)
                        OutlinedButton(
                            onClick = { 
                                currentWord?.let { word ->
                                    if (isFavorite) {
                                        favoriteWords.remove(word.id)
                                    } else {
                                        favoriteWords.add(word.id)
                                    }
                                    // Favori listesini SharedPreferences'a kaydet
                                    saveFavorites(favoriteWords.toSet())
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (isDarkMode) Color(0x80FFFFFF) else Color(0xCCFFFFFF) // Koyu modda daha şeffaf
                            )
                        ) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = null, 
                                modifier = Modifier.size(18.dp),
                                tint = if (isFavorite) Color.Red else LocalContentColor.current
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "Favori", 
                                fontSize = 12.sp,
                                color = if (isDarkMode) Color(0xFFFFFFFF) else Color(0xFF1E293B) // Koyu modda beyaz
                            )
                        }
                    }
                }
                
                // Düşük ses uyarısı - Kelime kartının altında
                if (showLowVolumeWarning) {
                    Text(
                        text = "🔊 Düşük ses tespit edildi! Ses seviyesini artırın.",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        color = if (isDarkMode) Color(0xFFFFFFFF) else Color(0xFF1E293B),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = horizontalPadding, vertical = cardSpacing / 2)
                    )
                }
                
                Spacer(modifier = Modifier.height(cardSpacing / 2))
                
                // İlerleme çubuğu
                LinearProgressIndicator(
                    progress = (currentIndex + 1).toFloat() / unlearnedWords.size.toFloat(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = if (isDarkMode) Color(0xFF8B5CF6) else Color(0xFF6366F1) // Koyu modda daha açık mor
                )
                
                Spacer(modifier = Modifier.weight(1f))
                
                // Navigasyon butonları
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = { 
                            if (currentIndex > 0) {
                                currentIndex--
                                isFlipped = false
                            }
                        },
                        enabled = currentIndex > 0,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(Icons.Default.KeyboardArrowLeft, contentDescription = "Önceki", modifier = Modifier.size(24.dp))
                    }
                    
                    IconButton(
                        onClick = { 
                            if (currentIndex < unlearnedWords.size - 1) {
                                currentIndex++
                                isFlipped = false
                            }
                        },
                        enabled = currentIndex < unlearnedWords.size - 1,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(Icons.Default.KeyboardArrowRight, contentDescription = "Sonraki", modifier = Modifier.size(24.dp))
                    }
                }
            }
        } else {
            // Öğrenilmemiş kelime yoksa
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "🎉 Tebrikler!",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDarkMode) Color(0xFFFFFFFF) else Color(0xFF1E293B),
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Text(
                        text = "Bu kategorideki tüm kelimeleri öğrendiniz!",
                        fontSize = 16.sp,
                        textAlign = TextAlign.Center,
                        color = if (isDarkMode) Color(0xFFFFFFFF) else Color(0xFF475569),
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    Button(
                        onClick = onBack,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isDarkMode) Color(0xFF8B5CF6) else Color(0xFF6366F1)
                        )
                    ) {
                        Text("Geri Dön", color = Color.White)
                    }
                }
            }
        }
    }
}
