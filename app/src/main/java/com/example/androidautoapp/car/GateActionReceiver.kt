package com.example.androidautoapp.car

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import java.io.IOException

/**
 * BroadcastReceiver do obsługi akcji otwierania bramy
 * Wywoływany gdy użytkownik kliknie "Otwórz bramę" w notification
 */
class GateActionReceiver : BroadcastReceiver() {
    
    companion object {
        private const val TAG = "GateActionReceiver"
        // URL do otwierania bramy (do skonfigurowania)
        private const val GATE_OPEN_URL = "http://brama.local/open"
        // Alternatywnie MQTT: "mqtt://brama.local:1883/gate/open"
    }
    
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == "OPEN_GATE") {
            Log.d(TAG, "Otrzymano żądanie otwarcia bramy")
            openGate(context)
        }
    }
    
    private fun openGate(context: Context) {
        // Implementacja otwierania bramy przez HTTP
        // TODO: Skonfiguruj właściwy URL bramy w GATE_OPEN_URL
        
        val client = OkHttpClient()
        val request = Request.Builder()
            .url(GATE_OPEN_URL)
            .get()
            .build()
        
        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                Log.e(TAG, "Błąd przy otwieraniu bramy: ${e.message}")
                // Możesz tutaj pokazać notification o błędzie
            }
            
            override fun onResponse(call: Call, response: Response) {
                if (response.isSuccessful) {
                    Log.d(TAG, "Brama otwarta pomyślnie")
                    // Możesz tutaj pokazać notification o sukcesie
                } else {
                    Log.e(TAG, "Błąd przy otwieraniu bramy: ${response.code}")
                }
                response.close()
            }
        })
    }
}
