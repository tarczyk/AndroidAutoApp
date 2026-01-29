package com.example.androidautoapp

import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
        // Wyświetl wersję aplikacji
        val versionTextView = findViewById<TextView>(R.id.versionText)
        val actionButton = findViewById<Button>(R.id.actionButton)
        
        // Funkcja do pobierania i wyświetlania wersji
        fun updateVersion() {
            try {
                val packageInfo = packageManager.getPackageInfo(
                    packageName,
                    PackageManager.GET_META_DATA
                )
                val versionName = packageInfo.versionName ?: "unknown"
                val versionCode = packageInfo.longVersionCode
                versionTextView.text = "Wersja: $versionName\nBuild: $versionCode"
            } catch (e: PackageManager.NameNotFoundException) {
                versionTextView.text = "Wersja: unknown"
            }
        }
        
        // Wyświetl wersję przy starcie
        updateVersion()
        
        // Obsługa kliknięcia przycisku
        actionButton.setOnClickListener {
            updateVersion()
            Toast.makeText(
                this,
                "Wersja aplikacji została odświeżona",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}
