#!/bin/bash

echo "=== Testowanie lokalnej aplikacji Android Auto ==="
echo ""

# Ustawienia
export JAVA_HOME=/Applications/Android\ Studio.app/Contents/jbr/Contents/Home
export PATH="$JAVA_HOME/bin:$HOME/Library/Android/sdk/platform-tools:$PATH"

echo "1. Budowanie APK..."
./gradlew assembleDebug --no-daemon 2>&1 | tail -3

echo ""
echo "2. Sprawdzanie czy telefon jest podłączony..."
if adb devices | grep -q "device$"; then
    echo "✓ Telefon wykryty!"
    echo ""
    echo "3. Instalowanie aplikacji..."
    LATEST_APK=$(ls -t app/build/outputs/apk/debug/AndroidAutoApp-*.apk 2>/dev/null | head -1)
    if [ -n "$LATEST_APK" ]; then
        adb install -r "$LATEST_APK"
        echo ""
        echo "4. Sprawdzanie rejestracji serwisu..."
        ./check_service.sh
        echo ""
        echo "5. Przygotowanie do monitorowania logów..."
        echo "   Uruchom w osobnym terminalu:"
        echo "   adb logcat | grep -i 'carapp\|androidauto\|CarAppService'"
    else
        echo "✗ Nie znaleziono APK"
    fi
else
    echo "✗ Telefon nie jest podłączony"
    echo ""
    echo "Instrukcje:"
    echo "1. Podłącz telefon przez USB"
    echo "2. Włącz debugowanie USB na telefonie"
    echo "3. Uruchom ponownie: ./test_app.sh"
    echo ""
    echo "Lub zainstaluj aplikację ręcznie przez OpenMTP"
fi

echo ""
echo "=== Następne kroki ==="
echo "1. Zrestartuj telefon po instalacji"
echo "2. Otwórz Android Auto → Ustawienia → Aplikacje do samochodu"
echo "3. Sprawdź czy aplikacja pojawiła się na liście"
echo "4. Włącz aplikację"
echo "5. Podłącz telefon do samochodu lub użyj DHU"
