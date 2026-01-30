package com.example.androidautoapp.car

import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import androidx.car.app.CarAppService
import androidx.car.app.Session
import androidx.car.app.validation.HostValidator
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.androidautoapp.R

class CarAppService : CarAppService() {
    override fun createHostValidator(): HostValidator {
        // Dla debugowania pozwalamy na wszystkie hosty
        // W produkcji użyj HostValidator.createAllowlistValidator z odpowiednimi pakietami
        return HostValidator.ALLOW_ALL_HOSTS_VALIDATOR
    }

    override fun onCreate() {
        super.onCreate()
        // Utwórz notification channel dla Android 8+
        createNotificationChannel()
        // Uruchom foreground service z notification dla monitorowania GPS w tle
        startForeground(1, createNotification())
    }
    
    /**
     * Tworzy notification channel dla Android 8+ - zgodnie z checklistą Perplexity
     */
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // Kanał dla GPS tracker
            val gpsChannel = NotificationChannel(
                "gps_channel",
                "GPS Tracker",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Kanał dla monitorowania lokalizacji GPS"
            }
            
            // Kanał dla alertów bramy
            val gateChannel = NotificationChannel(
                "gate",
                "Bramowe alerty",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Alerty geofence dla bramy"
            }
            
            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager?.createNotificationChannel(gpsChannel)
            notificationManager?.createNotificationChannel(gateChannel)
        }
    }

    override fun onCreateSession(): Session {
        return CarAppSession()
    }
    
    private fun createNotification(): android.app.Notification {
        // Kanał został już utworzony w createNotificationChannel()
        val channelId = "gps_channel"
        
        // Utwórz notification dla foreground service
        return NotificationCompat.Builder(this, channelId)
            .setContentTitle("GPS Tracker")
            .setContentText("Monitorowanie pozycji")
            .setSmallIcon(R.mipmap.ic_launcher)
            .setOngoing(true)
            .build()
    }
}
