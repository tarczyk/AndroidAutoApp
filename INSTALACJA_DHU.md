# Instalacja DHU (Desktop Head Unit) dla Android Auto

## Metoda 1: Przez Android Studio (NAJPROSTSZA)

### Krok 1: Otwórz Android Studio
1. Otwórz **Android Studio**

### Krok 2: Otwórz SDK Manager
1. W Android Studio: **Tools → SDK Manager**
   - Lub: **File → Settings → Appearance & Behavior → System Settings → Android SDK** (Windows/Linux)
   - Lub: **Android Studio → Preferences → Appearance & Behavior → System Settings → Android SDK** (macOS)

### Krok 3: Zainstaluj Android Auto Desktop Head Unit
1. Przejdź do zakładki **SDK Tools**
2. Przewiń w dół i znajdź **"Android Auto Desktop Head Unit"**
3. Zaznacz checkbox obok **"Android Auto Desktop Head Unit"**
4. Kliknij **"Apply"** lub **"OK"**
5. Poczekaj na zakończenie instalacji

### Krok 4: Uruchom DHU
1. W Android Studio: **Tools → Android Auto → Desktop Head Unit**
2. DHU powinien się uruchomić w osobnym oknie

## Metoda 2: Przez command line (sdkmanager)

Jeśli masz zainstalowany Android SDK command-line tools:

```bash
export JAVA_HOME=/Applications/Android\ Studio.app/Contents/jbr/Contents/Home
export PATH="$HOME/Library/Android/sdk/cmdline-tools/latest/bin:$PATH"

# Zainstaluj DHU
sdkmanager "extras;google;auto"
```

## Metoda 3: Sprawdź czy już jest zainstalowany

DHU powinien być w:
```
$HOME/Library/Android/sdk/extras/google/auto/
```

Sprawdź:
```bash
ls -la "$HOME/Library/Android/sdk/extras/google/auto/"
```

## Uruchamianie DHU

### Metoda 1: Użyj skryptu pomocniczego (NAJPROSTSZE)
```bash
cd /Users/tarczyk/GitReposPriv/AndroidAutoApp
./uruchom_dhu.sh
```

Skrypt automatycznie:
- Sprawdza czy telefon jest podłączony
- Uruchamia DHU z flagą `-u` (USB transport)

### Metoda 2: Z Android Studio:
1. **Tools → Android Auto → Desktop Head Unit**

### Metoda 3: Z command line (z flagą USB):
```bash
cd "$HOME/Library/Android/sdk/extras/google/auto"
./desktop-head-unit -u
```

**⚠️ Ważne:** Użyj flagi `-u` aby połączyć się przez USB. Bez tej flagi DHU próbuje połączyć się przez ADB forwarding (port 5277), co wymaga dodatkowej konfiguracji.

## Konfiguracja DHU

DHU uruchomi się w oknie przeglądarki. Możesz skonfigurować:
- Rozdzielczość ekranu
- Orientację (portrait/landscape)
- Symulację różnych czujników samochodu

## Podłączanie telefonu

1. Podłącz telefon do komputera przez **USB**
2. Włącz **debugowanie USB** na telefonie
3. W DHU powinieneś zobaczyć ekran telefonu
4. Uruchom Android Auto na telefonie
5. Aplikacja powinna pojawić się w DHU

## Rozwiązywanie problemów

### Problem: "Failed to start Google Automotive Link" lub "failed" przy połączeniu

**Rozwiązanie:** Użyj flagi `-u` dla transportu USB:
```bash
cd "$HOME/Library/Android/sdk/extras/google/auto"
./desktop-head-unit -u
```

Lub użyj skryptu pomocniczego:
```bash
./uruchom_dhu.sh
```

### Problem: "no devices/emulators found"

**Rozwiązanie:**
1. Podłącz telefon do komputera przez kabel USB
2. Włącz debugowanie USB na telefonie:
   - Ustawienia → O telefonie → Kliknij 7 razy na "Numer kompilacji"
   - Ustawienia → Opcje programistora → Włącz "Debugowanie USB"
3. Zaakceptuj dialog "Zezwolić na debugowanie USB" na telefonie
4. Sprawdź połączenie: `adb devices`

### Problem: DHU nie uruchamia się
1. Sprawdź czy Android SDK jest zainstalowany
2. Sprawdź czy Java/JDK jest zainstalowany
3. Sprawdź logi w konsoli Android Studio

### Problem: Telefon nie jest widoczny w DHU
1. Sprawdź czy debugowanie USB jest włączone
2. Sprawdź czy kabel USB obsługuje transfer danych
3. Spróbuj zrestartować ADB: `adb kill-server && adb start-server`
4. Upewnij się że używasz flagi `-u`: `./desktop-head-unit -u`