#!/bin/bash

# Skrypt do budowania i instalacji aplikacji Android Auto

set -e

# Ustawienie Java z Android Studio
export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
export PATH="$JAVA_HOME/bin:$PATH"

echo "🔨 Budowanie aplikacji..."
./gradlew assembleDebug

# Znajdź najnowszy APK
APK_FILE=$(find app/build/outputs/apk/debug -name "*.apk" -type f | sort -r | head -1)

if [ -z "$APK_FILE" ]; then
    echo "❌ Błąd: Nie znaleziono pliku APK"
    exit 1
fi

echo ""
echo "📦 Znaleziony APK: $APK_FILE"
echo ""

# Ustawienie ścieżki do ADB
export PATH="$HOME/Library/Android/sdk/platform-tools:$PATH"

# Sprawdź czy telefon jest podłączony
echo "📱 Sprawdzanie połączenia z telefonem..."
DEVICES=$(adb devices | grep -v "List" | grep "device$" | wc -l | tr -d ' ')

if [ "$DEVICES" -eq 0 ]; then
    echo "❌ Błąd: Telefon nie jest podłączony"
    echo ""
    echo "Wykonaj następujące kroki:"
    echo "1. Podłącz telefon do komputera przez kabel USB"
    echo "2. Włącz debugowanie USB na telefonie:"
    echo "   - Ustawienia → O telefonie → Kliknij 7 razy na 'Numer kompilacji'"
    echo "   - Ustawienia → Opcje programistora → Włącz 'Debugowanie USB'"
    echo "3. Zaakceptuj dialog 'Zezwolić na debugowanie USB' na telefonie"
    echo "4. Sprawdź połączenie: adb devices"
    echo ""
    echo "Lub zbuduj APK bez instalacji:"
    echo "   ./gradlew assembleDebug"
    echo "   APK będzie w: app/build/outputs/apk/debug/"
    echo ""
    exit 1
fi

echo "✅ Telefon jest podłączony ($DEVICES urządzeń)"
adb devices
echo ""

echo "🗑️  Odinstalowywanie starej wersji (jeśli istnieje)..."
adb uninstall com.example.androidautoapp 2>/dev/null || echo "Aplikacja nie była zainstalowana"

echo "📥 Instalowanie nowej wersji aplikacji..."
adb install "$APK_FILE"

echo ""
echo "✅ Aplikacja została zainstalowana!"
echo ""
echo "⚠️  WAŻNE: Zrestartuj telefon, aby Android Auto wykryło aplikację:"
echo "   ./restart_telefon.sh"
echo ""
