package com.example.lainassistant.service

import ai.picovoice.porcupine.PorcupineManager
import ai.picovoice.porcupine.PorcupineManagerCallback
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.lainassistant.BuildConfig
import com.example.lainassistant.R
import com.example.lainassistant.tts.TTSManager

class WakeWordService : Service() {
    private var porcupineManager: PorcupineManager? = null
    private lateinit var tts: TTSManager

    override fun onCreate() {
        super.onCreate()
        tts = TTSManager(this)
        val accessKey = BuildConfig.PICOVOICE_ACCESS_KEY

        porcupineManager = PorcupineManager.Builder()
            .setAccessKey(accessKey)
            .setKeywordPaths(arrayOf("lain.ppn", "ronya.ppn")) // from app/src/main/assets
            .setSensitivity(0.7f)
            .build(applicationContext, PorcupineManagerCallback { keywordIndex ->
                val response = if (keywordIndex == 0) "Да?" else "Чего желаете?"
                tts.speak(response)
                // TODO: trigger dialog pipeline (STT -> LLM -> TTS)
            })
        porcupineManager?.start()

        createNotificationChannel()
        startForeground(1, buildNotification())
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel("wake_channel", "Wake Word Service", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification =
        NotificationCompat.Builder(this, "wake_channel")
            .setContentTitle("Lain Assistant")
            .setContentText("Listening for wake words")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .build()

    override fun onDestroy() {
        porcupineManager?.stop()
        porcupineManager = null
        tts.shutdown()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?) = null as IBinder?
}