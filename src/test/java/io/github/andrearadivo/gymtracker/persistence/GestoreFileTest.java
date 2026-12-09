package io.github.andrearadivo.gymtracker.persistence;

import io.github.andrearadivo.gymtracker.model.Esercizio;
import io.github.andrearadivo.gymtracker.model.EsercizioCardio;
import io.github.andrearadivo.gymtracker.model.EsercizioPesi;
import io.github.andrearadivo.gymtracker.model.ZonaCardio;
import io.github.andrearadivo.gymtracker.service.GestoreScheda;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GestoreFileTest {

    @TempDir
    Path cartella;

    private final GestoreScheda scheda = new GestoreScheda();

    private static GestoreScheda schedaDiEsempio() {
        GestoreScheda scheda = new GestoreScheda();
        scheda.aggiungiEsercizio(new EsercizioPesi("Panca piana", "Petto", 4, 8, 80));
        scheda.aggiungiEsercizio(new EsercizioPesi("Squat", "Gambe", 5, 5, 82.5));
        scheda.aggiungiEsercizio(new EsercizioCardio("Corsa", 31, ZonaCardio.ZONA_3));
        return scheda;
    }

    private static List<String> righeDati(GestoreScheda scheda) {
        List<String> righe = new ArrayList<>();
        for (Esercizio esercizio : scheda.getEsercizi()) {
            righe.add(GestoreFile.serializza(esercizio));
        }
        return righe;
    }

    private Path scriviFile(String nome, String contenuto) throws IOException {
        Path file = cartella.resolve(nome);
        Files.writeString(file, contenuto, StandardCharsets.UTF_8);
        return file;
    }

    @Test
    void unaSchedaSalvataERicaricataContieneGliStessiEsercizi() throws IOException {
        GestoreScheda originale = schedaDiEsempio();
        Path file = cartella.resolve("scheda.txt");

        GestoreFile.salvaSuFile(file, originale);
        RisultatoCaricamento risultato = GestoreFile.caricaDaFile(file, scheda);

        assertEquals(3, risultato.eserciziCaricati());
        assertTrue(risultato.avvisi().isEmpty());
        assertEquals(righeDati(originale), righeDati(scheda));
    }

    @Test
    void ilFileSalvatoUsaIlFormatoDocumentato() throws IOException {
        Path file = cartella.resolve("scheda.txt");

        GestoreFile.salvaSuFile(file, schedaDiEsempio());

        List<String> righe = Files.readAllLines(file, StandardCharsets.UTF_8);
        assertTrue(righe.get(0).startsWith("#"), "Il file dovrebbe iniziare con un commento descrittivo");
        assertEquals(List.of(
                "PESI;Panca piana;Petto;4;8;80.0",
                "PESI;Squat;Gambe;5;5;82.5",
                "CARDIO;Corsa;31;3"), righe.subList(righe.size() - 3, righe.size()));
    }

    @Test
    void siCaricanoIFileSalvatiDallaVersioneDEsame() throws IOException {
        // La v1 terminava ogni riga con un ';' e girava su Windows (fine riga CRLF).
        Path file = scriviFile("v1.txt", "PESI;Panca piana;Petto;4;8;80.0;\r\nCARDIO;Corsa;30;2;\r\n");

        RisultatoCaricamento risultato = GestoreFile.caricaDaFile(file, scheda);

        assertEquals(2, risultato.eserciziCaricati());
        assertTrue(risultato.avvisi().isEmpty());
        assertEquals(List.of("PESI;Panca piana;Petto;4;8;80.0", "CARDIO;Corsa;30;2"), righeDati(scheda));
    }

    @Test
    void leRigheNonValideVengonoSaltateESegnalateConIlNumeroDiRiga() throws IOException {
        Path file = scriviFile("misto.txt", String.join("\n",
                "PESI;Stacco;Schiena;3;5;140",
                "PESI;Croci;Petto;-3;12;14",
                "CARDIO;Bici;45;9",
                "pesi;Trazioni;Dorso;4;6;0",
                "YOGA;Saluto al sole;10",
                ""));

        RisultatoCaricamento risultato = GestoreFile.caricaDaFile(file, scheda);

        assertEquals(2, risultato.eserciziCaricati());
        assertEquals(List.of(
                "Riga 2: Il numero di serie deve essere maggiore di zero (valore: -3).",
                "Riga 3: La zona cardio deve essere compresa tra 1 e 5 (valore: 9).",
                "Riga 5: Tipo di esercizio sconosciuto \"YOGA\" (ammessi: PESI, CARDIO)."), risultato.avvisi());
        assertTrue(scheda.contiene("Stacco"));
        assertTrue(scheda.contiene("Trazioni"));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            ";;;",
            "PESI;Panca;Petto;4;8",
            "PESI;Panca;Petto;4;8;80;extra",
            "PESI;Panca;Petto;quattro;8;80",
            "PESI;Panca;Petto;4;8;ottanta",
            "PESI; ;Petto;4;8;80",
            "PESI;Panca;;4;8;80",
            "CARDIO;Corsa;30",
            "CARDIO;Corsa;mezzora;2",
            "CARDIO;Corsa;30;0",
            "PILATES;Plank;3"
    })
    void deserializzaRifiutaLeRigheNonValide(String riga) {
        assertThrows(IllegalArgumentException.class, () -> GestoreFile.deserializza(riga));
    }

    @Test
    void deserializzaAccettaSpaziMaiuscoleMinuscoleEVirgolaDecimale() {
        Esercizio esercizio = GestoreFile.deserializza(" pesi ; Panca piana ; Petto ; 4 ; 8 ; 82,5 ");

        assertEquals("PESI;Panca piana;Petto;4;8;82.5", GestoreFile.serializza(esercizio));
    }

    @Test
    void serializzaRifiutaITipiDiEsercizioNonSupportati() {
        Esercizio sconosciuto = new Esercizio("Stretching", "Corpo libero") {
            @Override
            public double calcolaVolume() {
                return 0;
            }
        };

        assertThrows(IllegalArgumentException.class, () -> GestoreFile.serializza(sconosciuto));
    }

    @Test
    void leRigheVuoteEICommentiVengonoIgnorati() throws IOException {
        Path file = scriviFile("commenti.txt", "# commento\n\n   \nPESI;Squat;Gambe;5;5;100\n  # altro commento\n");

        RisultatoCaricamento risultato = GestoreFile.caricaDaFile(file, scheda);

        assertEquals(1, risultato.eserciziCaricati());
        assertTrue(risultato.avvisi().isEmpty());
    }

    @Test
    void ilByteOrderMarkInizialeVieneIgnorato() throws IOException {
        Path file = scriviFile("bom.txt", "﻿PESI;Military press;Spalle;4;6;45.5\n");

        RisultatoCaricamento risultato = GestoreFile.caricaDaFile(file, scheda);

        assertEquals(1, risultato.eserciziCaricati());
        assertTrue(scheda.contiene("Military press"));
    }

    @Test
    void gliEserciziGiaPresentiNellaSchedaNonVengonoDuplicati() throws IOException {
        scheda.aggiungiEsercizio(new EsercizioPesi("Panca piana", "Petto", 3, 10, 60));
        Path file = scriviFile("doppioni.txt", "PESI;panca piana;Petto;4;8;80\nPESI;Squat;Gambe;5;5;100\n");

        RisultatoCaricamento risultato = GestoreFile.caricaDaFile(file, scheda);

        assertEquals(1, risultato.eserciziCaricati());
        assertEquals(List.of("Riga 1: Nella scheda c'è già un esercizio chiamato \"Panca piana\"."),
                risultato.avvisi());
        assertEquals(60, ((EsercizioPesi) scheda.getEsercizio(0)).getCarico());
    }

    @Test
    void ilCaricamentoSiFermaQuandoLaSchedaEPiena() throws IOException {
        GestoreScheda piccola = new GestoreScheda(2);
        Path file = scriviFile("tanti.txt", "CARDIO;Corsa;30;2\nCARDIO;Bici;45;2\nCARDIO;Vogatore;20;3\n");

        RisultatoCaricamento risultato = GestoreFile.caricaDaFile(file, piccola);

        assertEquals(2, risultato.eserciziCaricati());
        assertEquals(List.of("Riga 3 e seguenti: la scheda è piena (capacità massima: 2)."), risultato.avvisi());
    }

    @Test
    void caricareUnFileInesistenteLanciaUnEccezioneENonModificaLaScheda() {
        Path file = cartella.resolve("inesistente.txt");

        assertThrows(NoSuchFileException.class, () -> GestoreFile.caricaDaFile(file, scheda));
        assertTrue(scheda.isVuota());
    }

    @Test
    void unFileConUnaCodificaDiversaDaUtf8VieneComunqueLetto() throws IOException {
        Path file = cartella.resolve("latin1.txt");
        Files.write(file, "PESI;Pressa 45°;Gambe;4;10;120\n".getBytes(StandardCharsets.ISO_8859_1));

        RisultatoCaricamento risultato = GestoreFile.caricaDaFile(file, scheda);

        assertEquals(1, risultato.eserciziCaricati());
    }

    @Test
    void iCaratteriAccentatiVengonoSalvatiInUtf8() throws IOException {
        GestoreScheda originale = new GestoreScheda();
        originale.aggiungiEsercizio(new EsercizioPesi("Pressa a 45°", "Quadricipiti e glutei", 4, 10, 120));
        Path file = cartella.resolve("utf8.txt");

        GestoreFile.salvaSuFile(file, originale);
        GestoreFile.caricaDaFile(file, scheda);

        assertTrue(Files.readString(file, StandardCharsets.UTF_8).contains("Pressa a 45°"));
        assertEquals("Pressa a 45°", scheda.getEsercizio(0).getNome());
    }

    @Test
    void ilSalvataggioCreaLeCartelleMancanti() throws IOException {
        Path file = cartella.resolve("schede").resolve("settimana-1").resolve("lunedi.txt");

        GestoreFile.salvaSuFile(file, schedaDiEsempio());

        assertTrue(Files.isRegularFile(file));
    }

    @Test
    void ilSalvataggioSovrascriveUnFileEsistente() throws IOException {
        Path file = scriviFile("scheda.txt", "contenuto precedente\n");

        GestoreFile.salvaSuFile(file, schedaDiEsempio());

        assertFalse(Files.readString(file, StandardCharsets.UTF_8).contains("contenuto precedente"));
    }

    @Test
    void ilFileDiEsempioDellaDocumentazioneEValido() throws IOException {
        RisultatoCaricamento risultato =
                GestoreFile.caricaDaFile(Path.of("examples", "scheda-esempio.txt"), scheda);

        assertEquals(8, risultato.eserciziCaricati());
        assertEquals(List.of(), risultato.avvisi());
    }

    @ParameterizedTest
    @CsvSource({
            "scheda,             scheda.txt",
            "scheda.txt,         scheda.txt",
            "Scheda.TXT,         Scheda.TXT",
            "'  lunedi  ',       lunedi.txt",
            "schede/lunedi,      schede/lunedi.txt"
    })
    void risolviPercorsoAggiungeLEstensioneSoloSeManca(String nome, String atteso) {
        assertEquals(Path.of(atteso), GestoreFile.risolviPercorso(nome));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void risolviPercorsoRifiutaINomiVuoti(String nome) {
        assertThrows(IllegalArgumentException.class, () -> GestoreFile.risolviPercorso(nome));
    }
}
