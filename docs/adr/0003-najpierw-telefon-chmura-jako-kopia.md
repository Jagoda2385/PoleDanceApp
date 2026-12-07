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
