# 🧪 Testowanie Geofence - Instrukcja

## 📋 Wymagania wstępne

1. ✅ Aplikacja zainstalowana na telefonie
2. ✅ Android Auto Developer Mode włączony
3. ✅ Uprawnienia lokalizacji przyznane
4. ✅ DHU uruchomiony (opcjonalnie, dla testów na komputerze)

## 🎯 Metoda 1: Test z Mock Location (Najłatwiejsza)

### Krok 1: Włącz Mock Location na telefonie

1. **Włącz tryb deweloperski:**
   - Ustawienia → O telefonie → Naciśnij 7x na "Numer kompilacji"

2. **Włącz opcje deweloperskie:**
   - Ustawienia → System → Opcje deweloperskie
   - Włącz "Mock location app"

3. **Zainstaluj aplikację do mock location:**
   - Pobierz z Play Store: "Fake GPS Location" lub podobną
   - Ustaw ją jako aplikację mock location w opcjach deweloperskich

### Krok 2: Skonfiguruj współrzędne bramy

Edytuj plik `GeofenceReceiver.kt` i ustaw współrzędne bramy:

```kotlin
// Współrzędne bramy (do skonfigurowania)
const val GATE_LAT = 50.123456  // Zmień na współrzędne Twojej bramy
const val GATE_LON = 19.987654   // Zmień na współrzędne Twojej bramy
```

**Jak znaleźć współrzędne:**
- Otwórz Google Maps na telefonie
- Znajdź lokalizację bramy
- Długo naciśnij na mapę → współrzędne pojawią się w wyszukiwarce

### Krok 3: Zbuduj i zainstaluj aplikację

```bash
./buduj_i_instaluj.sh
```

### Krok 4: Ustaw mock location POZA obszarem geofence

1. Otwórz aplikację mock location
2. Ustaw lokalizację **co najmniej 250m od bramy** (poza obszarem 200m)
3. Uruchom Android Auto (lub DHU)
4. Otwórz aplikację "GPS Tracker"

### Krok 5: Przenieś mock location DO obszaru geofence

1. W aplikacji mock location ustaw lokalizację **w promieniu 200m od bramy**
2. **Oczekiwany rezultat:**
   - Alert "🚪 Blisko bramy!" pojawi się nad mapą
   - Przycisk "Otwórz bramę" będzie dostępny
   - Alert zniknie po 20 sekundach lub po kliknięciu

## 🎯 Metoda 2: Test z rzeczywistą lokalizacją

### Krok 1: Skonfiguruj współrzędne bramy

Edytuj `GeofenceReceiver.kt` z rzeczywistymi współrzędnymi bramy.

### Krok 2: Zbuduj i zainstaluj

```bash
./buduj_i_instaluj.sh
```

### Krok 3: Uruchom aplikację

1. Podłącz telefon do samochodu z Android Auto (lub uruchom DHU)
2. Otwórz aplikację "GPS Tracker"
3. Jedź w kierunku bramy

### Krok 4: Obserwuj alert

Gdy znajdziesz się w promieniu **200m od bramy:**
- Alert "🚪 Blisko bramy!" pojawi się automatycznie
- Przycisk "Otwórz bramę" będzie dostępny

## 🔍 Sprawdzanie logów

### Monitoruj logi w czasie rzeczywistym:

```bash
adb logcat | grep -E "GeofenceReceiver|GeofenceManager|GateAlertScreen|GateActionReceiver"
```

### Zrzuć logi do pliku:

```bash
./zrzuc_logi.sh
```

### Sprawdź konkretne logi:

```bash
adb logcat -d | grep -E "GeofenceReceiver|Wjazd w obszar geofence|Blisko bramy"
```

## ✅ Oczekiwane zachowanie

### Gdy wjeżdżasz w obszar geofence (200m):

1. **Log w logcat:**
   ```
   GeofenceReceiver: Wjazd w obszar geofence - wysyłam broadcast do pokazania alertu bramy
   ```

2. **Alert na ekranie:**
   - MessageTemplate z tytułem "🚪 Blisko bramy!"
   - Tekst: "Otworzyć bramę?"
   - Przycisk "Otwórz bramę" (główny)
   - Przycisk "Anuluj" (dodatkowy)

3. **Po kliknięciu "Otwórz bramę":**
   - Log: `GateActionReceiver: Otrzymano żądanie otwarcia bramy`
   - HTTP request do `http://brama.local/open`
   - Alert znika

4. **Po 20 sekundach bez akcji:**
   - Alert znika automatycznie

## 🐛 Rozwiązywanie problemów

### Problem: Alert się nie pojawia

**Sprawdź:**
1. Czy geofence jest skonfigurowany:
   ```bash
   adb logcat -d | grep "Geofence skonfigurowany"
   ```

2. Czy uprawnienia lokalizacji są przyznane:
   - Ustawienia → Aplikacje → GPS Tracker → Uprawnienia → Lokalizacja → "Zawsze"

3. Czy aplikacja działa w tle:
   - Sprawdź notification "GPS Tracker" w panelu powiadomień

### Problem: Geofence nie działa

**Sprawdź:**
1. Czy Google Play Services są zaktualizowane
2. Czy lokalizacja GPS jest włączona na telefonie
3. Czy aplikacja ma uprawnienia do lokalizacji w tle

### Problem: Przycisk "Otwórz bramę" nie działa

**Sprawdź:**
1. Logi GateActionReceiver:
   ```bash
   adb logcat -d | grep "GateActionReceiver"
   ```

2. Czy URL bramy jest poprawny (domyślnie: `http://brama.local/open`)
3. Czy brama jest dostępna w sieci

## 🔧 Konfiguracja URL bramy

Edytuj `GateActionReceiver.kt`:

```kotlin
// URL do otwierania bramy (do skonfigurowania)
private const val GATE_OPEN_URL = "http://brama.local/open"
// Lub dla MQTT: "mqtt://brama.local:1883/gate/open"
```

**Przykłady:**
- HTTP: `http://192.168.1.100:8080/open`
- HTTPS: `https://brama.example.com/api/open`
- MQTT: `mqtt://brama.local:1883/gate/open`

## 📱 Testowanie na DHU (Desktop Head Unit)

1. **Uruchom DHU:**
   ```bash
   ./uruchom_dhu.sh
   ```

2. **Podłącz telefon przez USB**

3. **Uruchom aplikację w Android Auto**

4. **Użyj mock location** (patrz Metoda 1)

## 🎬 Szybki test (Mock Location)

```bash
# 1. Zbuduj i zainstaluj
./buduj_i_instaluj.sh

# 2. Uruchom DHU
./uruchom_dhu.sh

# 3. Włącz mock location na telefonie (250m od bramy)

# 4. Otwórz aplikację w Android Auto

# 5. Przenieś mock location do obszaru geofence (200m od bramy)

# 6. Obserwuj alert "🚪 Blisko bramy!"
```

## 📊 Sprawdzanie statusu geofence

```bash
# Sprawdź czy geofence jest aktywny
adb logcat -d | grep -E "Geofence|geofence" | tail -20

# Sprawdź ostatnie zdarzenia geofence
adb logcat -d | grep "GEOFENCE_TRANSITION"
```

---

**Gotowe!** 🎉 Teraz możesz przetestować aplikację z geofence.
