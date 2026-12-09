# Changelog

All notable changes to this project are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and this project
adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [2.0.0] - 2026-12-09

A rewrite of the exam version from scratch. The menu options keep their numbers, and save files
written by version 1 still load.

### Added

- Maven build with the Maven Wrapper. `./mvnw package` produces the executable
  `target/gym-tracker.jar`.
- 166 JUnit tests, including end-to-end tests of the console menu, and a JaCoCo coverage report.
- A GitHub Actions workflow that builds and tests the project on Java 17, 21 and 25.
- A fuller session summary: the volume of each exercise and the total tonnage. Version 1
  computed the tonnage of each exercise but never displayed it.
- A choice between replacing the current session and merging the loaded file into it.
- Two more ways to change a load: by any amount, up or down, or by setting a new value.
- Confirmation before deleting an exercise, overwriting a file or quitting with unsaved changes.
- A status line in the menu with the number of exercises and a notice of unsaved changes.
- The line number and the reason for every line of a file that cannot be loaded.
- Comment lines (`#`) in save files, and a commented header that explains the format.
- Decimal input with either a comma or a point (`17,5` or `17.5`).
- An empty answer cancels the choice of an exercise to delete or modify.
- An example session in `examples/scheda-esempio.txt`.
- README in English and Italian, architecture notes, this changelog, `.editorconfig` and
  `.gitattributes`.

### Changed

- The code is organized in the `model`, `service`, `persistence`, `ui` and `util` packages.
  `main` only starts the console interface, and each menu option has its own method.
- One generic input method replaces the 15 `do/while` loops and 12 `try/catch` blocks of `main`.
- The cardio zones are the `ZonaCardio` enum instead of a `switch` on numbers.
- Exercises validate their values. Names and muscle groups cannot be empty or contain `;`; sets,
  reps and minutes must be positive; loads cannot be negative.
- Exercise names are unique regardless of case, and searches ignore case and surrounding spaces.
- The session and file classes report errors with exceptions. Only the console interface prints,
  and all output goes to standard output.
- Save files are always read and written in UTF-8, whatever the platform default. A byte order
  mark at the start of a file is ignored.
- `.txt` is added to a file name only when it is missing, and missing folders are created on
  save.
- Numbers are shown in the Italian format with at most two decimals, for example `17,5` and `80`.
- Loading a file in replace mode leaves the session unchanged if the file has no valid exercise.

### Removed

- `Esercizio.setNome`. The name identifies an exercise in the session, so it no longer changes
  after creation. Version 1 never called this method.

### Fixed

- The program looped forever, printing the menu, when the input ended.
- Rounding noise in the output, for example a volume of `37.199999999999996` instead of `37,2`.
- A `;` in a name corrupted the save file, and the exercise was lost on reload.
- Empty names, and names that differ only in case, were accepted.
- An invalid load change returned to the menu instead of asking again.
- A file name that already ended in `.txt` was saved as `.txt.txt`.
- Values read from a file were not validated, so a file could load negative sets or loads.
- Lines with an unknown exercise type were skipped without any warning.
- A file could stay open if an I/O error occurred while it was being read.
- Error messages on standard error could appear out of order with the menu on standard output.
- The volume of an exercise with very large sets and reps overflowed `int`.

## [1.0.0] - 2026-11-09

The version submitted for the *Programmazione 1* exam: a console menu to add weight and cardio
exercises, list and delete them, compute the total volume of the session, change loads, and save
the session to a text file and load it back.
