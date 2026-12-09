# Architecture

This document explains how Gym Tracker is organized and why. To build and use the program, see
the [README](../README.md).

Gym Tracker is a single-module Maven project with no runtime dependencies; JUnit is used only by
the tests. Identifiers, messages and Javadoc are in Italian, the language of the course the
project was written for, so the code uses the same words as the domain: *scheda* (training
session), *esercizio* (exercise), *serie* (sets), *ripetizioni* (reps), *carico* (load).

## Layers

The code is divided into five packages. Each package depends only on the packages below it, and
there are no cycles.

```mermaid
flowchart TD
    Main["Main"]
    ui["ui<br/>InterfacciaConsole, LettoreInput"]
    persistence["persistence<br/>GestoreFile, RisultatoCaricamento"]
    service["service<br/>GestoreScheda"]
    model["model<br/>Esercizio, EsercizioPesi,<br/>EsercizioCardio, ZonaCardio"]
    util["util<br/>FormatoNumeri"]

    Main --> ui
    ui --> persistence
    ui --> service
    ui --> model
    ui --> util
    persistence --> service
    persistence --> model
    persistence --> util
    service --> model
    model --> util
```

| Package | Responsibility | Prints? |
| --- | --- | :---: |
| `ui` | Shows the menu, reads and validates input, prints results and errors. | Yes, the only one |
| `persistence` | Converts a session to and from the save file format. | No |
| `service` | Holds the exercises of the session: adds, removes, searches and totals them. | No |
| `model` | Defines the exercises: which values are valid and how the volume is computed. | No |
| `util` | Formats numbers for display and parses decimal input. | No |

## Classes

```mermaid
classDiagram
    direction TB

    class InterfacciaConsole {
        -LettoreInput input
        -GestoreScheda scheda
        -boolean modificheNonSalvate
        +avvia()
        -eseguiOpzione(int scelta)
    }
    class LettoreInput {
        +leggiValore(String messaggio, Function~String,T~ convertitore) T
        +leggiIntero(String messaggio, int minimo, int massimo) int
        +leggiDecimale(String messaggio, double minimo) double
        +leggiConferma(String domanda) boolean
    }
    class GestoreFile {
        <<utility>>
        +risolviPercorso(String nomeFile)$ Path
        +salvaSuFile(Path file, GestoreScheda scheda)$
        +caricaDaFile(Path file, GestoreScheda scheda)$ RisultatoCaricamento
    }
    class RisultatoCaricamento {
        <<record>>
        +int eserciziCaricati
        +List~String~ avvisi
    }
    class GestoreScheda {
        -Esercizio[] esercizi
        -int contatore
        +aggiungiEsercizio(Esercizio esercizio)
        +eliminaEsercizio(String nome) boolean
        +cercaEsercizio(String nome) Optional~Esercizio~
        +calcolaVolumeTotale() double
        +calcolaTonnellaggioTotale() double
        +getEsercizi() List~Esercizio~
    }
    class Esercizio {
        <<abstract>>
        -String nome
        -String gruppoMuscolare
        +getNome() String
        +calcolaVolume() double*
        +toString() String
    }
    class EsercizioPesi {
        +double MICRO_CARICO_KG$
        -int serie
        -int ripetizioni
        -double carico
        +aggiungiCarico()
        +aggiungiCarico(double kgExtra)
        +calcolaVolume() double
        +calcolaTonnellaggio() double
    }
    class EsercizioCardio {
        -int minuti
        -ZonaCardio zonaCardio
        +calcolaVolume() double
    }
    class ZonaCardio {
        <<enumeration>>
        ZONA_1
        ZONA_2
        ZONA_3
        ZONA_4
        ZONA_5
        +daNumero(int numero)$ ZonaCardio
        +getCoefficiente() double
    }

    InterfacciaConsole --> LettoreInput
    InterfacciaConsole --> GestoreScheda
    InterfacciaConsole ..> GestoreFile : saves and loads with
    GestoreFile ..> GestoreScheda : reads and fills
    GestoreFile ..> RisultatoCaricamento : returns
    GestoreScheda o-- "0..*" Esercizio
    Esercizio <|-- EsercizioPesi
    Esercizio <|-- EsercizioCardio
    EsercizioCardio --> ZonaCardio
```

