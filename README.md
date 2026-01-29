# Android Auto App

Aplikacja Android Auto, która po podłączeniu wyświetla popup na ekranie samochodu z przyciskiem "Hello World".

## Funkcjonalność

- Automatyczne wyświetlenie popupu po podłączeniu do Android Auto
- Przycisk "Hello World" dostępny na ekranie głównym
- Popup potwierdzający kliknięcie przycisku

## Wymagania

- Android SDK 23 (Android 6.0) lub wyższy
- Android Auto zainstalowane na urządzeniu
- Kompatybilne urządzenie z Android Auto lub emulator

## Instalacja

1. Otwórz projekt w Android Studio
2. Zsynchronizuj projekt z plikami Gradle
3. Zbuduj i zainstaluj aplikację na urządzeniu
4. Podłącz urządzenie do Android Auto

## Uruchomienie

1. Uruchom aplikację na telefonie
2. Podłącz telefon do samochodu z Android Auto
3. Aplikacja automatycznie pojawi się w Android Auto
4. Zobaczysz popup z przyciskiem "Hello World"

## Struktura projektu

- `MainActivity.kt` - Główna aktywność aplikacji
- `car/CarAppService.kt` - Usługa Android Auto
- `car/CarAppSession.kt` - Sesja aplikacji w samochodzie
- `car/HelloWorldScreen.kt` - Główny ekran z przyciskiem
- `car/PopupScreen.kt` - Ekran popupu po kliknięciu
