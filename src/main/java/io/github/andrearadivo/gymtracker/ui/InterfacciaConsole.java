package io.github.andrearadivo.gymtracker.ui;

import io.github.andrearadivo.gymtracker.model.Esercizio;
import io.github.andrearadivo.gymtracker.model.EsercizioCardio;
import io.github.andrearadivo.gymtracker.model.EsercizioPesi;
import io.github.andrearadivo.gymtracker.model.ZonaCardio;
import io.github.andrearadivo.gymtracker.persistence.GestoreFile;
import io.github.andrearadivo.gymtracker.persistence.RisultatoCaricamento;
import io.github.andrearadivo.gymtracker.service.GestoreScheda;
import io.github.andrearadivo.gymtracker.util.FormatoNumeri;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.AccessDeniedException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.Scanner;

/**
 * Interfaccia a riga di comando di Gym Tracker.
 * <p>
 * Mostra il menu principale e, per ogni opzione scelta, chiama il metodo che la gestisce.
 * Si occupa soltanto del dialogo con l'utente: la logica della scheda è in {@link GestoreScheda}
 * e il salvataggio su file in {@link GestoreFile}.
 */
public class InterfacciaConsole {

    private static final String TITOLO = "=========== GYM TRACKER ===========";
    private static final String MENU = """
            -----------------------------------
            1) Aggiungi esercizio con pesi
            2) Aggiungi esercizio cardio
            3) Mostra la scheda
            4) Elimina un esercizio
            5) Riepilogo volume e tonnellaggio
            6) Salva la scheda su file
            7) Carica una scheda da file
            8) Modifica il carico di un esercizio
            0) Esci
            -----------------------------------
            """;
    private static final int ULTIMA_OPZIONE = 8;

    /** Come trattare la scheda attuale quando si carica un file. */
    private enum ModalitaCaricamento { SOSTITUISCI, UNISCI, ANNULLA }

    private final LettoreInput input;
    private final PrintStream out;
    private final GestoreScheda scheda;
    private boolean modificheNonSalvate;
    private boolean inEsecuzione;

    /**
     * Crea l'interfaccia con una scheda vuota.
     *
     * @param scanner sorgente dell'input dell'utente
     * @param out     stream su cui scrivere l'output
     */
    public InterfacciaConsole(Scanner scanner, PrintStream out) {
        this(scanner, out, new GestoreScheda());
    }

    /**
     * Crea l'interfaccia partendo dalla scheda indicata.
     *
     * @param scanner sorgente dell'input dell'utente
     * @param out     stream su cui scrivere l'output
     * @param scheda  scheda iniziale
     */
    public InterfacciaConsole(Scanner scanner, PrintStream out, GestoreScheda scheda) {
        this.input = new LettoreInput(scanner, out);
        this.out = Objects.requireNonNull(out);
        this.scheda = Objects.requireNonNull(scheda);
    }

    /**
     * Avvia il ciclo principale: mostra il menu ed esegue le opzioni scelte
     * finché l'utente non esce o l'input non termina.
     */
    public void avvia() {
        out.println("Benvenuto in Gym Tracker!");
        inEsecuzione = true;
        try {
            while (inEsecuzione) {
                stampaMenu();
                int scelta = input.leggiIntero("Scegli un'opzione: ", 0, ULTIMA_OPZIONE);
                eseguiOpzione(scelta);
            }
        } catch (InputTerminatoException e) {
            out.println();
            out.println("Input terminato.");
            if (modificheNonSalvate) {
                out.println("Attenzione: le modifiche non salvate sono andate perse.");
            }
        }
        out.println("Chiusura di Gym Tracker. Alla prossima!");
    }

    /**
     * Chiama il metodo che gestisce l'opzione scelta nel menu.
     *
     * @param scelta numero dell'opzione, da 0 a {@value #ULTIMA_OPZIONE}
     */
    private void eseguiOpzione(int scelta) {
        out.println();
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
    }

    // ------------------------------------------------------------------
    // Opzioni del menu
    // ------------------------------------------------------------------

    /** Opzione 1: aggiunge alla scheda un esercizio con i pesi. */
    private void aggiungiEsercizioPesi() {
        stampaTitolo("Nuovo esercizio con pesi");
        if (segnalaSePiena()) {
            return;
        }
        String nome = leggiNomeNuovoEsercizio();
        String gruppoMuscolare = input.leggiValore("Gruppo muscolare principale: ",
                testo -> Esercizio.validaTesto(testo, "Il gruppo muscolare"));
        int serie = input.leggiIntero("Numero di serie: ", 1, Integer.MAX_VALUE);
        int ripetizioni = input.leggiIntero("Ripetizioni per serie: ", 1, Integer.MAX_VALUE);
        double carico = input.leggiDecimale("Carico in kg (0 se a corpo libero): ", 0);

        aggiungiAllaScheda(new EsercizioPesi(nome, gruppoMuscolare, serie, ripetizioni, carico));
    }

