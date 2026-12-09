# Gym Tracker

[![CI](https://github.com/andrearadivo/gym-tracker/actions/workflows/ci.yml/badge.svg)](https://github.com/andrearadivo/gym-tracker/actions/workflows/ci.yml)
![Java 17+](https://img.shields.io/badge/Java-17%2B-007396?logo=openjdk&logoColor=white)
[![Licenza: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

[English](README.md) · **Italiano**

Gym Tracker è un'applicazione Java a riga di comando per tenere traccia degli allenamenti. Si
compone una sessione con esercizi con i pesi ed esercizi cardio, si aggiornano i carichi man mano
che si progredisce, si consultano il volume e il tonnellaggio della sessione e la si salva in un
file di testo da ricaricare in seguito.

L'ho scritta come progetto finale per l'esame di *Programmazione 1* all'università. La versione
2.0.0 è una riscrittura da zero, con un'architettura a livelli, test automatici e integrazione
continua. L'interfaccia e gli identificatori del codice sono in italiano, la lingua del corso.

![Gym Tracker in un terminale: caricamento della scheda di esempio, aggiunta di un esercizio dopo un errore di battitura e riepilogo della sessione](docs/demo.png)

## Funzionalità

- **Due tipi di esercizio.** Gli esercizi con i pesi si registrano come serie × ripetizioni con
  un carico in kg, quelli cardio come minuti trascorsi in una delle cinque zone di frequenza
  cardiaca.
- **Riepilogo della sessione.** Mostra il volume di ogni esercizio, il volume totale e il
  tonnellaggio totale (il peso sollevato in tutto).
- **Progressione dei carichi.** Si può aggiungere il micro-carico standard di 2,5 kg, aumentare o
  diminuire il carico di una quantità qualsiasi oppure impostarne uno nuovo.
- **Salvataggio in file di testo.** Quando si carica un file si può sostituire la sessione
  attuale oppure unire il file a essa. Le righe non valide vengono saltate ed elencate con il loro
  numero; il resto del file viene caricato comunque.
- **Input tollerante.** Ogni risposta viene validata. Dopo un errore il programma spiega cosa non
  va e ripete la domanda. I decimali si possono scrivere come `17,5` o `17.5`.
- **Niente lavoro perso per sbaglio.** Il programma chiede conferma prima di eliminare un
  esercizio, prima di sovrascrivere un file e prima di uscire con modifiche non salvate. Il menu
  segnala quando ci sono modifiche non ancora salvate.

## Come iniziare

Serve il JDK 17 o successivo. Non occorre installare Maven: il Maven Wrapper incluso lo scarica
alla prima compilazione.

```bash
git clone https://github.com/andrearadivo/gym-tracker.git
cd gym-tracker
./mvnw package                     # su Windows: mvnw.cmd package
java -jar target/gym-tracker.jar
```

`./mvnw package` compila il codice, esegue i test e crea `target/gym-tracker.jar`.

Per provare subito il programma con dei dati, scegli l'opzione `7` e scrivi
`examples/scheda-esempio`. L'estensione `.txt` viene aggiunta in automatico.

## Utilizzo

| Opzione | Voce del menu | Cosa fa |
| :---: | --- | --- |
| 1 | Aggiungi esercizio con pesi | Aggiunge un esercizio con i pesi: nome, gruppo muscolare, serie, ripetizioni e carico in kg. |
| 2 | Aggiungi esercizio cardio | Aggiunge un esercizio cardio: nome, minuti e zona di frequenza cardiaca. |
| 3 | Mostra la scheda | Elenca gli esercizi della sessione. |
| 4 | Elimina un esercizio | Elimina un esercizio dopo averne chiesto conferma. |
| 5 | Riepilogo volume e tonnellaggio | Mostra il volume di ogni esercizio e i totali della sessione. |
| 6 | Salva la scheda su file | Salva la sessione in un file di testo. |
| 7 | Carica una scheda da file | Carica una sessione da un file di testo. |
| 8 | Modifica il carico di un esercizio | Modifica il carico di un esercizio con i pesi. |
| 0 | Esci | Chiude il programma, chiedendo prima conferma se ci sono modifiche non salvate. |

Ogni esercizio è identificato dal suo nome. Il nome deve essere unico (senza distinguere
maiuscole e minuscole) e non può contenere `;`, che il file di salvataggio usa come separatore.
Le opzioni 4 e 8 chiedono il nome dell'esercizio; premendo invio su una riga vuota si annulla.

### Come si calcolano volume e tonnellaggio

Il volume è il semplice indice di carico allenante definito dalla traccia originale:

| Esercizio | Volume | Tonnellaggio |
| --- | --- | --- |
| Pesi | serie × ripetizioni | serie × ripetizioni × carico (kg) |
| Cardio | minuti × coefficiente della zona | non previsto |

| Zona | Intensità | Frequenza cardiaca (% della massima) | Coefficiente |
| :---: | --- | :---: | :---: |
| 1 | Recupero attivo | 50–60% | 0,8 |
| 2 | Fondo aerobico | 60–70% | 1,0 |
| 3 | Ritmo medio | 70–80% | 1,2 |
| 4 | Soglia anaerobica | 80–90% | 1,5 |
| 5 | Massimale | 90–100% | 2,0 |

Ad esempio, 4 serie da 8 ripetizioni con 80 kg danno un volume di 32 e un tonnellaggio di
2560 kg, mentre 30 minuti in zona 4 danno un volume di 45.

### Formato del file di salvataggio

Un file di salvataggio è un file di testo UTF-8 con un esercizio per riga e i campi separati
da `;`:

```text
# Le righe che iniziano con '#' sono commenti. Le righe vuote vengono ignorate.
PESI;Panca piana;Petto;4;8;80.0
CARDIO;Tapis roulant;15;2
```

| Tipo | Campi dopo il tipo |
| --- | --- |
| `PESI` | nome; gruppo muscolare; serie; ripetizioni; carico in kg |
| `CARDIO` | nome; minuti; zona da 1 a 5 |

Al salvataggio l'estensione `.txt` viene aggiunta al nome del file se manca, le cartelle
mancanti vengono create e il programma chiede conferma prima di sovrascrivere un file esistente.

Al caricamento ogni riga viene controllata con le stesse regole dell'input da tastiera. Le righe
valide vengono caricate, le altre vengono segnalate:

```text
Esercizi caricati da "scheda-rotta.txt": 1.
Attenzione, alcune righe non sono state caricate:
 - Riga 2: Valore non valido per le serie: "tre" non è un numero intero.
 - Riga 3: Tipo di esercizio sconosciuto "YOGA" (ammessi: PESI, CARDIO).
 - Riga 4: La zona cardio deve essere compresa tra 1 e 5 (valore: 7).
```

I file salvati dalla versione 1 si caricano ancora.

## Struttura del progetto

```text
src/main/java/io/github/andrearadivo/gymtracker/
├── Main.java                       punto di ingresso: avvia l'interfaccia a console
├── model/                          classi del dominio e relative regole di validazione
│   ├── Esercizio.java              classe base astratta di ogni esercizio
│   ├── EsercizioPesi.java          esercizio con i pesi: serie, ripetizioni e carico
│   ├── EsercizioCardio.java        esercizio cardio: minuti e zona
│   └── ZonaCardio.java             le cinque zone di frequenza cardiaca (enum)
├── service/
│   └── GestoreScheda.java          la scheda: aggiunta, eliminazione, ricerca, totali
├── persistence/
│   ├── GestoreFile.java            formato del file: salvataggio e caricamento
│   └── RisultatoCaricamento.java   esito di un caricamento (record)
├── ui/
│   ├── InterfacciaConsole.java     menu principale, un metodo per ogni opzione
│   ├── LettoreInput.java           lettura validata dell'input da tastiera
│   └── InputTerminatoException.java
└── util/
    └── FormatoNumeri.java          formattazione e lettura dei numeri (17,5)
```

I test in `src/test/java` rispecchiano gli stessi package. `examples/` contiene una scheda di
esempio, `docs/` le note sull'architettura e i diagrammi originali, `.github/workflows/` la
pipeline di CI.

## Scelte progettuali principali

[docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) (in inglese) contiene i diagrammi e le motivazioni di
ogni scelta. In breve:

- **Livelli con dipendenze in un solo verso.** Ogni package dipende solo da quelli dei livelli
  sottostanti: `ui` → `persistence` → `service` → `model` → `util`. Solo `ui` legge l'input e
  stampa. Gli altri livelli comunicano gli esiti con valori di ritorno ed eccezioni, quindi
  ciascuno si può testare da solo.
- **Un modello a oggetti.** `Esercizio` è astratta. `EsercizioPesi` ed `EsercizioCardio`
  ridefiniscono `calcolaVolume()` e `toString()`, così la scheda calcola i totali e stampa
  l'elenco senza conoscere i tipi concreti. `aggiungiCarico()` ha due versioni (overloading):
  senza argomenti aggiunge il micro-carico standard, con un argomento aggiunge la quantità scelta.
- **Oggetti sempre validi.** Costruttori e setter rifiutano i valori non validi con una
  `IllegalArgumentException` il cui messaggio è scritto per l'utente. L'input da tastiera e il
  caricamento da file passano per le stesse regole, quindi non può esistere un esercizio non
  valido.
- **Un solo ciclo di input invece di quindici.** `LettoreInput.leggiValore(messaggio,
  convertitore)` ripete la domanda finché il convertitore non accetta la risposta. Sostituisce i
  15 cicli `do/while` e i 12 blocchi `try/catch` del `main` originale.
- **L'array del corso, incapsulato.** La scheda memorizza ancora gli esercizi in un array a
  capacità fissa gestito a mano (scalamento degli elementi in caso di eliminazione, ricerca
  lineare), come richiesto dal corso. L'array non esce mai da `GestoreScheda`: le altre classi
  ricevono una copia non modificabile sotto forma di `List`.
- **Java 17 moderno.** Record, enum con comportamento, switch expression, pattern matching per
  `instanceof`, text block, `Optional`, try-with-resources e codifica UTF-8 esplicita per i file.

## Test

```bash
./mvnw verify
```

- 166 test JUnit: test unitari per ogni classe e test end-to-end che guidano l'intero menu con un
  input prestabilito e controllano l'output.
- JaCoCo genera un report di copertura in `target/site/jacoco/index.html`. La copertura è circa
  del 95% delle righe e del 93% dei rami.
- I test di regressione coprono i bug trovati nella versione 1, come il ciclo infinito alla fine
  dell'input.
- GitHub Actions compila e testa il progetto con Java 17, 21 e 25 a ogni push e pull request.

## Dalla versione d'esame alla v2

La versione 1 l'ho scritta da solo per l'esame. La versione 2 è stata rifattorizzata con l'aiuto
di un assistente AI, e ho rivisto e studiato ogni modifica.

| | v1, consegna d'esame | v2, questa versione |
| --- | --- | --- |
| Struttura | 6 classi nel package predefinito | `Main` più 11 tipi in 5 package |
| Metodo `main` | 317 righe: l'intero programma | 5 righe: avvia l'interfaccia |
| Metodo più lungo | 317 righe | 25 righe |
| Validazione dell'input | 15 cicli `do/while` e 12 blocchi `try/catch` | un unico metodo generico |
| Segnalazione degli errori | stampe su `System.err` dalle classi di logica | eccezioni, mostrate solo dall'interfaccia |
| Test | nessuno | 166 test JUnit |
| Build | `javac` a mano | Maven Wrapper, CI su Java 17, 21 e 25 |

La riscrittura ha anche corretto i bug della versione 1, tra cui questi:

- Il programma entrava in un ciclo infinito, stampando il menu, quando l'input terminava (ad
  esempio dopo Ctrl+D).
- I volumi venivano stampati come `37.199999999999996` invece di `37,2`.
- Un `;` nel nome di un esercizio corrompeva il file di salvataggio e l'esercizio andava perso al
  caricamento.
- Un nome di file che finiva già con `.txt` veniva salvato come `.txt.txt`.
- I valori letti da file non venivano mai validati, quindi un file poteva caricare serie negative.

[CHANGELOG.md](CHANGELOG.md) (in inglese) elenca tutte le modifiche. I diagrammi originali delle
classi e del flusso sono in [docs/v1](docs/v1).

## Idee per le prossime versioni

- Un'interfaccia in inglese, con i messaggi spostati in resource bundle.
- Uno storico delle sessioni con le date, per seguire i progressi nel tempo.
- L'esportazione del riepilogo della sessione in CSV.

## Licenza

Distribuito con [licenza MIT](LICENSE).

## Autore

**Andrea Radivo** · [github.com/andrearadivo](https://github.com/andrearadivo)
