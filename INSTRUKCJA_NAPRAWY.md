# Instrukcja naprawy SecurityException

## Problem
```
Permission Denial: Accessing service com.example.androidautoapp/.car.CarAppService 
from pid=5033, uid=10081 requires androidx.car.app.CarAppService
```

## Rozwiązanie - Krok po kroku

### 1. Zbuduj aplikację z manifestem debugowym

Manifest debugowy (`app/src/debug/AndroidManifest.xml`) usuwa wymaganie uprawnienia dla buildów debug:

```bash
./gradlew assembleDebug
```

### 2. Odinstaluj starą aplikację

```bash
export PATH="$HOME/Library/Android/sdk/platform-tools:$PATH"
adb uninstall com.example.androidautoapp
```

### 3. Zainstaluj nową wersję

```bash
export PATH="$HOME/Library/Android/sdk/platform-tools:$PATH"
adb install -r app/build/outputs/apk/debug/AndroidAutoApp-v*.apk
```

### 4. Zrestartuj telefon

```bash
./restart_telefon.sh
```

Lub ręcznie zrestartuj telefon.

### 5. Przetestuj

Po restarcie:
1. Uruchom DHU: `./uruchom_dhu.sh`
2. Otwórz Android Auto na telefonie
3. Spróbuj uruchomić aplikację

## Co zostało zmienione

Utworzono `app/src/debug/AndroidManifest.xml`, który usuwa wymaganie uprawnienia `androidx.car.app.CarAppService` tylko dla buildów debug. To pozwala na testowanie lokalnych aplikacji bez tego uprawnienia systemowego.

## Ważne

- To rozwiązanie działa **tylko dla debug buildów**
- W produkcji uprawnienie jest wymagane ze względów bezpieczeństwa
- Aplikacja musi być zainstalowana **PO** włączeniu trybu deweloperskiego
