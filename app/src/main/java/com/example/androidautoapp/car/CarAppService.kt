package com.example.androidautoapp.car

import androidx.car.app.CarAppService
import androidx.car.app.Session
import androidx.car.app.validation.HostValidator

class CarAppService : CarAppService() {
    override fun createHostValidator(): HostValidator {
        // Dla debugowania pozwalamy na wszystkie hosty
        // W produkcji użyj HostValidator.createAllowlistValidator z odpowiednimi pakietami
        return HostValidator.ALLOW_ALL_HOSTS_VALIDATOR
    }

    override fun onCreateSession(): Session {
        return CarAppSession()
    }
}
