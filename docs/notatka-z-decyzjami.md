# Aplikacja Pole Dance — notatka z decyzjami

6 grudnia 2026, aktualizacja 9 grudnia 2026 · Jagoda

Słownik pojęć: [GLOSSARY.md](../GLOSSARY.md). Zapisy decyzji architektonicznych: [docs/adr/](adr/).

## Cel projektu

Aplikacja mobilna dla całej społeczności pole dance: kursantek, instruktorek i osób uczących się samodzielnie. Główny cel to projekt portfolio do rekrutacji w dużych firmach (Allegro, Google). Drugi cel to późniejsza monetyzacja.

Z tego celu wynikają dwie zasady:

- Mniejszy zakres, ale opublikowany w sklepie, z prawdziwymi użytkowniczkami, testami i CI/CD, jest wart więcej niż duży projekt niedokończony.
- Każda większa decyzja trafia do logu decyzji na końcu tej notatki. Na jego podstawie powstanie README i zapisy decyzji architektonicznych (ADR) w repozytorium.

| Grupa | Czego potrzebuje |
|---|---|
| Kursantka | Sprawdzić nazwę figury z zajęć, śledzić swoje postępy |
| Samouk | Opis krok po kroku, poziom, wymagania wstępne, zasady bezpieczeństwa |
| Instruktorka | Planować zajęcia dla grup i notować, co grupa już opanowała |

## Przegląd rynku

Aplikacji do pole dance jest kilkanaście, ale żadna z przejrzanych nie ma polskiej wersji i żadna nie służy instruktorce do planowania zajęć grup. Rynek dzieli się na trzy typy: katalogi figur ze śledzeniem postępów, kursy wideo w subskrypcji i systemy zapisów dla studiów.

| Aplikacja | Co oferuje | Model | Wniosek dla nas |
|---|---|---|---|
| Acrobacy | Własna lista ruchów ze statusami (To-Do, In Progress, Achieved), sesje treningowe, dziennik, obserwowanie znajomych, biblioteka tworzona przez użytkowników | Darmowa + subskrypcja (6,99 USD/mies., 52,99 USD/rok) | Najbliższy konkurent w śledzeniu postępów. Model „zgłoś figurę lub poprawkę” to wzór dla naszego katalogu |
| That Pole App | 250+ figur, wyszukiwanie po nazwie, trudności i umiejętnościach (np. rozciągnięcie), zdjęcia i filmy static/spin, listy, kolekcje tematyczne pod zajęcia | Freemium | Filtry po wymaganiach warto przejąć |
| Pole Moves App | Katalog, ulubione, postępy, własne listy, posty z Instagrama przy figurach, statystyki, udostępnianie list kursantkom | Darmowa | Linki do Instagrama zamiast własnych filmów to tani sposób na wideo |
| Aeriali Pole Dance | Biblioteka ze zdjęciami, budowanie własnych combo, plany treningowe, obsługa smart glasses | Subskrypcja | Kreator combo już istnieje. Wyróżnikiem musi być wyszukiwanie combo po figurze |
| Pole Dance: Move Library | Filmy z kilku kątów, animacje klatka po klatce, lustro, zwolnione tempo, offline | 2,99 USD jednorazowo | Przy wideo lustro i offline to oczekiwany standard |
| Pole Dance Companion (dawniej Polearn) | Instrukcje krok po kroku z wideo, dla kursantek i instruktorek | Freemium | Ocena 2,9/5, zniknęła z Google Play w sierpniu 2025, więc ta nisza jest wolna |
| Pole Therapy, EBFit Pole, X-Pole | Kursy wideo znanych instruktorek: figury, combo, programy | Subskrypcja (Pole Therapy 14,99 USD/mies.) | Inny model biznesu. Nie konkurujemy produkcją wideo |
| WodGuru (PL) | Zapisy, karnety, grafik studia | B2B dla studiów | Obsługuje administrację, a nie treść zajęć. Konspekty są uzupełnieniem, nie konkurencją |

Luki, które możemy zająć:

1. **Nazewnictwo.** Nie ma międzynarodowego standardu nazw figur, a ta sama figura ma kilka nazw. Według PoleFreaks Gemini bywa nazywana Closed Scorpio albo Seahorse. Wyszukiwarka po aliasach PL i EN rozwiązuje realny problem.
2. **Polski i angielski.** Interfejs i nazwy figur w obu językach. Żadna z przejrzanych aplikacji nie ma wersji polskiej.
3. **Narzędzia dla instruktorek.** Konspekty i postęp grupy. Konkurencja oferuje najwyżej udostępnianie list.
4. **Combo po figurze.** Wyszukiwanie combo, które zawierają daną figurę, osobno dla static i spin.
5. **Wymagania wstępne.** Mapa „co opanować wcześniej”, której nie ma żadna z przejrzanych aplikacji.
6. **Strona lewa i prawa.** Osobny status nauki dla każdej strony.

## Ocena pomysłów

Najmocniejsze pomysły to aliasy nazw i konspekty dla instruktorek, bo tego na rynku nie ma. Największe ryzyka to zdjęcia figur (prawa autorskie i wizerunek) oraz forum (moderacja i obowiązki prawne).

