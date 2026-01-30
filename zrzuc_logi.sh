#!/bin/bash

# Skrypt do zrzucania logów z telefonu do plików

set -e

# Kolorowe komunikaty
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

echo -e "${GREEN}📋 Zrzucanie logów z telefonu...${NC}"

# Ścieżka do ADB
export PATH="$HOME/Library/Android/sdk/platform-tools:$PATH"

# Sprawdź czy ADB jest dostępne
if ! command -v adb &> /dev/null; then
    echo "❌ Błąd: ADB nie jest dostępne"
    exit 1
fi

# Sprawdź czy telefon jest podłączony
DEVICES=$(adb devices | grep -v "List" | grep "device$" | wc -l | tr -d ' ')
if [ "$DEVICES" -eq 0 ]; then
    echo "❌ Błąd: Nie znaleziono podłączonego telefonu"
    exit 1
fi

TIMESTAMP=$(date +"%Y%m%d_%H%M%S")
LOG_DIR="logs_${TIMESTAMP}"
mkdir -p "$LOG_DIR"

echo -e "${YELLOW}📝 Zrzucanie pełnych logów...${NC}"
adb logcat -d > "$LOG_DIR/logcat_full.txt" 2>&1

echo -e "${YELLOW}🔍 Filtrowanie logów związanych z aplikacją...${NC}"
adb logcat -d | grep -i "androidautoapp\|carapp\|SecurityException\|Permission.*denied" > "$LOG_DIR/logcat_filtered.txt" 2>&1

echo -e "${YELLOW}🚨 Zrzucanie tylko błędów SecurityException...${NC}"
adb logcat -d | grep -i "SecurityException\|Permission.*Denial" | grep -i "androidautoapp\|carapp" > "$LOG_DIR/logcat_security_errors.txt" 2>&1

echo -e "${YELLOW}📊 Informacje o pakiecie aplikacji...${NC}"
adb shell dumpsys package com.example.androidautoapp > "$LOG_DIR/package_info.txt" 2>&1

echo -e "${YELLOW}📦 Informacje o Android Auto (gearhead)...${NC}"
adb shell dumpsys package com.google.android.projection.gearhead | grep -i "permission\|signature" > "$LOG_DIR/gearhead_permissions.txt" 2>&1

echo ""
echo -e "${GREEN}✅ Logi zapisane w katalogu: $LOG_DIR${NC}"
echo ""
echo "Pliki:"
echo "  - logcat_full.txt - wszystkie logi"
echo "  - logcat_filtered.txt - logi związane z aplikacją"
echo "  - logcat_security_errors.txt - błędy SecurityException"
echo "  - package_info.txt - informacje o pakiecie aplikacji"
echo "  - gearhead_permissions.txt - uprawnienia Android Auto"
echo ""

# Pokaż najważniejsze błędy
if [ -f "$LOG_DIR/logcat_security_errors.txt" ]; then
    ERROR_COUNT=$(wc -l < "$LOG_DIR/logcat_security_errors.txt" | tr -d ' ')
    if [ "$ERROR_COUNT" -gt 0 ]; then
        echo -e "${YELLOW}⚠️  Znaleziono $ERROR_COUNT błędów SecurityException:${NC}"
        head -5 "$LOG_DIR/logcat_security_errors.txt"
        echo ""
    fi
fi
