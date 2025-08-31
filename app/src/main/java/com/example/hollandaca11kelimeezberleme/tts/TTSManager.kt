package com.example.hollandaca11kelimeezberleme.tts

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import java.util.*

class TTSManager(private val context: Context) : TextToSpeech.OnInitListener {
    
    private var textToSpeech: TextToSpeech? = null
    private var isReady = false
    private var onInitListener: ((Boolean) -> Unit)? = null
    
    companion object {
        private const val TAG = "TTSManager"
        private const val DUTCH_LOCALE = "nl-NL"
    }
    
    fun initialize(onInit: (Boolean) -> Unit) {
        onInitListener = onInit
        textToSpeech = TextToSpeech(context, this)
    }
    
    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            // Hollandaca dil desteğini kontrol et
            val result = textToSpeech?.setLanguage(Locale(DUTCH_LOCALE))
            
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Log.w(TAG, "Hollandaca dil desteği bulunamadı, varsayılan dil kullanılıyor")
                // Varsayılan dil olarak İngilizce kullan
                textToSpeech?.setLanguage(Locale.US)
            } else {
                Log.d(TAG, "Hollandaca TTS başarıyla başlatıldı")
            }
            
            // TTS ayarları
            textToSpeech?.setSpeechRate(0.8f) // Biraz yavaş konuşma
            textToSpeech?.setPitch(1.0f) // Normal ton
            
            // Progress listener ekle
            textToSpeech?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    Log.d(TAG, "TTS başladı: $utteranceId")
                }
                
                override fun onDone(utteranceId: String?) {
                    Log.d(TAG, "TTS tamamlandı: $utteranceId")
                }
                
                override fun onError(utteranceId: String?) {
                    Log.e(TAG, "TTS hatası: $utteranceId")
                }
            })
            
            isReady = true
            onInitListener?.invoke(true)
        } else {
            Log.e(TAG, "TTS başlatılamadı, status: $status")
            isReady = false
            onInitListener?.invoke(false)
        }
    }
    
    fun speak(text: String, utteranceId: String = "utterance_${System.currentTimeMillis()}") {
        if (!isReady) {
            Log.w(TAG, "TTS henüz hazır değil")
            return
        }
        
        try {
            val result = textToSpeech?.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
            if (result == TextToSpeech.ERROR) {
                Log.e(TAG, "TTS konuşma hatası")
            }
        } catch (e: Exception) {
            Log.e(TAG, "TTS konuşma sırasında hata: ${e.message}")
        }
    }
    
    fun stop() {
        textToSpeech?.stop()
    }
    
    fun isReady(): Boolean = isReady
    
    fun getAvailableLanguages(): List<Locale> {
        return textToSpeech?.availableLanguages?.toList() ?: emptyList()
    }
    
    fun getCurrentLanguage(): Locale? {
        return textToSpeech?.language
    }
    
    fun cleanup() {
        textToSpeech?.stop()
        textToSpeech?.shutdown()
        textToSpeech = null
        isReady = false
    }
}

