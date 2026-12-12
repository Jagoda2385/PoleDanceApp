# Kawałek 3: Status nauki i notatka

Status: zaakceptowana · 9 grudnia 2026

Pierwszy kawałek z danymi użytkowniczki. Na karcie Figury, Tricku, Przejścia i Combo da się ustawić Status nauki i napisać notatkę, a zakładka Moje pokazuje elementy według statusu. Powstaje baza `user.db` z historią migracji sprawdzaną w CI. Nadal bez konta i bez internetu.

Pojęcia według [GLOSSARY.md](../../GLOSSARY.md). Decyzje: [ADR 0001](../adr/0001-jeden-model-element.md) (jeden model Element), [ADR 0003](../adr/0003-najpierw-telefon-chmura-jako-kopia.md) (najpierw telefon, dwie bazy, „wygrywa nowszy `updatedAt`”). Ekrany: makiety `Figura` (Twój status, Twoja notatka) i `Listy` (Moje). Kolejność kawałków: log decyzji z 9.12.2026.

## Zakres

**W kawałku:**

- Przełącznik „Twój status” (Chcę umieć, Uczę się, Umiem) i pole „Twoja notatka” na kartach Figury, Tricku, Przejścia i Combo.
- Zakładka Moje zamiast ekranu „Wkrótce”: trzy kafelki z licznikami i lista elementów wybranego statusu.
- Baza `user.db` w nowym module `shared/data-user`, schemat w wersji 1 zapisany w repozytorium i sprawdzanie migracji w CI.

**Poza kawałkiem:**

- Listy, Profil i podpowiedzi z makiety `Pierwsze`, w tym sekcja „Uczysz się teraz” (kawałek 6); Własne elementy (kawałek 5). Na ekranie Moje nie ma jeszcze sekcji „Twoje listy” ani „Moje elementy”.
- Znacznik statusu przy wierszach katalogu i filtr katalogu według statusu (backlog).
- Status osobno dla lewej i prawej strony oraz dla static i spin (wersja 2).
- Eksport i import danych (kawałek 6 albo później).

## Kryteria akceptacji

Status na karcie:

1. Karta Figury, Tricku, Przejścia i Combo ma pod „Zobacz film” przełącznik „Twój status” z trzema przyciskami: Chcę umieć, Uczę się, Umiem. Element nieoznaczony nie ma wybranego żadnego przycisku.
2. Dotknięcie przycisku ustawia ten status; zostaje po zamknięciu i ponownym otwarciu aplikacji.
3. Dotknięcie wybranego przycisku zdejmuje status: element wraca do stanu nieoznaczonego.
4. Element ma jeden status, niezależnie od Rurki (słownik).

Notatka:

5. Karta ma na końcu pole „Twoja notatka” z podpowiedzią „Np. na lewą stronę wychodzi mi lepiej”.
6. Notatka zapisuje się sama, bez przycisku: po chwili przerwy w pisaniu, przy wyjściu z karty i przy przejściu aplikacji w tło. Zamknięcie aplikacji zaraz po pisaniu nie gubi tekstu.
7. Notatka jest niezależna od statusu: można ją dodać do elementu nieoznaczonego, a zdjęcie statusu jej nie usuwa.
8. Notatka to zwykły tekst do 2000 znaków. Od 1800 znaków pod polem widać licznik („1850/2000”); dalszego tekstu nie da się wpisać.
9. Usunięcie całego tekstu usuwa notatkę.

Zakładka Moje:

10. Dolne menu „Moje” otwiera ekran z nagłówkiem „Moje” i trzema kafelkami z licznikami: Uczę się, Chcę umieć, Umiem.
11. Kafelki działają jak zakładki; domyślnie wybrany jest „Uczę się”. Pod nimi lista elementów z wybranym statusem.
12. Lista jest ułożona od ostatnio zmienionego statusu. Wiersz wygląda jak w katalogu; dotknięcie otwiera kartę elementu.
13. Zmiana statusu na karcie od razu zmienia liczniki i listę po powrocie do Moje, bez odświeżania.
14. Pusty kafelek pokazuje „Oznacz element na jego karcie, a pojawi się tutaj” i przycisk „Przejdź do katalogu”, który przełącza na zakładkę Katalog.
15. Element z samą notatką, bez statusu, nie pojawia się w żadnym kafelku.
16. Element wycofany z katalogu w nowej Rewizji katalogu nie pojawia się na liście ani w licznikach, ale jego status i notatka zostają w `user.db`. Gdy element wróci w późniejszej rewizji, wraca z nimi.

