package com.example.hollandaca11kelimeezberleme.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.platform.LocalConfiguration
import android.content.Context
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Intent
import androidx.compose.ui.platform.LocalContext
import com.example.hollandaca11kelimeezberleme.NotificationReceiver

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onThemeChanged: () -> Unit = {}
) {
    val context = LocalContext.current
    
    // Koyu mod ayarını oku - darkMode state'iyle senkronize et
    var isDarkMode by remember { 
        mutableStateOf(
            context.getSharedPreferences("settings", Context.MODE_PRIVATE)
                .getBoolean("dark_mode", false)
        )
    }
    
    // Ayarları SharedPreferences'dan yükle
    fun loadSettings(): Map<String, Any> {
        val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
        return mapOf(
            "daily_goal" to prefs.getInt("daily_goal", 0), // 0 = soru işareti
            "dark_mode" to prefs.getBoolean("dark_mode", false),
            "notifications_enabled" to prefs.getBoolean("notifications_enabled", false),
            "auto_speak_enabled" to prefs.getBoolean("auto_speak_enabled", true), // Varsayılan olarak açık
            "reminder_time" to (prefs.getString("reminder_time", "08:00") ?: "08:00"),
            "reminder_period" to (prefs.getString("reminder_period", "sabah") ?: "sabah")
        )
    }
    
    // Ayarları SharedPreferences'a kaydet
    fun saveSettings(key: String, value: Any) {
        val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
        when (value) {
            is Int -> prefs.edit().putInt(key, value).apply()
            is Boolean -> prefs.edit().putBoolean(key, value).apply()
            is String -> prefs.edit().putString(key, value).apply()
        }
    }
    
    // Uygulamayı sıfırla
    fun resetApp() {
        val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
        prefs.edit().clear().apply()
        
        // Favori kelimeleri de sıfırla
        val favoritesPrefs = context.getSharedPreferences("favorites", Context.MODE_PRIVATE)
        favoritesPrefs.edit().clear().apply()
        
        // Öğrenilen kelimeleri de sıfırla
        val learnedPrefs = context.getSharedPreferences("learned_words", Context.MODE_PRIVATE)
        learnedPrefs.edit().clear().apply()
        
        // Bildirimleri de sıfırla
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, NotificationReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context, 
            0, 
            intent, 
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }
    
    // Ayarları yükle
    val settings = remember { loadSettings() }
    
    // State'ler
    var dailyGoal by remember { mutableStateOf(settings["daily_goal"] as Int) }
    var darkMode by remember { mutableStateOf(isDarkMode) } // isDarkMode ile senkronize et
    var notificationsEnabled by remember { mutableStateOf(settings["notifications_enabled"] as Boolean) }
    var autoSpeakEnabled by remember { mutableStateOf(settings["auto_speak_enabled"] as? Boolean ?: true) }
    
    // Sıfırlama dialog state'i
    var showResetDialog by remember { mutableStateOf(false) }
    
    // Hatırlatıcı ayarları state'leri
    var showReminderSettings by remember { mutableStateOf(false) }
    var reminderTime by remember { mutableStateOf(settings["reminder_time"] as? String ?: "08:00") }
    var reminderPeriod by remember { mutableStateOf(settings["reminder_period"] as? String ?: "08:00") }
    var showTimePicker by remember { mutableStateOf(false) }
    
    // Bildirim planla
    fun scheduleNotification(time: String, period: String) {
        try {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            
            // Önce mevcut bildirimleri iptal et
            val existingIntent = Intent(context, NotificationReceiver::class.java)
            val existingPendingIntent = PendingIntent.getBroadcast(
                context, 
                0, 
                existingIntent, 
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (existingPendingIntent != null) {
                alarmManager.cancel(existingPendingIntent)
                existingPendingIntent.cancel()
            }
            
            val intent = Intent(context, NotificationReceiver::class.java).apply {
                action = "DAILY_REMINDER"
                putExtra("period", period)
                putExtra("time", time)
            }
            
            val pendingIntent = PendingIntent.getBroadcast(
                context, 
                0, 
                intent, 
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            
            // Eğer zaman seçilmişse, o saate bildirim planla
            if (time.isNotEmpty()) {
                val timeParts = time.split(":")
                val hour = timeParts[0].toInt()
                val minute = timeParts[1].toInt()
                
                val calendar = java.util.Calendar.getInstance()
                calendar.set(java.util.Calendar.HOUR_OF_DAY, hour)
                calendar.set(java.util.Calendar.MINUTE, minute)
                calendar.set(java.util.Calendar.SECOND, 0)
                
                // Eğer bugün o saat geçtiyse, yarına planla
                if (calendar.timeInMillis <= System.currentTimeMillis()) {
                    calendar.add(java.util.Calendar.DAY_OF_YEAR, 1)
                }
                
                // Test için 10 saniye sonra bildirim gönder
                val testCalendar = java.util.Calendar.getInstance()
                testCalendar.add(java.util.Calendar.SECOND, 10)
                
                // Önce test bildirimi gönder
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    testCalendar.timeInMillis,
                    pendingIntent
                )
                
                // Sonra günlük bildirimi planla
                alarmManager.setRepeating(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    AlarmManager.INTERVAL_DAY,
                    pendingIntent
                )
                
                // Debug için log
                android.util.Log.d("Notification", "Bildirim planlandı: ${hour}:${minute} - ${calendar.timeInMillis}")
            }
            // Eğer dönem seçilmişse, her gün o dönem aralığında rastgele saat seç
            else if (period.isNotEmpty()) {
                val (startHour, endHour) = when (period) {
                    "sabah" -> Pair(7, 11)
                    "öğlen" -> Pair(12, 17)
                    "akşam" -> Pair(18, 23)
                    else -> Pair(8, 9)
                }
                
                // Her gün için rastgele saat seç
                val randomHour = (startHour..endHour).random()
                val randomMinute = (0..59).random()
                
                val calendar = java.util.Calendar.getInstance()
                calendar.set(java.util.Calendar.HOUR_OF_DAY, randomHour)
                calendar.set(java.util.Calendar.MINUTE, randomMinute)
                calendar.set(java.util.Calendar.SECOND, 0)
                
                // Eğer bugün o saat geçtiyse, yarına planla
                if (calendar.timeInMillis <= System.currentTimeMillis()) {
                    calendar.add(java.util.Calendar.DAY_OF_YEAR, 1)
                }
                
                // Her gün için yeni rastgele saat planla
                alarmManager.setRepeating(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    AlarmManager.INTERVAL_DAY,
                    pendingIntent
                )
                
                // Debug için log
                android.util.Log.d("Notification", "Dönem bildirimi planlandı: ${period} - ${randomHour}:${randomMinute}")
            }
        } catch (e: Exception) {
            android.util.Log.e("Notification", "Bildirim planlanırken hata: ${e.message}")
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
        // Üst bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 48.dp, start = 16.dp, end = 16.dp, bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = "Geri",
                    tint = if (isDarkMode) Color(0xFFFFFFFF) else Color(0xFF1E293B) // Koyu modda beyaz
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = "Ayarlar",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = if (isDarkMode) Color(0xFFFFFFFF) else Color(0xFF1E293B) // Koyu modda beyaz
            )
        }
        
        // Ayarlar listesi
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Günlük hedef
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Star,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Günlük Hedef",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        Text(
                            text = "$dailyGoal kelime",
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Text(
                        text = "Günde kaç kelime öğrenmek istiyorsun?",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        listOf(5, 10, 20, 30).forEach { goal ->
                            OutlinedButton(
                                onClick = {
                                    dailyGoal = goal
                                    saveSettings("daily_goal", goal)
                                },
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (dailyGoal == goal) 
                                        MaterialTheme.colorScheme.primaryContainer 
                                    else 
                                        MaterialTheme.colorScheme.surface
                                ),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = goal.toString(),
                                    fontSize = 14.sp,
                                    fontWeight = if (dailyGoal == goal) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                            if (goal != 30) Spacer(modifier = Modifier.width(8.dp))
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // Hedefi kaldır butonu
                    OutlinedButton(
                        onClick = {
                            dailyGoal = 0
                            saveSettings("daily_goal", 0)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Text(
                            text = "Hedefi Kaldır",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Görünüm ayarları
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                                                    Icon(
                                Icons.Default.Settings,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Görünüm",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Koyu mod
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Koyu Mod",
                            fontSize = 16.sp
                        )
                        Switch(
                            checked = darkMode,
                            onCheckedChange = { 
                                darkMode = it
                                isDarkMode = it // isDarkMode state'ini de güncelle
                                saveSettings("dark_mode", it)
                                onThemeChanged() // Tema değişikliğini tetikle
                            }
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // TTS ayarları
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.PlayArrow,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Ses Ayarları",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    

                    
                    // Otomatik seslendirme ayarı
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Seslendirme",
                            fontSize = 16.sp
                        )
                        Switch(
                            checked = autoSpeakEnabled,
                            onCheckedChange = { 
                                autoSpeakEnabled = it
                                saveSettings("auto_speak_enabled", it)
                            }
                        )
                    }
                    

                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Bildirim ayarları
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Notifications,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Bildirimler",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Bildirimler
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Günlük Hatırlatıcı",
                            fontSize = 16.sp
                        )
                        Switch(
                            checked = notificationsEnabled,
                            onCheckedChange = { 
                                notificationsEnabled = it
                                saveSettings("notifications_enabled", it)
                                if (it) {
                                    showReminderSettings = true
                                }
                            }
                        )
                    }
                    
                    // Hatırlatıcı ayarları gösterimi
                    if (notificationsEnabled) {
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Text(
                                    text = "Hatırlatıcı Ayarları",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                
                                Spacer(modifier = Modifier.height(8.dp))
                                
                                if (reminderTime.isNotEmpty()) {
                                    Text(
                                        text = "Seçilen Saat: $reminderTime",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                } else if (reminderPeriod.isNotEmpty()) {
                                    val timeRange = when (reminderPeriod) {
                                        "sabah" -> "07:00 - 11:59"
                                        "öğlen" -> "12:00 - 17:59"
                                        "akşam" -> "18:00 - 23:00"
                                        else -> ""
                                    }
                                    
                                    Text(
                                        text = "Seçilen Dönem: ${reminderPeriod.capitalize()} ($timeRange)",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                    Text(
                                        text = "Her gün rastgele saatte bildirim",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                } else {
                                    Text(
                                        text = "Henüz seçim yapılmadı",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                            }
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Uygulamayı sıfırla butonu
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Text(
                        text = "Uygulamayı Sıfırla",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = "Tüm ayarları ve verileri sıfırlar",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Button(
                        onClick = { showResetDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Text(
                            text = "Sıfırla",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onError
                        )
                    }
                }
            }
        }
        
        // Sıfırlama onay dialogu
        if (showResetDialog) {
            AlertDialog(
                onDismissRequest = { showResetDialog = false },
                title = {
                    Text(
                        text = "Uygulamayı Sıfırla",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Text(
                        text = "Tüm ayarlarınız, favori kelimeleriniz ve öğrenme verileriniz silinecek. Bu işlem geri alınamaz. Devam etmek istiyor musunuz?",
                        fontSize = 14.sp
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            resetApp()
                            // State'leri varsayılan değerlere sıfırla
                            dailyGoal = 0
                            darkMode = false
                            notificationsEnabled = false
                            showResetDialog = false
                        }
                    ) {
                        Text(
                            text = "Sıfırla",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { showResetDialog = false }
                    ) {
                        Text("İptal")
                    }
                }
            )
        }
        
        // Hatırlatıcı ayarları sayfası
        if (showReminderSettings) {
            ReminderSettingsDialog(
                onDismiss = { showReminderSettings = false },
                onCancel = {
                    showReminderSettings = false
                    // İptal edildiğinde hatırlatıcıyı kapat
                    notificationsEnabled = false
                    saveSettings("notifications_enabled", false)
                    // Mevcut bildirimleri iptal et
                    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
                    val intent = Intent(context, NotificationReceiver::class.java)
                    val pendingIntent = PendingIntent.getBroadcast(
                        context, 
                        0, 
                        intent, 
                        PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
                    )
                    if (pendingIntent != null) {
                        alarmManager.cancel(pendingIntent)
                        pendingIntent.cancel()
                    }
                },
                onSave = { time, period ->
                    reminderTime = time
                    reminderPeriod = period
                    showReminderSettings = false
                    saveSettings("reminder_time", time)
                    saveSettings("reminder_period", period)
                },
                currentTime = reminderTime,
                currentPeriod = reminderPeriod,
                onScheduleNotification = { time, period ->
                    scheduleNotification(time, period)
                }
            )
        }
    }
}

@Composable
fun ReminderSettingsDialog(
    onDismiss: () -> Unit,
    onCancel: () -> Unit,
    onSave: (String, String) -> Unit,
    currentTime: String,
    currentPeriod: String,
    onScheduleNotification: (String, String) -> Unit
) {
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp
    
    // Responsive değerler
    val titleFontSize = if (screenWidth < 360) 18.sp else 20.sp
    val subtitleFontSize = if (screenWidth < 360) 16.sp else 18.sp
    val periodButtonFontSize = if (screenWidth < 360) 12.sp else 14.sp
    val timeLabelFontSize = if (screenWidth < 360) 14.sp else 16.sp
    val buttonFontSize = if (screenWidth < 360) 14.sp else 16.sp
    val dialogPadding = if (screenWidth < 360) 16.dp else 24.dp
    val buttonSpacing = if (screenWidth < 360) 4.dp else 6.dp
    
    var selectedTime by remember { mutableStateOf(currentTime) }
    var selectedPeriod by remember { mutableStateOf(currentPeriod) }
    var showTimePicker by remember { mutableStateOf(false) }
    
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = false
        )
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier.padding(dialogPadding)
            ) {
                // Başlık
                Text(
                    text = "Günlük Hatırlatıcı Ayarları",
                    fontSize = titleFontSize,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
                
                Spacer(modifier = Modifier.height(if (screenWidth < 360) 20.dp else 24.dp))
                
                // Rastgele yazısı
                Text(
                    text = "Rastgele",
                    fontSize = subtitleFontSize,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
                
                Spacer(modifier = Modifier.height(if (screenWidth < 360) 12.dp else 16.dp))
                
                                // Zaman dilimi butonları
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (screenWidth < 360) Arrangement.spacedBy(2.dp) else Arrangement.spacedBy(buttonSpacing)
                ) {
                    listOf("sabah", "öğlen", "akşam").forEach { period ->
                        OutlinedButton(
                            onClick = { 
                                selectedPeriod = period
                                selectedTime = "" // Dönem seçildiğinde zamanı sıfırla
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(if (screenWidth < 360) 40.dp else 48.dp),
                            contentPadding = if (screenWidth < 360) PaddingValues(horizontal = 4.dp, vertical = 8.dp) else PaddingValues(horizontal = 8.dp, vertical = 12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (selectedPeriod == period && selectedTime.isEmpty()) 
                                    MaterialTheme.colorScheme.primaryContainer 
                                else 
                                    MaterialTheme.colorScheme.surface
                            ),
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (selectedPeriod == period && selectedTime.isEmpty()) 
                                    MaterialTheme.colorScheme.primary 
                                else 
                                    MaterialTheme.colorScheme.outline
                            )
                        ) {
                            Text(
                                text = period.capitalize(),
                                fontSize = if (screenWidth < 360) 10.sp else 12.sp,
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                color = if (selectedPeriod == period && selectedTime.isEmpty()) 
                                    MaterialTheme.colorScheme.onPrimaryContainer 
                                    else 
                                    MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(if (screenWidth < 360) 20.dp else 24.dp))
                
                // Zaman seçimi
                Text(
                    text = "Şu saatte:",
                    fontSize = timeLabelFontSize,
                    fontWeight = FontWeight.Medium
                )
                
                Spacer(modifier = Modifier.height(if (screenWidth < 360) 10.dp else 12.dp))
                
                // Özel saat seçimi butonu
                OutlinedButton(
                    onClick = { 
                        // TimePicker dialog'u açılacak
                        showTimePicker = true
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (selectedTime.isNotEmpty() && selectedPeriod.isEmpty()) 
                            MaterialTheme.colorScheme.primaryContainer 
                        else 
                            MaterialTheme.colorScheme.surface,
                        contentColor = if (selectedTime.isNotEmpty() && selectedPeriod.isEmpty()) 
                            MaterialTheme.colorScheme.onPrimaryContainer 
                        else 
                            MaterialTheme.colorScheme.onSurface
                    ),
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (selectedTime.isNotEmpty() && selectedPeriod.isEmpty()) 
                            MaterialTheme.colorScheme.primary 
                        else 
                            MaterialTheme.colorScheme.outline
                    )
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            Icons.Default.Notifications,
                            contentDescription = "Saat seç",
                            tint = if (selectedTime.isNotEmpty() && selectedPeriod.isEmpty()) 
                                MaterialTheme.colorScheme.onPrimaryContainer 
                            else 
                                MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (selectedTime.isNotEmpty() && selectedPeriod.isEmpty()) "Seçilen: $selectedTime" else "Saat Seç",
                            fontSize = buttonFontSize,
                            color = if (selectedTime.isNotEmpty() && selectedPeriod.isEmpty()) 
                                MaterialTheme.colorScheme.onPrimaryContainer 
                            else 
                                MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(if (screenWidth < 360) 28.dp else 32.dp))
                
                // Butonlar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    OutlinedButton(
                        onClick = onCancel,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            "İptal",
                            fontSize = buttonFontSize
                        )
                    }
                    
                    Spacer(modifier = Modifier.width(if (screenWidth < 360) 12.dp else 16.dp))
                    
                    Button(
                        onClick = { 
                            // Sadece bir tanesi seçilmiş olmalı
                            if (selectedTime.isNotEmpty()) {
                                onSave(selectedTime, "")
                                // Bildirim planla
                                onScheduleNotification(selectedTime, "")
                            } else {
                                onSave("", selectedPeriod)
                                // Bildirim planla
                                onScheduleNotification("", selectedPeriod)
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            "Kaydet",
                            fontSize = buttonFontSize
                        )
                    }
                }
            }
        }
    }
    
    // TimePicker dialog'u
    if (showTimePicker) {
        TimePickerDialog(
            onDismiss = { showTimePicker = false },
            onCancel = {
                showTimePicker = false
                // TimePicker'da iptal edildiğinde de hatırlatıcıyı kapat
                onCancel()
            },
            onTimeSelected = { time ->
                selectedTime = time
                selectedPeriod = "" // Zaman seçildiğinde dönemi sıfırla
                showTimePicker = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimePickerDialog(
    onDismiss: () -> Unit,
    onCancel: () -> Unit,
    onTimeSelected: (String) -> Unit
) {
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp
    
    // Responsive değerler
    val titleFontSize = if (screenWidth < 360) 18.sp else 20.sp
    val buttonFontSize = if (screenWidth < 360) 14.sp else 16.sp
    val dialogPadding = if (screenWidth < 360) 16.dp else 24.dp
    val buttonSpacing = if (screenWidth < 360) 12.dp else 16.dp
    
    val timePickerState = rememberTimePickerState()
    
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = false
        )
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(if (screenWidth < 360) 12.dp else 16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier.padding(dialogPadding),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Saat Seçin",
                    fontSize = titleFontSize,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
                
                Spacer(modifier = Modifier.height(if (screenWidth < 360) 20.dp else 24.dp))
                
                TimePicker(
                    state = timePickerState
                )
                
                Spacer(modifier = Modifier.height(if (screenWidth < 360) 20.dp else 24.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    OutlinedButton(
                        onClick = onCancel,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            "İptal",
                            fontSize = buttonFontSize
                        )
                    }
                    
                    Spacer(modifier = Modifier.width(buttonSpacing))
                    
                    Button(
                        onClick = {
                            val hour = timePickerState.hour.toString().padStart(2, '0')
                            val minute = timePickerState.minute.toString().padStart(2, '0')
                            onTimeSelected("$hour:$minute")
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            "Tamam",
                            fontSize = buttonFontSize
                        )
                    }
                }
            }
        }
    }
}
