package com.example.hollandaca11kelimeezberleme

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.hollandaca11kelimeezberleme.MainActivity

class NotificationReceiver : BroadcastReceiver() {
    
    companion object {
        const val CHANNEL_ID = "daily_reminder_channel"
        const val NOTIFICATION_ID = 1
    }
    
    override fun onReceive(context: Context, intent: Intent) {
        android.util.Log.d("NotificationReceiver", "onReceive çağrıldı: ${intent.action}")
        if (intent.action == "DAILY_REMINDER") {
            android.util.Log.d("NotificationReceiver", "DAILY_REMINDER tetiklendi")
            showNotification(context)
        }
    }
    
    private fun showNotification(context: Context) {
        android.util.Log.d("NotificationReceiver", "showNotification çağrıldı")
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        
        // Android 8.0+ için notification channel oluştur
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Günlük Hatırlatıcı",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Hollandaca kelime çalışma hatırlatıcısı"
                enableVibration(true)
                enableLights(true)
                setShowBadge(true) // Badge göster
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC // Kilit ekranında görünür
            }
            notificationManager.createNotificationChannel(channel)
        }
        
        // Bildirime tıklandığında uygulamayı açacak Intent
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            action = Intent.ACTION_MAIN
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        // Bildirim oluştur
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("🔄 Hollandaca Kelime Hatırlatıcısı")
            .setContentText("Günlük kelime çalışmanızı yapmayı unutmayın!")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER) // Hatırlatıcı kategorisi
            .setAutoCancel(true)
            .setVibrate(longArrayOf(1000, 1000, 1000, 1000, 1000))
            .setContentIntent(pendingIntent) // Tıklanabilir yap
            .setDefaults(NotificationCompat.DEFAULT_ALL) // Varsayılan ses ve titreşim
            .build()
        
        notificationManager.notify(NOTIFICATION_ID, notification)
        android.util.Log.d("NotificationReceiver", "Bildirim gösterildi: ID=$NOTIFICATION_ID")
    }
}
