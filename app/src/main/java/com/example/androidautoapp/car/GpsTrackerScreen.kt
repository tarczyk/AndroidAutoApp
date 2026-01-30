package com.example.androidautoapp.car

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Handler
import android.os.Looper
import androidx.car.app.CarContext
import androidx.car.app.Screen
import androidx.car.app.annotations.RequiresCarApi
import androidx.car.app.model.Action
import androidx.car.app.model.CarLocation
import androidx.car.app.model.CarText
import androidx.car.app.model.Header
import androidx.car.app.model.ItemList
import androidx.car.app.model.MessageTemplate
import androidx.car.app.model.Pane
import androidx.car.app.model.PaneTemplate
import androidx.car.app.model.Place
import androidx.car.app.model.PlaceListMapTemplate
import androidx.car.app.model.Row
import androidx.car.app.model.Template
import androidx.core.content.ContextCompat
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingClient
import com.google.android.gms.location.GeofencingRequest
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlin.math.max

@RequiresCarApi(3) // PlaceListMapTemplate wymaga Car API 3+
class GpsTrackerScreen(carContext: CarContext) : Screen(carContext) {
    // Współrzędne bramy (do skonfigurowania) - zgodnie z Perplexity
    private val GATE_LAT = 50.123456
    private val GATE_LON = 19.987654
    private val GEOFENCE_RADIUS = 200.0f // 200 metrów
    
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var geofencingClient: GeofencingClient
    private var currentLocation: android.location.Location? = null
    private val handler = Handler(Looper.getMainLooper())
    private val SHOW_INTERVAL_MS = 20000L // 20 sekund
    private var refreshRunnable: Runnable? = null
    private var hideRunnable: Runnable? = null
    private var isShowing = true // Zawsze pokazuj MessageTemplate
    private var gateAlertHideRunnable: Runnable? = null
    private var gateAlertReceiver: BroadcastReceiver? = null
    
