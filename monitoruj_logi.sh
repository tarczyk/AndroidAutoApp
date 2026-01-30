#!/bin/bash

# Skrypt do monitorowania logów aplikacji Android Auto w czasie rzeczywistym

echo "📱 Monitorowanie logów aplikacji GPS Tracker..."
echo "Uruchom aplikację w DHU i obserwuj logi poniżej..."
echo "Naciśnij Ctrl+C aby zatrzymać"
echo ""

adb logcat -c

adb logcat | grep -E "GpsTrackerScreen|CarApp|AndroidAutoApp|Error|Exception|FATAL|onGetTemplate|PlaceListMapTemplate|CarApp.H.Tem"
