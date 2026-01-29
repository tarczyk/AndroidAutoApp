#!/bin/bash
LATEST_APK=$(ls -t app/build/outputs/apk/debug/AndroidAutoApp-*.apk 2>/dev/null | head -1)

if [ -z "$LATEST_APK" ]; then
    echo "Nie znaleziono APK"
    exit 1
fi

echo "Szukam telefonu..."
for i in {1..10}; do
    for VOL in /Volumes/*; do
        if [ -d "$VOL" ] && [ -w "$VOL" ] 2>/dev/null; then
            VOL_NAME=$(basename "$VOL")
            if [ "$VOL_NAME" != "Macintosh HD" ] && [ "$VOL_NAME" != "config" ]; then
                if [ -d "$VOL/Download" ]; then
                    echo "✓ Znaleziono telefon: $VOL_NAME"
                    cp "$LATEST_APK" "$VOL/Download/" && echo "✓ APK skopiowany!" && exit 0
                elif [ -d "$VOL/Internal Storage/Download" ]; then
                    echo "✓ Znaleziono telefon: $VOL_NAME"
                    cp "$LATEST_APK" "$VOL/Internal Storage/Download/" && echo "✓ APK skopiowany!" && exit 0
                fi
            fi
        fi
    done
    sleep 1
done

echo "Telefon nie został znaleziony. Upewnij się że:"
echo "1. Telefon jest podłączony przez USB"
echo "2. Na telefonie wybrano 'Transfer plików'"