Baza i jakość:

17. Aktualizacja aplikacji nie gubi statusów ani notatek: schemat `user.db` w wersji 1 jest zapisany w repozytorium, a CI sprawdza, że każda późniejsza migracja `.sqm` prowadzi do schematu z plików `.sq`.
18. Przebudowa `catalog.db` po zmianie jej schematu (ADR 0003) nie zmienia `user.db`.
19. CI przechodzi na każdym pull requeście (jak w kawałku 1) razem z nowymi testami.

## Model danych

Dwie tabele w `user.db`, obie z kluczem `element_id`:

```sql
CREATE TABLE learning_status (
  element_id TEXT NOT NULL PRIMARY KEY,
  status TEXT NOT NULL,          -- WANT, LEARNING, KNOW
  created_at INTEGER NOT NULL,   -- milisekundy UTC
  updated_at INTEGER NOT NULL,
  deleted_at INTEGER             -- status zdjęty
);

CREATE TABLE element_note (
  element_id TEXT NOT NULL PRIMARY KEY,
  text TEXT NOT NULL,
  created_at INTEGER NOT NULL,
  updated_at INTEGER NOT NULL,
  deleted_at INTEGER             -- notatka usunięta
);
```

- **Klucz `element_id`, nie UUID.** Status i notatka są zawsze „jeden na element”. Z losowym UUID dwa telefony tej samej osoby utworzyłyby w wersji 2 dwa rekordy statusu tego samego elementu. Zasada ([uzupełnienie ADR 0003](../adr/0003-najpierw-telefon-chmura-jako-kopia.md)): UUID dla rzeczy, których może być wiele (konspekty, listy, własne elementy), klucz naturalny dla rzeczy „jedna na element”.
- **Dwie tabele, nie jedna.** Reguła „wygrywa nowszy `updatedAt`” działa na całym rekordzie, więc zmiana statusu na jednym telefonie i notatki na drugim nie może zgubić żadnej z nich.
- **Zdjęcie statusu i usunięcie notatki są miękkie** (`deleted_at`), jak każde usunięcie danych użytkowniczki: synchronizacja w wersji 2 musi je przenieść. Ponowne ustawienie statusu zeruje `deleted_at` i ustawia nowy `updated_at`.
- **Brak klucza obcego do katalogu**, bo to inna baza. Elementy wycofane z katalogu odfiltrowuje łączenie w Kotlinie (niżej).
- Czas bierze `LearningRepository` z wstrzykiwanego `Clock` (`kotlin.time`), więc testy ustawiają go same. Wspólny czas z serwera to decyzja wersji 2 (ADR 0003).

## Warstwy i moduły

| Moduł | Zmiana |
|---|---|
| `shared/data-user` (nowy) | SQLDelight `UserDatabase` w pliku `user.db`, `LearningRepository`, fabryki dla Androida i iOS jak w `data-catalog` |
| `shared/feature-mine` (nowy) | Ekran Moje i `MineViewModel` |
| `shared/feature-catalog` | Status i notatka na karcie: `ElementViewModel` dostaje `LearningRepository` |
| `shared/data-catalog` | `CatalogRepository.summaries(ids)`: krótkie opisy elementów o podanych `id`, z pominięciem tych, których nie ma w katalogu |
| `shared/designsystem` | Wiersz elementu (`ElementRow`) z etykietami Rodzaju i Poziomu przechodzi tu z `feature-catalog`, wspólny dla katalogu, wyszukiwania i ekranu Moje; moduł dostaje zależność od `shared/domain` (czysty Kotlin) |
| `shared/app` | Składa `LearningRepository` i ekran Moje; zakładka Moje przestaje być „Wkrótce” |

`LearningRepository`:

- `status(id): Flow<LearningStatus?>` i `note(id): Flow<String?>` dla karty;
- `setStatus(id, status)`, `clearStatus(id)`, `setNote(id, text)` (pusty tekst usuwa notatkę);
- `statuses(): Flow<List<StatusEntry>>` z `elementId`, statusem i `updatedAt`, bez zdjętych statusów, dla ekranu Moje.

