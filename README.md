# Pokerowy Analityk – poligon doświadczalny Texas Hold'em

Serious game do nauki matematyki pokerowej: szacowania equity, liczenia pot odds
i podejmowania decyzji według wartości oczekiwanej (EV) w warunkach niepełnej informacji.

Projekt na przedmiot *Języki programowania wysokiego poziomu*.
Autor: Michał Dunowski, s203152, EiT 2A.

![Stół](docs/stol.png)

![Ocena decyzji](docs/ocena.png)

## Przebieg gry

1. **Menu** – start treningu, wybór poziomu trudności, postępy, instrukcja.
2. **Scenariusz** – losowe rozdanie: Twoje karty, karty wspólne (preflop/flop/turn/river),
   pula i zakład przeciwnika ze statystykami HUD (VPIP, PFR, 3-BET, AF, WTSD).
3. **Analiza** – w limicie czasu oceniasz swoje equity względem zakresu przeciwnika i pot odds.
4. **Decyzja** – CALL, FOLD albo RAISE (2x / 2.5x / 3x / 4x lub własna kwota).
5. **Ocena** – gra liczy EV każdej opcji, ocenia Twój ruch (optymalny / dopuszczalny / błąd),
   pokazuje pasek „Twoje equity vs potrzebne equity” i krótkie wyjaśnienie
   (pełna analiza pod przyciskiem *Szczegóły*), a następnie zapisuje wynik.
6. **Dalej** – kolejne rozdanie albo podsumowanie sesji.

### Poziomy trudności

| Poziom | Czas | Podpowiedzi na stole | Mnożnik punktów |
|--------|------|----------------------|-----------------|
| Łatwy  | 30 s | equity, pot odds, typ gracza | ×1 |
| Średni | 20 s | pot odds | ×1.5 |
| Trudny | 12 s | brak | ×2 |

Szybsza poprawna decyzja daje więcej punktów (premia do +50). W podsumowaniu sesji widać,
czy średni czas poprawnych decyzji spada – to miara postępu.

## Model matematyczny

* **Zakres przeciwnika** (`ModelZakresu`): preflop – top PFR% rąk według rankingu Chena;
  postflop – ręce z top VPIP%, ważone prawdopodobieństwem betu zależnym od siły ręki na stole
  (percentyl Hand Strength + premia za projekty) i agresji (AF) – im wyższy AF, tym więcej blefów.
* **Equity** (`KalkulatorEquity`): Monte Carlo – losowanie ręki przeciwnika z ważonego zakresu
  i brakujących kart wspólnych.
* **EV** (`AnalizatorEV`):
  * `EV(fold) = 0`
  * `EV(call) = equity × (pula + 2·bet) − bet`
  * `EV(raise) = P(fold) × (pula + bet) + (1 − P(fold)) × (equity_vs_call × (pula + 2·raise) − raise)`
* Uproszczenie: liczymy EV tylko bieżącej decyzji (bez zakładów na kolejnych ulicach),
  na przebicie przeciwnik tylko pasuje lub sprawdza.

## Struktura projektu

```
src/pokeranalityk/
├── Main.java                 punkt wejścia
├── model/                    karty, ulice, poziomy, przeciwnicy i ich typy, decyzje
├── logika/                   ocena układów, zakresy, equity, EV, generator scenariuszy,
│                             ocena decyzji i wskazówki, statystyki sesji
├── dzwiek/                   muzyka i efekty dźwiękowe
├── zapis/                    zapis postępów (properties)
└── gui/                      Swing: menu, stół, panele boczne, pasek dolny, okna dialogowe
```

## Wymagania i uruchomienie

* Java SE 6 lub nowsza (kod napisany w składni i API Javy 6, bez lambd, `<>`, try-with-resources).
* Okno o stałym obszarze 1024 × 768, obsługa myszą.
* Postępy zapisywane są w `~/.pokerowy-analityk/postep.properties`.
* Dźwięk: pliki WAV w folderze `muzyka/` (w folderze projektu albo obok JAR-a):
  `menu.wav` (menu), `ingame.wav` (rozgrywka), `right.wav` / `wrong.wav` (efekty po ocenie).
  Pliki są ignorowane przez git. Bez nich gra działa normalnie, tylko po cichu.

### Ant (zalecane)

```bash
ant            # buduje dist/PokerowyAnalityk.jar (bajtkod Javy 1.6)
ant run        # buduje i uruchamia grę
java -jar dist/PokerowyAnalityk.jar
```

Kompilacja pod 1.6 wymaga JDK 6–11. Na JDK 12+ (np. 17, 21) zbuduj z wyższym poziomem:

```bash
ant -Djava.level=1.8
```

### Bez Anta

```bash
mkdir -p build/classes
javac -encoding UTF-8 -d build/classes $(find src -name "*.java")
java -cp build/classes pokeranalityk.Main
```

### IntelliJ IDEA / Eclipse

Otwórz folder projektu, oznacz katalog `src` jako *Sources Root* i uruchom klasę
`pokeranalityk.Main`. Ustaw kodowanie plików na UTF-8.