| Pomysł | Ocena | Co zmienić lub dodać |
|---|---|---|
| Ekran powitalny | OK | Prowadzi prosto do katalogu. Onboardingu nie ma: poziom i rola wynikają z filtrów i statusów, a podpowiedzi pojawiają się w kontekście |
| Wyszukiwarka figur ze zdjęciami | Mocny, największe ryzyko | Zdjęć z internetu i Instagrama nie wolno kopiować. Zdjęcie osoby to jej wizerunek, więc potrzebna jest pisemna zgoda. Wyszukiwanie powinno działać po nazwach i aliasach, a zdjęcie to tylko miniatura |
| Karta figury: nazwy, kroki, poziom | Mocny | Dodać: wymagania wstępne (figury, siła, rozciągnięcie), typ (spin, climb, invert, sit, hold), chwyt, „na co uważać”, typowe błędy, link do inspiracji. Dodać zastrzeżenie, że trudne figury ćwiczy się z asekuracją |
| Statusy umiem / nie umiem / uczę się | Dobry, standard rynkowy | „Nie umiem” to stan domyślny, więc lepiej: Chcę umieć / Uczę się / Umiem. Wyróżnik: osobno strona lewa i prawa, static i spin, plus notatka do figury |
| Wyszukiwarka combo (static i spin) | Dobry wyróżnik | Combo to uporządkowana lista figur z przejściami. Na start combo dodajesz Ty, później własne combo użytkowniczek i generator combo z opanowanych figur |
| Zakładka konspektów | Najmocniejszy wyróżnik, ryzyko rozrostu | To właściwie osobny produkt i najpewniej to, za co ktoś zapłaci. W MVP wersja minimalna. Grupa to nazwa i opis, bez list kursantek, więc bez ich danych osobowych |
| Własne figury w profilu | Dobry | Prywatne figury widzi tylko autorka. Przycisk „zaproponuj do katalogu” łączy je z katalogiem |
| Forum, dodawanie figur przez wszystkich | Nie w MVP | Publiczne treści użytkowników oznaczają moderację, zgłaszanie nadużyć, regulamin, obowiązki z unijnego DSA i zgody na wizerunek. Zamiast forum zgłoszenia figur trafiają do Twojej kolejki akceptacji. Taki proces ról i moderacji też dobrze wygląda w CV |
| Jak najmniej RODO | Realne, ale nie do zera | Konto z adresem e-mail to już dane osobowe, więc potrzebna jest polityka prywatności. Apple i Google wymagają też, żeby konto dało się usunąć z poziomu aplikacji, jeśli da się je założyć. Najprościej: tryb bez konta z danymi w telefonie i opcjonalne logowanie do synchronizacji |

## Zakres MVP

MVP to aplikacja na Androida i iOS, po polsku i angielsku: katalog elementów z aliasami (figury, tricki, przejścia, combo), statusy nauki, własne listy, własne elementy i minimalne konspekty, bez zakładania konta. Ma być gotowa do pokazania w CV w ciągu 3 miesięcy. Etap każdej funkcji można zmienić w kolumnie „Etap”.

| Funkcja | Etap | Zakres w MVP |
|---|---|---|
| Android i iOS | MVP | Jedna aplikacja w Compose Multiplatform na obie platformy |
| Dwa języki | MVP | Interfejs PL i EN od startu, z przełącznikiem języka w profilu; opisy elementów po polsku, tłumaczenia EN dochodzą stopniowo |
| Pierwsze uruchomienie | MVP | Bez onboardingu: ekran powitalny prowadzi prosto do katalogu. Na ekranie głównym są podpowiedzi (np. „Zaplanuj trening albo zajęcia”), a filtry static/spin i poziomu są zapamiętywane |
| Katalog i wyszukiwarka | MVP | Jeden katalog: figury, tricki, combo i przejścia. Wyszukiwanie po nazwach PL i EN oraz aliasach, działa też bez polskich znaków. Filtry: rodzaj, static/spin i poziom |
| Karta elementu | MVP | Zdjęcie, nazwa i aliasy, instrukcja, poziom, rurka, na co uważać, typowe błędy, combo z tym elementem. Trick ma własną kartę z instrukcją w trzech punktach: wejście, wykonanie, lądowanie, plus asekuracja. Przycisk „Zobacz film” z linkiem do Instagrama lub YouTube (także przy własnych elementach); w profilu link do Instagrama autorki |
| Przejścia | MVP | Osobne karty przejść: z której figury lub tricku, do której, instrukcja, status nauki |
| Combo | MVP | Ciąg kroków (figury, tricki i przejścia, bez innych combo) na static, spin albo obu. Przejście w combo pasuje do sąsiednich kroków. W katalogu jest pod filtrem „Combo”, a na karcie elementu jest lista combo z tym elementem. Combo i przejścia w katalogu dodajesz Ty |
| Statusy nauki | MVP | Chcę umieć / Uczę się / Umiem, plus prywatna notatka. Dotyczą figur, tricków, przejść i combo, również własnych. Jeden status na element |
| Własne listy i kolekcje | MVP | Np. „na zawody”, „na ten miesiąc” |
| Własne elementy | MVP | Figura, trick, przejście, combo lub ćwiczenie spoza katalogu. Przy dodawaniu wybiera się rodzaj. Widzi je tylko osoba, która je dodała. Ćwiczenie ma tylko nazwę i opis |
| Konspekty, wersja minimalna | MVP | Konspekt z datą i rurką (static albo spin), w grupie albo bez grupy (także dla siebie). Grupy jako foldery z nazwą i dowolnym opisem (np. „wtorek 16:00”). Sekcje: rozgrzewka, figury i tricki, combo; sekcja nie ogranicza rodzaju elementów. Elementy z katalogu lub własne, z przejściem do karty elementu. Ocena pozycji „Poszło / Do powtórki” bez liczników, notatki o grupie, eksport do PDF i JSON, import z pliku. Bez danych kursantek |
| Tryb offline | MVP | Katalog zapisany w telefonie; dane użytkowniczki tylko lokalnie, chronione kopią systemową (Android, iCloud) |
| Panel admina | MVP | Dla Ciebie: dodawanie i edycja figur, tricków, przejść, aliasów, zdjęć i combo |

