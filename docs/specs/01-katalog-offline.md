# Kawałek 1: katalog offline

Status: zaakceptowana · 7 grudnia 2026

Pierwszy działający kawałek aplikacji: na Androidzie i iOS da się przeglądać wbudowany katalog, filtrować go, szukać po nazwach i aliasach (także bez polskich znaków) i otwierać kartę każdego elementu. Nie potrzeba do tego internetu, backendu ani konta. Od pierwszego commita działa CI.

Pojęcia według [GLOSSARY.md](../../GLOSSARY.md). Decyzje: [ADR 0001](../adr/0001-jeden-model-element.md) (jeden model Element), [ADR 0002](../adr/0002-sqldelight-i-wlasna-normalizacja.md) (SQLDelight, normalizacja w Kotlinie), [ADR 0003](../adr/0003-najpierw-telefon-chmura-jako-kopia.md) (najpierw telefon, dwie bazy). Ekrany: [makiety](../../makiety/README.md).

## Zakres

**W kawałku:**

- Ekran powitalny (`Start`) z przyciskiem „Zaczynamy”, pokazywany tylko przy pierwszym uruchomieniu.
- Ekran główny z katalogiem (`Main`): lista elementów, filtry Rodzaju, Rurki i Poziomu, licznik wyników, stan pusty „Nic tu nie ma dla tych filtrów”.
- Wyszukiwanie (`Szukaj`): wyniki pogrupowane według Rodzaju, z informacją „Inna nazwa: …”, gdy trafienie dotyczy Aliasu, oraz z grupą „Combo z …” dla combo zawierających znalezioną figurę.
- Karty: Figura, Trick, Przejście, Combo (makiety `Figura`, `Trick`, `Przejscie`, `ComboKarta`), z przejściami między nimi (np. z kroku combo do karty figury) i przyciskiem „Zobacz film”, który otwiera link w przeglądarce.
- Język interfejsu PL i EN według ustawienia telefonu oraz reguła braku tłumaczenia (niżej).
- Wbudowana kopia katalogu (plik JSON) wczytywana do bazy katalogu przy pierwszym uruchomieniu i po aktualizacji aplikacji, gdy wbudowana Rewizja katalogu jest nowsza niż ta w bazie.
- Zapamiętywanie ostatnich filtrów.
- CI w GitHub Actions.

**Poza kawałkiem** (kolejne kawałki):

- Status nauki, notatka, listy, własne elementy, ekran „Moje” (baza danych użytkowniczki powstaje dopiero w kawałku 3).
- Konspekty i grupy.
- Profil z przełącznikiem języka, eksport i import JSON.
- Podpowiedzi na ekranie pierwszego uruchomienia (`Pierwsze`) i sekcja „Uczysz się teraz”.
- Backend, panel admina, pobieranie zmian katalogu, zdjęcia z R2 (kawałek 2). Zdjęcia w tym kawałku zastępuje miejsce zastępcze z makiet.
- Dolne menu prowadzi tylko do Katalogu; Konspekty i Moje są widoczne, ale wyłączone albo prowadzą do ekranu „Wkrótce”.

## Kryteria akceptacji

Katalog i filtry:

1. Po instalacji i pierwszym uruchomieniu bez internetu ekran powitalny prowadzi do katalogu ze wszystkimi elementami z wbudowanej kopii.
2. Filtr Rodzaju (Wszystko, Figury, Tricki, Combo, Przejścia) pokazuje tylko elementy danego Rodzaju.
3. Filtr Rurki (static, spin, brak) pokazuje elementy, których zbiór Rurek zawiera wybraną rurkę; element „oba” pasuje do każdej.
4. Filtr Poziomu pokazuje elementy o wybranym poziomie (1–6).
5. Filtry się łączą (koniunkcja). Bez wyników widać stan pusty.
6. Po zamknięciu i ponownym otwarciu aplikacji filtry są takie jak ostatnio.

Wyszukiwanie:

