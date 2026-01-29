#!/bin/bash
PACKAGE="com.example.androidautoapp"

echo "=== Sprawdzanie rejestracji serwisu ==="
echo ""

echo "1. Czy aplikacja jest zainstalowana?"
if adb shell pm list packages | grep -q "$PACKAGE"; then
    echo "✓ Tak"
else
    echo "✗ Nie"
    exit 1
fi

echo ""
echo "2. Czy serwis jest zarejestrowany?"
if adb shell dumpsys package "$PACKAGE" | grep -q "CarAppService"; then
    echo "✓ Tak"
else
    echo "✗ Nie"
fi

echo ""
echo "3. Czy intent-filter ma akcję CarAppService?"
if adb shell dumpsys package "$PACKAGE" | grep -q "androidx.car.app.CarAppService"; then
    echo "✓ Tak"
else
    echo "✗ Nie"
fi

echo ""
echo "4. Czy intent-filter ma kategorię PROJECTION?"
if adb shell dumpsys package "$PACKAGE" | grep -q "PROJECTION"; then
    echo "✓ Tak"
else
    echo "✗ Nie"
fi

echo ""
echo "5. Czy serwis jest exported?"
if adb shell dumpsys package "$PACKAGE" | grep -A 3 "CarAppService" | grep -q "exported=true"; then
    echo "✓ Tak"
else
    echo "✗ Nie"
fi

echo ""
echo "=== Szczegóły serwisu ==="
adb shell dumpsys package "$PACKAGE" | grep -A 10 "CarAppService"