`Flow` z SQLDelight (`asFlow`), bo ekran Moje ma się zmieniać, gdy status zmieni się na karcie (kryterium 13). `CatalogRepository` zostaje przy funkcjach `suspend`, bo katalog nie zmienia się w trakcie działania aplikacji.

**Łączenie dwóch baz w Kotlinie.** `MineViewModel` bierze `statuses()` z `user.db` i dla nich `summaries(ids)` z `catalog.db`; elementy, których `summaries` nie zwróci, odpadają (kryterium 16). Bez `ATTACH DATABASE`: SQLDelight nie sprawdza typów zapytań do dołączonej bazy, a bazy mają zostać niezależne, bo `catalog.db` bywa tworzona od nowa.

**Wspólny wiersz elementu.** Odrzucone: `feature-mine` zależne od `feature-catalog`, bo jedna funkcja nie powinna zależeć od drugiej.

**Model domeny.** `LearningStatus` (WANT, LEARNING, KNOW) w `shared/domain`, z nazwami ze słownika (Chcę umieć, Uczę się, Umiem). Ćwiczenie nie ma statusu, ale nie trafia na karty katalogu, więc w tym kawałku nic tego nie sprawdza.

## Migracje `user.db`

- Schemat w wersji 1 to pliki `.sq`. SQLDelight zapisuje go jako `shared/data-user/src/commonMain/sqldelight/databases/1.db` (`schemaOutputDirectory`) i ten plik trafia do repozytorium.
- `verifyMigrations = true`: każda kolejna zmiana schematu wymaga pliku `1.sqm`, `2.sqm` itd., a zadanie `verifySqlDelightMigration` w CI sprawdza, że migracje ze starego schematu dają schemat z plików `.sq`.
- Inaczej niż `catalog.db` (przebudowa od zera), bo danych użytkowniczki nie wolno stracić.

## Ekran karty

- Kolejność jak w makiecie `Figura`: po „Zobacz film” jest „Twój status”, a na końcu karty „Twoja notatka”. Tak samo na kartach Tricku, Przejścia i Combo.
- Przełącznik: grupa trzech przycisków (rola przełącznika, stan „wybrany” dla czytnika ekranu), wybrany ciemny jak w makiecie.
- Notatka: `ElementViewModel` trzyma tekst pola u siebie i zapisuje go 500 ms po ostatniej zmianie, w `onCleared` oraz od razu przy przejściu aplikacji w tło (`ON_STOP` cyklu życia karty), więc zapis nie czeka na bazę przy każdej literze. Przejście w tło jest potrzebne, bo system może potem zamknąć aplikację bez `onCleared`. Sam zapis idzie w zakresie aplikacji, nie ekranu, więc zamknięcie karty go nie przerywa.
- Karta „nie znaleziono” (element wycofany) nie pokazuje statusu ani notatki.

## Ekran Moje

- Makieta `Listy`, tylko nagłówek i kafelki; sekcje list i własnych elementów dojdą w kawałkach 5 i 6.
- Wybrany kafelek ciemny, pozostałe „szklane”, jak w makiecie. Licznik liczy tylko elementy obecne w katalogu.
- Wybrany kafelek nie jest zapamiętywany po zamknięciu aplikacji: zawsze startuje „Uczę się”.
- Język interfejsu i nazwy elementów według tych samych reguł co katalog.

## Testy

- **Jednostkowe (domain):** `LearningStatus` i jego kolejność w przełączniku.
- **Integracyjne (data-user):** sterownik w pamięci, na JVM i iOS. Ustawienie, zmiana i zdjęcie statusu (`deleted_at`, ponowne ustawienie); notatka, pusty tekst usuwa; `statuses()` emituje po każdej zmianie; kolejność według `updatedAt` przy stałym `Clock`.
- **Migracje:** `verifySqlDelightMigration` w CI.
- **ViewModele:** `ElementViewModel` (dotknięcie wybranego statusu go zdejmuje; zapis notatki po przerwie i w `onCleared`); `MineViewModel` (kafelek domyślny, kolejność, pominięcie elementów spoza katalogu, element z samą notatką poza kafelkami).
- **UI (Compose na JVM):** ustawienie statusu na karcie zmienia licznik na ekranie Moje; pusty kafelek prowadzi do katalogu.

