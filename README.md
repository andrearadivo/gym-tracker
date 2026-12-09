# Gym Tracker

[![CI](https://github.com/andrearadivo/gym-tracker/actions/workflows/ci.yml/badge.svg)](https://github.com/andrearadivo/gym-tracker/actions/workflows/ci.yml)
![Java 17+](https://img.shields.io/badge/Java-17%2B-007396?logo=openjdk&logoColor=white)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

**English** · [Italiano](README.it.md)

Gym Tracker is a command-line workout tracker written in Java. You build a training session
from weight and cardio exercises, adjust loads as you progress, see the volume and tonnage of the
session, and save it to a plain-text file to load later.

I first wrote it as my final project for the *Programmazione 1* (Programming 1) exam at
university. Version 2.0.0 is a rewrite from scratch, with a layered design, automated tests and
continuous integration. The user interface and the identifiers in the code are in Italian, the
language of the course.

![Gym Tracker in a terminal: loading the example session, adding an exercise after a typing error, and the session summary](docs/demo.png)

## Features

- **Two kinds of exercise.** Weight exercises are recorded as sets × reps at a load in kg. Cardio
  exercises are recorded as minutes spent in one of five heart-rate zones.
- **Session summary.** Shows the volume of each exercise, the total volume and the total tonnage
  (the total weight lifted).
- **Load progression.** Add the standard 2.5 kg micro-load, increase or decrease the load by any
  amount, or set a new value.
- **Plain-text save files.** When you load a file you can replace the current session or merge
  the file into it. Invalid lines are skipped and listed with their line number; the rest of the
  file still loads.
- **Forgiving input.** Every answer is validated. After a mistake the program explains what went
  wrong and asks again. Decimals can be typed as `17,5` or `17.5`.
- **Protection against lost work.** The program asks for confirmation before deleting an
  exercise, before overwriting a file and before quitting with unsaved changes. The menu tells
  you when there are changes you have not saved.

## Getting started

You need JDK 17 or newer. You do not need to install Maven: the included Maven Wrapper downloads
it the first time you build.

```bash
git clone https://github.com/andrearadivo/gym-tracker.git
cd gym-tracker
./mvnw package                     # on Windows: mvnw.cmd package
java -jar target/gym-tracker.jar
```

`./mvnw package` compiles the code, runs the tests and builds `target/gym-tracker.jar`.

To try the program with some data, choose option `7` and type `examples/scheda-esempio`. The
`.txt` extension is added for you.

## Usage

| Option | Menu entry | What it does |
| :---: | --- | --- |
| 1 | Aggiungi esercizio con pesi | Adds a weight exercise: name, muscle group, sets, reps and load in kg. |
| 2 | Aggiungi esercizio cardio | Adds a cardio exercise: name, minutes and heart-rate zone. |
| 3 | Mostra la scheda | Lists the exercises in the session. |
| 4 | Elimina un esercizio | Removes an exercise after asking for confirmation. |
| 5 | Riepilogo volume e tonnellaggio | Shows the volume of each exercise and the session totals. |
| 6 | Salva la scheda su file | Saves the session to a text file. |
| 7 | Carica una scheda da file | Loads a session from a text file. |
| 8 | Modifica il carico di un esercizio | Changes the load of a weight exercise. |
| 0 | Esci | Quits, asking first if there are unsaved changes. |

Each exercise is identified by its name. A name must be unique (case is ignored) and cannot
contain `;`, which the save file uses as a separator. Options 4 and 8 ask for the name of the
exercise; press Enter on an empty line to cancel.

### How volume and tonnage are calculated

Volume is the simple training-load index defined by the original assignment:

| Exercise | Volume | Tonnage |
| --- | --- | --- |
| Weights | sets × reps | sets × reps × load (kg) |
| Cardio | minutes × zone coefficient | not applicable |

| Zone | Intensity | Share of maximum heart rate | Coefficient |
| :---: | --- | :---: | :---: |
| 1 | Active recovery (*Recupero attivo*) | 50–60% | 0.8 |
| 2 | Aerobic base (*Fondo aerobico*) | 60–70% | 1.0 |
| 3 | Tempo (*Ritmo medio*) | 70–80% | 1.2 |
| 4 | Anaerobic threshold (*Soglia anaerobica*) | 80–90% | 1.5 |
| 5 | Maximal effort (*Massimale*) | 90–100% | 2.0 |

For example, 4 sets of 8 reps at 80 kg give a volume of 32 and a tonnage of 2560 kg, and
30 minutes in zone 4 give a volume of 45.

### Save file format

A save file is UTF-8 text with one exercise per line and fields separated by `;`:

```text
# Lines that start with '#' are comments. Blank lines are ignored.
PESI;Panca piana;Petto;4;8;80.0
CARDIO;Tapis roulant;15;2
```

| Type | Fields after the type |
| --- | --- |
| `PESI` (weights) | name; muscle group; sets; reps; load in kg |
| `CARDIO` | name; minutes; zone from 1 to 5 |

When you save, `.txt` is added to the file name if it is missing, missing folders are created,
and the program asks before overwriting an existing file.

When you load, every line is checked against the same rules as keyboard input. Valid lines are
loaded and the others are reported:

```text
Esercizi caricati da "scheda-rotta.txt": 1.
Attenzione, alcune righe non sono state caricate:
 - Riga 2: Valore non valido per le serie: "tre" non è un numero intero.
 - Riga 3: Tipo di esercizio sconosciuto "YOGA" (ammessi: PESI, CARDIO).
 - Riga 4: La zona cardio deve essere compresa tra 1 e 5 (valore: 7).
```

Files saved by version 1 still load.

## Project structure

```text
src/main/java/io/github/andrearadivo/gymtracker/
├── Main.java                       entry point: starts the console interface
├── model/                          domain classes and their validation rules
│   ├── Esercizio.java              abstract base class of every exercise
│   ├── EsercizioPesi.java          weight exercise: sets, reps and load
│   ├── EsercizioCardio.java        cardio exercise: minutes and zone
│   └── ZonaCardio.java             the five heart-rate zones (enum)
├── service/
│   └── GestoreScheda.java          the session: add, remove, search, totals
├── persistence/
│   ├── GestoreFile.java            save file format: saving and loading
│   └── RisultatoCaricamento.java   outcome of a load (record)
├── ui/
│   ├── InterfacciaConsole.java     main menu, one method per option
│   ├── LettoreInput.java           validated keyboard input
│   └── InputTerminatoException.java
└── util/
    └── FormatoNumeri.java          number formatting and parsing (17,5)
```

The tests in `src/test/java` mirror the same packages. `examples/` holds a sample session, `docs/`
the architecture notes and the original diagrams, and `.github/workflows/` the CI pipeline.

## Design highlights

[docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) has the diagrams and the reasons behind each choice.
In short:

- **Layers with one-way dependencies.** Each package depends only on the packages below it:
  `ui` → `persistence` → `service` → `model` → `util`. Only `ui` reads input or prints. The
  other layers report results through return values and exceptions, so each one can be tested
  on its own.
- **An object-oriented model.** `Esercizio` is abstract. `EsercizioPesi` and `EsercizioCardio`
  override `calcolaVolume()` and `toString()`, so the session computes its totals and prints its
  list without knowing the concrete types. `aggiungiCarico()` is overloaded: with no argument it
  adds the standard micro-load, with an argument it adds a chosen amount.
- **Valid by construction.** Constructors and setters reject invalid values with an
  `IllegalArgumentException` whose message is written for the user. Keyboard input and file
  loading go through the same rules, so an invalid exercise cannot exist.
- **One input loop instead of fifteen.** `LettoreInput.leggiValore(prompt, converter)` asks again
  until the converter accepts the answer. It replaces the 15 `do/while` loops and 12 `try/catch`
  blocks of the original `main`.
- **The course's array, encapsulated.** The session still stores its exercises in a fixed-size
  array managed by hand (shift on removal, linear search), as the course required. The array
  never leaves `GestoreScheda`: other classes get an unmodifiable `List` copy.
- **Modern Java 17.** Records, enums with behavior, switch expressions, pattern matching for
  `instanceof`, text blocks, `Optional`, try-with-resources and explicit UTF-8 file encoding.

## Testing

```bash
./mvnw verify
```

- 166 JUnit tests: unit tests for every class, plus end-to-end tests that drive the whole menu
  with scripted input and check the output.
- JaCoCo writes a coverage report to `target/site/jacoco/index.html`. Coverage is about 95% of
  lines and 93% of branches.
- Regression tests cover the bugs found in version 1, such as the endless loop at the end of
  input.
- GitHub Actions builds and tests the project on Java 17, 21 and 25 on every push and pull
  request.

## From the exam version to v2

I wrote version 1 on my own for the exam. Version 2 was refactored with the help of an AI
assistant, and I reviewed and studied every change.

| | v1, exam submission | v2, this version |
| --- | --- | --- |
| Structure | 6 classes in the default package | `Main` plus 11 types in 5 packages |
| `main` method | 317 lines: the whole program | 5 lines: starts the interface |
| Longest method | 317 lines | 25 lines |
| Input validation | 15 `do/while` loops and 12 `try/catch` blocks | one generic method |
| Error reporting | printed to `System.err` from the logic classes | exceptions, shown only by the interface |
| Tests | none | 166 JUnit tests |
| Build | `javac` by hand | Maven Wrapper, CI on Java 17, 21 and 25 |

The rewrite also fixed the bugs of version 1, including these:

- The program looped forever, printing the menu, when the input ended (for example after Ctrl+D).
- Volumes were printed as `37.199999999999996` instead of `37,2`.
- A `;` in an exercise name corrupted the save file, and the exercise was lost on reload.
- A file name that already ended in `.txt` was saved as `.txt.txt`.
- Values read from a file were never validated, so a file could load negative sets.

[CHANGELOG.md](CHANGELOG.md) lists every change. The original class and flow diagrams are in
[docs/v1](docs/v1).

## Ideas for future versions

- An English user interface, with the messages moved to resource bundles.
- A history of sessions with dates, to follow progress over time.
- Export of the session summary to CSV.

## License

Released under the [MIT License](LICENSE).

## Author

**Andrea Radivo** · [github.com/andrearadivo](https://github.com/andrearadivo)
