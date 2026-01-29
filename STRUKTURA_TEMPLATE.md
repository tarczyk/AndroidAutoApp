# Struktura Template'ów w aplikacji Android Auto

## 📁 Pliki z template'ami

### 1. **HelloWorldScreen.kt** - Główny ekran (PaneTemplate)
**Lokalizacja:** `app/src/main/java/com/example/androidautoapp/car/HelloWorldScreen.kt`

**Template:** `PaneTemplate` (linie 74-78)

**Co wyświetla:**
- Tytuł: "Android Auto App"
- Tekst: "Kliknij przycisk 'Hello World' poniżej" + wersja aplikacji
- Przycisk "Hello World" w ActionStrip (na dole ekranu)
- Przycisk "Hello World" w Pane (w środku ekranu)

**Metoda:** `onGetTemplate()` (linia 45)

```kotlin
return PaneTemplate.Builder(pane)
    .setHeaderAction(Action.BACK)
    .setActionStrip(actionStrip)
    .setTitle("Android Auto App")
    .build()
```

### 2. **PopupScreen.kt** - Popup/Message (MessageTemplate)
**Lokalizacja:** `app/src/main/java/com/example/androidautoapp/car/PopupScreen.kt`

**Template:** `MessageTemplate` (linie 34-40)

**Co wyświetla:**
- Tytuł: "Hello World"
- Wiadomość: "Hello World!\nPrzycisk został kliknięty.\n\nWersja: ..."
- Przycisk "OK" do zamknięcia

**Metoda:** `onGetTemplate()` (linia 25)

```kotlin
return MessageTemplate.Builder("Hello World!...")
    .setTitle("Hello World")
    .setHeaderAction(Action.BACK)
    .addAction(okAction)
    .build()
```

### 3. **CarAppSession.kt** - Punkt wejścia
**Lokalizacja:** `app/src/main/java/com/example/androidautoapp/car/CarAppSession.kt`

**Rola:** Zwraca pierwszy ekran który się wyświetli

**Metoda:** `onCreateScreen()` (linia 7)

```kotlin
override fun onCreateScreen(intent: Intent): Screen {
    return HelloWorldScreen(carContext)  // ← To jest pierwszy ekran
}
```

## 🔄 Przepływ wyświetlania

```
CarAppService
    ↓
CarAppSession.onCreateScreen()
    ↓
HelloWorldScreen (PaneTemplate) ← GŁÓWNY EKRAN
    ↓ (automatycznie po starcie)
PopupScreen (MessageTemplate) ← POPUP
    ↓ (po kliknięciu przycisku)
PopupScreen (MessageTemplate) ← POPUP
```

## 📝 Jak dodać nowy template?

### Przykład: Dodanie ListTemplate

1. **Utwórz nowy plik:** `app/src/main/java/com/example/androidautoapp/car/ListScreen.kt`

```kotlin
package com.example.androidautoapp.car

import androidx.car.app.CarContext
import androidx.car.app.Screen
import androidx.car.app.model.Action
import androidx.car.app.model.ItemList
import androidx.car.app.model.ListTemplate
import androidx.car.app.model.Row
import androidx.car.app.model.Template

class ListScreen(carContext: CarContext) : Screen(carContext) {
    override fun onGetTemplate(): Template {
        val itemList = ItemList.Builder()
            .addItem(
                Row.Builder()
                    .setTitle("Element 1")
                    .addText("Opis elementu 1")
                    .build()
            )
            .addItem(
                Row.Builder()
                    .setTitle("Element 2")
                    .addText("Opis elementu 2")
                    .build()
            )
            .build()

        return ListTemplate.Builder()
            .setSingleList(itemList)
            .setTitle("Lista elementów")
            .setHeaderAction(Action.BACK)
            .build()
    }
}
```

2. **Dodaj nawigację do tego ekranu:**

W `HelloWorldScreen.kt` dodaj przycisk:
```kotlin
val listAction = Action.Builder()
    .setTitle("Pokaż listę")
    .setOnClickListener {
        screenManager.push(ListScreen(carContext))
    }
    .build()
```

## 🎨 Dostępne typy template'ów

### 1. **PaneTemplate** - Panel z przyciskami
- Używany w: `HelloWorldScreen.kt`
- Najlepszy dla: Główny ekran z przyciskami i tekstem

### 2. **MessageTemplate** - Wiadomość/Popup
- Używany w: `PopupScreen.kt`
- Najlepszy dla: Komunikaty, potwierdzenia, alerty

### 3. **ListTemplate** - Lista elementów
- Nie używany (można dodać)
- Najlepszy dla: Listy elementów do wyboru

### 4. **GridTemplate** - Siatka przycisków
- Nie używany (można dodać)
- Najlepszy dla: Menu z ikonami

### 5. **SearchTemplate** - Wyszukiwarka
- Nie używany (można dodać)
- Najlepszy dla: Wyszukiwanie treści

## 🔍 Gdzie szukać template'ów?

### Główny ekran (pierwszy widoczny):
📄 **CarAppSession.kt** → `onCreateScreen()` → zwraca `HelloWorldScreen`

### Template głównego ekranu:
📄 **HelloWorldScreen.kt** → `onGetTemplate()` → zwraca `PaneTemplate`

### Template popupu:
📄 **PopupScreen.kt** → `onGetTemplate()` → zwraca `MessageTemplate`

## ✏️ Edycja template'u

Aby zmienić co wyświetla się na ekranie Android Auto:

1. **Edytuj główny ekran:** `HelloWorldScreen.kt`
   - Zmień tekst w `Row.Builder().addText(...)`
   - Zmień tytuł w `PaneTemplate.Builder().setTitle(...)`
   - Dodaj/usuń przyciski w `ActionStrip` lub `Pane`

2. **Edytuj popup:** `PopupScreen.kt`
   - Zmień wiadomość w `MessageTemplate.Builder(...)`
   - Zmień tytuł w `.setTitle(...)`

3. **Zbuduj i zainstaluj:**
```bash
./gradlew assembleDebug
```

## 📚 Dokumentacja template'ów

- **PaneTemplate:** https://developer.android.com/reference/androidx/car/app/model/PaneTemplate
- **MessageTemplate:** https://developer.android.com/reference/androidx/car/app/model/MessageTemplate
- **ListTemplate:** https://developer.android.com/reference/androidx/car/app/model/ListTemplate
- **Wszystkie template'y:** https://developer.android.com/reference/androidx/car/app/model/package-summary