    private val locationCallback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {
            currentLocation = result.lastLocation
            if (isShowing) {
                invalidate() // Odśwież jeśli widoczne
            }
        }
    }

    init {
        lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onStart(owner: LifecycleOwner) {
                super.onStart(owner)
                startLocationUpdates()
                scheduleShowMessage()
                setupGeofence()
                registerGateAlertReceiver()
            }
            
            override fun onStop(owner: LifecycleOwner) {
                super.onStop(owner)
                stopLocationUpdates()
                cancelScheduledMessages()
                removeGeofence()
                unregisterGateAlertReceiver()
                hideGateAlert()
            }
        })
    }
    
    /**
     * Rejestruje BroadcastReceiver do odbierania alertów geofence
     */
    private fun registerGateAlertReceiver() {
        gateAlertReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                if (intent?.action == GeofenceReceiver.ACTION_SHOW_GATE_ALERT) {
                    showGateAlert()
                }
            }
        }
        
        val filter = IntentFilter(GeofenceReceiver.ACTION_SHOW_GATE_ALERT)
        carContext.registerReceiver(gateAlertReceiver, filter)
    }
    
    /**
     * Wyrejestrowuje BroadcastReceiver
     */
    private fun unregisterGateAlertReceiver() {
        gateAlertReceiver?.let {
            try {
                carContext.unregisterReceiver(it)
            } catch (e: Exception) {
                // Ignoruj błędy przy wyrejestrowywaniu
            }
        }
        gateAlertReceiver = null
    }
    
    /**
     * Pokazuje alert bramy nad mapą (MessageTemplate)
     * Zgodnie z sugestiami Perplexity: NavigationAlert z przyciskiem "Otwórz bramę"
     * Alert znika po 20s lub po kliknięciu przycisku
     */
    private fun showGateAlert() {
        // Anuluj poprzedni timer ukrywania
        gateAlertHideRunnable?.let { handler.removeCallbacks(it) }
        
        // Pokaż GateAlertScreen jako overlay nad obecnym ekranem
        screenManager.push(
            GateAlertScreen(
                carContext = carContext,
                onOpenGate = {
                    // Otwórz bramę przez HTTP/MQTT
                    openGate()
                },
                onDismiss = {
                    // Alert został zamknięty przez użytkownika
                }
            )
        )
        
        // Zaplanuj automatyczne ukrycie alertu po 20 sekundach
        gateAlertHideRunnable = Runnable {
            hideGateAlert()
        }
        handler.postDelayed(gateAlertHideRunnable!!, 20000) // 20 sekund
    }
    
    /**
     * Ukrywa alert bramy
     */
    private fun hideGateAlert() {
        gateAlertHideRunnable?.let { handler.removeCallbacks(it) }
        gateAlertHideRunnable = null
        
        // Jeśli GateAlertScreen jest na szczycie stosu, usuń go
        // (screenManager.pop() jest już wywoływane w GateAlertScreen)
    }
    
    /**
     * Otwiera bramę przez HTTP/MQTT
     * Zgodnie z sugestiami Perplexity: wywołaj HTTP/MQTT do bramy
     */
    private fun openGate() {
        // Wyślij broadcast do GateActionReceiver, który wykona HTTP request
        val intent = Intent(carContext, GateActionReceiver::class.java).apply {
            action = "OPEN_GATE"
        }
        carContext.sendBroadcast(intent)
    }
    
    /**
     * Konfiguruje geofence dla bramy - zgodnie z Perplexity
     * Geofence: Android GeofencingClient (200m od lat/lon bramy)
     */
    private fun setupGeofence() {
        geofencingClient = LocationServices.getGeofencingClient(carContext)
        
        if (!hasLocationPermission()) {
            android.util.Log.w("GpsTrackerScreen", "Brak uprawnień do lokalizacji - nie można skonfigurować geofence")
            return
        }
        
        try {
            val geofence = Geofence.Builder()
                .setRequestId("gate")
                .setCircularRegion(GATE_LAT, GATE_LON, GEOFENCE_RADIUS)
                .setExpirationDuration(Geofence.NEVER_EXPIRE)
                .setTransitionTypes(Geofence.GEOFENCE_TRANSITION_ENTER)
                .build()

            val geofencingRequest = GeofencingRequest.Builder()
                .setInitialTrigger(GeofencingRequest.INITIAL_TRIGGER_ENTER)
                .addGeofence(geofence)
                .build()

            geofencingClient.addGeofences(geofencingRequest, geofencePendingIntent)
                .addOnSuccessListener {
                    android.util.Log.d("GpsTrackerScreen", "Geofence skonfigurowany pomyślnie")
                }
                .addOnFailureListener { e ->
                    android.util.Log.e("GpsTrackerScreen", "Błąd przy konfigurowaniu geofence: ${e.message}")
                }
        } catch (e: SecurityException) {
            android.util.Log.e("GpsTrackerScreen", "Błąd uprawnień: ${e.message}")
        }
    }
    
    /**
     * Tworzy PendingIntent dla GeofenceReceiver - zgodnie z Perplexity
     * Pełny kod PendingIntent jak w checklistzie
     */
    private val geofencePendingIntent: PendingIntent by lazy {
        val intent = Intent(carContext, GeofenceReceiver::class.java)
        PendingIntent.getBroadcast(
            carContext,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
    
    /**
     * Sprawdza czy aplikacja ma uprawnienia do lokalizacji
     */
    private fun hasLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            carContext,
            android.Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
        ContextCompat.checkSelfPermission(
            carContext,
            android.Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }
    
    /**
     * Usuwa geofence
     */
    private fun removeGeofence() {
        try {
            geofencingClient.removeGeofences(listOf("gate"))
                .addOnSuccessListener {
                    android.util.Log.d("GpsTrackerScreen", "Geofence usunięty")
                }
                .addOnFailureListener { e ->
                    android.util.Log.e("GpsTrackerScreen", "Błąd przy usuwaniu geofence: ${e.message}")
                }
        } catch (e: Exception) {
            android.util.Log.e("GpsTrackerScreen", "Błąd przy usuwaniu geofence: ${e.message}")
        }
    }

    private fun startLocationUpdates() {
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(carContext)
        
        val locationRequest = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 5000L)
            .setWaitForAccurateLocation(false)
            .setMaxUpdateDelayMillis(10000L)
            .build()
        
        try {
            fusedLocationClient.requestLocationUpdates(
                locationRequest,
                locationCallback,
                Looper.getMainLooper()
            )
        } catch (e: SecurityException) {
            // Brak uprawnień - pokaż komunikat błędu
        }
    }

    private fun stopLocationUpdates() {
        try {
            fusedLocationClient.removeLocationUpdates(locationCallback)
        } catch (e: Exception) {
            // Ignoruj błędy przy zatrzymywaniu
        }
    }

    private fun scheduleShowMessage() {
        // Anuluj poprzednie schedulery
        cancelScheduledMessages()
        
        // Zaplanuj odświeżanie MessageTemplate co 20 sekund
        refreshRunnable = object : Runnable {
            override fun run() {
                invalidate() // Odśwież MessageTemplate z aktualną lokalizacją GPS
                
                // Zaplanuj ukrycie po 20 sekundach (jeśli użytkownik nie zamknie)
                hideRunnable = Runnable {
                    isShowing = false
                    invalidate() // Ukrywa wiadomość (pokazuje loading)
                    
                    // Zaplanuj ponowne pokazanie za 20 sekund
                    handler.postDelayed({
                        isShowing = true
                        invalidate()
                    }, SHOW_INTERVAL_MS)
                }
                handler.postDelayed(hideRunnable!!, SHOW_INTERVAL_MS)
                
                // Zaplanuj następne odświeżanie za 20 sekund
                handler.postDelayed(this, SHOW_INTERVAL_MS)
            }
        }
        // Pierwsze odświeżanie natychmiast
        handler.post(refreshRunnable!!)
    }

    private fun cancelScheduledMessages() {
        refreshRunnable?.let { handler.removeCallbacks(it) }
        hideRunnable?.let { handler.removeCallbacks(it) }
        refreshRunnable = null
        hideRunnable = null
    }

    /**
     * onGetTemplate() z pełnym try-catch i fallbackami - naprawka crasha
     * Zgodnie z diagnozą: NULL w Template Builder, brak fallbacków
     */
    override fun onGetTemplate(): Template {
        return try {
            val location = currentLocation
            
            // Fallback 1: Jeśli nie mamy lokalizacji, pokaż PaneTemplate z loading
            if (location == null) {
                return createLoadingTemplate()
            }

            // Fallback 2: Sprawdź czy lokalizacja jest poprawna
            if (!location.hasAccuracy() || location.accuracy <= 0) {
                return createLoadingTemplate()
            }

            // Formatuj pozycję GPS dla wyświetlenia
            val lat = String.format("%.6f", location.latitude)
            val lon = String.format("%.6f", location.longitude)
            val accuracy = String.format("%.0fm", max(10f, location.accuracy))
            val positionText = "$lat, $lon\n±$accuracy"

            // Utwórz Place dla aktualnej lokalizacji (z null check)
            val currentPlace = try {
                Place.Builder(
                    CarLocation.create(location.latitude, location.longitude)
                ).build()
            } catch (e: Exception) {
                android.util.Log.e("GpsTrackerScreen", "Błąd przy tworzeniu Place: ${e.message}")
                return createLoadingTemplate()
            }

            // Utwórz Row z aktualną pozycją (z null check)
            val positionRow = try {
                Row.Builder()
                    .setTitle(CarText.create("📍 Aktualna pozycja"))
                    .addText(CarText.create(positionText))
                    .setBrowsable(true) // browsable=true nie wymaga DistanceSpan
                    .setOnClickListener {
                        // Kliknięcie na pozycję - można dodać akcję jeśli potrzeba
                    }
                    .build()
            } catch (e: Exception) {
                android.util.Log.e("GpsTrackerScreen", "Błąd przy tworzeniu Row: ${e.message}")
                return createLoadingTemplate()
            }

            // Utwórz ItemList z pozycją (z null check)
            val itemList = try {
                ItemList.Builder()
                    .addItem(positionRow)
                    .build()
            } catch (e: Exception) {
                android.util.Log.e("GpsTrackerScreen", "Błąd przy tworzeniu ItemList: ${e.message}")
                return createLoadingTemplate()
            }

            // Utwórz PlaceListMapTemplate z mapą (z null check)
            // NAPRAWKA: Usunięto setAnchor() - wymaga @RequiresCarApi(5)
            // Mapa będzie pokazywać aktualną lokalizację użytkownika automatycznie
            return try {
                PlaceListMapTemplate.Builder()
                    .setTitle(CarText.create("GPS Tracker"))
                    .setHeaderAction(Action.BACK)
                    .setItemList(itemList)
                    // .setAnchor(currentPlace) // USUNIĘTE - wymaga @RequiresCarApi(5)
                    // Mapa automatycznie pokazuje aktualną lokalizację użytkownika
                    .build()
            } catch (e: Exception) {
                android.util.Log.e("GpsTrackerScreen", "Błąd przy tworzeniu PlaceListMapTemplate: ${e.message}", e)
                // Fallback na PaneTemplate jeśli PlaceListMapTemplate nie działa
                createPaneTemplateWithLocation(location, positionText)
            }
        } catch (e: Exception) {
            // Ultimate fallback - jeśli wszystko się nie powiedzie
            android.util.Log.e("GpsTrackerScreen", "Krytyczny błąd w onGetTemplate(): ${e.message}", e)
            return createErrorTemplate(e)
        }
    }
    
    /**
     * Tworzy template z loading state
     */
    private fun createLoadingTemplate(): Template {
        val header = Header.Builder()
            .setTitle(CarText.create("GPS Tracker"))
            .setStartHeaderAction(Action.BACK)
            .build()
        
        return MessageTemplate.Builder(CarText.create("Pobieranie lokalizacji..."))
            .setHeader(header)
            .setLoading(true)
            .build()
    }
    
    /**
     * Fallback: PaneTemplate z lokalizacją (gdy PlaceListMapTemplate nie działa)
     */
    private fun createPaneTemplateWithLocation(
        location: android.location.Location,
        positionText: String
    ): Template {
        val pane = Pane.Builder()
            .addRow(
                Row.Builder()
                    .setTitle(CarText.create("📍 Aktualna pozycja"))
                    .addText(CarText.create(positionText))
                    .build()
            )
            .build()
        
        return PaneTemplate.Builder(pane)
            .setTitle("GPS Tracker")  // PaneTemplate.setTitle() przyjmuje CharSequence (String), nie CarText
            .setHeaderAction(Action.BACK)
            .build()
    }
    
    /**
     * Ultimate fallback: Template z komunikatem błędu
     */
    private fun createErrorTemplate(e: Exception): Template {
        val pane = Pane.Builder()
            .addRow(
                Row.Builder()
                    .setTitle(CarText.create("Błąd"))
                    .addText(CarText.create("Błąd: ${e.message ?: "Nieoczekiwany błąd"}"))
                    .build()
            )
            .build()
        
        return PaneTemplate.Builder(pane)
            .setTitle("GPS Tracker")  // PaneTemplate.setTitle() przyjmuje CharSequence (String), nie CarText
            .setHeaderAction(Action.BACK)
            .build()
    }
}
