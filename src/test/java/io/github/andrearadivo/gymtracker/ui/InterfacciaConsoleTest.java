package io.github.andrearadivo.gymtracker.ui;

import io.github.andrearadivo.gymtracker.model.EsercizioCardio;
import io.github.andrearadivo.gymtracker.model.EsercizioPesi;
import io.github.andrearadivo.gymtracker.model.ZonaCardio;
import io.github.andrearadivo.gymtracker.service.GestoreScheda;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Test end-to-end dell'interfaccia: simulano una sessione completa fornendo l'input
 * dell'utente riga per riga e verificano lo stato della scheda e l'output prodotto.
 */
class InterfacciaConsoleTest {

    @TempDir
    Path cartella;

    private final GestoreScheda scheda = new GestoreScheda();

    /** Avvia l'interfaccia sulla scheda indicata con le righe di input date e restituisce l'output. */
    private static String esegui(GestoreScheda scheda, String... righe) {
        Scanner input = new Scanner(String.join("\n", righe) + "\n");
        OutputLimitato output = new OutputLimitato();

        assertTimeoutPreemptively(Duration.ofSeconds(5),
                () -> new InterfacciaConsole(input, output.comePrintStream(), scheda).avvia());
        return output.testo();
    }

    private String esegui(String... righe) {
        return esegui(scheda, righe);
    }

    private void aggiungiPancaESquat() {
        scheda.aggiungiEsercizio(new EsercizioPesi("Panca piana", "Petto", 4, 8, 80));
        scheda.aggiungiEsercizio(new EsercizioPesi("Squat", "Gambe", 5, 5, 100));
    }

    private double caricoDi(String nome) {
        return ((EsercizioPesi) scheda.cercaEsercizio(nome).orElseThrow()).getCarico();
    }

    @Test
    void aggiungeUnEsercizioConIPesiEMostraIlRiepilogo() {
        String output = esegui("1", "Panca piana", "Petto", "4", "8", "80", "5", "0", "s");

        assertEquals(1, scheda.getNumeroEsercizi());
        assertTrue(output.contains("Esercizio aggiunto: Panca piana [Petto] -> 4x8 @ 80 kg"));
        assertTrue(output.contains("Volume totale:       32"));
        assertTrue(output.contains("Tonnellaggio totale: 2560 kg"));
    }

    @Test
    void aggiungeUnEsercizioCardioEMostraIlVolumeSenzaErroriDiArrotondamento() {
        // Regressione: nella v1 il volume di 31 minuti in zona 3 veniva stampato come 37.199999999999996.
        String output = esegui("2", "Corsa", "31", "3", "5", "0", "s");

        assertTrue(output.contains("Esercizio aggiunto: Corsa [Cardio] -> 31 min in zona 3 (Ritmo medio)"));
        assertTrue(output.contains("Volume totale:       37,2"));
    }

    @Test
    void ripeteLeRichiesteQuandoIValoriNonSonoValidi() {
        String output = esegui("9", "abc", "1", "Panca;piana", "Panca piana", "Petto", "0", "4", "8", "-5", "80,5",
                "0", "s");

        assertEquals(2, output.split("Inserire un numero intero compreso tra 0 e 8", -1).length - 1);
        assertTrue(output.contains("ERRORE: Il nome non può contenere il carattere ';'."));
        assertTrue(output.contains("ERRORE: Inserire un numero intero maggiore o uguale a 1."));
        assertTrue(output.contains("ERRORE: Inserire un numero maggiore o uguale a 0."));
        assertEquals(80.5, caricoDi("Panca piana"));
    }

    @Test
    void rifiutaINomiGiaPresentiSenzaDistinguereLeMaiuscole() {
        aggiungiPancaESquat();

        String output = esegui("1", "PANCA PIANA", "Panca inclinata", "Petto", "3", "10", "60", "0", "s");

        assertTrue(output.contains("ERRORE: Nella scheda c'è già un esercizio chiamato \"Panca piana\"."));
        assertEquals(3, scheda.getNumeroEsercizi());
    }

