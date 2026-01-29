# Testowanie lokalnej aplikacji Android Auto

## ✅ Konfiguracja - Sprawdzenie

### 1. Meta-data w AndroidManifest.xml
✅ **DODANE** - Plik ma poprawną konfigurację:
```xml
<meta-data
    android:name="com.google.android.gms.car.application"
    android:resource="@xml/automotive_app_desc" />
```

### 2. Plik automotive_app_desc.xml
✅ **UTWORZONY** - `app/src/main/res/xml/automotive_app_desc.xml`
```xml
<automotiveApp>
    <uses name="template" />
    <uses name="notification" />
</automotiveApp>
```

### 3. Service w manifeście
✅ **SKONFIGUROWANY** - CarAppService z poprawnym intent-filter:
- Akcja: `androidx.car.app.CarAppService`
- Kategoria: `androidx.car.app.category.PROJECTION`
- Uprawnienia: `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_CONNECTED_DEVICE`

### 4. Biblioteka Car App Library
✅ **DODANA** - `androidx.car.app:app:1.4.0`

## 🧪 Metody testowania

### Metoda 1: Bezpośrednie testowanie na telefonie

#### Krok 1: Zbuduj i zainstaluj APK
```bash
# Zbuduj APK
./gradlew assembleDebug

# Zainstaluj na telefonie (jeśli ADB działa)
export PATH="$HOME/Library/Android/sdk/platform-tools:$PATH"
adb install -r app/build/outputs/apk/debug/AndroidAutoApp-v1.0-b1-debug-*.apk
```

#### Krok 2: Zrestartuj telefon
Po instalacji zrestartuj telefon - Android Auto wymaga restartu aby wykryć nową aplikację.

#### Krok 3: Sprawdź w Android Auto
1. Otwórz aplikację **Android Auto** na telefonie
2. Przejdź do: **Ustawienia → Aplikacje do samochodu** (lub "Dostosuj aplikacje w Menu")
3. Sprawdź czy **"Android Auto App"** pojawiła się na liście
4. Jeśli tak, **włącz ją**

#### Krok 4: Podłącz do samochodu
- Podłącz telefon do samochodu przez USB
- Aplikacja powinna pojawić się w Android Auto

### Metoda 2: Desktop Head Unit (DHU) - Emulator Android Auto

#### Instalacja DHU

**W Android Studio:**
1. Otwórz **Tools → SDK Manager**
2. Przejdź do zakładki **SDK Tools**
3. Znajdź **"Android Auto Desktop Head Unit emulator"**
4. Zaznacz i kliknij **Apply** aby zainstalować

**Lub przez terminal:**
```bash
export PATH="$HOME/Library/Android/sdk/tools/bin:$PATH"
sdkmanager "extras;google;auto"
```

#### Uruchomienie DHU

**W Android Studio:**
1. Otwórz **Tools → Android Auto → Desktop Head Unit**
2. DHU uruchomi się jako osobne okno

**Lub przez terminal:**
```bash
export PATH="$HOME/Library/Android/sdk/extras/google/auto:$PATH"
./desktop-head-unit
```

#### Testowanie z DHU

1. **Podłącz telefon przez USB** (lub WiFi jeśli wspierane)
2. **Włącz debugowanie USB** na telefonie
3. **Uruchom DHU** na komputerze
4. **Zainstaluj aplikację** na telefonie (jeśli jeszcze nie zainstalowana)
5. **W DHU** aplikacja powinna pojawić się w launcherze Android Auto

### Metoda 3: Debugowanie logów

#### Sprawdzanie logów podczas podłączenia:
```bash
export PATH="$HOME/Library/Android/sdk/platform-tools:$PATH"

# Wyczyść logi
adb logcat -c

# Podłącz telefon do samochodu/DHU

# Sprawdź logi związane z CarAppService
adb logcat | grep -i "carapp\|androidauto\|CarAppService\|com.example.androidautoapp"
```

