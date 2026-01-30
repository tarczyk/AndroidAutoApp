package com.example.androidautoapp

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

/**
 * MainActivity - puste, tylko dla telefonu
 * Zgodnie z checklistą Perplexity: MUSI być puste (tylko telefon)
 * Android Auto działa przez CarAppService, nie przez Activity
 */
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Puste - tylko dla telefonu
    }
}
