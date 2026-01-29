package com.example.androidautoapp.car

import android.content.pm.PackageManager
import androidx.car.app.CarContext
import androidx.car.app.Screen
import androidx.car.app.model.Action
import androidx.car.app.model.MessageTemplate
import androidx.car.app.model.Template

class PopupScreen(carContext: CarContext) : Screen(carContext) {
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
    
    override fun onGetTemplate(): Template {
        val okAction = Action.Builder()
            .setTitle("OK")
            .setOnClickListener {
                screenManager.pop()
            }
            .build()

        val appVersion = getAppVersion()
        val messageTemplate = MessageTemplate.Builder(
            "Hello World!\nPrzycisk został kliknięty.\n\nWersja: $appVersion"
        )
            .setTitle("Hello World")
            .setHeaderAction(Action.BACK)
            .addAction(okAction)
            .build()

        return messageTemplate
    }
}