7. „pajak”, „Pająk”, „PAJĄK” znajdują ten sam element; „lodz” znajduje „łódź” (normalizacja obejmuje „ł”).
8. Szukanie działa po polskiej nazwie, angielskiej nazwie i każdym Aliasie, niezależnie od języka interfejsu.
9. Szukanie działa od początku słowa: „sea” znajduje „Seahorse”, „Closed Sco” znajduje „Closed Scorpio”.
10. Gdy trafienie pochodzi tylko z Aliasu, wynik pokazuje główną nazwę i „Inna nazwa: <alias>”.
11. Kolejność w grupie: najpierw dokładne trafienie w nazwę, potem początek nazwy, potem Alias, potem alfabetycznie.
12. Gdy wśród wyników jest Figura, pojawia się grupa „Combo z <nazwa>” z combo, które mają ją w Krokach.
13. Brak wyników pokazuje „Nie ma tego, czego szukasz?” (bez przycisku dodawania własnego elementu, który dojdzie w kawałku 3).

Karty:

14. Karta Figury: miejsce na zdjęcie, Rodzaj · Rurka · Poziom, nazwa, Aliasy, „Zobacz film” (jeśli jest link), Instrukcja, „Na co uważać” z dopiskiem o asekuracji, lista combo z tą figurą.
15. Karta Tricku: jak figura, ale Instrukcja ma trzy stałe punkty Wejście, Wykonanie, Lądowanie, a zamiast „Na co uważać” jest „Asekuracja”.
16. Karta Przejścia: „Z elementu” i „Do elementu” jako linki do kart, Instrukcja, „Na co uważać”, „Występuje w combo”.
17. Karta Combo: Rurka · Poziom, Kroki po kolei (Figura, Trick, Przejście), każdy jako link do karty, Wskazówki.
18. Interfejs EN: nazwa angielska, a jeśli jej nie ma, polska. Opis, Instrukcja i uwagi bez wersji EN są po polsku z informacją „Description available in Polish”.

Aktualizacja wbudowanej kopii:

19. Nowsza wersja aplikacji z wyższą Rewizją katalogu zastępuje katalog w bazie; niższa albo równa rewizja niczego nie zmienia.

Jakość:

20. CI przechodzi na każdym pull requeście: build Androida, build frameworka iOS, testy jednostkowe, lint.
21. Wbudowany plik katalogu przechodzi walidację w teście (niżej), więc błędny plik nie przejdzie CI.

## Wbudowana kopia katalogu

Plik `catalog.json` jest zasobem Compose (`files/catalog.json`) w module `shared/data-catalog`; moduł ma tylko bibliotekę zasobów i runtime Compose, bez interfejsu. Ten sam format posłuży później jako odpowiedź `GET /v1/catalog/changes` (lista zmienionych elementów plus rewizja).

```json
{
  "revision": 1,
  "elements": [
    {
      "id": "6f1c2b0e-3b7a-4c1e-9d55-0a1f6c2e8b11",
      "kind": "MOVE",
      "poles": ["STATIC"],
      "level": 3,
      "name": { "pl": "Gemini", "en": "Gemini" },
      "aliases": [
        { "text": "Closed Scorpio", "lang": "en" },
        { "text": "Seahorse", "lang": "en" }
      ],
      "videoUrl": "https://www.instagram.com/p/...",
      "instructions": [
        { "pl": "Pozycja startowa i chwyt" },
        { "pl": "Wejście w figurę" },
        { "pl": "Pozycja końcowa i bezpieczne wyjście" }
      ],
      "cautions": { "pl": "Najczęstsze błędy przy tej figurze" },
      "updatedAt": "2026-12-07T12:00:00Z",
      "deletedAt": null
    }
  ]
}
```

Pola zależne od Rodzaju:

