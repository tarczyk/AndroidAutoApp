#!/bin/bash

# Skrypt do restartowania telefonu przez ADB

export PATH="$HOME/Library/Android/sdk/platform-tools:$PATH"

if ! command -v adb &> /dev/null; then
    echo "❌ Błąd: ADB nie jest dostępne"
    echo "Sprawdź czy Android SDK jest zainstalowany w: $HOME/Library/Android/sdk"
    exit 1
fi

if ! adb devices | grep -q "device$"; then
    echo "❌ Błąd: Telefon nie jest podłączony"
    echo "Sprawdź połączenie USB i debugowanie USB"
    exit 1
fi

echo "🔄 Restartowanie telefonu..."
adb reboot

echo "✅ Telefon został zrestartowany"
echo "Poczekaj aż telefon się uruchomi..."
