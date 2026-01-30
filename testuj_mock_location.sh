#!/bin/bash

# Skrypt do testowania geofence z mock location

set -e

RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

echo -e "${BLUE}🧪 Testowanie geofence z mock location${NC}"
echo ""

# Sprawdź czy urządzenie jest podłączone
DEVICES=$(adb devices | grep -v "List" | grep "device$" | wc -l | tr -d ' ')

if [ "$DEVICES" -eq 0 ]; then
    echo -e "${RED}❌ Brak podłączonego urządzenia!${NC}"
    echo ""
    echo "Opcje:"
    echo "1. Podłącz telefon przez USB i włącz USB debugging"
    echo "2. Uruchom emulator Android:"
    echo "   emulator -avd <nazwa_avd>"
    echo ""
    exit 1
fi

echo -e "${GREEN}✅ Urządzenie wykryte${NC}"
adb devices
echo ""

# Sprawdź czy to emulator czy telefon
DEVICE_TYPE=$(adb shell getprop ro.build.characteristics | grep -q "emulator" && echo "emulator" || echo "phone")

if [ "$DEVICE_TYPE" = "emulator" ]; then
    echo -e "${BLUE}📱 Wykryto emulator${NC}"
    echo ""
    echo "Ustawianie mock location na emulatorze..."
    echo "Współrzędne bramy: 50.123456, 19.987654"
    echo ""
    
    # Ustaw mock location POZA obszarem geofence (250m od bramy)
    echo -e "${YELLOW}1. Ustawiam lokalizację POZA obszarem geofence (250m od bramy)...${NC}"
    adb emu geo fix 50.123456 19.987654
    
    echo ""
    echo -e "${GREEN}✅ Lokalizacja ustawiona${NC}"
    echo ""
    echo -e "${YELLOW}2. Teraz ustaw lokalizację W obszarze geofence (200m od bramy):${NC}"
    echo "   adb emu geo fix 50.123456 19.987654"
    echo ""
    echo "   Lub użyj aplikacji 'Fake GPS Location' na telefonie"
    
else
    echo -e "${BLUE}📱 Wykryto telefon fizyczny${NC}"
    echo ""
    echo -e "${YELLOW}⚠️  Na telefonie fizycznym nie można użyć 'adb emu geo fix'${NC}"
    echo ""
    echo "Użyj aplikacji mock location:"
    echo ""
    echo "1. Zainstaluj aplikację 'Fake GPS Location' z Play Store"
    echo "2. Włącz opcje deweloperskie:"
    echo "   Ustawienia → O telefonie → Kliknij 7x na 'Numer kompilacji'"
    echo "3. Ustaw mock location app:"
    echo "   Ustawienia → Opcje programistora → Mock location app → Wybierz 'Fake GPS Location'"
    echo "4. Otwórz aplikację 'Fake GPS Location'"
    echo "5. Ustaw lokalizację POZA obszarem geofence (250m od bramy)"
    echo "6. Otwórz aplikację GPS Tracker w Android Auto"
    echo "7. Przenieś mock location DO obszaru geofence (200m od bramy)"
    echo ""
    echo "Współrzędne bramy (z GeofenceReceiver.kt):"
    echo "  GATE_LAT = 50.123456"
    echo "  GATE_LON = 19.987654"
    echo "  Promień geofence = 200m"
    echo ""
    echo "Aby obliczyć współrzędne 200m od bramy:"
    echo "  https://www.movable-type.co.uk/scripts/latlong.html"
    echo ""
fi

echo ""
echo -e "${BLUE}💡 Monitoruj logi geofence:${NC}"
echo "   ./testuj_geofence.sh"
echo "   (wybierz opcję 1 - Monitoruj logi geofence w czasie rzeczywistym)"