| Rodzaj (`kind`) | Pola dodatkowe |
|---|---|
| Figura (`MOVE`) | `instructions`, `cautions` |
| Trick (`TRICK`) | `instructions` dokładnie 3 punkty (Wejście, Wykonanie, Lądowanie), `spotting` (Asekuracja) |
| Przejście (`TRANSITION`) | `fromId`, `toId`, `instructions`, `cautions` |
| Combo (`COMBO`) | `steps`: lista `{ "elementId": "…" }` w kolejności, `tips` (Wskazówki) |

Teksty wielojęzyczne mają postać `{ "pl": "…", "en": "…" }`, gdzie `pl` jest wymagane, a `en` opcjonalne. Ćwiczenie (`EXERCISE`) nigdy nie występuje w katalogu.

**Walidacja** (kod domeny, uruchamiana na wbudowanym pliku w teście i później na odpowiedzi serwera):

- `id` są unikalne; `poles` jest niepuste; `level` od 1 do 6.
- `fromId` i `toId` Przejścia wskazują istniejącą Figurę albo Trick z katalogu.
- Krok Combo wskazuje istniejącą Figurę, Trick albo Przejście, nigdy Combo. Ten sam element może wystąpić wiele razy.
- Przejście stojące w Combo pasuje do sąsiednich Kroków: jego `fromId` to poprzedni Krok, a `toId` następny.
- Trick ma dokładnie 3 punkty Instrukcji.
- Rurki Combo nie są sprawdzane względem Kroków (decyduje autorka).

**Wczytywanie:**

- `parseCatalog(json)` zamienia plik na `CatalogSnapshot(revision, elements)` przez osobne klasy formatu (kotlinx.serialization), więc domena nie zależy od JSON-a. Nieznane pola są pomijane, żeby starsza aplikacja przeczytała nowszy format z serwera. Elementy z `deletedAt` nie trafiają do katalogu; `updatedAt` jest wczytywane na potrzeby synchronizacji w kawałku 2.
- `CatalogRepository.load(revision, elements)`: pusta baza liczy się jak rewizja 0. Wyższa rewizja w jednej transakcji zastępuje cały katalog (elementy i indeks wyszukiwania) i zapisuje rewizję; równa albo niższa niczego nie zmienia.
- Aplikacja wywołuje `loadBundledCatalog()` przy starcie, przed pierwszym ekranem.
- Zmiana schematu `catalog.db`: podniesiona `CATALOG_SCHEMA_VERSION` powoduje usunięcie wszystkich tabel i utworzenie bazy od nowa, po czym wbudowany katalog wczytuje się jak przy pierwszym uruchomieniu (uzupełnienie ADR 0003). Test-strażnik pilnuje, żeby zmiana plików `.sq` szła w parze z nową wersją.
- Walidację wbudowanego pliku uruchamia test (na JVM i iOS), nie aplikacja przy starcie.
- Rewizja 1 zawiera 9 elementów z makiety z tymczasowymi instrukcjami „(do uzupełnienia)”; prawdziwe treści przyjdą jako rewizja 2.

## Normalizacja i wyszukiwanie

- `normalize(text)`: małe litery, zamiana liter ze znakami diakrytycznymi na litery podstawowe według tabeli (polskie, w tym `ł → l`, oraz popularne akcenty łacińskie, np. „Fouetté”); tabela zamiast dekompozycji Unicode, bo wspólny kod Kotlina jej nie ma, a tabela działa identycznie na każdej platformie, zamiana myślników i znaków interpunkcyjnych na spacje, zwinięcie wielu spacji. Jedna funkcja w module domeny, używana przy budowaniu indeksu i przy zapytaniu.
- Indeks FTS4 w bazie katalogu (FTS5 nie ma w SQLite wbudowanym w Androida, zob. uzupełnienie ADR 0002): jedna tabela z kolumnami `element_id`, `source` (NAME_PL, NAME_EN, ALIAS), `text_normalized`, `display_text`.
- Zapytanie: każde słowo po normalizacji staje się prefiksem (`słowo*`), wszystkie słowa muszą wystąpić. Kolejność według kryterium 11 jest liczona w Kotlinie na wynikach z FTS (katalog ma dziesiątki do setek elementów, więc to wystarczy): dokładnie nazwa PL lub EN, początek nazwy, słowo dalej w nazwie, tylko Alias; w obrębie poziomu alfabetycznie według nazwy PL.
- `CatalogRepository.search(query, language)` zwraca płaską listę trafień (krótki opis elementu i `matchedAlias`, wypełniony tylko przy trafieniu wyłącznie przez Alias). Grupowanie według Rodzaju robi `SearchViewModel`; grupa „Combo z …” korzysta z osobnej metody `combosWith(elementId, language)` (tabela `combo_step`: combo, pozycja, element), wspólnej z kartą Figury.

