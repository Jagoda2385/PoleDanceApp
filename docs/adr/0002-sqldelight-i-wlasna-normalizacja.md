---
status: accepted
---

# SQLDelight z FTS5 i normalizacją nazw w Kotlinie

Lokalną bazą w telefonie (Android i iOS) jest SQLite przez SQLDelight, a nie Room KMP. Zapytania są zwykłym SQL w plikach `.sq`, więc każde z nich da się pokazać i wyjaśnić. Wyszukiwanie po nazwach PL i EN oraz aliasach korzysta z FTS5 (Room obsługuje tylko FTS4). Normalizację tekstu (małe litery, usunięcie polskich znaków, także „ł” na „l”) robimy sami w Kotlinie, w kodzie domeny, i obejmujemy testami. Wbudowany w SQLite tokenizer `unicode61` z `remove_diacritics` nie zamienia „ł” na „l”, bo w Unicode to osobna litera, a nie „l” ze znakiem diakrytycznym. Ta sama funkcja normalizuje tekst przy zapisie do indeksu i przy wyszukiwaniu.

## Rozważane warianty

- **Room KMP.** Bliższy typowemu projektowi na Androida, ale obsługuje tylko FTS4, ma krótszą historię na iOS, a zapytania są ukryte za adnotacjami.
