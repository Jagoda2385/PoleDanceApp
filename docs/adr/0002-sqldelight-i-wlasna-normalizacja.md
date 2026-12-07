---
status: accepted
---

# SQLDelight z indeksem FTS i normalizacją nazw w Kotlinie

Lokalną bazą w telefonie (Android i iOS) jest SQLite przez SQLDelight, a nie Room KMP. Zapytania są zwykłym SQL w plikach `.sq`, więc każde z nich da się pokazać i wyjaśnić. Wyszukiwanie po nazwach PL i EN oraz aliasach korzysta z FTS5 (Room obsługuje tylko FTS4). Normalizację tekstu (małe litery, usunięcie polskich znaków, także „ł” na „l”) robimy sami w Kotlinie, w kodzie domeny, i obejmujemy testami. Wbudowany w SQLite tokenizer `unicode61` z `remove_diacritics` nie zamienia „ł” na „l”, bo w Unicode to osobna litera, a nie „l” ze znakiem diakrytycznym. Ta sama funkcja normalizuje tekst przy zapisie do indeksu i przy wyszukiwaniu.

## Rozważane warianty

- **Room KMP.** Bliższy typowemu projektowi na Androida, ale obsługuje tylko FTS4, ma krótszą historię na iOS, a zapytania są ukryte za adnotacjami.

## Uzupełnienie (7.12.2026): FTS4 zamiast FTS5

SQLite wbudowane w Androida nie ma modułu FTS5. Sprawdzone na emulatorze z Androidem 16 (SQLite 3.50.4): `fts3` i `fts4` działają, `fts5` kończy się błędem „no such module: fts5”. Skoro nie ma go nawet w najnowszej wersji, nie będzie go też przy minSdk 26. Indeks wyszukiwania używa więc FTS4, dostępnego na Androidzie i iOS bez dodatkowych bibliotek. Wyszukiwanie od początku słowa (`clos* sco*`) działa w FTS4 tak samo, a ranking i normalizację i tak robimy w Kotlinie, więc braki FTS4 względem FTS5 (ranking BM25, tokenizery) nas nie dotyczą.

Odrzucone: dołączenie własnej kopii SQLite z FTS5 (aplikacja większa o 1–2 MB na architekturę procesora, a SQLDelight nie ma oficjalnego sterownika do takiej kopii) oraz zwykła tabela z `LIKE` (zapytanie z kilkoma słowami trzeba by składać w Kotlinie).

Ten wynik osłabia jeden z argumentów przeciw Room KMP, bo Room też obsługuje FTS4. SQLDelight zostaje: zapytania pozostają zwykłym SQL, ma dłuższą historię na iOS, a szkielet projektu już go używa.
