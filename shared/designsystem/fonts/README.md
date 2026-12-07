# Czcionki

Czcionki z makiet, w aplikacji jako zasoby Compose w `src/commonMain/composeResources/font/`. Obie na licencji SIL Open Font License 1.1 ([OFL-CormorantGaramond.txt](OFL-CormorantGaramond.txt), [OFL-DMSans.txt](OFL-DMSans.txt)); żadna nie zastrzega nazwy fontu, więc przycięta wersja zachowuje oryginalną nazwę.

| Plik | Źródło | Zmiany |
|---|---|---|
| `dm_sans_regular.ttf`, `dm_sans_medium.ttf`, `dm_sans_semibold.ttf` | [googlefonts/dm-fonts](https://github.com/googlefonts/dm-fonts) `Sans/fonts/ttf/DMSans-{Regular,Medium,SemiBold}.ttf`, commit `4412393b` | bez zmian |
| `cormorant_garamond_medium.ttf`, `cormorant_garamond_semibold.ttf`, `cormorant_garamond_semibold_italic.ttf` | [CatharsisFonts/Cormorant](https://github.com/CatharsisFonts/Cormorant) `fonts/ttf/CormorantGaramond-{Medium,SemiBold,SemiBoldItalic}.ttf`, commit `01678483` | przycięte, z ok. 0,7–1 MB do ok. 90 KB |

Cormorant jest przycięty do alfabetu łacińskiego ze znakami polskimi i zachodnioeuropejskimi, typograficznych cudzysłowów i myślników, strzałek oraz standardowych funkcji składu (ligatury, kerning), bez instrukcji hintingu, których Android i iOS nie używają:

```sh
pip install fonttools
pyftsubset CormorantGaramond-SemiBold.ttf \
  --unicodes="U+0020-007E,U+00A0-00FF,U+0100-017F,U+2010-2027,U+2030-203A,U+20AC,U+2122,U+2190-2193,U+2212" \
  --name-IDs='*' --notdef-outline --no-hinting \
  --output-file=cormorant_garamond_semibold.ttf
```

(to samo dla `Medium` i `SemiBoldItalic`). Nowy znak spoza tych zakresów (np. cyrylica) wymaga ponownego przycięcia z oryginału.
