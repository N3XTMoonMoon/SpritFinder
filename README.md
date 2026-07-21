# SpritFinder

Super einfache Android-App (Kotlin + Jetpack Compose) zum Finden von Tankstellen
in der Nähe über die **Tankerkönig API**. Package: `com.iu.spritfinder`.

## Verwendete Android-/Toolchain-Version

- **compileSdk / targetSdk: 35** (Android 15)
- **minSdk: 26** (Android 8.0, damit unterstützt die App praktisch alle aktuell
  genutzten Geräte)
- Kotlin 1.9.24, Android Gradle Plugin 8.5.2, Gradle 8.7
- Jetpack Compose (BOM 2024.06.00), Compose Compiler Extension 1.5.14

Du kannst `compileSdk`/`targetSdk` in `app/build.gradle.kts` problemlos anpassen,
falls du eine andere Android-Version in Android Studio installiert hast.

## Funktionsweise

1. **App öffnen** → aktueller Standort wird per `FusedLocationProviderClient`
   einmalig abgefragt.
2. Die Koordinaten werden an `list.php` der Tankerkönig API geschickt →
   die nächstgelegenen Tankstellen werden angezeigt (Name, Distanz, Favoriten-Stern).
3. **Tankstelle antippen** → Detailansicht ruft `detail.php` auf und zeigt
   Adresse, Öffnungsstatus und Preise für Diesel/E5/E10.
4. **Favorit setzen** (Stern) → Tankstellen-ID wird lokal in SharedPreferences
   gemerkt (keine Tankstellen-Datenbank, nur "welche ID ist Favorit").
5. Ein **WorkManager Job** läuft ca. stündlich im Hintergrund, ruft `detail.php`
   für die Favoriten-Tankstelle ab und vergleicht den Dieselpreis mit dem zuletzt
   gespeicherten Wert. Ist er gesunken, wird eine lokale Push-artige
   Benachrichtigung angezeigt.

Es gibt bewusst **keine lokale Datenbank** für Tankstellendaten – jede Anzeige
(Liste & Details) fragt live die API ab. Persistiert wird ausschließlich die
Favoriten-ID und der zuletzt bekannte Preis (für den Preisvergleich).

## Einrichtung

1. Kostenlosen API-Key holen: https://creativecommons.tankerkoenig.de/
2. In `gradle.properties` den Platzhalter ersetzen:
   ```
   TANKERKOENIG_API_KEY=DEIN-ECHTER-KEY
   ```
3. Projekt in Android Studio (Jellyfish oder neuer empfohlen) öffnen,
   Gradle-Sync abwarten, auf Gerät/Emulator ausführen.
4. Beim ersten Start nach Standort- und Benachrichtigungsberechtigung fragen lassen.

## Projektstruktur

```
app/src/main/java/com/iu/spritfinder/
├── MainActivity.kt              # Navigation + Berechtigungen + Worker-Start
├── model/                       # Datenklassen für list.php / detail.php
├── network/                     # Retrofit-Setup + API-Interface
├── repository/                  # Einzige Quelle: Tankerkönig API (kein DB-Layer)
├── location/                    # Standortabfrage (FusedLocationProviderClient)
├── favorites/                   # SharedPreferences: Favorit-ID + letzter Preis
├── worker/                      # Stündlicher Preis-Check via WorkManager
├── notification/                # Benachrichtigung bei Preissenkung
└── ui/                          # Compose-Screens (Liste & Detail) + Theme
```

## Hinweis zum Kartenausschnitt

Der Screenshot zeigt einen Kartenausschnitt in der Detailansicht. Um Kosten/
API-Key-Aufwand gering zu halten, ist dort aktuell ein Platzhalter eingebaut.
Wer eine echte Karte möchte, kann leicht das Google Maps Compose SDK
(`com.google.maps.android:maps-compose`) ergänzen und dort einbinden.
