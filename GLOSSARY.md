# Pole Dance App

Słownik domeny aplikacji dla kursantek, samouków i instruktorek pole dance: katalog elementów, nauka i konspekty zajęć. Każdy termin ma polską nazwę i jej angielski odpowiednik (w nawiasie).

## Katalog i elementy

**Element** (Element):
Wszystko, co da się wykonać na rurce i zapisać w aplikacji; każdy element ma dokładnie jeden Rodzaj.
_Unikaj_: figura (jako nazwa ogólna), ruch, pozycja

**Rodzaj** (Kind):
Kategoria elementu: Figura, Trick, Przejście, Combo albo Ćwiczenie.
_Unikaj_: typ, kategoria

**Figura** (Move):
Element będący pozycją lub ułożeniem ciała na rurce.
_Unikaj_: pozycja, ruch

**Trick** (Trick):
Element dynamiczny z fazami wejścia, wykonania i lądowania, wymagający asekuracji przy nauce.

**Przejście** (Transition):
Element opisujący drogę z jednej Figury lub Tricku do drugiej Figury lub Tricku.

**Combo** (Combo):
Element złożony z uporządkowanej listy Kroków.
_Unikaj_: sekwencja, układ, flow

**Krok** (Step):
Jedna pozycja w combo: Figura, Trick albo Przejście, nigdy inne Combo; ten sam element może wystąpić w combo wiele razy, a Przejście stojące w combo musi pasować „z” i „do” do sąsiednich kroków, więc combo nie zaczyna się ani nie kończy Przejściem.
_Unikaj_: krok jako punkt opisu wykonania (to Punkt Instrukcji)

**Instrukcja** (Instructions):
Numerowany opis wykonania elementu złożony z punktów; dla Tricku to trzy stałe punkty: Wejście, Wykonanie, Lądowanie.
_Unikaj_: kroki wejścia, opis krok po kroku

**Ćwiczenie** (Exercise):
Element pomocniczy (np. rozgrzewka, rozciąganie) istniejący wyłącznie jako Własny element, nigdy w Katalogu; ma tylko nazwę i opis, bez Rurki, Poziomu i Statusu nauki.

**Rurka** (Pole):
Tryb rurki: static albo spin. Element (także Combo) ma static, spin albo oba, według decyzji osoby, która go dodaje; Konspekt ma dokładnie jedną.
_Unikaj_: tryb, wariant

**Poziom** (Level):
Stopień trudności elementu w skali 6 stopni: początkujący, początkujący/średniozaawansowany, średniozaawansowany, średniozaawansowany/zaawansowany, zaawansowany, master.
_Unikaj_: trudność

**Alias** (Alias):
Inna nazwa tego samego elementu, polska lub angielska (np. Gemini: Closed Scorpio, Seahorse).
_Unikaj_: synonim, druga nazwa

**Katalog** (Catalog):
Wspólny, redagowany przez autorkę zbiór elementów widoczny dla wszystkich.
_Unikaj_: biblioteka, baza figur

**Rewizja katalogu** (Catalog revision):
Numer kolejnej opublikowanej wersji Katalogu; telefon pamięta, którą rewizję ma, i pobiera tylko zmiany od niej.
_Unikaj_: wersja katalogu, aktualizacja

**Szkic** (Draft):
Zmiana w Katalogu zrobiona przez autorkę, której telefony jeszcze nie widzą; staje się widoczna dopiero po Publikacji.

**Publikacja** (Publish):
Udostępnienie wszystkich Szkiców naraz jako nowej Rewizji katalogu.

**Własny element** (Custom element):
Element spoza katalogu, dodany przez użytkowniczkę i widoczny tylko dla niej.
_Unikaj_: prywatna figura, moja figura

## Nauka

**Status nauki** (Learning status):
Stan nauki elementu przez użytkowniczkę: Chcę umieć (Want to learn), Uczę się (Learning) albo Umiem (Got it); mają go Figura, Trick, Przejście i Combo, zarówno z Katalogu, jak i własne. Jeden status na element, niezależnie od Rurki; brak statusu oznacza element nieoznaczony.
_Unikaj_: Chcę się nauczyć, Nie umiem, postęp

**Lista** (List):
Nazwana, uporządkowana lista elementów ułożona przez użytkowniczkę (np. „Na zawody”); element może wystąpić na niej więcej niż raz.
_Unikaj_: kolekcja, ulubione

## Konspekty

**Grupa** (Group):
Opcjonalny folder konspektów odpowiadający grupie zajęciowej: nazwa i opcjonalny opis w wolnym tekście; bez danych kursantek.
_Unikaj_: klasa, kurs

**Konspekt** (Lesson plan):
Plan jednych zajęć albo własnego treningu z datą, jedną Rurką (static albo spin), Sekcjami i opcjonalną Grupą; jest „zaplanowany”, gdy jego data jeszcze nie minęła.
_Unikaj_: trening, plan zajęć, lekcja, scenariusz

**Sekcja** (Section):
Część konspektu: Rozgrzewka (Warm-up), Figury i tricki (Moves & tricks) albo Combo (Combos); nie ogranicza Rodzaju dodawanych elementów.

**Pozycja konspektu** (Plan item):
Jedno wystąpienie elementu w Sekcji konspektu; ten sam element może być w konspekcie wiele razy.
_Unikaj_: krok

**Ocena pozycji** (Outcome):
Zapis przy Pozycji konspektu: Poszło albo Do powtórki; niezależna od Statusu nauki.
_Unikaj_: Nie poszło, wynik
