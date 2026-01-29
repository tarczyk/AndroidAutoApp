package com.example.androidautoapp.car

import android.content.pm.PackageManager
import androidx.car.app.CarContext
import androidx.car.app.Screen
import androidx.car.app.model.Action
import androidx.car.app.model.ActionStrip
import androidx.car.app.model.Pane
import androidx.car.app.model.PaneTemplate
import androidx.car.app.model.Row
import androidx.car.app.model.Template
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner

class HelloWorldScreen(carContext: CarContext) : Screen(carContext) {
    private var popupShown = false
    
    private fun getAppVersion(): String {
        return try {
            val packageInfo = carContext.packageManager.getPackageInfo(
                carContext.packageName,
                PackageManager.GET_META_DATA
            )
            val versionName = packageInfo.versionName ?: "unknown"
            val versionCode = packageInfo.longVersionCode
            "v$versionName (Build: $versionCode)"
        } catch (e: PackageManager.NameNotFoundException) {
            "unknown"
        }
    }

    init {
        lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onStart(owner: LifecycleOwner) {
                super.onStart(owner)
                // Wyświetl popup automatycznie po podłączeniu (tylko raz)
                if (!popupShown) {
                    popupShown = true
                    screenManager.push(PopupScreen(carContext))
                }
            }
        })
    }

    override fun onGetTemplate(): Template {
        // Tworzenie przycisku "Hello World"
        val helloWorldAction = Action.Builder()
            .setTitle("Hello World")
            .setOnClickListener {
                // Wyświetlenie popupu po kliknięciu
                screenManager.push(PopupScreen(carContext))
            }
            .build()

        // Tworzenie ActionStrip z przyciskiem
        val actionStrip = ActionStrip.Builder()
            .addAction(helloWorldAction)
            .build()

        // Pobierz wersję aplikacji
        val appVersion = getAppVersion()

        // Tworzenie głównego ekranu z przyciskiem i wersją
        val pane = Pane.Builder()
            .addRow(
                Row.Builder()
                    .setTitle("Android Auto App")
                    .addText("Kliknij przycisk 'Hello World' poniżej\n\nWersja: $appVersion")
                    .build()
            )
            .addAction(helloWorldAction)
            .build()

        return PaneTemplate.Builder(pane)
            .setHeaderAction(Action.BACK)
            .setActionStrip(actionStrip)
            .setTitle("Android Auto App")
            .build()
    }
}