## Filtry

- `CatalogRepository.elements(filter: CatalogFilter)`, gdzie `CatalogFilter(kind, pole, level)`; każde pole może być puste i wtedy nie ogranicza listy. Filtry łączą się (koniunkcja) w zapytaniu SQL.
- Poziom to jedna wartość (1–6), nie zakres.
- Lista jest alfabetyczna według nazwy w języku interfejsu po `normalize`, żeby „Łódź” stała przy „L”: w wersji PL według nazwy polskiej, w każdej innej według angielskiej (albo polskiej, gdy angielskiej nie ma). Alfabetyczna część kolejności wyszukiwania dostanie tę samą regułę razem z ekranem Szukaj.
- Zapamiętanie filtrów (kryterium 6) i liczniki w zakładkach należą do ekranu.

### Zapamiętanie filtrów

- Rodzaj, rura i poziom zapisuje `CatalogFilterStore` (DataStore Preferences 1.3.0, plik `settings.preferences_pb` w katalogu aplikacji, wspólny z flagą ekranu Start) przy każdej zmianie filtra.
- `CatalogViewModel` odczytuje zapisane filtry przed pierwszym wczytaniem listy. Jeśli użytkowniczka zmieni filtr, zanim odczyt się skończy, wygrywa jej wybór.
- Nieznana wartość w pliku (np. po zmianie nazw w kodzie) liczy się jak brak filtra.
- Zmiana języka nie zeruje już filtrów. Zakładka wyników na ekranie Szukaj nie jest zapamiętywana.

## Ekran Start

- Makieta `Start`: różowy gradient ze świecącą rurą (rysowane gradientami, bo `blur` działa na Androidzie dopiero od 12), nazwa aplikacji kursywą Cormorant Garamond 600, hasło „Twoja mapa figur pole dance”, przycisk „Zaczynamy” i „Bez zakładania konta · działa offline”.
- Nazwa aplikacji to na razie „Pole Dance” (zasób `app_name`), do czasu wyboru właściwej nazwy.
- „Zaczynamy” prowadzi do katalogu (ekran główny z podpowiedziami z makiety `Pierwsze` to późniejszy kawałek) i usuwa Start ze stosu, więc „wstecz” z katalogu zamyka aplikację.
- `StartStore` zapisuje „Start widziany” po kliknięciu, nie po wyświetleniu: kto zamknie aplikację na ekranie Start, zobaczy go znowu. Aplikacja odczytuje flagę razem z wczytywaniem katalogu, przed pierwszym ekranem.
- Filtry i flaga Start leżą w jednym pliku ustawień (`settings.preferences_pb`) przez wspólny `Settings`, bo na jeden plik może przypadać tylko jeden DataStore w procesie.

## Ekran katalogu

