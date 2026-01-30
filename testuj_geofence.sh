#!/bin/bash

# Skrypt do testowania geofence
# Pomaga w konfiguracji i testowaniu funkcjonalności geofence

set -e

RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

echo -e "${BLUE}🧪 Testowanie Geofence - GPS Tracker${NC}"
echo ""

# Sprawdź czy telefon jest podłączony
if ! adb devices | grep -q "device$"; then
    echo -e "${RED}❌ Telefon nie jest podłączony!${NC}"
    echo ""
    echo "Upewnij się, że:"
    echo "1. Telefon jest podłączony przez USB"
    echo "2. USB debugging jest włączony"
    echo "3. Zaakceptowałeś połączenie na telefonie"
    exit 1
fi

echo -e "${GREEN}✅ Telefon jest podłączony${NC}"
echo ""

# Sprawdź czy aplikacja jest zainstalowana
if ! adb shell pm list packages | grep -q "com.example.androidautoapp"; then
    echo -e "${YELLOW}⚠️  Aplikacja nie jest zainstalowana${NC}"
    echo "Instalowanie aplikacji..."
    ./buduj_i_instaluj.sh
else
    echo -e "${GREEN}✅ Aplikacja jest zainstalowana${NC}"
fi

echo ""
echo -e "${BLUE}📋 Wybierz metodę testowania:${NC}"
echo ""
echo "1) Monitoruj logi geofence w czasie rzeczywistym"
echo "2) Sprawdź ostatnie logi geofence"
echo "3) Sprawdź status geofence"
echo "4) Sprawdź uprawnienia lokalizacji"
echo "5) Zrzuć wszystkie logi do pliku"
echo "6) Wyjście"
echo ""

read -p "Wybierz opcję (1-6): " choice

case $choice in
    1)
        echo -e "${GREEN}📊 Monitorowanie logów geofence...${NC}"
        echo "Naciśnij Ctrl+C aby zatrzymać"
        echo ""
        adb logcat -c  # Wyczyść logi
        adb logcat | grep -E "GeofenceReceiver|GeofenceManager|GateAlertScreen|GateActionReceiver|GEOFENCE_TRANSITION"
        ;;
    2)
        echo -e "${GREEN}📋 Ostatnie logi geofence:${NC}"
        echo ""
        adb logcat -d | grep -E "GeofenceReceiver|GeofenceManager|GateAlertScreen|GateActionReceiver|GEOFENCE_TRANSITION" | tail -30
        ;;
    3)
        echo -e "${GREEN}🔍 Status geofence:${NC}"
        echo ""
        echo "Sprawdzanie konfiguracji geofence..."
        adb logcat -d | grep -E "Geofence skonfigurowany|Geofence usunięty|GeofenceManager" | tail -10
        echo ""
        echo "Sprawdzanie zdarzeń geofence..."
        adb logcat -d | grep "GEOFENCE_TRANSITION" | tail -10
        ;;
    4)
        echo -e "${GREEN}🔐 Sprawdzanie uprawnień lokalizacji:${NC}"
        echo ""
        adb shell dumpsys package com.example.androidautoapp | grep -A 5 "permissions:"
        echo ""
        echo "Sprawdzanie uprawnień runtime..."
        adb shell dumpsys package com.example.androidautoapp | grep -E "ACCESS_FINE_LOCATION|ACCESS_COARSE_LOCATION|ACCESS_BACKGROUND_LOCATION"
        ;;
    5)
        echo -e "${GREEN}💾 Zrzucanie logów do pliku...${NC}"
        OUTPUT_FILE="geofence_logs_$(date +%Y%m%d_%H%M%S).txt"
        adb logcat -d > "$OUTPUT_FILE"
        echo "Logi zapisane w: $OUTPUT_FILE"
        ;;
    6)
        echo "Do widzenia!"
        exit 0
        ;;
    *)
        echo -e "${RED}❌ Nieprawidłowa opcja${NC}"
        exit 1
        ;;
esac

echo ""
echo -e "${BLUE}💡 Wskazówki:${NC}"
echo ""
echo "Aby przetestować geofence:"
echo "1. Użyj mock location (aplikacja 'Fake GPS Location')"
echo "2. Ustaw lokalizację POZA obszarem geofence (250m+ od bramy)"
echo "3. Otwórz aplikację w Android Auto"
echo "4. Przenieś mock location DO obszaru geofence (200m od bramy)"
echo "5. Obserwuj alert '🚪 Blisko bramy!'"
echo ""
echo "Więcej informacji: patrz TESTOWANIE_GEOFENCE.md"
