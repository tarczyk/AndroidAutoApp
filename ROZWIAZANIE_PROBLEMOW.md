# Rozwiązanie problemów z Android Auto

## Problem 1: Aplikacja nie pojawia się w Android Auto

### Diagnoza:
- ✅ Aplikacja jest zainstalowana (`com.example.androidautoapp`)
- ✅ CarAppService jest zarejestrowany z poprawnymi kategoriami
- ❌ Android Auto nie uruchamia aplikacji (brak logów `onCreateSession`)

### Rozwiązanie:

#### Krok 1: Sprawdź ustawienia Android Auto na telefonie
1. Otwórz aplikację **Android Auto** na telefonie
2. Menu (☰) → **Ustawienia**
3. **Developer mode**: Dotknij "Wersja" 10 razy
4. Włącz **"Unknown sources"**
5. Ustaw **"Application mode"** na **"Developer"**
6. Przejdź do **"Customize launcher"** lub **"Dostosuj aplikacje w Menu"**
7. Sprawdź czy **"GPS Tracker"** jest na liście aplikacji
8. Jeśli jest w sekcji "Ukryte", przenieś do widocznych i **włącz**

#### Krok 2: Wyczyść cache Android Auto
```bash
export PATH="$HOME/Library/Android/sdk/platform-tools:$PATH"
adb shell pm clear com.google.android.projection.gearhead
```

#### Krok 3: Zrestartuj telefon
```bash
./restart_telefon.sh
```

#### Krok 4: Sprawdź czy aplikacja jest widoczna
Po restarcie, podłącz telefon do DHU lub auta i sprawdź czy "GPS Tracker" pojawia się w launcherze Android Auto.

## Problem 2: Biała ramka wokół ekranu DHU

### Rozwiązanie:
✅ **Naprawione** - Usunięto marginesy w konfiguracji DHU:
- `marginwidth = 0`
- `marginheight = 0`

Jeśli nadal widzisz ramkę, zrestartuj DHU:
```bash
# Zatrzymaj DHU (Ctrl+C)
# Uruchom ponownie:
./uruchom_dhu.sh
```

## Problem 3: Rozdzielczość 7 cali nie działa

### Rozwiązanie:
✅ **Zaktualizowano** konfigurację do:
- Rozdzielczość: `1280x720` (HD dla 7 cali)
- DPI: `213` (odpowiednie dla 7 cali)
- Framerate: `60` FPS

### Jeśli nadal widzisz 750x370:
1. Zatrzymaj DHU (Ctrl+C w terminalu)
2. Sprawdź czy plik konfiguracyjny istnieje:
   ```bash
   cat "$HOME/Library/Android/sdk/extras/google/auto/config/default_7in.ini"
   ```
3. Uruchom DHU ponownie:
   ```bash
   ./uruchom_dhu.sh
   ```

## Sprawdzanie logów na żywo

### Monitoruj logi podczas uruchamiania aplikacji:
```bash
export PATH="$HOME/Library/Android/sdk/platform-tools:$PATH"
adb logcat | grep -i "CarApp\|AndroidAutoApp\|GPS\|onCreateSession"
```

### Sprawdź wszystkie logi aplikacji:
```bash
./sprawdz_logi.sh
```

## Weryfikacja konfiguracji

### Sprawdź czy aplikacja jest poprawnie skonfigurowana:
```bash
export PATH="$HOME/Library/Android/sdk/platform-tools:$PATH"
adb shell dumpsys package com.example.androidautoapp | grep -A 5 "CarAppService"
```

Powinieneś zobaczyć:
```
androidx.car.app.CarAppService:
  Action: "androidx.car.app.CarAppService"
  Category: "androidx.car.app.category.PROJECTION"
  Category: "androidx.car.app.category.POI"
```

## Jeśli nadal nie działa

1. **Sprawdź czy aplikacja jest widoczna w Android Auto:**
   - Otwórz Android Auto na telefonie
   - Sprawdź "Customize launcher"
   - Jeśli aplikacji nie ma, sprawdź ustawienia "Unknown sources"

2. **Sprawdź logi podczas uruchamiania:**
   ```bash
   adb logcat -c  # Wyczyść logi
   # Teraz uruchom aplikację w Android Auto
   adb logcat | grep -i "CarApp\|SecurityException\|Permission"
   ```

3. **Zainstaluj aplikację ponownie:**
   ```bash
   ./buduj_i_instaluj.sh
   ./restart_telefon.sh
   ```

4. **Sprawdź czy debug manifest działa:**
   - Debug build automatycznie usuwa wymaganie uprawnienia `androidx.car.app.CarAppService`
   - Upewnij się że budujesz debug build: `./gradlew assembleDebug`