    @Test
    void mostraGliEserciziNumerati() {
        aggiungiPancaESquat();
        scheda.aggiungiEsercizio(new EsercizioCardio("Corsa", 30, ZonaCardio.ZONA_2));

        String output = esegui("3", "0");

        assertTrue(output.contains(" 1. Panca piana [Petto] -> 4x8 @ 80 kg"));
        assertTrue(output.contains(" 2. Squat [Gambe] -> 5x5 @ 100 kg"));
        assertTrue(output.contains(" 3. Corsa [Cardio] -> 30 min in zona 2 (Fondo aerobico)"));
    }

    @Test
    void leOperazioniSuUnaSchedaVuotaVengonoSegnalate() {
        String output = esegui("3", "4", "5", "6", "8", "0");

        assertEquals(5, output.split("La scheda è vuota", -1).length - 1);
    }

    @Test
    void eliminaUnEsercizioDopoLaConferma() {
        aggiungiPancaESquat();

        esegui("4", "panca piana", "s", "0", "s");

        assertFalse(scheda.contiene("Panca piana"));
        assertEquals(1, scheda.getNumeroEsercizi());
    }

    @Test
    void nonEliminaNullaSeLUtenteNonConferma() {
        aggiungiPancaESquat();

        String output = esegui("4", "Squat", "n", "0");

        assertTrue(output.contains("Eliminazione annullata."));
        assertEquals(2, scheda.getNumeroEsercizi());
    }

    @Test
    void richiedeIlNomeSeLEsercizioNonEsisteEPermetteDiAnnullare() {
        aggiungiPancaESquat();

        String output = esegui("4", "Stacco", "", "0");

        assertTrue(output.contains("ERRORE: Nella scheda non c'è nessun esercizio chiamato \"Stacco\"."));
        assertTrue(output.contains("Operazione annullata."));
        assertEquals(2, scheda.getNumeroEsercizi());
    }

    @Test
    void aggiungeIlMicroCaricoStandard() {
        aggiungiPancaESquat();

        esegui("8", "Panca piana", "1", "0", "s");

        assertEquals(82.5, caricoDi("Panca piana"));
    }

    @Test
    void variaIlCaricoSenzaPermettereDiScendereSottoZero() {
        aggiungiPancaESquat();

        String output = esegui("8", "Panca piana", "2", "-90", "-10", "0", "s");

        assertTrue(output.contains("ERRORE: Inserire un numero maggiore o uguale a -80."));
        assertEquals(70, caricoDi("Panca piana"));
    }

    @Test
    void impostaUnNuovoCarico() {
        aggiungiPancaESquat();

        esegui("8", "Squat", "3", "120", "0", "s");

        assertEquals(120, caricoDi("Squat"));
    }

    @Test
    void nonModificaIlCaricoDiUnEsercizioCardio() {
        scheda.aggiungiEsercizio(new EsercizioCardio("Corsa", 30, ZonaCardio.ZONA_2));

        String output = esegui("8", "corsa", "0");

        assertTrue(output.contains("ERRORE: \"Corsa\" è un esercizio cardio e non ha un carico in kg."));
    }

    @Test
    void salvaUnaSchedaELaRicaricaInUnaNuovaSessione() {
        aggiungiPancaESquat();
        Path file = cartella.resolve("lunedi");

        esegui("6", file.toString(), "0");

        assertTrue(Files.isRegularFile(cartella.resolve("lunedi.txt")));
        GestoreScheda nuovaScheda = new GestoreScheda();
        String output = esegui(nuovaScheda, "7", file + ".txt", "0");
        assertTrue(output.contains("Esercizi caricati"));
        assertEquals(2, nuovaScheda.getNumeroEsercizi());
        assertEquals(scheda.getEsercizi().toString(), nuovaScheda.getEsercizi().toString());
    }

