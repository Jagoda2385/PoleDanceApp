# Pole Dance App

Aplikacja mobilna (Android i iOS) dla społeczności pole dance: katalog figur z aliasami PL/EN, statusy nauki i konspekty zajęć. Kotlin Multiplatform + Compose Multiplatform.

- Słownik domeny: [GLOSSARY.md](GLOSSARY.md)
- Notatka z decyzjami i log: [docs/notatka-z-decyzjami.md](docs/notatka-z-decyzjami.md)
- Zapisy decyzji architektonicznych: [docs/adr/](docs/adr/)
- Specyfikacje kawałków: [docs/specs/](docs/specs/)
- Makiety: [makiety/](makiety/README.md)

## Struktura

| Moduł | Zawartość |
|---|---|
| `shared/domain` | Model domeny, czysty Kotlin |
| `shared/data-catalog` | Baza katalogu (SQLDelight), wczytywanie katalogu |
| `shared/data-user` | Baza danych użytkowniczki `user.db` (SQLDelight, migracje sprawdzane w CI): Status nauki i notatki |
| `shared/designsystem` | Motyw, czcionki i wspólne elementy interfejsu (np. wiersz elementu) |
| `shared/feature-catalog` | Ekrany katalogu i karty elementu ze Statusem nauki i notatką (Compose Multiplatform) |
| `shared/feature-mine` | Zakładka Moje: elementy według Statusu nauki |
| `shared/app` | Składa funkcje w aplikację; framework `Shared` dla iOS |
| `androidApp` | Aplikacja na Androida |
| `iosApp` | Aplikacja na iOS (projekt Xcode) |

## Uruchamianie

Wymagania: JDK 25, Android SDK (platforma 37.2 pobiera się sama przy pierwszym buildzie), Xcode na macOS.

```sh
./gradlew ktlintCheck jvmTest              # lint i szybkie testy
./gradlew verifySqlDelightMigration       # migracje user.db prowadzą do aktualnego schematu
./gradlew :androidApp:assembleDebug        # aplikacja na Androida
./gradlew iosSimulatorArm64Test            # testy na symulatorze iOS
open iosApp/iosApp.xcodeproj               # aplikacja na iOS: uruchom w Xcode
```

Do uruchomienia na własnym iPhonie ustaw w Xcode swój zespół (Signing & Capabilities).

## Praca z AI

Projekt powstaje z pomocą Claude. Decyzje architektoniczne podejmuje autorka (warianty i ich uzasadnienie są w ADR i w logu decyzji), a do repozytorium trafia tylko kod, który autorka umie wyjaśnić.