The diagram shows only the most important members. `GestoreScheda` never asks which kind of
exercise it holds to compute the volume: it calls `calcolaVolume()`, and each subclass answers in
its own way. Its only type check is in `calcolaTonnellaggioTotale()`, because tonnage exists only
for weight exercises.

## The console interface

`InterfacciaConsole.avvia()` runs the main loop: it prints the menu, reads a choice between 0 and
8 and passes it to `eseguiOpzione`, which calls the method that handles that option:

```java
switch (scelta) {
    case 1 -> aggiungiEsercizioPesi();
    case 2 -> aggiungiEsercizioCardio();
    case 3 -> mostraScheda();
    case 4 -> eliminaEsercizio();
    case 5 -> mostraRiepilogo();
    case 6 -> salvaScheda();
    case 7 -> caricaScheda();
    case 8 -> modificaCarico();
    case 0 -> esci();
    default -> throw new IllegalStateException("Opzione non prevista: " + scelta);
}
```

Each option method reads its input through `LettoreInput`, calls the service or persistence
layer, and prints the result. The interface also tracks unsaved changes, so it can show them in
the menu and ask for confirmation before quitting.

## Loading a file

Loading shows how the layers work together. When the user chooses to replace the current
session, the file is first loaded into a temporary session, and the real session changes only if
at least one exercise was valid:

```mermaid
sequenceDiagram
    actor U as User
    participant UI as InterfacciaConsole
    participant GF as GestoreFile
    participant T as GestoreScheda (temporary)
    participant S as GestoreScheda (session)

    U->>UI: option 7 and a file name
    UI->>GF: risolviPercorso(name)
    GF-->>UI: path, with ".txt" added if missing
    opt the session is not empty
        UI->>U: replace, merge or cancel?
        U->>UI: replace
    end
    UI->>T: new GestoreScheda(capacity)
    UI->>GF: caricaDaFile(path, temporary session)
    loop each line that is not blank or a comment
        GF->>GF: deserializza(line)
        GF->>T: aggiungiEsercizio(exercise)
    end
    Note over GF: an invalid line becomes a warning<br/>with its line number, and loading goes on
    GF-->>UI: RisultatoCaricamento(loaded, warnings)
    alt at least one exercise was loaded
        UI->>S: svuota(), then aggiungiEsercizio(...) for each exercise
        UI->>U: number of exercises loaded, and the warnings
    else no valid exercise
        UI->>U: the session is unchanged, and the warnings
    end
```

In merge mode the file is loaded straight into the session. Nothing needs undoing: the file is
read completely before any exercise is added, and only valid exercises are added.

## Design decisions

### Only the interface talks to the user

In version 1, `GestoreScheda` and `GestoreFile` printed their own errors on `System.err`. Those
messages could appear out of order with the menu, and the classes could not be used or tested
without a console. Now the lower layers report outcomes with return values and exceptions:

| Exception | Thrown when | Handled by |
| --- | --- | --- |
| `IllegalArgumentException` | A value is invalid: an empty name, negative sets, a duplicate name, a malformed line in a file. The message is written for the user. | `LettoreInput` prints it and asks again. `GestoreFile` turns it into a warning for that line. |
| `IllegalStateException` | An exercise is added to a full session. | The interface checks for a full session before asking for data, and `GestoreFile` stops loading with a warning. |
| `IOException` | A file cannot be read or written. | The interface explains the error and returns to the menu. |
| `InputTerminatoException` | The input ends, for example after Ctrl+D. | `avvia()` ends the program and warns about unsaved changes. |

### Validation lives in the model

