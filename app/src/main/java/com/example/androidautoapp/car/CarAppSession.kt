package com.example.androidautoapp.car

import androidx.car.app.Screen
import androidx.car.app.Session

class CarAppSession : Session() {
    override fun onCreateScreen(intent: android.content.Intent): Screen {
        return GpsTrackerScreen(carContext)
    }
}
