---
status: accepted
---

# Najpierw telefon, chmura jako kopia (offline-first)

Telefon zawsze ma pełne dane i działa bez internetu, bo na sali często nie ma zasięgu. Serwer jest źródłem Katalogu i, od wersji 2, kopią danych użytkowniczki synchronizowaną między jej urządzeniami. Aplikacja nigdy nie czeka na serwer, żeby pokazać ekran.

W telefonie są od pierwszego dnia dwie osobne bazy: **katalog** (tylko do odczytu, aktualizowany przez pobieranie zmian od Rewizji katalogu) i **dane użytkowniczki** (statusy, listy, własne elementy, konspekty). Synchronizacja konta obejmie wyłącznie drugą bazę. W MVP rekordy nie mają pola `ownerId`: przy pierwszym logowaniu wszystkie lokalne rekordy stają się własnością tego konta.

Konflikty rozstrzyga ta sama reguła, której używa import JSON: dla każdego rekordu wygrywa nowszy `updatedAt`, a usunięcie (`deletedAt`) jest zmianą jak każda inna.

## Rozważane warianty

- **Najpierw chmura** (dane tylko na serwerze, telefon je wyświetla). Prostszy model danych bez konfliktów, ale aplikacja nie działa bez zasięgu, a darmowa baza Neon usypia się po 5 minutach, więc każde pierwsze otwarcie po przerwie czekałoby na serwer.

## Konsekwencje

- Reguła „wygrywa nowsza zmiana” działa na poziomie całego rekordu: jednoczesne edycje dwóch pól jednego konspektu na dwóch urządzeniach zachowają tylko nowszą wersję. Na MVP i wersję 2 to wystarczy. Scalanie pola po polu to ewentualna późniejsza decyzja.
- Zegary telefonów mogą się różnić, więc `updatedAt` może być nieprecyzyjny. W wersji 2 trzeba zdecydować, czy serwer nadaje własny znacznik przy synchronizacji.

## Uzupełnienie (7.12.2026): zmiany schematu baz

`catalog.db` jest tylko kopią wbudowanego katalogu i serwera, więc nie ma migracji: gdy wersja schematu (`CATALOG_SCHEMA_VERSION`) rośnie, aplikacja usuwa wszystkie tabele, tworzy bazę od nowa i wczytuje wbudowany katalog (w kawałku 2 dociągnie też zmiany z serwera). Test-strażnik porównuje schemat z zapisanym wzorcem, więc zmiana plików `.sq` bez podniesienia wersji nie przejdzie CI. `user.db` dostanie prawdziwe migracje SQLDelight (pliki `.sqm` sprawdzane w CI), bo danych użytkowniczki nie wolno stracić.

## Uzupełnienie (9.12.2026): klucze rekordów użytkowniczki

Rekordy, których może być wiele (konspekty, listy, własne elementy), mają UUID nadawany w telefonie. Rekordy, które są zawsze „jeden na element” (Status nauki, notatka do elementu), mają klucz naturalny: `element_id`. Z losowym UUID dwa telefony tej samej osoby utworzyłyby dwa rekordy statusu tego samego elementu, a synchronizacja musiałaby wybierać między nimi; z kluczem `element_id` to ten sam rekord i rozstrzyga go zwykła reguła „wygrywa nowszy `updatedAt`”.

Status i notatka są w osobnych tabelach, bo reguła działa na całym rekordzie: zmiana statusu na jednym telefonie i notatki na drugim nie może zgubić żadnej z nich. Szczegóły: [specyfikacja kawałka 3](../specs/03-status-nauki.md).