Katalog startuje z 50 figurami i będzie rósł. Skala poziomów ma 6 stopni: początkujący, początkujący/średniozaawansowany, średniozaawansowany, średniozaawansowany/zaawansowany, zaawansowany, master. Typów ruchu i tagów na razie nie ma. Opisy piszesz Ty jako instruktorka. Zdjęcia robisz sama i jesteś na nich jedyną osobą, więc nie trzeba zgód na wizerunek ani umowy z fotografem.

## Backlog

Po MVP najpierw konta (logowanie i synchronizacja), bo wymagają ich zgłoszenia figur i udostępnianie konspektów; potem zgłoszenia figur, które otwierają drogę do docelowego forum. Monetyzacja jest na razie odłożona, aplikacja jest w całości darmowa.

| Funkcja | Etap | Uwagi |
|---|---|---|
| Generator combo, wersja prosta | Wersja 2 | Combo z figur wybranych z katalogu: losowa kolejność, filtr static/spin i długość |
| Logowanie Google/Apple i synchronizacja | Wersja 2, pierwsza po MVP | Szacunek 3–4 tygodnie. Sign in with Apple obowiązkowe obok logowania Google; usuwanie konta z poziomu aplikacji; polityka prywatności; przeniesienie lokalnych danych na konto przy pierwszym logowaniu; zdecydować, czy serwer nadaje własny znacznik czasu |
| Zgłoszenia figur do katalogu | Wersja 2 | Kolejka akceptacji u Ciebie. Model danych od początku z autorem i statusem zgłoszenia, żeby dało się dojść do forum |
| Udostępnianie konspektów i list | Wersja 2 | Np. link lub kod dla kursantek; wymaga synchronizacji |
| Pełne tłumaczenia opisów na angielski | Wersja 2 | Interfejs po angielsku jest już w MVP |
| Status dla lewej i prawej strony oraz dla static i spin | Wersja 2 | Mały koszt, wyróżnik na tle konkurencji; ten sam wzorzec: status liczony dla wariantu |
| Wymagania wstępne figur | Wersja 2 | Graf „najpierw opanuj X”; dobry temat techniczny na rozmowę |
| Generator combo z regułami przejść | Później | Przejścia jako osobne elementy (od MVP) tworzą gotowy graf figur |
| Typy ruchu i tagi | Później | Typ: spin, climb, sit, invert, hold; tagi: chwyt, siła, gibkość |
| Forum | Później | Cel długoterminowy. Wymaga moderacji, zgłaszania nadużyć, regulaminu i obowiązków z DSA |
| Filmy w aplikacji | Później | Własne krótkie pętle figur z lustrem, zwolnionym tempem i działaniem offline; linki do filmów są już w MVP |
| Statystyki i dziennik treningów | Później | Standard u konkurencji, np. w Acrobacy |
| Monetyzacja | Później | Decyzja po MVP. Punkt odniesienia: Acrobacy 6,99 USD/mies., Pole Therapy 14,99 USD/mies. |

## Decyzje techniczne

Całość powstaje w Kotlinie: aplikacja w Kotlin Multiplatform na Androida i iOS od startu oraz backend w Ktor, ze wspólnym modułem modeli. Serwer działa w darmowych limitach, więc kosztuje 0 zł. Kotlin jest jednym z głównych języków w Allegro.

