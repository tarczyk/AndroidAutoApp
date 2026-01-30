# Jak sprawdzić czy aplikacja jest widoczna w Android Auto

## Krok po kroku - Sprawdzenie w "Customize launcher"

### 1. Otwórz aplikację Android Auto na telefonie
- Znajdź ikonę **Android Auto** na telefonie
- Otwórz aplikację

### 2. Przejdź do ustawień
- Kliknij menu hamburger (☰) w lewym górnym rogu
- Wybierz **"Ustawienia"** (Settings)

### 3. Włącz Developer mode (jeśli jeszcze nie włączone)
- Przewiń do dołu
- Znajdź **"Wersja"** (Version)
- **Dotknij 10 razy** na "Wersja"
- Powinieneś zobaczyć komunikat "Developer mode enabled"

### 4. Włącz Unknown sources
- W ustawieniach znajdź **"Developer mode"** (po włączeniu)
- Włącz **"Unknown sources"** (umożliwia sideload APK)
- Ustaw **"Application mode"** na **"Developer"**

### 5. Przejdź do "Customize launcher"
- W ustawieniach Android Auto znajdź:
  - **"Customize launcher"** lub
  - **"Dostosuj aplikacje w Menu"** lub
  - **"Customize apps"**
- Otwórz tę opcję

### 6. Sprawdź czy "GPS Tracker" jest na liście
W "Customize launcher" powinieneś zobaczyć listę aplikacji podzieloną na sekcje:

#### Sekcja "Widoczne" (Visible/Enabled):
- Tutaj powinny być aplikacje widoczne w Android Auto
- **Szukaj: "GPS Tracker"** lub **"Android Auto App"**

#### Sekcja "Ukryte" (Hidden):
- Tutaj mogą być aplikacje, które są zainstalowane ale ukryte
- **Sprawdź czy "GPS Tracker" jest tutaj**

### 7. Jeśli aplikacja jest w sekcji "Ukryte":
- **Przenieś** aplikację "GPS Tracker" do sekcji "Widoczne"
- **Włącz** aplikację (przełącznik powinien być ON)

### 8. Jeśli aplikacji NIE MA na liście:
To oznacza, że Android Auto nie wykrywa aplikacji. Wykonaj:

#### a) Wyczyść cache Android Auto:
```bash
export PATH="$HOME/Library/Android/sdk/platform-tools:$PATH"
adb shell pm clear com.google.android.projection.gearhead
```

#### b) Zrestartuj telefon:
```bash
./restart_telefon.sh
```

#### c) Sprawdź czy aplikacja jest zainstalowana:
```bash
adb shell pm list packages | grep androidautoapp
```
Powinieneś zobaczyć: `package:com.example.androidautoapp`

#### d) Zainstaluj aplikację ponownie:
```bash
./buduj_i_instaluj.sh
```

#### e) Sprawdź logi:
```bash
./sprawdz_logi.sh
```

### 9. Po włączeniu aplikacji:
1. **Odłącz telefon** od USB/DHU
2. **Zrestartuj telefon** (ważne!)
3. **Podłącz ponownie** do DHU lub auta
4. **Sprawdź** czy "GPS Tracker" pojawia się w launcherze Android Auto

## Alternatywna metoda sprawdzenia przez ADB

Możesz sprawdzić czy aplikacja jest widoczna dla Android Auto przez ADB:

```bash
export PATH="$HOME/Library/Android/sdk/platform-tools:$PATH"

# Sprawdź czy aplikacja jest zainstalowana
adb shell pm list packages | grep androidautoapp

# Sprawdź szczegóły aplikacji
adb shell dumpsys package com.example.androidautoapp | grep -A 5 "CarAppService"

# Sprawdź czy Android Auto widzi aplikację
adb shell dumpsys package com.google.android.projection.gearhead | grep -i "androidautoapp\|GPS"
```

## Rozwiązywanie problemów

### Problem: Aplikacja nie pojawia się w "Customize launcher"

**Możliwe przyczyny:**
1. ❌ "Unknown sources" nie jest włączone
2. ❌ Developer mode nie jest włączony
3. ❌ Aplikacja nie jest poprawnie zainstalowana
4. ❌ Android Auto nie wykryło aplikacji (trzeba restart telefonu)

**Rozwiązanie:**
1. Włącz "Unknown sources" i Developer mode
2. Wyczyść cache Android Auto: `adb shell pm clear com.google.android.projection.gearhead`
3. Zrestartuj telefon
4. Zainstaluj aplikację ponownie: `./buduj_i_instaluj.sh`
5. Sprawdź logi: `./sprawdz_logi.sh`

### Problem: Aplikacja jest w "Ukryte" ale nie można jej przenieść

**Rozwiązanie:**
- Wyłącz i włącz aplikację (przełącznik)
- Zrestartuj telefon
- Sprawdź czy aplikacja ma poprawne uprawnienia

## Weryfikacja

Po wykonaniu wszystkich kroków, aplikacja "GPS Tracker" powinna:
- ✅ Być widoczna w "Customize launcher" w sekcji "Widoczne"
- ✅ Mieć włączony przełącznik (ON)
- ✅ Pojawiać się w launcherze Android Auto po podłączeniu do auta/DHU