    @Test
    void chiedeConfermaPrimaDiSovrascrivereUnFile() throws IOException {
        aggiungiPancaESquat();
        Path file = cartella.resolve("scheda.txt");
        Files.writeString(file, "PESI;Stacco;Schiena;3;5;140\n");

        String output = esegui("6", file.toString(), "n", "0");

        assertTrue(output.contains("Salvataggio annullato."));
        assertEquals("PESI;Stacco;Schiena;3;5;140\n", Files.readString(file));
    }

    @Test
    void caricandoUnFileSiPuoSostituireLaSchedaAttuale() throws IOException {
        aggiungiPancaESquat();
        Path file = cartella.resolve("cardio.txt");
        Files.writeString(file, "CARDIO;Corsa;30;2\n");

        esegui("7", file.toString(), "1", "0");

        assertEquals(1, scheda.getNumeroEsercizi());
        assertTrue(scheda.contiene("Corsa"));
    }

    @Test
    void caricandoUnFileSiPuoUnireLaSchedaAQuellaAttuale() throws IOException {
        aggiungiPancaESquat();
        Path file = cartella.resolve("misto.txt");
        Files.writeString(file, "PESI;Squat;Gambe;3;3;120\nCARDIO;Corsa;30;2\n");

        String output = esegui("7", file.toString(), "2", "0", "s");

        assertEquals(3, scheda.getNumeroEsercizi());
        assertEquals(100, caricoDi("Squat"));
        assertTrue(output.contains("Riga 1: Nella scheda c'è già un esercizio chiamato \"Squat\"."));
    }

    @Test
    void unFileSenzaEserciziValidiNonCancellaLaSchedaAttuale() throws IOException {
        aggiungiPancaESquat();
        Path file = cartella.resolve("rotto.txt");
        Files.writeString(file, "questo non è un file di Gym Tracker\n");

        String output = esegui("7", file.toString(), "1", "0");

        assertTrue(output.contains("Nessun esercizio valido nel file: la scheda non è stata modificata."));
        assertEquals(2, scheda.getNumeroEsercizi());
    }

    @Test
    void segnalaIFileInesistenti() {
        String output = esegui("7", cartella.resolve("inesistente").toString(), "0");

        assertTrue(output.contains("non esiste"));
    }

    @Test
    void segnalaQuandoLaSchedaEPiena() {
        GestoreScheda piena = new GestoreScheda(1);
        piena.aggiungiEsercizio(new EsercizioCardio("Corsa", 30, ZonaCardio.ZONA_2));

        String output = esegui(piena, "1", "2", "0");

        assertEquals(2, output.split("la scheda è piena", -1).length - 1);
    }

    @Test
    void chiedeConfermaPrimaDiUscireConModificheNonSalvate() {
        String output = esegui("2", "Corsa", "30", "2", "0", "n", "0", "s");

        assertTrue(output.contains("Ci sono modifiche non salvate. Uscire comunque? (s/n): "));
        assertTrue(output.contains("Uscita annullata."));
        assertTrue(output.contains("Alla prossima!"));
    }

    @Test
    void esceSubitoSeNonCiSonoModificheNonSalvate() {
        String output = esegui("0");

        assertFalse(output.contains("modifiche non salvate"));
        assertTrue(output.contains("Alla prossima!"));
    }

    @Test
    void lInputTerminatoChiudeIlProgrammaInveceDiCiclareAllInfinito() {
        // Regressione: nella v1 un input terminato (Ctrl+D, file in ingresso finito) bloccava il programma
        // in un ciclo infinito di messaggi di errore.
        String output = esegui("2", "Corsa", "30", "2");

        assertTrue(output.contains("Input terminato."));
        assertTrue(output.contains("Attenzione: le modifiche non salvate sono andate perse."));
        assertTrue(output.contains("Alla prossima!"));
    }
}