| Obszar | Decyzja | Dlaczego |
|---|---|---|
| Aplikacja | Kotlin Multiplatform + Compose Multiplatform, Android i iOS od startu | Jeden kod UI i logiki. Wersję iOS budujesz na swoim Macu z Xcode, bo Apple pozwala na to tylko na Macu |
| Języki | Teksty interfejsu w zasobach PL i EN; treści katalogu z polami dla każdego języka | Kolejny język bez zmian w kodzie |
| Model domeny | Jeden model Element z Rodzajem i Rurką jako osobnymi cechami ([ADR 0001](adr/0001-jeden-model-element.md)); nazwy w kodzie według [GLOSSARY.md](../GLOSSARY.md) | Statusy, listy, konspekty i wyszukiwanie odwołują się do jednego identyfikatora |
| Backend | Ktor + PostgreSQL, REST API katalogu (figury, tricki, przejścia, aliasy, combo) | Własny kod backendu do pokazania; modele wspólne z aplikacją (kotlinx.serialization) |
| Panel admina | Prosty panel webowy serwowany przez Ktor; logowanie przez Google tylko dla adresu z listy dozwolonych; zmiany są szkicem do czasu „Opublikuj”, które zwiększa rewizję katalogu | Bez haseł na serwerze; telefony nigdy nie pobiorą katalogu w połowie edycji |
| Hosting backendu | Google Cloud Run, Ktor w kontenerze Docker | 2 mln zapytań miesięcznie za darmo, skaluje się do zera |
| Baza danych | Neon Postgres, plan Free | 1 GB na projekt, bez karty, usypia się po 5 min bezczynności |
| Zdjęcia | Cloudflare R2, cache w aplikacji | 10 GB miesięcznie za darmo, bez opłat za transfer |
| Dane w telefonie | Lokalna baza SQLite przez SQLDelight ([ADR 0002](adr/0002-sqldelight-i-wlasna-normalizacja.md)) | Bez konta dane użytkowniczki zostają w telefonie; katalog działa offline, więc uśpiony serwer nie przeszkadza |
| Architektura danych | Najpierw telefon, chmura jako kopia ([ADR 0003](adr/0003-najpierw-telefon-chmura-jako-kopia.md)); w telefonie dwie bazy: katalog i dane użytkowniczki; bez `ownerId` w MVP | Działa na sali bez zasięgu; synchronizacja konta obejmie tylko dane użytkowniczki |
| Katalog w telefonie | Kopia katalogu wbudowana w każde wydanie aplikacji, z numerem rewizji; przy dostępie do internetu `GET /v1/catalog/changes?since=<rewizja>` pobiera tylko zmiany (także wycofane elementy). Zdjęcia z R2 z pamięcią podręczną | Pierwsze uruchomienie działa bez internetu; ten sam wzorzec posłuży synchronizacji |
| Wyszukiwanie | Pełnotekstowe w SQLite (FTS4, bo Android nie ma FTS5) po nazwach PL i EN oraz aliasach, niezależnie od języka interfejsu; normalizacja polskich znaków (także „ł”) w Kotlinie | „pajak” znajdzie „pająk”; szybko i bez internetu |
| Brak tłumaczenia | Nazwa EN, a jeśli jej nie ma, to PL; opis po polsku z informacją „Description available in Polish”; element się nie ukrywa | Pusty katalog po angielsku byłby gorszy niż katalog po polsku |
| Import JSON | Scalanie: dla każdego rekordu wygrywa nowszy `updatedAt`, usunięcia też się przenoszą; przed importem podsumowanie zmian | Ta sama reguła posłuży synchronizacji w wersji 2 |
| Jakość | Moduły per funkcja, testy jednostkowe i UI, GitHub Actions (build Android i iOS, testy, lint), automatyczne wydania testowe | To rekruter ocenia w repozytorium |
| Dokumentacja | README, GLOSSARY, ADR dla decyzji trudnych do odwrócenia, diagram architektury | Materiał na rozmowę rekrutacyjną |

**Publikacja.** Nowe osobiste konto w Google Play musi przed publikacją przeprowadzić testy zamknięte z co najmniej 12 testerami, zapisanymi bez przerwy przez 14 dni. Testerki muszą mieć Androida, więc jeśli większość kursantek używa iPhone'a, trzeba szukać też poza grupami. Testy warto zacząć około 9. tygodnia. W App Store testy prowadzi się przez TestFlight, dostępny w płatnym Apple Developer Program.

**Koszty.** Serwer kosztuje 0 zł w darmowych limitach. Google Cloud wymaga podpięcia karty, dlatego ustawiamy alert budżetowy. Google Play: 25 USD jednorazowo. Apple Developer Program: 99 USD rocznie, opłacany dopiero przed testami. Do tego czasu uruchamiasz aplikację na swoim iPhonie za darmo, bo zwykłe konto Apple wystarcza do testów na własnych urządzeniach.

**Przygotowanie pod logowanie.** Logowanie i synchronizacja w wersji 2 mają być dodatkiem, a nie przepisywaniem aplikacji. Dlatego od MVP:

- każdy rekord użytkowniczki ma UUID nadawany w telefonie, a nie numer z licznika bazy;
- każdy rekord ma `createdAt` i `updatedAt`, a usunięcie to znacznik `deletedAt`, nie fizyczne skasowanie;
- konspekty i listy odwołują się do elementów z katalogu po stałym ID, nie po nazwie;
- ekrany korzystają z repozytoriów, a nie bezpośrednio z bazy; w wersji 2 dochodzi źródło zdalne i moduł synchronizacji;
- baza w telefonie ma od początku numerowane migracje schematu, a API ma wersję w adresie (`/v1/`);
- eksport JSON używa tego samego modelu danych, który później posłuży do synchronizacji.

**Praca z Claude.** Na rozmowie w Allegro czy Google zapytają, dlaczego coś zostało zrobione tak, a nie inaczej. Dlatego:

- decyzje architektoniczne podejmujesz Ty, Claude proponuje warianty; decyzje trudne do odwrócenia trafiają do ADR;
- do repozytorium trafia tylko kod, który umiesz wyjaśnić;
- testy piszesz albo przeglądasz sama;
- w README uczciwie opisujesz, jak korzystałaś z AI.

## Otwarte pytania

Do ustalenia przed startem kodowania lub w pierwszych tygodniach:

