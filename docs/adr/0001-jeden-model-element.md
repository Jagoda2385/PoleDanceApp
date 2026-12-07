---
status: accepted
---

# Jeden model Element z Rodzajem i Rurką jako osobnymi cechami

Figury, tricki, przejścia, combo i ćwiczenia są jednym pojęciem, **Elementem** (zob. [GLOSSARY.md](../../GLOSSARY.md)). Różnią się **Rodzajem** (Figura, Trick, Przejście, Combo, Ćwiczenie). **Rurka** (static, spin albo obie) to osobna, niezależna cecha. Statusy nauki, listy, konspekty, wyszukiwanie i własne elementy odwołują się więc do jednego identyfikatora elementu, a nie do pięciu różnych tabel. Ten sam identyfikator przejdzie bez zmian do eksportu JSON i do synchronizacji w wersji 2. Ćwiczenie też jest Elementem, chociaż nie ma go w katalogu i nie ma Statusu nauki: dzięki temu konspekt ma jeden rodzaj pozycji, a nie osobny przypadek „pozycja albo ćwiczenie”.

## Rozważane warianty

- **Osobna tabela dla każdego rodzaju.** Pola każdego rodzaju są precyzyjne, ale każda funkcja przekrojowa (status, lista, pozycja konspektu, wyszukiwanie FTS) musiałaby obsługiwać pięć typów odwołań albo odwołanie polimorficzne bez klucza obcego.
- **Rurka jako część rodzaju** (np. „combo na static” i „combo na spinie” jako osobne byty). Odrzucone, bo to ten sam element wykonywany na innej rurce, a filtr static/spin działa w poprzek wszystkich rodzajów.

## Konsekwencje

- Pola, które mają tylko niektóre rodzaje, są opcjonalne: kroki combo, „z” i „do” przejścia, trzy stałe punkty Instrukcji tricku. Reguły typu „Ćwiczenie nie ma Rurki ani Poziomu” i „Przejście w combo pasuje do sąsiednich kroków” muszą być sprawdzane w kodzie domeny, a nie przez schemat bazy.
- Rurka combo jest deklarowana przez autorkę i nie jest wyliczana z kroków.
- Usunięcie elementu jest miękkie (`deletedAt`): stare konspekty dalej go pokazują, a listy i wyszukiwanie pomijają.
