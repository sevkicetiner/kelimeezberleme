package com.example.hollandaca11kelimeezberleme

import android.os.Bundle
import android.content.Context
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.LaunchedEffect
import android.widget.Toast
import com.example.hollandaca11kelimeezberleme.ui.theme.Hollandaca11KelimeEzberlemeTheme
import com.example.hollandaca11kelimeezberleme.ui.screens.*
import com.example.hollandaca11kelimeezberleme.data.WordRepository
import com.example.hollandaca11kelimeezberleme.data.Word

class MainActivity : ComponentActivity() {
    companion object {
        private const val NOTIFICATION_PERMISSION_REQUEST_CODE = 100
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Bildirim izni kontrolü
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    NOTIFICATION_PERMISSION_REQUEST_CODE
                )
            }
        }
        
        setContent {
            App()
        }
    }
}

@Composable
fun App() {
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Home) }
    var currentWords by remember { mutableStateOf<List<Word>>(emptyList()) }
    
    // Çift geri tuş kontrolü için state
    var backPressedTime by remember { mutableStateOf(0L) }
    
    // Koyu mod ayarını oku ve değişiklikleri dinle
    val context = LocalContext.current
    var isDarkMode by remember { 
        mutableStateOf(
            context.getSharedPreferences("settings", Context.MODE_PRIVATE)
                .getBoolean("dark_mode", false)
        )
    }
    
    // Tema değişikliği callback'i
    val onThemeChanged = remember {
        {
            val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
            isDarkMode = prefs.getBoolean("dark_mode", false)
        }
    }
    
    Hollandaca11KelimeEzberlemeTheme(darkTheme = isDarkMode) {
        Surface(
            modifier = Modifier
                .fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            when (currentScreen) {
                Screen.Home -> {
                    // Ana sayfa için çift geri tuş kontrolü
                    BackHandler {
                        val currentTime = System.currentTimeMillis()
                        if (currentTime - backPressedTime > 2000) {
                            // İlk geri tuş - zamanı kaydet ve uyarı göster
                            backPressedTime = currentTime
                            Toast.makeText(context, "Çıkmak için tekrar geri tuşuna basın", Toast.LENGTH_SHORT).show()
                        } else {
                            // İkinci geri tuş - uygulamadan çık
                            android.os.Process.killProcess(android.os.Process.myPid())
                        }
                    }
                    
                    HomeScreen(
                        onStartLearning = {
                            // Tüm kelimeleri random sırayla al
                            currentWords = WordRepository.getAllRandomWords()
                            currentScreen = Screen.Flashcards
                        },
                        onViewProgress = {
                            currentScreen = Screen.Progress
                        },
                        onViewFavorites = {
                            currentScreen = Screen.Favorites
                        },
                        onViewSettings = {
                            currentScreen = Screen.Settings
                        },
                        onViewLearnedWords = {
                            currentScreen = Screen.LearnedWords
                        },
                        onViewReviewWords = {
                            // Gerçek tekrar edilecek kelimeleri al
                            currentWords = WordRepository.getReviewWords(context)
                            currentScreen = Screen.ReviewWords
                        },

                    )
                }
                
                Screen.Flashcards -> {
                    BackHandler {
                        currentScreen = Screen.Home
                    }
                    FlashcardScreen(
                        words = currentWords,
                        onBack = {
                            currentScreen = Screen.Home
                        },
                        onWordLearned = { word ->
                            // Kelime öğrenildi olarak işaretle ve başarı streak sistemini güncelle
                            // Bu fonksiyon HomeScreen'de tanımlanacak
                        },
                        categoryName = if (currentWords.isNotEmpty()) {
                            // Kategoriden gelen kelimeler için kategori adını bul
                            val firstWord = currentWords.first()
                            val wordIndex = com.example.hollandaca11kelimeezberleme.data.WordRepository.getWords().indexOf(firstWord)
                            when {
                                wordIndex < 10 -> "Temel Selamlaşma ve İfadeler"
                                wordIndex < 40 -> "Sayılar"
                                wordIndex < 52 -> "Renkler"
                                wordIndex < 64 -> "Aile"
                                wordIndex < 80 -> "Yiyecek ve İçecek"
                                wordIndex < 100 -> "Ev ve Mobilya"
                                wordIndex < 115 -> "Meslekler"
                                wordIndex < 125 -> "Hava Durumu"
                                wordIndex < 137 -> "Ulaşım"
                                wordIndex < 152 -> "Alışveriş"
                                wordIndex < 164 -> "Spor ve Hobi"
                                wordIndex < 174 -> "Teknoloji"
                                wordIndex < 186 -> "Sağlık"
                                wordIndex < 196 -> "Eğitim"
                                wordIndex < 208 -> "İş ve Ticaret"
                                wordIndex < 228 -> "Ev Eşyaları"
                                wordIndex < 248 -> "Hayvanlar"
                                wordIndex < 268 -> "Müzik"
                                wordIndex < 288 -> "Film ve TV"
                                else -> "Kelime Kartları"
                            }
                        } else "Kelime Kartları",

                    )
                }
                
                Screen.Progress -> {
                    BackHandler {
                        currentScreen = Screen.Home
                    }
                    ProgressScreen(
                        onBack = {
                            currentScreen = Screen.Home
                        }
                    )
                }
                
                Screen.Favorites -> {
                    BackHandler {
                        currentScreen = Screen.Home
                    }
                    FavoritesScreen(
                        onBack = {
                            currentScreen = Screen.Home
                        }
                    )
                }
                
                Screen.Settings -> {
                    BackHandler {
                        currentScreen = Screen.Home
                        }
                    SettingsScreen(
                        onBack = {
                            currentScreen = Screen.Home
                        },
                        onThemeChanged = onThemeChanged
                    )
                }
                
                Screen.LearnedWords -> {
                    BackHandler {
                        currentScreen = Screen.Home
                    }
                    LearnedWordsScreen(
                        onBack = {
                            currentScreen = Screen.Home
                        }
                    )
                }
                
                Screen.ReviewWords -> {
                    BackHandler {
                        currentScreen = Screen.Home
                    }
                    ReviewWordsScreen(
                        words = currentWords,
                        onBack = {
                            currentScreen = Screen.Home
                        }
                    )
                }
                

            }
        }
    }
}

sealed class Screen {
    object Home : Screen()
    object Flashcards : Screen()
    object Progress : Screen()
    object Favorites : Screen()
    object Settings : Screen()
    object LearnedWords : Screen()
    object ReviewWords : Screen()
}