    /** Opzione 2: aggiunge alla scheda un esercizio cardio. */
    private void aggiungiEsercizioCardio() {
        stampaTitolo("Nuovo esercizio cardio");
        if (segnalaSePiena()) {
            return;
        }
        String nome = leggiNomeNuovoEsercizio();
        int minuti = input.leggiIntero("Durata in minuti: ", 1, Integer.MAX_VALUE);
        ZonaCardio zona = leggiZonaCardio();

        aggiungiAllaScheda(new EsercizioCardio(nome, minuti, zona));
    }

    /** Opzione 3: mostra gli esercizi della scheda, numerati. */
    private void mostraScheda() {
        stampaTitolo("Scheda attuale");
        if (segnalaSeVuota()) {
            return;
        }
        List<Esercizio> esercizi = scheda.getEsercizi();
        for (int i = 0; i < esercizi.size(); i++) {
            // toString() è polimorfico: ogni tipo di esercizio si descrive a modo suo.
            out.println(String.format(Locale.ROOT, "%2d. %s", i + 1, esercizi.get(i)));
        }
    }

    /** Opzione 4: elimina un esercizio, dopo averne chiesto conferma. */
    private void eliminaEsercizio() {
        stampaTitolo("Elimina un esercizio");
        Optional<Esercizio> selezionato = selezionaEsercizio("Esercizio da eliminare");
        if (selezionato.isEmpty()) {
            return;
        }
        Esercizio esercizio = selezionato.get();
        if (input.leggiConferma("Eliminare \"" + esercizio + "\"?")) {
            scheda.eliminaEsercizio(esercizio.getNome());
            modificheNonSalvate = true;
            out.println("Esercizio eliminato.");
        } else {
            out.println("Eliminazione annullata.");
        }
    }

    /** Opzione 5: mostra il volume di ogni esercizio e i totali della sessione. */
    private void mostraRiepilogo() {
        stampaTitolo("Riepilogo della sessione");
        if (segnalaSeVuota()) {
            return;
        }
        List<Esercizio> esercizi = scheda.getEsercizi();
        int larghezzaNome = 0;
        for (Esercizio esercizio : esercizi) {
            larghezzaNome = Math.max(larghezzaNome, esercizio.getNome().length());
        }
        for (int i = 0; i < esercizi.size(); i++) {
            Esercizio esercizio = esercizi.get(i);
            out.println(String.format(Locale.ROOT, "%2d. %-" + larghezzaNome + "s   volume %s",
                    i + 1, esercizio.getNome(), FormatoNumeri.formatta(esercizio.calcolaVolume())));
        }
        out.println();
        out.println("Volume totale:       " + FormatoNumeri.formatta(scheda.calcolaVolumeTotale()));
        out.println("Tonnellaggio totale: " + FormatoNumeri.formatta(scheda.calcolaTonnellaggioTotale()) + " kg");
    }

    /** Opzione 6: salva la scheda su un file di testo. */
    private void salvaScheda() {
        stampaTitolo("Salva la scheda");
        if (segnalaSeVuota()) {
            return;
        }
        Path file = input.leggiValore("Nome del file (es. scheda-lunedi): ", GestoreFile::risolviPercorso);
        if (Files.exists(file) && !input.leggiConferma("Il file \"" + file + "\" esiste già. Sovrascriverlo?")) {
            out.println("Salvataggio annullato.");
            return;
        }
        try {
            GestoreFile.salvaSuFile(file, scheda);
            modificheNonSalvate = false;
            out.println("Scheda salvata in \"" + file.toAbsolutePath().normalize() + "\" ("
                    + descriviNumeroEsercizi(scheda.getNumeroEsercizi()) + ").");
        } catch (IOException e) {
            out.println("ERRORE: impossibile salvare il file: " + descriviErrore(e));
        }
    }

    /** Opzione 7: carica una scheda da file, sostituendo quella attuale o unendola a essa. */
    private void caricaScheda() {
        stampaTitolo("Carica una scheda");
        Path file = input.leggiValore("Nome del file da caricare: ", GestoreFile::risolviPercorso);
        if (!Files.isRegularFile(file)) {
            out.println("ERRORE: il file \"" + file + "\" non esiste.");
            return;
        }
        ModalitaCaricamento modalita = scheda.isVuota()
                ? ModalitaCaricamento.SOSTITUISCI
                : chiediModalitaCaricamento();
        if (modalita == ModalitaCaricamento.ANNULLA) {
            out.println("Caricamento annullato.");
            return;
        }
        importaDaFile(file, modalita == ModalitaCaricamento.SOSTITUISCI);
    }

