#!/bin/bash

# Skrypt do wyświetlania logów z błędami aplikacji

# Ustawienie ścieżki do ADB
export PATH="$HOME/Library/Android/sdk/platform-tools:$PATH"

echo "=== Błędy aplikacji GPS Tracker ==="
adb logcat -d | grep -E "com.example.androidautoapp.*Error|com.example.androidautoapp.*Exception|com.example.androidautoapp.*FATAL" | tail -20

echo ""
echo "=== Błędy CarApp ==="
adb logcat -d | grep -E "CarApp.H.Tem.*Error|CarApp.*Exception|CarApp.*FATAL" | tail -20

echo ""
echo "=== Wszystkie logi aplikacji ==="
adb logcat -d | grep "com.example.androidautoapp" | tail -30

echo ""
echo "=== Stacktrace (jeśli jest) ==="
adb logcat -d | grep -A 20 "com.example.androidautoapp" | grep -A 20 "Exception\|Error\|FATAL\|at " | tail -50

echo ""
echo "=== Błędy ClassCastException ==="
adb logcat -d | grep -A 10 "ClassCastException" | tail -30

echo ""
echo "=== Błędy IllegalArgumentException ==="
adb logcat -d | grep -A 10 "IllegalArgumentException" | grep -E "androidautoapp|CarApp" | tail -30
