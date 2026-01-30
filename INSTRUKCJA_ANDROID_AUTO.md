# Instrukcja konfiguracji Android Auto

## 1. Ustawienia Android Auto (najczęstszy problem)

### Developer mode
W aplikacji **Android Auto** na telefonie:
1. Otwórz aplikację Android Auto
2. Menu hamburger (☰) → **Ustawienia**
3. Przewiń do dołu i znajdź **Wersja** (Version)
4. **Dotknij 10 razy** na "Wersja" aby włączyć Developer mode

### Unknown sources
1. W ustawieniach Android Auto znajdź **Developer mode** (po włączeniu)
2. Włącz **"Unknown sources"** (umożliwia sideload APK)
3. Ustaw **"Application mode"** na **"Developer"**

### Customize launcher
1. W ustawieniach Android Auto znajdź **"Customize launcher"** lub **"Dostosuj aplikacje w Menu"**
2. Sprawdź, czy aplikacja **"GPS Tracker"** jest na liście
3. Jeśli jest w sekcji "Ukryte", przenieś ją do widocznych aplikacji
4. Włącz aplikację

### Restart
1. **Odłącz telefon** od auta/USB
2. **Zrestartuj telefon** (ważne!)
3. **Podłącz ponownie** do auta lub uruchom Android Auto ponownie

## 2. Instalacja aplikacji

### Zbuduj i zainstaluj APK:
```bash
./buduj_i_instaluj.sh
```

### Lub ręcznie:
```bash
# Zbuduj APK
./gradlew assembleDebug

# Zainstaluj na telefonie
export PATH="$HOME/Library/Android/sdk/platform-tools:$PATH"
adb install -r app/build/outputs/apk/debug/*.apk
```

## 3. Wyczyść cache Android Auto

Jeśli aplikacja nie pojawia się:
1. **Ustawienia** → **Aplikacje** → **Android Auto**
2. **Wyczyść dane** (Clear data)
3. **Wyczyść cache** (Clear cache)
4. **Zrestartuj telefon**

## 4. Sprawdź logi

Jeśli aplikacja nadal nie działa, sprawdź logi:
```bash
export PATH="$HOME/Library/Android/sdk/platform-tools:$PATH"
adb logcat | grep -i "CarApp\|AndroidAutoApp\|GPS"
```

## 5. Testowanie z DHU (Desktop Head Unit)

### Uruchom DHU:
```bash
./uruchom_dhu.sh
```

### Sprawdź połączenie:
```bash
adb devices
```

DHU powinien pokazać aplikację "GPS Tracker" w launcherze.

## 6. Rozwiązywanie problemów

### Problem: Aplikacja nie pojawia się w Android Auto
**Rozwiązanie:**
1. ✅ Sprawdź czy "Unknown sources" jest włączone
2. ✅ Sprawdź czy Developer mode jest włączony
3. ✅ Sprawdź "Customize launcher" - czy aplikacja jest włączona
4. ✅ Zrestartuj telefon
5. ✅ Wyczyść cache Android Auto

### Problem: SecurityException przy uruchomieniu
**Rozwiązanie:**
- Debug build automatycznie usuwa wymaganie uprawnienia `androidx.car.app.CarAppService`
- Dla release build: aplikacja musi być podpisana i opublikowana w Google Play

### Problem: Brak uprawnień do lokalizacji
**Rozwiązanie:**
1. Otwórz aplikację na telefonie (nie Android Auto)
2. Przyznaj uprawnienia do lokalizacji
3. Włącz "Zawsze" dla lokalizacji w tle

### Problem: Samsung - aplikacja się wyłącza
**Rozwiązanie:**
1. Ustawienia → Bateria → Optymalizacja baterii
2. Znajdź "GPS Tracker"
3. Wyłącz optymalizację baterii dla aplikacji

## 7. Konfiguracja w kodzie

### AndroidManifest.xml
- ✅ `androidx.car.app.minCarApiLevel` = 1
- ✅ `androidx.car.app.minCarSdkVersion` = 1
- ✅ `com.google.android.gms.car.application` → `@xml/automotive_app_desc`
- ✅ Intent-filter z `PROJECTION` i `POI` kategoriami
- ✅ Foreground service z typem `location|connectedDevice`

### automotive_app_desc.xml
- ✅ `<uses name="template" />` - wymagane dla MessageTemplate

### Uprawnienia
- ✅ `FOREGROUND_SERVICE`
- ✅ `FOREGROUND_SERVICE_LOCATION`
- ✅ `FOREGROUND_SERVICE_CONNECTED_DEVICE`
- ✅ `ACCESS_FINE_LOCATION`
- ✅ `ACCESS_BACKGROUND_LOCATION`

## 8. Po poprawkach

1. **Rebuild** aplikacji: `./gradlew assembleDebug`
2. **Install** na telefonie: `adb install -r app/build/outputs/apk/debug/*.apk`
3. **Restart** Android Auto (wyczyść cache lub zrestartuj telefon)
4. **Sprawdź** czy aplikacja pojawia się w launcherze jako **"GPS Tracker"**

## 9. Weryfikacja

Aplikacja powinna:
- ✅ Pojawiać się w Android Auto launcherze jako "GPS Tracker"
- ✅ Pokazywać MessageTemplate z pozycją GPS
- ✅ Odświeżać się co 20 sekund
- ✅ Działać w tle jako foreground service
- ✅ Pokazywać notification w drawerze telefonu

Jeśli nadal nie działa, prześlij logi z `adb logcat | grep -i "CarApp"`.
