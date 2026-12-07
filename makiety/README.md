# Makiety aplikacji pole dance

Stan na 7 grudnia 2026 (wersja płótna `1796640621-c918`).

- Płótno z makietami (na żywo, edytowalne): https://claude.ai/artifact/HssmREedSU2hqtqJy3BtZm
- Notatka z decyzjami: https://claude.ai/artifact/C3AfyQjAo9VhdXt2miwf4f (aktualna wersja w repozytorium: `../docs/notatka-z-decyzjami.md`; starsza kopia w PDF: `../Notatka z decyzjami.pdf`)

## Jak kontynuować pracę

**Sposób 1, najprostszy: płótno w Claude.** Otwórz nową rozmowę z Claude, wklej link do płótna i napisz, co zmienić. Claude odczyta aktualne ekrany i zapisze zmiany jako nową wersję tego samego płótna. Historia wersji zostaje zachowana.

**Sposób 2: z tych plików.** Folder `project/` to źródło płótna: każdy ekran to jeden plik `*.dc.html`, a `canvas.json` zapisuje, gdzie leżą ekrany, ich rozmiary i podpisy sekcji. Gdy płótno zniknie albo zechcesz zacząć od tej wersji, dołącz folder `project/` w rozmowie z Claude i poproś o opublikowanie go jako płótna Claude Design (do tego samego linku albo jako nowe płótno).

Pliki `*.dc.html` działają tylko w płótnie Claude Design. Otwarte bezpośrednio w przeglądarce pokażą surowy szablon (np. `{{rows}}`) zamiast gotowego ekranu.

Po każdej większej zmianie warto podmienić pliki w tym folderze na nową wersję, żeby kopia była aktualna.

## Ekrany

| Plik | Ekran |
| --- | --- |
| `Start.dc.html` | Ekran powitalny |
| `Pierwsze.dc.html` | Ekran główny przy pierwszym uruchomieniu (z podpowiedziami) |
| `Main.dc.html` | Katalog: figury, tricki, combo i przejścia z filtrem rodzaju |
| `Szukaj.dc.html` | Wyniki wyszukiwania, pogrupowane według rodzaju |
| `Figura.dc.html` | Karta figury |
| `Trick.dc.html` | Karta tricku |
| `Przejscie.dc.html` | Karta przejścia |
| `ComboKarta.dc.html` | Karta combo |
| `Grupy.dc.html` | Konspekty: lista grup |
| `Grupa.dc.html` | Grupa i jej konspekty |
| `Konspekt.dc.html` | Konspekt zajęć |
| `Dodaj.dc.html` | Dodawanie do konspektu: z katalogu albo własny element |
| `Listy.dc.html` | Moje: statusy, listy, własne elementy |
| `Lista.dc.html` | Pojedyncza lista |
| `NowaFigura.dc.html` | Nowy własny element (figura, trick, przejście, combo) |
| `Profil.dc.html` | Profil i ustawienia |

## Styl (do przeniesienia do Compose)

| Element | Wartość |
| --- | --- |
| Tło | `#F6E7E9` z różowymi gradientami (`#E9B7C0`, `#F1D2D7`) |
| Tekst główny | `#2E1F23` |
| Tekst pomocniczy | `#6E5459` |
| Akcent (aktywna zakładka, ostrzeżenia) | `#9A4652` |
| Ciemne przyciski i dolne menu | `#1F1719` |
| Karty „szklane” | biel 45–60% krycia, ramka biel 75–90%, rozmycie tła |
| Nagłówki | Cormorant Garamond 500–600 |
| Tekst | DM Sans 400–600 |
| Ekran | 390 × 844, marginesy 22 |
| Pola dotyku | minimum 44 × 44 |
| Zaokrąglenia | karty 20–24, przyciski w kształcie pigułki |
| Motyw | pionowa, świecąca smuga światła jako rurka |