- [ ] Nazwa aplikacji: angielska i „aesthetic”. Krótka lista: Spinelle, Poléa, Polerina, Spinerina, Fouetté. Odpadły: PoLekcja, PoleAtlas, PoleLingo, PoleNotes, Spin & Static, Spinella (już istnieje) i wszystko od „Gemini” (nazwa AI Google). Przed wyborem: sprawdzić sklepy, domenę i bazy znaków towarowych (EUIPO, UPRP). Termin: koniec grudnia 2026
- [x] Konta i dane w chmurze: najpierw telefon, chmura jako kopia; konta jako pierwsza rzecz po MVP
- [x] Baza w telefonie: SQLDelight
- [x] Katalog w telefonie: kopia wbudowana plus pobieranie zmian
- [x] Brak tłumaczenia EN: nazwa EN lub PL, opis PL z informacją
- [x] Import JSON: scalanie, wygrywa nowsza zmiana
- [x] Panel admina: logowanie przez Google, szkic i publikacja
- [x] Kolejność: kawałek 1 aplikacja z wbudowanym katalogiem, potem kawałki 3–6 (statusy, konspekty, własne elementy, listy), backend i panel admina w marcu
- [ ] Sprawdzić, ile kursantek ma Androida (testy w Google Play wymagają co najmniej 12 osób); ankieta w grupach w tygodniu od 9.12
- [ ] Polityka prywatności do obu sklepów: styczeń, na GitHub Pages
- [ ] Konto Google Cloud z alertem budżetowym: marzec, ze startem backendu
- [x] Makiety głównych ekranów w jasnym, minimalistycznym stylu ([makiety/](../makiety/README.md))
- [x] Słownik domeny ([GLOSSARY.md](../GLOSSARY.md))
- [x] Liczba figur na start: 50
- [x] Skala poziomów: 6 stopni
- [x] Typy figur: na razie bez
- [x] Model combo: przejścia jako osobne elementy
- [x] Zgoda na wizerunek: niepotrzebna
- [x] Hosting i budżet: 0 zł
- [x] Testerki: kursantki z grup
- [x] Styl wizualny: jasny, minimalistyczny

## Log decyzji