    /** Opzione 8: modifica il carico di un esercizio con i pesi. */
    private void modificaCarico() {
        stampaTitolo("Modifica il carico");
        Optional<Esercizio> selezionato = selezionaEsercizio("Esercizio da modificare");
        if (selezionato.isEmpty()) {
            return;
        }
        if (selezionato.get() instanceof EsercizioPesi esercizioPesi) {
            scegliVariazioneCarico(esercizioPesi);
        } else {
            out.println("ERRORE: \"" + selezionato.get().getNome()
                    + "\" è un esercizio cardio e non ha un carico in kg.");
        }
    }

    /** Opzione 0: termina il programma, chiedendo conferma se ci sono modifiche non salvate. */
    private void esci() {
        if (modificheNonSalvate && !input.leggiConferma("Ci sono modifiche non salvate. Uscire comunque?")) {
            out.println("Uscita annullata.");
            return;
        }
        inEsecuzione = false;
    }

    // ------------------------------------------------------------------
    // Metodi di supporto
    // ------------------------------------------------------------------

    private void stampaMenu() {
        out.println();
        out.println(TITOLO);
        String contenuto = scheda.isVuota() ? "vuota" : descriviNumeroEsercizi(scheda.getNumeroEsercizi());
        out.println("Scheda: " + contenuto + (modificheNonSalvate ? " (modifiche non salvate)" : ""));
        out.print(MENU);
    }

    private void stampaTitolo(String titolo) {
        out.println("--- " + titolo + " ---");
    }

    /** Legge il nome di un nuovo esercizio, rifiutando i nomi già presenti nella scheda. */
    private String leggiNomeNuovoEsercizio() {
        return input.leggiValore("Nome dell'esercizio: ", testo -> {
            String nome = Esercizio.validaTesto(testo, "Il nome");
            Optional<Esercizio> esistente = scheda.cercaEsercizio(nome);
            if (esistente.isPresent()) {
                throw new IllegalArgumentException(
                        "Nella scheda c'è già un esercizio chiamato \"" + esistente.get().getNome() + "\".");
            }
            return nome;
        });
    }

    /** Mostra le zone cardio disponibili e legge quella scelta dall'utente. */
    private ZonaCardio leggiZonaCardio() {
        out.println("Zone cardio:");
        for (ZonaCardio zona : ZonaCardio.values()) {
            out.println(String.format(Locale.ROOT, "%d) %-18s %-15s coefficiente %s",
                    zona.getNumero(), zona.getDescrizione(), zona.getIntervalloFc(),
                    FormatoNumeri.formatta(zona.getCoefficiente())));
        }
        int numero = input.leggiIntero("Zona in cui hai svolto la maggior parte dell'esercizio: ",
                1, ZonaCardio.values().length);
        return ZonaCardio.daNumero(numero);
    }

    /**
     * Mostra gli esercizi presenti e chiede il nome di quello su cui operare,
     * ripetendo la richiesta finché il nome non esiste. Premendo solo invio si annulla.
     *
     * @param richiesta testo della richiesta, ad esempio {@code "Esercizio da eliminare"}
     * @return l'esercizio scelto, oppure un {@link Optional} vuoto se la scheda è vuota
     *         o l'utente ha annullato
     */
    private Optional<Esercizio> selezionaEsercizio(String richiesta) {
        if (segnalaSeVuota()) {
            return Optional.empty();
        }
        out.println("Esercizi in scheda: " + elencoNomi());
        Optional<Esercizio> selezionato = input.leggiValore(richiesta + " (invio per annullare): ", nome -> {
            if (nome.isEmpty()) {
                return Optional.empty();
            }
            Optional<Esercizio> trovato = scheda.cercaEsercizio(nome);
            if (trovato.isEmpty()) {
                throw new IllegalArgumentException("Nella scheda non c'è nessun esercizio chiamato \"" + nome + "\".");
            }
            return trovato;
        });
        if (selezionato.isEmpty()) {
            out.println("Operazione annullata.");
        }
        return selezionato;
    }

    /** Chiede se gli esercizi del file devono sostituire quelli della scheda o aggiungersi a essi. */
    private ModalitaCaricamento chiediModalitaCaricamento() {
        out.println("La scheda attuale contiene " + descriviNumeroEsercizi(scheda.getNumeroEsercizi())
                + (modificheNonSalvate ? " con modifiche non salvate." : "."));
        out.println("1) Sostituiscila con quella del file");
        out.println("2) Aggiungi gli esercizi del file a quelli attuali");
        out.println("0) Annulla");
        return switch (input.leggiIntero("Scelta: ", 0, 2)) {
            case 1 -> ModalitaCaricamento.SOSTITUISCI;
            case 2 -> ModalitaCaricamento.UNISCI;
            default -> ModalitaCaricamento.ANNULLA;
        };
    }

