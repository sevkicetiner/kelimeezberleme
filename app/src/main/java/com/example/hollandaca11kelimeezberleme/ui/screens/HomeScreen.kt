package com.example.hollandaca11kelimeezberleme.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.shadow
import android.content.Context

@Composable
fun HomeScreen(
    onStartLearning: () -> Unit,
    onViewProgress: () -> Unit,
    onViewFavorites: () -> Unit,
    onViewSettings: () -> Unit,
    onViewLearnedWords: () -> Unit,
    onViewReviewWords: () -> Unit
) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    
    // Koyu mod ayarını oku
    val isDarkMode = remember {
        context.getSharedPreferences("settings", Context.MODE_PRIVATE)
            .getBoolean("dark_mode", false)
    }
    
    // Ekran boyutuna göre responsive değerler
    val screenHeight = configuration.screenHeightDp
    val screenWidth = configuration.screenWidthDp
    
    // Responsive spacing ve boyutlar
    val topPadding = if (screenHeight < 600) 4.dp else if (screenHeight < 800) 8.dp else 12.dp
    val horizontalPadding = if (screenWidth < 360) 12.dp else if (screenWidth < 480) 16.dp else 20.dp
    val titleFontSize = if (screenWidth < 360) 24.sp else if (screenWidth < 480) 28.sp else 32.sp
    val titleLineHeight = if (screenWidth < 360) 30.sp else if (screenWidth < 480) 35.sp else 40.sp
    val buttonHeight = if (screenHeight < 600) 44.dp else 48.dp
    val cardSpacing = if (screenHeight < 600) 12.dp else if (screenHeight < 800) 16.dp else 20.dp
    val buttonSpacing = if (screenHeight < 600) 12.dp else 16.dp
    
    // Günlük hedefi SharedPreferences'dan oku
    fun loadDailyGoal(): Int {
        val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
        return prefs.getInt("daily_goal", 0) // 0 = soru işareti
    }
    
    // Öğrenilen kelime sayısını oku
    fun loadLearnedWordsCount(): Int {
        val prefs = context.getSharedPreferences("learned_words", Context.MODE_PRIVATE)
        val learnedWordIds = prefs.getStringSet("learned_word_ids", emptySet())?.mapNotNull { it.toIntOrNull() }?.toSet() ?: emptySet()
        return learnedWordIds.size
    }
    
    // Başarı streak sistemini oku
    fun loadSuccessStreak(): Int {
        val prefs = context.getSharedPreferences("progress", Context.MODE_PRIVATE)
        return prefs.getInt("success_streak", 0)
    }
    
    // Son çalışma tarihini oku
    fun loadLastStudyDate(): String {
        val prefs = context.getSharedPreferences("progress", Context.MODE_PRIVATE)
        return prefs.getString("last_study_date", "") ?: ""
    }
    
    // Bugün öğrenilen kelime sayısını oku
    fun loadTodayLearnedCount(): Int {
        val prefs = context.getSharedPreferences("progress", Context.MODE_PRIVATE)
        return prefs.getInt("today_learned_count", 0)
    }
    
    // Başarı streak sistemini kaydet
    fun saveSuccessStreak(streak: Int) {
        val prefs = context.getSharedPreferences("progress", Context.MODE_PRIVATE)
        prefs.edit().putInt("success_streak", streak).apply()
    }
    
    // Son çalışma tarihini kaydet
    fun saveLastStudyDate(date: String) {
        val prefs = context.getSharedPreferences("progress", Context.MODE_PRIVATE)
        prefs.edit().putString("last_study_date", date).apply()
    }
    
    // Bugün öğrenilen kelime sayısını kaydet
    fun saveTodayLearnedCount(count: Int) {
        val prefs = context.getSharedPreferences("progress", Context.MODE_PRIVATE)
        prefs.edit().putInt("today_learned_count", count).apply()
    }
    
    // Başarı streak sistemini kontrol et ve güncelle
    fun checkAndUpdateStreak() {
        val today = java.time.LocalDate.now().toString()
        val lastStudyDate = loadLastStudyDate()
        val currentStreak = loadSuccessStreak()
        val todayLearnedCount = loadTodayLearnedCount()
        val dailyGoal = loadDailyGoal()
        
        if (lastStudyDate != today) {
            // Bugün henüz çalışılmamış
            if (lastStudyDate.isNotEmpty()) {
                // Dün çalışılmış mı kontrol et
                val yesterday = java.time.LocalDate.now().minusDays(1).toString()
                if (lastStudyDate != yesterday) {
                    // Dün çalışılmamış, streak sıfırla
                    saveSuccessStreak(0)
                }
            }
            // Bugünkü sayacı sıfırla
            saveTodayLearnedCount(0)
        }
        
        // Eğer bugün hedef tamamlandıysa streak artır
        if (todayLearnedCount >= dailyGoal && dailyGoal > 0) {
            if (lastStudyDate != today) {
                // İlk kez bugün hedef tamamlandı
                saveSuccessStreak(currentStreak + 1)
                saveLastStudyDate(today)
            }
        }
    }
    

    
    val dailyGoal = remember { loadDailyGoal() }
    val learnedWordsCount = remember { loadLearnedWordsCount() }
    var successStreak by remember { mutableStateOf(loadSuccessStreak()) }
    
    // Başarı streak sistemini kontrol et
    LaunchedEffect(Unit) {
        checkAndUpdateStreak()
    }
    
    // Her gün streak kontrolü yap ve UI'ı güncelle
    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(60000) // 1 dakika bekle
            checkAndUpdateStreak()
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
            .verticalScroll(rememberScrollState())
            .padding(top = topPadding, start = horizontalPadding, end = horizontalPadding, bottom = horizontalPadding),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Ayarlar ikonu - Sağ üst köşede
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            IconButton(
                onClick = onViewSettings,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    Icons.Default.Settings,
                    contentDescription = "Ayarlar",
                    modifier = Modifier.size(28.dp),
                    tint = if (isDarkMode) Color(0xFFFFFFFF) else Color(0xFF334155) // Koyu modda beyaz
                )
            }
        }
        
        Spacer(modifier = Modifier.height(cardSpacing))
        
        // Başlık
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = if (screenWidth < 360) 4.dp else 8.dp)
                .shadow(
                    elevation = 12.dp,
                    shape = RoundedCornerShape(16.dp),
                    spotColor = Color(0x1A000000)
                ),
            colors = CardDefaults.cardColors(
                containerColor = if (isDarkMode) Color(0x80FFFFFF) else Color(0xCCFFFFFF) // Koyu modda daha şeffaf
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
                            Text(
                    text = "Hollandaca Kelimeler",
                    fontSize = titleFontSize,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    color = if (isDarkMode) Color(0xFFFFFFFF) else Color(0xFF1E293B), // Koyu modda beyaz
                    lineHeight = titleLineHeight,
                    modifier = Modifier.padding(
                        vertical = if (screenHeight < 600) 16.dp else 20.dp, 
                        horizontal = if (screenWidth < 360) 12.dp else 16.dp
                    )
                )
        }
        
        Spacer(modifier = Modifier.height(cardSpacing))
        

        
        // Hızlı başlangıç butonu
        Button(
            onClick = onStartLearning,
            modifier = Modifier
                .fillMaxWidth()
                .height(buttonHeight)
                .shadow(
                    elevation = 4.dp,
                    shape = RoundedCornerShape(16.dp),
                    spotColor = Color(0x1A000000)
                ),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isDarkMode) Color(0xFF6366F1) else Color(0xFF8B5CF6) // Koyu modda daha açık mor
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                text = "Başla",
                fontSize = if (screenWidth < 360) 16.sp else 18.sp,
                fontWeight = FontWeight.Medium
            )
        }
        
        Spacer(modifier = Modifier.height(buttonSpacing))
        

        
        // İlerleme butonu
        OutlinedButton(
            onClick = onViewProgress,
            modifier = Modifier
                .fillMaxWidth()
                .height(buttonHeight)
                .shadow(
                    elevation = 4.dp,
                    shape = RoundedCornerShape(16.dp),
                    spotColor = Color(0x1A000000)
                ),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = if (isDarkMode) Color(0x80FFFFFF) else Color(0xFFD1E7FF) // Koyu modda şeffaf beyaz
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                text = "İlerleme Durumu",
                fontSize = if (screenWidth < 360) 16.sp else 18.sp,
                fontWeight = FontWeight.Medium,
                color = if (isDarkMode) Color(0xFFFFFFFF) else Color(0xFF1E293B) // Koyu modda beyaz
            )
        }
        
        Spacer(modifier = Modifier.height(buttonSpacing))
        
        // Favori kelimeler butonu
        OutlinedButton(
            onClick = onViewFavorites,
            modifier = Modifier
                .fillMaxWidth()
                .height(buttonHeight)
                .shadow(
                    elevation = 4.dp,
                    shape = RoundedCornerShape(16.dp),
                    spotColor = Color(0x1A000000)
                ),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = if (isDarkMode) Color(0x80FFFFFF) else Color(0xFFD1E7FF) // Koyu modda şeffaf beyaz
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(
                Icons.Default.Favorite,
                contentDescription = null,
                modifier = Modifier.size(if (screenWidth < 360) 20.dp else 24.dp),
                tint = if (isDarkMode) Color(0xFFFFFFFF) else Color(0xFF334155) // Koyu modda beyaz
            )
            Spacer(modifier = Modifier.width(if (screenWidth < 360) 8.dp else 12.dp))
            Text(
                text = "Favori Kelimeler",
                fontSize = if (screenWidth < 360) 16.sp else 18.sp,
                fontWeight = FontWeight.Medium,
                color = if (isDarkMode) Color(0xFFFFFFFF) else Color(0xFF1E293B) // Koyu modda beyaz
            )
        }
        
        Spacer(modifier = Modifier.height(cardSpacing))
        
        // Bilgi kartları
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(if (screenWidth < 360) 6.dp else 8.dp)
        ) {
            // Günlük hedef kartı
            Card(
                modifier = Modifier
                    .weight(1f)
                    .shadow(
                        elevation = 4.dp,
                        shape = RoundedCornerShape(16.dp),
                        spotColor = Color(0x1A000000)
                    ),
                colors = CardDefaults.cardColors(
                    containerColor = if (isDarkMode) Color(0x80FFFFFF) else Color(0xFFD1E7FF) // Koyu modda şeffaf beyaz
                ),
                shape = RoundedCornerShape(16.dp),
                onClick = onViewSettings
            ) {
                Column(
                    modifier = Modifier.padding(if (screenWidth < 360) 6.dp else 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Günlük",
                        fontSize = if (screenWidth < 360) 10.sp else 12.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                        color = if (isDarkMode) Color(0xFFFFFFFF) else Color(0xFF1E293B) // Koyu modda beyaz
                    )
                    
                    Text(
                        text = "Hedef",
                        fontSize = if (screenWidth < 360) 10.sp else 12.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                        color = if (isDarkMode) Color(0xFFFFFFFF) else Color(0xFF1E293B) // Koyu modda beyaz
                    )
                    
                    Spacer(modifier = Modifier.height(if (screenHeight < 600) 4.dp else 6.dp))
                    
                    Text(
                        text = "$dailyGoal kelime",
                        fontSize = if (screenWidth < 360) 14.sp else 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDarkMode) Color(0xFFFFFFFF) else Color(0xFF475569) // Koyu modda beyaz
                    )
                }
            }
            
            // Başarı streak kartı
            Card(
                modifier = Modifier
                    .weight(1f)
                    .shadow(
                        elevation = 4.dp,
                        shape = RoundedCornerShape(16.dp),
                        spotColor = Color(0x1A000000)
                    ),
                colors = CardDefaults.cardColors(
                    containerColor = if (isDarkMode) Color(0x80FFFFFF) else Color(0xFFD1E7FF) // Koyu modda şeffaf beyaz
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(if (screenWidth < 360) 6.dp else 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Başarı",
                        fontSize = if (screenWidth < 360) 10.sp else 12.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                        color = if (isDarkMode) Color(0xFFFFFFFF) else Color(0xFF1E293B) // Koyu modda beyaz
                    )
                    
                    Text(
                        text = "Günü",
                        fontSize = if (screenWidth < 360) 10.sp else 12.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                        color = if (isDarkMode) Color(0xFFFFFFFF) else Color(0xFF1E293B) // Koyu modda beyaz
                    )
                    
                    Spacer(modifier = Modifier.height(if (screenHeight < 360) 4.dp else 6.dp))
                    
                    Text(
                        text = "${loadSuccessStreak()} gün",
                        fontSize = if (screenWidth < 360) 14.sp else 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDarkMode) Color(0xFFFFFFFF) else Color(0xFF475569) // Koyu modda beyaz
                    )
                }
            }
            
            // Toplam öğrenilen kartı
            Card(
                modifier = Modifier
                    .weight(1f)
                    .shadow(
                        elevation = 4.dp,
                        shape = RoundedCornerShape(16.dp),
                        spotColor = Color(0x1A000000)
                    ),
                colors = CardDefaults.cardColors(
                    containerColor = if (isDarkMode) Color(0x80FFFFFF) else Color(0xFFD1E7FF) // Koyu modda şeffaf beyaz
                ),
                shape = RoundedCornerShape(16.dp),
                onClick = onViewLearnedWords
            ) {
                Column(
                    modifier = Modifier.padding(if (screenWidth < 360) 6.dp else 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Öğrenilen",
                        fontSize = if (screenWidth < 360) 10.sp else 12.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                        color = if (isDarkMode) Color(0xFFFFFFFF) else Color(0xFF1E293B) // Koyu modda beyaz
                    )
                    
                    Text(
                        text = "kelime",
                        fontSize = if (screenWidth < 360) 10.sp else 12.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                        color = if (isDarkMode) Color(0xFFFFFFFF) else Color(0xFF1E293B) // Koyu modda beyaz
                    )
                    
                    Spacer(modifier = Modifier.height(if (screenHeight < 600) 4.dp else 6.dp))
                    
                    Text(
                        text = "$learnedWordsCount",
                        fontSize = if (screenWidth < 360) 14.sp else 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDarkMode) Color(0xFFFFFFFF) else Color(0xFF475569) // Koyu modda beyaz
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(buttonSpacing))
        
        // Tekrar edilecek kelimeler kartı
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 4.dp,
                    shape = RoundedCornerShape(16.dp),
                    spotColor = Color(0x1A000000)
                ),
            colors = CardDefaults.cardColors(
                containerColor = if (isDarkMode) Color(0x80FFFFFF) else Color(0xFFD1E7FF) // Koyu modda şeffaf beyaz
            ),
            shape = RoundedCornerShape(16.dp),
            onClick = onViewReviewWords
        ) {
            Row(
                modifier = Modifier.padding(if (screenWidth < 360) 12.dp else 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Tekrar Edilecek",
                        fontSize = if (screenWidth < 360) 14.sp else 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (isDarkMode) Color(0xFFFFFFFF) else Color(0xFF1E293B) // Koyu modda beyaz
                    )
                    
                    Spacer(modifier = Modifier.height(if (screenHeight < 600) 3.dp else 4.dp))
                    
                    Text(
                        text = "${com.example.hollandaca11kelimeezberleme.data.WordRepository.getReviewWordsCount(context)} kelime",
                        fontSize = if (screenWidth < 360) 16.sp else 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDarkMode) Color(0xFFFFFFFF) else Color(0xFF475569) // Koyu modda beyaz
                    )
                }
                
                Text(
                    text = "→",
                    fontSize = if (screenWidth < 360) 20.sp else 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isDarkMode) Color(0xFFFFFFFF) else Color(0xFF334155) // Koyu modda beyaz
                )
            }
        }
        
        Spacer(modifier = Modifier.height(buttonSpacing))
        
        // Motivasyon mesajı
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 4.dp,
                    shape = RoundedCornerShape(16.dp),
                    spotColor = Color(0x1A000000)
                ),
            colors = CardDefaults.cardColors(
                containerColor = if (isDarkMode) Color(0x80FFFFFF) else Color(0xFFD1E7FF) // Koyu modda şeffaf beyaz
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(if (screenWidth < 360) 12.dp else 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "💪 Her gün birkaç kelime öğren!",
                    fontSize = if (screenWidth < 360) 14.sp else 16.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    color = if (isDarkMode) Color(0xFFFFFFFF) else Color(0xFF1E293B) // Koyu modda beyaz
                )
                
                Spacer(modifier = Modifier.height(if (screenHeight < 600) 6.dp else 8.dp))
                
                Text(
                    text = "Hollandaca becerilerini geliştirmek için düzenli çalışmak önemli.",
                    fontSize = if (screenWidth < 360) 12.sp else 14.sp,
                    textAlign = TextAlign.Center,
                    color = if (isDarkMode) Color(0xFFFFFFFF) else Color(0xFF475569) // Koyu modda beyaz
                )
            }
        }
    }
}
