# Jak podłączyć urządzenie Android do komputera

## Problem: "adb: no devices/emulators found"

To oznacza że ADB nie widzi żadnego podłączonego urządzenia Android.

## Rozwiązanie krok po kroku:

### 1. Sprawdź połączenie USB

**Na telefonie:**
- Podłącz telefon do komputera przez kabel USB
- Upewnij się że kabel obsługuje transfer danych (nie tylko ładowanie)
- Użyj oryginalnego kabla od producenta telefonu

### 2. Włącz Debugowanie USB

**Na telefonie Android:**
1. Przejdź do **Ustawienia → O telefonie**
2. Kliknij 7 razy na **Numer kompilacji** (Build number)
3. Zobaczysz komunikat "Jesteś teraz programistą"
4. Wróć do **Ustawienia**
5. Znajdź **Opcje programistora** (Developer options)
6. Włącz **Debugowanie USB** (USB debugging)
7. Jeśli pojawi się dialog, zaakceptuj **Zawsze pozwalaj z tego komputera**

### 3. Sprawdź połączenie

**W terminalu:**
```bash
export PATH="$HOME/Library/Android/sdk/platform-tools:$PATH"
adb devices
```

Powinieneś zobaczyć:
```
List of devices attached
XXXXXXXXX    device
```

Jeśli widzisz `unauthorized`:
- Sprawdź telefon - powinien pojawić się dialog z pytaniem o pozwolenie
- Zaakceptuj dialog na telefonie
- Sprawdź ponownie: `adb devices`

### 4. Jeśli nadal nie działa

**Restart ADB:**
```bash
adb kill-server
adb start-server
adb devices
```

**Sprawdź czy USB jest w trybie transferu danych:**
- Na telefonie powinien pojawić się dialog "Zezwolić na dostęp do danych USB?"
- Wybierz "Zezwól" lub "Transfer plików"

**Sprawdź czy kabel działa:**
- Spróbuj innego kabla USB
- Spróbuj innego portu USB w komputerze

### 5. Instalacja aplikacji

Gdy urządzenie jest widoczne:
```bash
export PATH="$HOME/Library/Android/sdk/platform-tools:$PATH"
adb install -r app/build/outputs/apk/debug/AndroidAutoApp-v1.0-b1-debug-*.apk
```

## Alternatywa: Instalacja ręczna

Jeśli ADB nie działa, możesz zainstalować aplikację ręcznie:

1. **Skopiuj APK na telefon:**
   - Przez email, AirDrop, lub bezpośrednio przez USB (tryb transferu plików)
   - APK znajduje się w: `app/build/outputs/apk/debug/AndroidAutoApp-v1.0-b1-debug-*.apk`

2. **Zainstaluj na telefonie:**
   - Otwórz plik APK na telefonie
   - Jeśli pojawi się ostrzeżenie o "nieznanych źródłach", włącz instalację z nieznanych źródeł w ustawieniach
   - Zainstaluj aplikację

## Sprawdzenie czy urządzenie jest podłączone

```bash
# Sprawdź listę urządzeń
adb devices

# Jeśli widzisz urządzenie, możesz zainstalować aplikację
adb install -r app/build/outputs/apk/debug/AndroidAutoApp-v1.0-b1-debug-*.apk
```

## Troubleshooting

### Problem: "device unauthorized"
**Rozwiązanie:** Zaakceptuj dialog na telefonie o debugowaniu USB

### Problem: "no devices/emulators found"
**Rozwiązanie:**
1. Sprawdź czy kabel USB jest podłączony
2. Sprawdź czy debugowanie USB jest włączone
3. Spróbuj innego kabla USB
4. Restart ADB: `adb kill-server && adb start-server`

### Problem: Telefon się ładuje ale nie jest widoczny
**Rozwiązanie:** Zmień tryb USB na "Transfer plików" w ustawieniach telefonu