- `CatalogViewModel` trzyma `CatalogUiState` (filtry, wiersze, `isLoading`) jako `StateFlow`. Zmiana filtra od razu ustawia `isLoading`, a do czasu nowych wyników widać poprzednie wiersze. Nowszy filtr anuluje starsze zapytanie.
- ViewModel dostaje język interfejsu i jest tworzony z kluczem zawierającym ten język, więc po zmianie języka w telefonie lista sortuje się według nowego języka.
- Zależności składa ręcznie moduł `shared/app` (na Androidzie przez `Application`, na iOS w `MainViewController`), bez biblioteki do wstrzykiwania zależności.
- Teksty interfejsu to zasoby Compose Multiplatform: angielskie domyślne (`values`) i polskie (`values-pl`), z polską odmianą liczebników. Telefon w języku innym niż polski dostaje interfejs i nazwy po angielsku.
- Motyw: kolory, zaokrąglenia i „szklane” karty z makiet oraz czcionki z makiet: DM Sans (400, 500, 600) jako domyślna w całej typografii Material, Cormorant Garamond (500, 600 i 600 kursywą) dla nagłówków przez `PoleDanceTheme.displayFont`. Rozmiary tekstu ustawiają ekrany. Pliki TTF są zasobami Compose w `shared/designsystem`, Cormorant przycięty do alfabetu łacińskiego (źródło i komenda w `shared/designsystem/fonts/README.md`); kursywa 500 z makiety `Main` dojdzie razem z tym ekranem.

## Ekran Szukaj

- Wejście przez pole „Szukaj w katalogu” na górze katalogu; ekran otwiera się z klawiaturą, strzałka albo gest wstecz wraca do katalogu. Nawigacja: Navigation 3, stos ekranów (`Screen.Catalog`, `Screen.Search`) zapisywany przy zamknięciu aplikacji w tle; każdy ekran na stosie ma własne ViewModele.
- Wyniki zmieniają się przy każdej literze; nowsze zapytanie anuluje starsze. Puste pole nie pokazuje wyników.
- Grupy: Figury, Tricki, Przejścia, Combo, a potem „Combo z <nazwa>” dla każdej znalezionej Figury, która występuje w combo. Nagłówek ma licznik („Figury · 1”). Zakładka Combo pokazuje też grupy „Combo z …”; pusta zakładka pokazuje „Brak wyników w tej kategorii.”, a na dole zawsze jest „Nie ma tego, czego szukasz?” (bez przycisku, kryterium 13).
- Test UI (Compose na JVM): wpisanie Aliasu pokazuje element z „Inna nazwa”, a dotknięcie wyniku otwiera jego kartę; osobny test karty sprawdza nazwę, Inne nazwy i Instrukcję.

## Dolne menu

- Makieta `Main`: ciemna „pigułka” u dołu ekranu z zakładkami Katalog, Konspekty i Moje; wybrana zakładka ma ikonę i nazwę na jasnym tle, pozostałe tylko ikonę (z opisem dla czytnika ekranu).
- Konspekty i Moje prowadzą do ekranu „Wkrótce” z nazwą zakładki i zapowiedzią; prawdziwe ekrany dojdą w kawałkach 4 i 3.
- Jeden stos ekranów z Katalogiem na dnie: wybór zakładki zostawia na stosie tylko Katalog i dokłada ekran zakładki, więc „wstecz” z Konspektów albo Moich wraca do Katalogu. Katalog nie jest tworzony od nowa, więc zachowuje filtry i pozycję listy. Osobny stos dla każdej zakładki nie jest potrzebny, dopóki zakładki nie mają własnych podekranów.
- Menu widać tylko na ekranach głównych zakładek; karty elementów i Szukaj (otwierany z klawiaturą) go nie mają. Lista katalogu kończy się nad menu, więc ostatni wiersz nie jest zasłonięty.
- Menu i ekran „Wkrótce” są w `shared/app`, bo menu zna wszystkie funkcje; rysowanie ikon z makiety (`strokeIcon`) przeszło do `shared/designsystem`, wspólne dla menu i ekranów katalogu.

## Karty elementów

