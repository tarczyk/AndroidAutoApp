# Jak włączyć debugowanie USB na Androidzie

## 📱 Krok po kroku - Włączanie debugowania USB

### Krok 1: Włącz opcje programisty (Developer Options)

**Opcje programisty są domyślnie ukryte.** Musisz je najpierw aktywować:

1. Otwórz **Ustawienia** na telefonie
2. Przejdź do **O telefonie** (About phone) lub **Informacje o telefonie**
   - Może być w sekcji: Ustawienia → System → O telefonie
   - Lub: Ustawienia → O urządzeniu
3. Znajdź **Numer kompilacji** (Build number) lub **Numer wersji** (Version number)
4. **Kliknij 7 razy** na "Numer kompilacji"
5. Zobaczysz komunikat: **"Jesteś teraz programistą!"** lub **"You are now a developer!"**

✅ **Gotowe!** Opcje programisty są teraz aktywne.

### Krok 2: Włącz debugowanie USB

1. Wróć do głównego menu **Ustawień**
2. Znajdź sekcję **Opcje programisty** (Developer options)
   - Może być w: Ustawienia → System → Opcje programisty
   - Lub bezpośrednio w głównym menu Ustawień
3. Otwórz **Opcje programisty**
4. Znajdź opcję **Debugowanie USB** (USB debugging)
5. **Włącz** przełącznik obok "Debugowanie USB"
6. Jeśli pojawi się ostrzeżenie, kliknij **OK** lub **Zezwól**

✅ **Gotowe!** Debugowanie USB jest teraz włączone.

### Krok 3: Podłącz telefon do komputera

1. Podłącz telefon do komputera przez **kabel USB**
2. Na telefonie pojawi się dialog: **"Zezwolić na debugowanie USB?"**
3. Zaznacz checkbox: **"Zawsze pozwalaj z tego komputera"** (Always allow from this computer)
4. Kliknij **Zezwól** (Allow) lub **OK**

### Krok 4: Sprawdź połączenie

**W terminalu na komputerze:**

```bash
export PATH="$HOME/Library/Android/sdk/platform-tools:$PATH"
adb devices
```

Powinieneś zobaczyć:
```
List of devices attached
XXXXXXXX    device
```

Gdzie `XXXXXXXX` to ID twojego telefonu.

## 🔍 Szczegółowe instrukcje dla różnych producentów

### Samsung
- Ustawienia → O telefonie → Informacje o oprogramowaniu → Numer kompilacji (7 kliknięć)
- Ustawienia → Opcje programisty → Debugowanie USB

### Xiaomi / Redmi
- Ustawienia → O telefonie → Wszystkie specyfikacje → Kliknij 7 razy na "Wersja MIUI"
- Ustawienia → Dodatkowe ustawienia → Opcje programisty → Debugowanie USB

### OnePlus
- Ustawienia → O telefonie → Numer kompilacji (7 kliknięć)
- Ustawienia → System → Opcje programisty → Debugowanie USB

### Google Pixel
- Ustawienia → O telefonie → Numer kompilacji (7 kliknięć)
- Ustawienia → System → Opcje programisty → Debugowanie USB

### Huawei / Honor
- Ustawienia → O telefonie → Numer kompilacji (7 kliknięć)
- Ustawienia → System i aktualizacje → Opcje programisty → Debugowanie USB

## ⚠️ Rozwiązywanie problemów

### Problem: Nie widzę "Opcje programisty" w ustawieniach

**Rozwiązanie:**
- Upewnij się że kliknąłeś 7 razy na "Numer kompilacji"
- Sprawdź czy widzisz komunikat "Jesteś teraz programistą!"
- Jeśli nie działa, spróbuj kliknąć na "Numer wersji" lub "Wersja oprogramowania"

### Problem: Dialog "Zezwolić na debugowanie USB?" nie pojawia się

**Rozwiązanie:**
1. Odłącz i podłącz ponownie kabel USB
2. Zmień tryb USB na telefonie:
   - Przeciągnij w dół powiadomienia
   - Kliknij na powiadomienie o podłączeniu USB
   - Wybierz "Transfer plików" lub "PTP"
3. Sprawdź czy debugowanie USB jest włączone w Opcjach programisty

### Problem: "device unauthorized" w `adb devices`

**Rozwiązanie:**
1. Sprawdź telefon - powinien pojawić się dialog z pytaniem o pozwolenie
2. Zaakceptuj dialog na telefonie
3. Zaznacz "Zawsze pozwalaj z tego komputera"
4. Sprawdź ponownie: `adb devices`

### Problem: "no devices/emulators found"

**Rozwiązanie:**
1. Sprawdź czy kabel USB jest podłączony
2. Sprawdź czy debugowanie USB jest włączone
3. Sprawdź czy kabel obsługuje transfer danych (nie tylko ładowanie)
4. Spróbuj innego kabla USB
5. Zrestartuj ADB:
   ```bash
   adb kill-server
   adb start-server
   adb devices
   ```

## 🔐 Bezpieczeństwo

**Uwaga:** Debugowanie USB daje pełny dostęp do telefonu z komputera. Używaj tylko z zaufanymi komputerami.

**Aby wyłączyć debugowanie USB:**
- Ustawienia → Opcje programisty → Wyłącz "Debugowanie USB"

**Aby ukryć opcje programisty:**
- Ustawienia → Opcje programisty → Wyłącz przełącznik na górze

## 📋 Szybka checklista

- [ ] Kliknąłem 7 razy na "Numer kompilacji"
- [ ] Widzę komunikat "Jesteś teraz programistą!"
- [ ] Opcje programisty są widoczne w Ustawieniach
- [ ] Włączyłem "Debugowanie USB"
- [ ] Podłączyłem telefon do komputera przez USB
- [ ] Zaakceptowałem dialog "Zezwolić na debugowanie USB?"
- [ ] Zaznaczyłem "Zawsze pozwalaj z tego komputera"
- [ ] `adb devices` pokazuje mój telefon

## 🎯 Następne kroki

Po włączeniu debugowania USB możesz:

1. **Zainstalować aplikację na telefonie:**
   ```bash
   adb install -r app/build/outputs/apk/debug/AndroidAutoApp-v1.0-b*.apk
   ```

2. **Uruchomić Desktop Head Unit (DHU):**
   ```bash
   ./uruchom_dhu.sh
   ```

3. **Sprawdzić logi aplikacji:**
   ```bash
   adb logcat | grep -i "androidautoapp"
   ```

## 📚 Dodatkowe informacje

- **Opcje programisty** zawierają wiele przydatnych narzędzi dla deweloperów
- **Debugowanie USB** jest wymagane do instalacji aplikacji przez ADB
- Niektóre funkcje mogą wymagać dodatkowych uprawnień w Opcjach programisty
