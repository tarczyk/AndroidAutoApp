#!/bin/bash

# Skrypt do sprawdzania logów po crashu aplikacji

echo "📱 Sprawdzanie logów aplikacji GPS Tracker..."
echo ""

echo "=== Błędy aplikacji ==="
adb logcat -d | grep -E "com.example.androidautoapp.*Error|com.example.androidautoapp.*Exception|com.example.androidautoapp.*FATAL" | tail -20

echo ""
echo "=== Błędy CarApp ==="
adb logcat -d | grep -E "CarApp.H.Tem.*Error|CarApp.*Exception" | tail -20

echo ""
echo "=== Ostatnie logi aplikacji ==="
adb logcat -d | grep "com.example.androidautoapp" | tail -30

echo ""
echo "=== Stacktrace (jeśli jest) ==="
adb logcat -d | grep -A 15 "com.example.androidautoapp" | grep -A 15 "Exception\|Error\|FATAL" | tail -30