| Data | Decyzja | Uzasadnienie |
|---|---|---|
| 11.12.2026 | Angielskie nazwy Statusów nauki w słowniku i interfejsie: Want to learn, Learning, Got it (w kodzie `WANT`, `LEARNING`, `KNOW`) | Krótkie i naturalne w przełączniku na trzy przyciski; jeden angielski odpowiednik każdego terminu, jak w reszcie słownika |
| 11.12.2026 | Notatka zapisuje się też od razu przy przejściu aplikacji w tło (`ON_STOP`), nie tylko po 500 ms przerwy w pisaniu i przy wyjściu z karty (zmiana kryterium 6 kawałka 3) | System może zamknąć aplikację w tle bez `onCleared`, a wtedy końcówka notatki wpisana w ostatnich 500 ms by przepadła |
| 9.12.2026 | Specyfikacja kawałka 3 zaakceptowana ([docs/specs/03-status-nauki.md](specs/03-status-nauki.md)): status i notatka na kartach, zakładka Moje z kafelkami (domyślnie „Uczę się”, kolejność od ostatniej zmiany), ponowne dotknięcie zdejmuje status, notatka zapisuje się sama i jest niezależna od statusu (do 2000 znaków); `user.db` w module `shared/data-user` z dwiema tabelami (`learning_status`, `element_note`) o kluczu `element_id` (uzupełnienie ADR 0003) i migracjami sprawdzanymi w CI; łączenie z katalogiem w Kotlinie, bez `ATTACH`; `Flow` dla danych użytkowniczki; wiersz elementu w `shared/designsystem`; katalog bez znacznika i filtra statusu | Najmniejszy kawałek, który zakłada `user.db` i daje testerkom coś do robienia; klucz naturalny i osobne tabele usuwają konflikty synchronizacji, zanim powstaną; bazy zostają niezależne, bo `catalog.db` bywa tworzona od nowa |
| 9.12.2026 | Plan do testów: kawałek 1 zamyka dolne menu (Konspekty i Moje prowadzą do ekranu „Wkrótce”) i rewizja 2 katalogu z 10 prawdziwymi elementami (6 figur, 2 tricki, przejście Fireman spin → Front hook spin, „Combo spinów”); pozostałe figury dochodzą kolejnymi rewizjami, partiami po 5 | Kryteria kawałka 1 spełnione w całości; prawdziwa treść zamiast „(do uzupełnienia)” w pierwszym kontakcie z aplikacją |
| 9.12.2026 | Nowa kolejność kawałków: 3 Status nauki i notatka (`user.db`), 4 Konspekty w wersji minimalnej, 5 Własne elementy, 6 Listy z Profilem i podpowiedziami z makiety `Pierwsze`, a dopiero potem 2 backend i panel admina (marzec). Eksport i import konspektów odpadają pierwsze, jeśli zabraknie czasu. Każdy kawałek zaczyna się od zaakceptowanej specyfikacji | Testerki w lutym potrzebują rzeczy do robienia, nie tylko katalogu do czytania; treść i tak trafia do aplikacji przez `catalog.json`; backend nic nie daje testerkom przed kontami w wersji 2 |
| 9.12.2026 | Harmonogram publikacji: nazwa aplikacji do końca grudnia (przed pierwszym wysłaniem do Google Play, bo `applicationId` jest potem stały); w styczniu konto Google Play, wydania na ścieżkę testów wewnętrznych z CI i polityka prywatności na GitHub Pages; pod koniec stycznia Apple Developer i TestFlight; testy na obu platformach od początku lutego; konto Google Cloud dopiero w marcu, ze startem backendu | Większość kursantek ma iPhone'a, więc same testy w Play nie wystarczą; za Apple płaci się dopiero, gdy jest co testować; konto z kartą nie leży bez użytku |
| 7.12.2026 | Ekran Start z makiety: tymczasowa nazwa „Pole Dance”, „Zaczynamy” prowadzi do katalogu i usuwa Start ze stosu; flaga zapisywana po kliknięciu i odczytywana przed pierwszym ekranem; jeden `Settings` (DataStore) na plik ustawień dla filtrów i flagi; tło gradientami zamiast `blur`; kursywa Cormorant 600 | Nazwa aplikacji wciąż do wyboru; ekran główny to późniejszy kawałek; zamknięcie aplikacji na Start nie gubi powitania; DataStore pozwala na jedną instancję na plik; `blur` od Androida 12, a minimum to 8 |
| 7.12.2026 | Czcionki z makiet: statyczne TTF jako zasoby Compose w nowym module `shared/designsystem` (tam też motyw); DM Sans bez zmian, Cormorant Garamond przycięty `pyftsubset` do alfabetu łacińskiego bez hintingu (z ok. 1 MB do ok. 90 KB na plik); DM Sans domyślny w typografii, Cormorant przez `PoleDanceTheme.displayFont`; bez kursywy; test, że każdy plik czcionki jest w zasobach | Działa offline na obu platformach, bez osi fontu zmiennego; ok. 0,4 MB zamiast 2,3 MB; ekrany z kolejnych modułów biorą motyw z jednego miejsca; licencja OFL bez zastrzeżonej nazwy pozwala przyciąć plik |
| 7.12.2026 | Zapamiętanie filtrów katalogu w DataStore Preferences (plik `settings.preferences_pb`), zapis przy każdej zmianie, odczyt przed pierwszym wczytaniem listy; wybór użytkowniczki wygrywa ze spóźnionym odczytem; bez zapamiętywania zakładki w Szukaj | DataStore działa w KMP na Androidzie i iOS; trzy pola nie potrzebują tabeli w bazie; ten sam plik przyda się na inne ustawienia |
| 7.12.2026 | Karty elementów: treść w kolumnie `body` (format `catalog.json`), schemat bazy w wersji 3; jeden wpis nawigacji `Screen.Element(id)` z linkami między kartami; poziom jako liczba; bez Statusu nauki, notatki i dodawania do list (późniejsze kawałki) | Treść kart jest tylko do odczytu i zawsze w całości; ten sam parser co dla pliku katalogu; słownik nie definiuje nazw poziomów |
| 7.12.2026 | `catalog.db` bez migracji: po zmianie wersji schematu baza jest tworzona od nowa i wczytuje wbudowany katalog; test-strażnik wymusza podniesienie wersji przy zmianie `.sq`. `user.db` dostanie prawdziwe migracje (uzupełnienie ADR 0003) | Baza katalogu to kopia, którą zawsze można odtworzyć, więc migracje byłyby pracą bez korzyści; dane użytkowniczki muszą przetrwać każdą aktualizację |
| 7.12.2026 | Ekran Szukaj i nawigacja: Navigation 3 (1.2.0) ze stosem ekranów w naszym kodzie; wyniki przy każdej literze bez opóźnienia; grupy według Rodzaju i „Combo z …” w `SearchViewModel`; tabela `combo_step` i `combosWith`; test UI Compose na JVM | Aktualny standard Google dla Compose, działa na Androidzie i iOS; baza lokalna jest szybka; kroki combo to relacja niezależna od przechowywania treści kart |
| 7.12.2026 | Wczytywanie `catalog.json`: plik jako zasób Compose w `shared/data-catalog`; wyższa rewizja zastępuje cały katalog w jednej transakcji, równa albo niższa nic nie zmienia; elementy z `deletedAt` pomijane; nieznane pola w JSON pomijane; walidacja pliku w teście, nie przy starcie. Rewizja 1 to 9 elementów z makiety z tymczasowymi instrukcjami | Katalog i jego dane w jednym module; zgodność starszej aplikacji z nowszym formatem z serwera; błędny plik nie przejdzie CI |
| 7.12.2026 | Angielski jest językiem domyślnym: telefon w języku innym niż polski dostaje interfejs i nazwy elementów po angielsku (nazwa polska, gdy angielskiej nie ma) | Społeczność pole dance jest międzynarodowa, a nazwy figur i tak są często angielskie |
| 7.12.2026 | Pierwszy ekran katalogu: `CatalogViewModel` ze `StateFlow`, zależności składane ręcznie w `shared/app`, teksty PL/EN jako zasoby Compose, kolory z makiet (czcionki później); tymczasowa lista elementów z makiety do czasu `catalog.json`; lista sortowana według nazwy w języku interfejsu | Działający ekran na Androidzie i iOS przed wczytywaniem katalogu; mniej bibliotek, każda linijka do wyjaśnienia; teksty od razu gotowe na dwa języki |
| 7.12.2026 | Filtry katalogu: `elements(CatalogFilter(kind, pole, level))`, puste pole bez ograniczenia; Poziom to jedna wartość; lista alfabetycznie według nazwy (PL, a w wersji EN według angielskiej) | Zgodnie z kryteriami 2–5 i makietą; sortowanie po `normalize`, bo SQL nie umie ustawić „Ł” przy „L” |
| 7.12.2026 | Wyszukiwanie na FTS4 zamiast FTS5 (uzupełnienie ADR 0002); SQLDelight zostaje. `search` zwraca płaską listę trafień z `matchedAlias`, a kolejność wyników jest testowana przez `search` na JVM i iOS. Słowo dalej w nazwie („Inverted Gemini” dla „gemini”) idzie za początkiem nazwy, a przed Aliasem | SQLite wbudowane w Androida nie ma FTS5 (sprawdzone na Androidzie 16); FTS4 wystarcza do wyszukiwania od początku słowa, a ranking i tak liczymy w Kotlinie |
| 7.12.2026 | Combo nie zaczyna się ani nie kończy Przejściem; walidacja katalogu zgłasza takie combo. Normalizacja wyszukiwania przez tabelę zamian liter zamiast dekompozycji Unicode | Przejście łączy dwa kroki, więc potrzebuje sąsiada z obu stron; wspólny kod Kotlina nie ma dekompozycji Unicode, a tabela działa tak samo na każdej platformie |
| 7.12.2026 | Szkielet projektu: Kotlin 2.5, Compose Multiplatform 1.13, AGP 9.5 (compileSdk 37.2, targetSdk 36, minSdk 26), SQLDelight 2.4, Gradle 9.9, ktlint; minimalny iOS 18.5; moduł zbiorczy `shared/app` buduje framework iOS; identyfikator aplikacji `app.poledance` tymczasowy do wyboru nazwy | Najnowsze stabilne wersje sprawdzone buildem na Androidzie i iOS; biblioteki Compose 1.13 wymagają compileSdk 37.1+ |
| 7.12.2026 | Specyfikacja kawałka 1 zaakceptowana ([docs/specs/01-katalog-offline.md](specs/01-katalog-offline.md)): 10 elementów w startowej kopii katalogu, publiczne repozytorium, język interfejsu według telefonu | Każdy rodzaj sprawdzony od początku; darmowe CI na macOS; repozytorium widoczne dla rekruterów |
| 7.12.2026 | Najpierw telefon, chmura jako kopia (ADR 0003); dwie bazy w telefonie od pierwszego dnia (katalog i dane użytkowniczki), bez `ownerId` w MVP | Działa bez zasięgu; konta później bez przepisywania warstwy danych |
| 7.12.2026 | Konta i synchronizacja jako pierwsza rzecz po MVP, przed zgłoszeniami figur | Zgłoszenia i udostępnianie konspektów wymagają kont; konta w MVP zajęłyby ok. 1/3 czasu |
| 7.12.2026 | Baza w telefonie: SQLDelight z FTS5; normalizacja polskich znaków (także „ł”) w Kotlinie (ADR 0002) | Widoczny SQL do wyjaśnienia na rozmowie; FTS5; tokenizer SQLite nie obsługuje „ł” |
| 7.12.2026 | Katalog wbudowany w aplikację z numerem rewizji, aktualizowany przez pobieranie zmian od rewizji | Działa offline od pierwszego uruchomienia; uśpiony serwer nie przeszkadza |
| 7.12.2026 | Brak tłumaczenia EN: nazwa EN lub PL, opis PL z informacją; wyszukiwanie zawsze w obu językach | Element nigdy nie znika z katalogu |
| 7.12.2026 | Import JSON scala dane: wygrywa nowszy `updatedAt`, usunięcia się przenoszą; podsumowanie przed importem | Jedna reguła dla importu i przyszłej synchronizacji |
| 7.12.2026 | Panel admina: logowanie przez Google z listą dozwolonych adresów; szkic i publikacja jako nowa rewizja | Bez haseł; spójny katalog w telefonach |
| 7.12.2026 | Kawałek 1: aplikacja z wbudowanym katalogiem, wyszukiwaniem, filtrami i kartą elementu, z CI od pierwszego dnia. Kawałek 2: backend, panel admina, aktualizacje katalogu | Działająca aplikacja na telefonie po ok. 2 tygodniach; backend nie blokuje startu |
| 7.12.2026 | Słownik domeny w GLOSSARY.md: każdy termin ma polską nazwę i jeden angielski odpowiednik, który obowiązuje w kodzie i w angielskim interfejsie | Jeden język w rozmowie, w kodzie i w aplikacji |
| 7.12.2026 | Jeden model Element z Rodzajem (Figura, Trick, Przejście, Combo, Ćwiczenie) i Rurką jako osobnymi cechami (ADR 0001) | Statusy, listy, konspekty i wyszukiwanie odwołują się do jednego identyfikatora |
| 7.12.2026 | Każdy element, także combo, może być na static, spin albo obu; decyduje osoba, która go dodaje. Konspekt ma dokładnie jedną rurkę | Zajęcia nigdy nie łączą dwóch rodzajów rurki w jednej godzinie |
| 7.12.2026 | Ćwiczenie to piąty rodzaj, tylko jako własny element: bez katalogu, rurki, poziomu i statusu | Rozgrzewka i siła w konspektach bez zaśmiecania katalogu |
| 7.12.2026 | Status nauki („Chcę umieć”, „Uczę się”, „Umiem”) mają figury, tricki, przejścia i combo, również własne; jeden status na element | Prosty model w MVP; status osobno dla każdej rurki trafia do backlogu |
| 7.12.2026 | Combo składa się z kroków (figura, trick, przejście, bez innych combo); przejście w combo pasuje do sąsiednich kroków; powtórzenia są dozwolone. Poziom combo ustawia autorka, formularz podpowiada najwyższy poziom spośród kroków | Gotowy graf pod generator combo |
| 7.12.2026 | Konspekt może należeć do grupy, ale nie musi (także dla siebie); sekcja „Bez grupy”; grupa to nazwa i dowolny opis | Konspekty też dla osób, które nie prowadzą zajęć |
| 7.12.2026 | Ocena pozycji w konspekcie: „Poszło” albo „Do powtórki”, bez liczników i bez wpływu na status nauki | Ocena dotyczy zajęć, status dotyczy umiejętności |
| 7.12.2026 | Usunięcie elementu jest miękkie: znika z list i wyszukiwania, w starych konspektach zostaje jako „usunięty element” | Historia konspektów się nie psuje |
| 7.12.2026 | Jeden katalog dla figur, tricków, combo i przejść, z filtrem rodzaju; bez osobnej zakładki Combo. Dolne menu: Katalog, Konspekty, Moje | Jedno miejsce do szukania i prostsza nawigacja |
| 7.12.2026 | Rodzaj elementu (figura, trick, przejście, combo) i rurka (static, spin) to dwie osobne cechy; trick ma własną kartę | Combo na static i na spinie to ta sama rzecz; czytelny model danych |
| 7.12.2026 | Przy dodawaniu własnego elementu wybiera się jego rodzaj; w konspekcie dodatkowo „ćwiczenie” | Własne elementy działają z tymi samymi filtrami co katalog |
| 7.12.2026 | Filmy jako linki (Instagram, YouTube) przy figurach i link do Instagrama autorki w profilu; filmy w aplikacji w backlogu | Bez przechowywania wideo w MVP |
| 7.12.2026 | Konspekt z wyborem static lub spin; bez podliczeń „poszło / do powtórki”; przegląd czytelności usunął zbędne podpisy i liczniki | Mniej szumu na ekranach |
| 6.12.2026 | Bez onboardingu: start prowadzi do katalogu, podpowiedzi w kontekście, filtry zapamiętywane | Szybsze dojście do wartości; poziom i rolę aplikacja odczytuje z użycia |
| 6.12.2026 | Konspekty w MVP tylko w telefonie: kopia systemowa, eksport do PDF i JSON, import z pliku; synchronizacja w wersji 2 | Bez kont w MVP; dane od początku przygotowane pod synchronizację |
| 6.12.2026 | Nazwa angielska i „aesthetic”; wybór w toku | Aplikacja ma działać też na rynku anglojęzycznym |
| 6.12.2026 | Android i iOS od startu, jeden kod w Compose Multiplatform; iOS budowany na własnym Macu | Większość kursantek używa iPhone'a |
| 6.12.2026 | Konto Apple Developer opłacone dopiero przed testami | Do tego czasu testy na własnym iPhonie za darmo |
| 6.12.2026 | Serwer za 0 zł: Cloud Run, Neon, Cloudflare R2; karta w Google Cloud z alertem budżetowym | Darmowe limity wystarczą na start |
| 6.12.2026 | Interfejs PL i EN od MVP, opisy figur po angielsku stopniowo | Szerszy rynek bez opóźniania MVP |
| 6.12.2026 | Styl wizualny: jasny, minimalistyczny | Wybór autorki |
| 6.12.2026 | Testerki: kursantki z grup autorki | Naturalna grupa użytkowniczek |
| 6.12.2026 | Zdjęcia robi autorka i jest na nich jedyną osobą | Bez zgód na wizerunek i umowy z fotografem |
| 6.12.2026 | Combo z figur i przejść; przejścia jako osobne elementy | Gotowy graf pod przyszły generator combo |
| 6.12.2026 | Generator combo przeniesiony do wersji 2 | Zmiana etapu przez autorkę w tabeli MVP |
| 6.12.2026 | Bez typów ruchu i tagów w MVP | Prostszy katalog na start |
| 6.12.2026 | Skala 6 poziomów, od początkującego do master | Skala używana przez autorkę na zajęciach |
| 6.12.2026 | Katalog startuje z 50 figurami | Realna ilość treści na 3 miesiące |
| 6.12.2026 | Technologia: Kotlin Multiplatform | Kotlin pod rekrutację |
| 6.12.2026 | Backend: własny, Ktor + PostgreSQL | Cały stack w Kotlinie do pokazania w CV |
| 6.12.2026 | Bez konta w MVP, dane użytkowniczki lokalnie | Minimum danych osobowych, działanie offline |
| 6.12.2026 | Nazwy figur PL i EN z aliasami | Aliasy porządkują chaos nazw |
| 6.12.2026 | Opisy figur pisze autorka, instruktorka pole dance | Wiarygodność i bezpieczeństwo treści |
| 6.12.2026 | Konspekty w MVP, wersja minimalna, bez danych kursantek | Główny wyróżnik; bez danych osobowych |
| 6.12.2026 | Listy i kolekcje w MVP | Wybór autorki |
| 6.12.2026 | Forum poza MVP; w wersji 2 zgłoszenia figur z akceptacją, docelowo pełne forum | Moderacja i obowiązki prawne; model danych od początku gotowy na forum |
| 6.12.2026 | Aplikacja darmowa, model zarabiania po MVP | Najpierw użytkowniczki |
| 6.12.2026 | Projekt w CV w ciągu 3 miesięcy | Wyznacza zakres MVP |
| 6.12.2026 | Aplikacja powstaje z pomocą Claude, autorka rozumie każdą decyzję i kod | Gotowość do rozmowy rekrutacyjnej |
