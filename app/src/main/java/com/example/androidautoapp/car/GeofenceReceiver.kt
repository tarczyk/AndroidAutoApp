package com.example.androidautoapp.car

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingEvent

/**
 * BroadcastReceiver do obsługi zdarzeń geofence
 * Wywoływany gdy użytkownik wjeżdża w obszar geofence (200m od bramy)
 * 
 * Zgodnie z sugestiami Perplexity:
 * - Geofence triggeruje ENTER → pokazuje alert nad mapą
 * - Alert ma przycisk "Otwórz bramę" (HTTP/MQTT)
 * - Alert znika po 20s lub po kliknięciu
 */
class GeofenceReceiver : BroadcastReceiver() {
    
    companion object {
        private const val TAG = "GeofenceReceiver"
        
        // Współrzędne bramy (do skonfigurowania)
        const val GATE_LAT = 50.123456
        const val GATE_LON = 19.987654
        
        // Akcja do komunikacji z GpsTrackerScreen
        const val ACTION_SHOW_GATE_ALERT = "com.example.androidautoapp.SHOW_GATE_ALERT"
    }
    
    override fun onReceive(context: Context, intent: Intent) {
        val geofencingEvent = GeofencingEvent.fromIntent(intent)
        
        if (geofencingEvent == null) {
            Log.e(TAG, "GeofencingEvent jest null")
            return
        }
        
        if (geofencingEvent.hasError()) {
            Log.e(TAG, "Błąd geofence: ${geofencingEvent.errorCode}")
            return
        }
        
        val geofenceTransition = geofencingEvent.geofenceTransition
        
        // Sprawdź czy to zdarzenie ENTER (wjazd w obszar geofence)
        if (geofenceTransition == Geofence.GEOFENCE_TRANSITION_ENTER) {
            Log.d(TAG, "Wjazd w obszar geofence - wysyłam broadcast do pokazania alertu bramy")
            
            // Wyślij broadcast do GpsTrackerScreen, aby pokazał alert nad mapą
            val alertIntent = Intent(ACTION_SHOW_GATE_ALERT)
            context.sendBroadcast(alertIntent)
        }
    }
}
