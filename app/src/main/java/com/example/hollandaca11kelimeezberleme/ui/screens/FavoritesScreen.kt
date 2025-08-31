package com.example.hollandaca11kelimeezberleme.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalConfiguration
import com.example.hollandaca11kelimeezberleme.data.Word
import android.content.Context
import androidx.compose.ui.platform.LocalContext
import com.example.hollandaca11kelimeezberleme.data.WordRepository

@Composable
fun FavoritesScreen(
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
    
    // Favori kelimeleri SharedPreferences'dan yükle
    fun loadFavorites(): Set<Int> {
        val prefs = context.getSharedPreferences("favorites", Context.MODE_PRIVATE)
        return prefs.getStringSet("favorite_words", emptySet())?.mapNotNull { it.toIntOrNull() }?.toSet() ?: emptySet()
    }
    
    // Favori kelimeleri yükle ve Word objelerine dönüştür
    val favoriteWords = remember { 
        val favoriteIds = loadFavorites()
        val allWords = WordRepository.getWords()
        mutableStateListOf<Word>().apply {
            addAll(allWords.filter { it.id in favoriteIds })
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
                text = "Favori Kelimeler",
                fontSize = titleFontSize,
                fontWeight = FontWeight.Bold,
                color = if (isDarkMode) Color(0xFFFFFFFF) else Color(0xFF1E293B) // Koyu modda beyaz
            )
        }
        
        if (favoriteWords.isEmpty()) {
            // Favori kelime yoksa
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        Icons.Default.Favorite,
                        contentDescription = null,
                        modifier = Modifier.size(80.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    Text(
                        text = "Henüz Favori Kelime Yok",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Text(
                        text = "Kelime çalışırken kalp ikonuna tıklayarak kelimeleri favorilere ekleyebilirsin.",
                        fontSize = 16.sp,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    
                    Spacer(modifier = Modifier.height(32.dp))
                    
                    Button(
                        onClick = onBack,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Kelime Çalışmaya Başla")
                    }
                }
            }
        } else {
            // Favori kelimeler listesi
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(favoriteWords) { word ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = word.dutch,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                
                                Spacer(modifier = Modifier.height(8.dp))
                                
                                Text(
                                    text = word.turkish,
                                    fontSize = 16.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                
                                Spacer(modifier = Modifier.height(4.dp))
                                
                                Text(
                                    text = word.pronunciation,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontStyle = FontStyle.Italic
                                )
                            }
                            
                            // Favoriden çıkar butonu
                            IconButton(
                                onClick = {
                                    // Kelimeyi favorilerden çıkar
                                    favoriteWords.remove(word)
                                    
                                    // SharedPreferences'dan da kaldır
                                    val prefs = context.getSharedPreferences("favorites", Context.MODE_PRIVATE)
                                    val currentFavorites = prefs.getStringSet("favorite_words", emptySet())?.mapNotNull { it.toIntOrNull() }?.toMutableSet() ?: mutableSetOf()
                                    currentFavorites.remove(word.id)
                                    prefs.edit().putStringSet("favorite_words", currentFavorites.map { it.toString() }.toSet()).apply()
                                }
                            ) {
                                Icon(
                                    Icons.Default.Favorite,
                                    contentDescription = "Favorilerden çıkar",
                                    tint = Color.Red,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