Constructors and setters of the exercises validate every value, so an invalid exercise cannot
exist. The same rules protect keyboard input and file loading. The constructors call the static
validation methods directly instead of the setters, because calling an overridable method from a
constructor is unsafe: a subclass could override it and run before it is fully initialized.

### One input loop

The original `main` repeated the same pattern for every question: a `do/while` loop, a
`try/catch` around the parsing, and an error message. `LettoreInput` reduces this to one generic
method:

```java
public <T> T leggiValore(String messaggio, Function<String, T> convertitore) {
    while (true) {
        String riga = leggiRiga(messaggio);
        try {
            return convertitore.apply(riga);
        } catch (IllegalArgumentException e) {
            out.println("ERRORE: " + e.getMessage());
        }
    }
}
```

The converter decides what a valid answer is: any function that throws
`IllegalArgumentException` for an invalid answer will do. It can be a validation method of the
model, such as `Esercizio.validaTesto` for the muscle group, or `GestoreFile::risolviPercorso`
for a file name. `leggiTesto`, `leggiIntero`, `leggiDecimale` and `leggiConferma` are built on the
same method.

`leggiRiga` throws `InputTerminatoException` when the input ends. Version 1 caught the
`NoSuchElementException` with a generic `catch (Exception e)` and showed the menu again, forever.

### The fixed-size array

The course required managing the exercises in an array by hand, so `GestoreScheda` keeps a
fixed-size array (100 exercises by default), inserts at the end, shifts the following elements
left on removal and searches linearly. The array is private and never escapes:
`getEsercizi()` returns an unmodifiable copy as a `List`. Outside the course an `ArrayList`
would be the natural choice, and only `GestoreScheda` would change.

### The save file format

The format is plain text, one exercise per line, so it can be read and edited by hand:

- `;` separates the fields. The model rejects names that contain it, so a name can never break
  the file.
- Numbers are written with a point (`80.0`), whatever the locale. When reading, both a point and
  a comma are accepted.
- Lines that start with `#` are comments, and saved files begin with a header that explains the
  format.
- Files are written in UTF-8. When reading, bytes that are not valid UTF-8 are replaced instead
  of aborting the load, and a byte order mark is ignored.
- The whole file is read before any exercise is added, so a read error leaves the session as it
  was.
- Every line is validated on its own: invalid lines become warnings with their line number, and
  the valid lines still load.
- Files saved by version 1, whose lines end with an extra `;`, still load.

### Numbers without rounding noise

`31 × 1.2` is `37.199999999999996` in binary floating point, and version 1 printed it as is.
`FormatoNumeri.formatta` rounds to two decimals with `BigDecimal`, drops trailing zeros and uses
the decimal comma that Italian users expect, so the volume is shown as `37,2`.

### Testability

`InterfacciaConsole` receives its `Scanner` and `PrintStream` in the constructor. The end-to-end
tests pass a `Scanner` built on a string of scripted answers and inspect everything the program
printed, without a real console.

These tests write to `OutputLimitato`, a buffer that fails after 1 MB of output. If a change
brought back an endless loop like the one in version 1, the test would fail within seconds
instead of filling memory and hanging the build.

## Extending the program

To add a new kind of exercise, for example stretching:

1. Create a subclass of `Esercizio` in `model` that validates its fields and implements
   `calcolaVolume()` and `toString()`.
2. Give it a type name in `GestoreFile` and handle it in `serializza` and `deserializza`.
3. Add a menu option to `InterfacciaConsole`, with a method that reads its fields.

The session, the list and the summary need no changes, because they work with `Esercizio`.

## Version 1

The exam version is kept in the Git history, and its diagrams are in [`docs/v1`](v1): the
[class diagram](v1/uml-class-diagram.png) and the [flow diagram](v1/flow-diagram.png) of its
`main` loop. The [README](../README.md#from-the-exam-version-to-v2) compares the two versions,
and the [changelog](../CHANGELOG.md) lists every change.
