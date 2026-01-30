#!/bin/bash

# Skrypt do uruchamiania Desktop Head Unit (DHU) dla Android Auto
# Używa transportu USB (-u) zamiast ADB forwarding

set -e

# Kolorowe komunikaty
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m' # No Color

echo -e "${GREEN}🚗 Uruchamianie Desktop Head Unit (DHU)${NC}"

# Ścieżka do ADB
export PATH="$HOME/Library/Android/sdk/platform-tools:$PATH"

# Sprawdź czy ADB jest dostępne
if ! command -v adb &> /dev/null; then
    echo -e "${RED}❌ Błąd: ADB nie jest dostępne${NC}"
    echo "Sprawdź czy Android SDK jest zainstalowany w: $HOME/Library/Android/sdk"
    exit 1
fi

# Sprawdź czy telefon jest podłączony
echo -e "${YELLOW}📱 Sprawdzanie połączenia z telefonem...${NC}"
DEVICES=$(adb devices | grep -v "List" | grep "device$" | wc -l | tr -d ' ')

if [ "$DEVICES" -eq 0 ]; then
    echo -e "${RED}❌ Błąd: Nie znaleziono podłączonego telefonu${NC}"
    echo ""
    echo "Wykonaj następujące kroki:"
    echo "1. Podłącz telefon do komputera przez kabel USB"
    echo "2. Włącz debugowanie USB na telefonie:"
    echo "   - Ustawienia → O telefonie → Kliknij 7 razy na 'Numer kompilacji'"
    echo "   - Ustawienia → Opcje programistora → Włącz 'Debugowanie USB'"
    echo "3. Zaakceptuj dialog 'Zezwolić na debugowanie USB' na telefonie"
    echo "4. Sprawdź połączenie: adb devices"
    echo ""
    exit 1
fi

echo -e "${GREEN}✅ Telefon jest podłączony${NC}"
adb devices

# Ścieżka do DHU
DHU_PATH="$HOME/Library/Android/sdk/extras/google/auto/desktop-head-unit"

# Sprawdź czy DHU istnieje
if [ ! -f "$DHU_PATH" ]; then
    echo -e "${RED}❌ Błąd: DHU nie został znaleziony${NC}"
    echo "Ścieżka: $DHU_PATH"
    echo ""
    echo "Zainstaluj DHU przez Android Studio:"
    echo "Tools → SDK Manager → SDK Tools → Android Auto Desktop Head Unit"
    exit 1
fi

# Uruchom DHU z flagą -u (USB transport) i konfiguracją 7 cali
echo -e "${GREEN}🚀 Uruchamianie DHU z transportem USB (ekran 7 cali)...${NC}"
echo -e "${YELLOW}💡 Wskazówka: DHU uruchomi się w oknie przeglądarki${NC}"
echo ""

cd "$HOME/Library/Android/sdk/extras/google/auto"

# Sprawdź czy istnieje konfiguracja dla 7 cali, jeśli nie - utwórz ją
CONFIG_FILE="$HOME/Library/Android/sdk/extras/google/auto/config/default_7in.ini"
if [ ! -f "$CONFIG_FILE" ]; then
    echo -e "${YELLOW}📝 Tworzenie konfiguracji dla ekranu 7 cali...${NC}"
    cat > "$CONFIG_FILE" << 'EOF'
[general]
touch = true
touchpad = false
controller = false
instrumentcluster = false
resolution = 1280x720
marginwidth = 0
marginheight = 0
dpi = 213
framerate = 60

[sensors]
location = true
night_mode = true
driving_status = true
EOF
fi

./desktop-head-unit -u -c "$CONFIG_FILE"