- Treść karty jest w kolumnie `body` tabeli `element`: cały element w formacie `catalog.json`, czytany tym samym parserem. Treść jest tylko do odczytu i zawsze pokazywana w całości, więc osobne tabele nic by nie dały; relacje, po których szukamy, mają własne tabele (`combo_step`).
- Nawigacja: wpis `Screen.Element(id)`; kartę otwiera wiersz w katalogu i w wynikach wyszukiwania, a linki w kartach (Z/Do elementu, Kroki combo, combo z elementem) dokładają kolejną kartę na stos.
- `ElementViewModel` wczytuje element, powiązane elementy (końce Przejścia, Kroki combo) i combo z tym elementem; brakujący `id` daje stan „nie znaleziono”.
- Nagłówek: „Rodzaj · Rurka · Poziom 3/6” (liczba, bo słownik nie nazywa poziomów słowami), nazwa, Inne nazwy, „Zobacz film” (otwiera link w systemie).
- Poza tym kawałkiem: Status nauki, notatka, „Dodaj do listy”, „Dodaj do konspektu”.
- Kryterium 18: w interfejsie innym niż polski, gdy któryś tekst karty nie ma tłumaczenia, karta pokazuje „Description available in Polish”.

## Moduły i warstwy

Kotlin Multiplatform, jeden projekt Gradle:

| Moduł | Zawartość |
|---|---|
| `shared/domain` | Model Element i Rodzaje, Rurka, Poziom, `normalize`, walidacja katalogu, reguła tłumaczeń. Czysty Kotlin, bez zależności od platformy |
| `shared/data-catalog` | SQLDelight: schemat bazy katalogu i indeks FTS4, wczytywanie `catalog.json` według rewizji, `CatalogRepository` |
| `shared/designsystem` | Motyw `PoleDanceTheme`: kolory, tło, typografia i czcionki z makiet (z licencjami OFL) |
| `shared/feature-catalog` | Ekrany Compose Multiplatform (Start, Katalog, Szukaj, karty) i ich ViewModele |
| `shared/app` | Składa funkcje w aplikację (nawigacja, motyw z `shared/designsystem`); buduje framework `Shared` dla iOS, do którego podłączą się kolejne funkcje |
| `androidApp`, `iosApp` | Punkty startowe aplikacji |

Ekrany korzystają z `CatalogRepository`, nigdy bezpośrednio z bazy. Baza danych użytkowniczki (ADR 0003) nie powstaje w tym kawałku. Plik bazy katalogu ma jednak od początku własną nazwę (`catalog.db`), żeby obok niego mogła powstać `user.db`.

## Testy

- **Jednostkowe (domain):** `normalize` (tabela przypadków z polskimi znakami, „ł”, wielkimi literami, myślnikami), walidacja katalogu (po jednym teście na regułę, poprawnie i błędnie), reguła tłumaczeń.
- **Integracyjne (data-catalog):** sterownik SQLite w pamięci, testy we wspólnym kodzie uruchamiane na JVM i na symulatorze iOS. Wczytanie katalogu, ponowne wczytanie tej samej i wyższej rewizji, wyszukiwanie dla kryteriów 7–12 (także kolejność wyników, przez `search`), filtry dla kryteriów 2–5.
- **Wbudowany plik:** test wczytuje prawdziwy `catalog.json` i przepuszcza go przez walidację.
- **UI:** test Compose dla ścieżki „wpisz alias, zobacz wynik z «Inna nazwa», otwórz kartę”.

## CI

GitHub Actions na każdy push i pull request:

- runner Linux: build Androida, testy JVM i Androida (unit), lint (ktlint albo detekt, wybór przy zakładaniu projektu);
- runner macOS: build frameworka iOS i testy `iosSimulatorArm64`.

## Ustalenia

1. **Startowa kopia katalogu:** 10 prawdziwych elementów (6 figur, 2 tricki, 1 przejście, 1 combo), żeby sprawdzić każdy Rodzaj. Opisy przygotowuje autorka przed startem; pozostałe z 50 figur dochodzą przez panel admina w kawałku 2.
2. **Repozytorium publiczne** na GitHubie: darmowe runnery macOS i repozytorium widoczne dla rekruterów.
3. **Język interfejsu** według ustawienia telefonu; przełącznik w profilu dochodzi w kolejnym kawałku.
