#!/bin/bash

# Skrypt do sprawdzania logów Android Auto i aplikacji

export PATH="$HOME/Library/Android/sdk/platform-tools:$PATH"

echo "📱 Sprawdzanie logów Android Auto..."
echo ""

echo "=== Aplikacja zainstalowana? ==="
adb shell pm list packages | grep -i "androidautoapp\|com.example"
echo ""

echo "=== Logi CarAppService (ostatnie 30 linii) ==="
adb logcat -d | grep -i "CarAppService\|onCreateSession\|com.example.androidautoapp" | tail -30
echo ""

echo "=== Logi Android Auto (ostatnie 20 linii) ==="
adb logcat -d | grep -i "AndroidAuto\|gearhead\|projection" | tail -20
echo ""

echo "=== Błędy i SecurityException (ostatnie 20 linii) ==="
adb logcat -d | grep -i "SecurityException\|Permission.*denied\|CarApp" | tail -20
echo ""

echo "=== Informacje o pakiecie ==="
adb shell dumpsys package com.example.androidautoapp | grep -A 3 -i "service\|car\|auto" | head -20
echo ""

echo "✅ Sprawdzanie zakończone"
echo ""
echo "💡 Aby monitorować logi na żywo:"
echo "   adb logcat | grep -i 'CarApp\|AndroidAutoApp\|GPS'"