#### Sprawdzanie błędów:
```bash
# Wszystkie błędy
adb logcat | grep -i "error\|exception\|crash"

# Błędy związane z aplikacją
adb logcat | grep -i "com.example.androidautoapp.*error"
```

## 🔍 Diagnostyka problemów

### Problem: Aplikacja nie pojawia się w Android Auto

**Sprawdź:**
1. ✅ Czy `automotive_app_desc.xml` istnieje i jest poprawny
2. ✅ Czy meta-data jest dodana w AndroidManifest.xml
3. ✅ Czy service ma poprawny intent-filter z kategorią PROJECTION
4. ✅ Czy aplikacja ma uprawnienia FOREGROUND_SERVICE
5. ✅ Czy telefon został zrestartowany po instalacji

**Rozwiązanie:**
```bash
# Sprawdź rejestrację serwisu
export PATH="$HOME/Library/Android/sdk/platform-tools:$PATH"
./check_service.sh
```

### Problem: Crash na starcie

**Sprawdź logi:**
```bash
adb logcat | grep -i "com.example.androidautoapp.*fatal\|crash"
```

**Możliwe przyczyny:**
- Błąd w Session.onCreateScreen()
- Błąd w Screen.onGetTemplate()
- Brakujące uprawnienia

**Rozwiązanie:**
- Użyj minimalnego Session bez błędów UI
- Sprawdź czy wszystkie klasy są poprawnie zaimplementowane

### Problem: Tylko media app jest widoczna

**Przyczyna:** Nieprawidłowa konfiguracja `automotive_app_desc.xml`

**Rozwiązanie:**
Upewnij się że masz:
```xml
<automotiveApp>
    <uses name="template" />
</automotiveApp>
```

Nie używaj `<uses name="media" />` chyba że tworzysz aplikację muzyczną.

## 📋 Szybki test - Checklist

- [ ] APK zbudowany (`./gradlew assembleDebug`)
- [ ] APK zainstalowany na telefonie
- [ ] Telefon zrestartowany po instalacji
- [ ] Android Auto otwarte na telefonie
- [ ] Aplikacja widoczna w "Aplikacje do samochodu"
- [ ] Aplikacja włączona w ustawieniach Android Auto
- [ ] Telefon podłączony do samochodu/DHU
- [ ] Aplikacja pojawia się w Android Auto

## 🚀 Przykładowe komendy do szybkiego testu

```bash
# 1. Zbuduj APK
cd /Users/tarczyk/GitReposPriv/AndroidAutoApp
export JAVA_HOME=/Applications/Android\ Studio.app/Contents/jbr/Contents/Home
export PATH="$JAVA_HOME/bin:$PATH"
./gradlew assembleDebug

# 2. Zainstaluj na telefonie
export PATH="$HOME/Library/Android/sdk/platform-tools:$PATH"
adb install -r app/build/outputs/apk/debug/AndroidAutoApp-v1.0-b1-debug-*.apk

# 3. Sprawdź rejestrację serwisu
./check_service.sh

# 4. Sprawdź logi podczas podłączenia
adb logcat -c
adb logcat | grep -i "carapp\|androidauto\|CarAppService"
```

## 📚 Dodatkowe zasoby

- **Oficjalna dokumentacja:** https://developer.android.com/training/cars/apps
- **Codelab:** https://developer.android.com/codelabs/car-app-library-fundamentals
- **Samples w Android Studio:** New Project > Automotive > Media App lub Navigation Template
- **DHU dokumentacja:** https://developer.android.com/training/cars/testing

## ⚠️ Ważne uwagi

1. **Aplikacja lokalna nie wymaga publikacji w Google Play** - można testować bezpośrednio
2. **Android Auto wymaga restartu telefonu** po instalacji aplikacji
3. **Niektóre urządzenia mogą wymagać** aktualizacji Android Auto do najnowszej wersji
4. **DHU jest najlepszym narzędziem** do testowania bez prawdziwego samochodu
