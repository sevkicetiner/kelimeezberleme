package com.example.hollandaca11kelimeezberleme.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import android.content.Context

@Composable
fun ProgressScreen(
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
    
    // Gerçek verileri oku
    fun loadProgressData(): Pair<Int, Int> {
        val prefs = context.getSharedPreferences("learned_words", Context.MODE_PRIVATE)
        val learnedWordIds = prefs.getStringSet("learned_word_ids", emptySet())?.mapNotNull { it.toIntOrNull() }?.toSet() ?: emptySet()
        val learnedWords = learnedWordIds.size
        val totalWords = 1500 // Toplam kelime sayısı (1500 kelime)
        return Pair(learnedWords, totalWords)
    }
    
    val (learnedWords, totalWords) = remember { loadProgressData() }
    val totalProgress = if (totalWords > 0) learnedWords.toFloat() / totalWords else 0f
    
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
        // Basit üst bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = topPadding, start = horizontalPadding, end = horizontalPadding, bottom = horizontalPadding),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.Default.ArrowBack, 
                    contentDescription = "Geri",
                    tint = if (isDarkMode) Color(0xFFFFFFFF) else Color(0xFF1E293B) // Koyu modda beyaz
                )
            }
            Spacer(modifier = Modifier.width(horizontalPadding))
            Text(
                text = "İlerleme Durumu",
                fontSize = titleFontSize,
                fontWeight = FontWeight.Bold,
                color = if (isDarkMode) Color(0xFFFFFFFF) else Color(0xFF1E293B) // Koyu modda beyaz
            )
        }
        
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontalPadding),
            verticalArrangement = Arrangement.spacedBy(cardSpacing)
        ) {
            // Genel ilerleme kartı
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Genel İlerleme",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDarkMode) Color(0xFFFFFFFF) else MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        // Dairesel ilerleme göstergesi
                        Box(
                            modifier = Modifier.size(120.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                progress = totalProgress,
                                modifier = Modifier.size(120.dp),
                                strokeWidth = 12.dp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "${(totalProgress * 100).toInt()}%",
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDarkMode) Color(0xFFFFFFFF) else MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = "$learnedWords kelime",
                                    fontSize = 14.sp,
                                    color = if (isDarkMode) Color(0xFFFFFFFF) else MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        // İstatistikler
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "$learnedWords",
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDarkMode) Color(0xFFFFFFFF) else MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = "Öğrenilen",
                                    fontSize = 12.sp,
                                    color = if (isDarkMode) Color(0xFFFFFFFF) else MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "$totalWords",
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDarkMode) Color(0xFFFFFFFF) else MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = "Toplam",
                                    fontSize = 12.sp,
                                    color = if (isDarkMode) Color(0xFFFFFFFF) else MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                }
            }
            
            // Motivasyon mesajı
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.Star,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Text(
                            text = if (learnedWords > 0) "Harika İlerliyorsun!" else "Henüz Başlamadın",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Text(
                            text = if (learnedWords > 0) 
                                "Her gün birkaç kelime öğrenerek Hollandaca becerilerini geliştiriyorsun." 
                            else 
                                "İlk kelimelerini öğrenmeye başla ve ilerlemeni gör!",
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