    /**
     * Carica gli esercizi del file nella scheda e mostra l'esito.
     * <p>
     * Per sostituire la scheda, il file viene prima caricato in una scheda temporanea:
     * quella attuale cambia solo se la lettura riesce e trova almeno un esercizio valido.
     *
     * @param file        file da leggere
     * @param sostituisci {@code true} per sostituire gli esercizi attuali,
     *                    {@code false} per aggiungere quelli del file
     */
    private void importaDaFile(Path file, boolean sostituisci) {
        GestoreScheda destinazione = sostituisci ? new GestoreScheda(scheda.getCapacita()) : scheda;
        RisultatoCaricamento risultato;
        try {
            risultato = GestoreFile.caricaDaFile(file, destinazione);
        } catch (IOException e) {
            out.println("ERRORE: impossibile leggere il file: " + descriviErrore(e));
            return;
        }

        if (risultato.eserciziCaricati() == 0) {
            out.println("Nessun esercizio valido nel file: la scheda non è stata modificata.");
        } else {
            if (sostituisci) {
                scheda.svuota();
                for (Esercizio esercizio : destinazione.getEsercizi()) {
                    scheda.aggiungiEsercizio(esercizio);
                }
            }
            // Dopo una sostituzione la scheda corrisponde al file; dopo un'unione no.
            modificheNonSalvate = !sostituisci;
            out.println("Esercizi caricati da \"" + file + "\": " + risultato.eserciziCaricati() + ".");
        }
        stampaAvvisi(risultato.avvisi());
    }

    /** Chiede come modificare il carico dell'esercizio e applica la modifica. */
    private void scegliVariazioneCarico(EsercizioPesi esercizio) {
        out.println("Carico attuale di \"" + esercizio.getNome() + "\": "
                + FormatoNumeri.formatta(esercizio.getCarico()) + " kg");
        out.println("1) Aggiungi il micro-carico standard (+"
                + FormatoNumeri.formatta(EsercizioPesi.MICRO_CARICO_KG) + " kg)");
        out.println("2) Aumenta o diminuisci di una quantità a scelta");
        out.println("3) Imposta un nuovo carico");
        out.println("0) Annulla");
        int scelta = input.leggiIntero("Scelta: ", 0, 3);
        if (scelta == 0) {
            out.println("Modifica annullata.");
            return;
        }
        switch (scelta) {
            case 1 -> esercizio.aggiungiCarico();
            case 2 -> esercizio.aggiungiCarico(input.leggiDecimale(
                    "Variazione in kg (con il segno meno per diminuire): ", -esercizio.getCarico()));
            case 3 -> esercizio.setCarico(input.leggiDecimale("Nuovo carico in kg: ", 0));
            default -> throw new IllegalStateException("Scelta non prevista: " + scelta);
        }
        modificheNonSalvate = true;
        out.println("Nuovo carico di \"" + esercizio.getNome() + "\": "
                + FormatoNumeri.formatta(esercizio.getCarico()) + " kg.");
    }

    private void aggiungiAllaScheda(Esercizio esercizio) {
        scheda.aggiungiEsercizio(esercizio);
        modificheNonSalvate = true;
        out.println("Esercizio aggiunto: " + esercizio);
    }

    /** Se la scheda è vuota lo segnala all'utente e restituisce {@code true}. */
    private boolean segnalaSeVuota() {
        if (scheda.isVuota()) {
            out.println("La scheda è vuota: aggiungi un esercizio (opzioni 1 e 2) o caricane una da file (opzione 7).");
            return true;
        }
        return false;
    }

    /** Se la scheda è piena lo segnala all'utente e restituisce {@code true}. */
    private boolean segnalaSePiena() {
        if (scheda.isPiena()) {
            out.println("ERRORE: la scheda è piena (capacità massima: " + scheda.getCapacita()
                    + "). Elimina un esercizio per aggiungerne altri.");
            return true;
        }
        return false;
    }

    private void stampaAvvisi(List<String> avvisi) {
        if (avvisi.isEmpty()) {
            return;
        }
        out.println("Attenzione, alcune righe non sono state caricate:");
        for (String avviso : avvisi) {
            out.println(" - " + avviso);
        }
    }

    private String elencoNomi() {
        List<String> nomi = new ArrayList<>();
        for (Esercizio esercizio : scheda.getEsercizi()) {
            nomi.add(esercizio.getNome());
        }
        return String.join(", ", nomi);
    }

    private static String descriviNumeroEsercizi(int numero) {
        return numero == 1 ? "1 esercizio" : numero + " esercizi";
    }

    private static String descriviErrore(IOException e) {
        if (e instanceof NoSuchFileException mancante) {
            return "il percorso \"" + mancante.getFile() + "\" non esiste.";
        }
        if (e instanceof AccessDeniedException negato) {
            return "accesso negato a \"" + negato.getFile() + "\".";
        }
        return e.getMessage();
    }
}
