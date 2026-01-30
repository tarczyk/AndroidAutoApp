package com.example.androidautoapp.car

import androidx.car.app.CarContext
import androidx.car.app.Screen
import androidx.car.app.annotations.RequiresCarApi
import androidx.car.app.model.Action
import androidx.car.app.model.CarText
import androidx.car.app.model.Header
import androidx.car.app.model.MessageTemplate
import androidx.car.app.model.Template

/**
 * Screen do wyświetlania alertu bramy nad mapą
 * Pojawia się gdy użytkownik wjeżdża w obszar geofence (200m od bramy)
 * Znika po 20 sekundach lub po kliknięciu "Otwórz bramę"
 */
@RequiresCarApi(3)
class GateAlertScreen(
    carContext: CarContext,
    private val onOpenGate: () -> Unit,
    private val onDismiss: () -> Unit
) : Screen(carContext) {
    
    override fun onGetTemplate(): Template {
        val header = Header.Builder()
            .setTitle(CarText.create("🛡️ Blisko bramy!"))
            .setStartHeaderAction(Action.BACK)
            .build()
        
        return MessageTemplate.Builder(CarText.create("Otworzyć bramę?"))
            .setHeader(header)
            .addAction(
                Action.Builder()
                    .setTitle("Otwórz bramę")
                    .setOnClickListener {
                        onOpenGate()
                        screenManager.pop()
                    }
                    .build()
            )
            .addAction(
                Action.Builder()
                    .setTitle("Anuluj")
                    .setOnClickListener {
                        onDismiss()
                        screenManager.pop()
                    }
                    .build()
            )
            .build()
    }
}
