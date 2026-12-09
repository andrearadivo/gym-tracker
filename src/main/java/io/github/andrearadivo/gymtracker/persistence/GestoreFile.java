package io.github.andrearadivo.gymtracker.persistence;

import io.github.andrearadivo.gymtracker.model.Esercizio;
import io.github.andrearadivo.gymtracker.model.EsercizioCardio;
import io.github.andrearadivo.gymtracker.model.EsercizioPesi;
import io.github.andrearadivo.gymtracker.model.ZonaCardio;
import io.github.andrearadivo.gymtracker.service.GestoreScheda;
import io.github.andrearadivo.gymtracker.util.FormatoNumeri;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Salva e carica le schede di allenamento su file di testo (UTF-8).
 * <p>
 * Ogni riga descrive un esercizio, con i campi separati da {@code ;}:
 * <pre>
 * PESI;Panca piana;Petto;4;8;80.0
 * CARDIO;Corsa;30;2
 * </pre>
 * Le righe vuote e quelle che iniziano con {@code #} sono commenti e vengono ignorate.
 * <p>
 * Il caricamento è tollerante agli errori: una riga non valida (manomessa o scritta male)
 * viene saltata e segnalata, senza interrompere la lettura delle righe successive.
 */
public final class GestoreFile {

    /** Estensione aggiunta ai nomi di file che ne sono privi. */
    public static final String ESTENSIONE = ".txt";

    static final String TIPO_PESI = "PESI";
    static final String TIPO_CARDIO = "CARDIO";

    private static final String SEPARATORE = Esercizio.CARATTERE_RISERVATO;
    private static final String INIZIO_COMMENTO = "#";
    private static final int CAMPI_PESI = 6;
    private static final int CAMPI_CARDIO = 4;

    /** Byte Order Mark: alcuni editor (ad esempio il Blocco note) lo aggiungono all'inizio dei file. */
    private static final String BOM = "﻿";

    private static final List<String> INTESTAZIONE = List.of(
            "# Scheda di allenamento salvata da Gym Tracker",
            "# PESI;nome;gruppo muscolare;serie;ripetizioni;carico in kg",
            "# CARDIO;nome;minuti;zona cardio da 1 a 5");

    private GestoreFile() {
        // Classe di utilità: non va istanziata.
    }

    /**
     * Converte il nome di file inserito dall'utente in un percorso,
     * aggiungendo l'estensione {@value #ESTENSIONE} se manca.
     *
     * @param nomeFile nome o percorso del file, con o senza estensione
     * @return il percorso del file
     * @throws IllegalArgumentException se il nome è vuoto o non è un percorso valido
     */
    public static Path risolviPercorso(String nomeFile) {
        if (nomeFile == null || nomeFile.isBlank()) {
            throw new IllegalArgumentException("Il nome del file non può essere vuoto.");
        }
        String nome = nomeFile.strip();
        if (!nome.toLowerCase(Locale.ROOT).endsWith(ESTENSIONE)) {
            nome += ESTENSIONE;
        }
        try {
            return Path.of(nome);
        } catch (InvalidPathException e) {
            throw new IllegalArgumentException("\"" + nomeFile.strip() + "\" non è un nome di file valido.");
        }
    }

    /**
     * Salva tutti gli esercizi della scheda nel file indicato, sovrascrivendolo se esiste già.
     * Le cartelle mancanti nel percorso vengono create.
     *
     * @param file   file di destinazione
     * @param scheda scheda da salvare
     * @throws IOException se il file non può essere scritto
     */
    public static void salvaSuFile(Path file, GestoreScheda scheda) throws IOException {
        List<String> righe = new ArrayList<>(INTESTAZIONE);
        for (Esercizio esercizio : scheda.getEsercizi()) {
            righe.add(serializza(esercizio));
        }
        Path cartella = file.toAbsolutePath().getParent();
        if (cartella != null) {
            Files.createDirectories(cartella);
        }
        Files.write(file, righe, StandardCharsets.UTF_8);
    }

    /**
     * Carica gli esercizi dal file indicato e li aggiunge in coda alla scheda.
     * <p>
     * Le righe non valide, gli esercizi con un nome già presente nella scheda e quelli
     * che non entrano perché la scheda è piena vengono scartati e descritti negli avvisi.
     *
     * @param file   file da leggere
     * @param scheda scheda in cui aggiungere gli esercizi letti
     * @return il numero di esercizi caricati e gli avvisi sulle righe scartate
     * @throws IOException se il file non esiste o non può essere letto;
     *                     in questo caso la scheda non viene modificata
     */
    public static RisultatoCaricamento caricaDaFile(Path file, GestoreScheda scheda) throws IOException {
        List<String> righe = leggiRighe(file);
        int caricati = 0;
        List<String> avvisi = new ArrayList<>();

        for (int i = 0; i < righe.size(); i++) {
            String riga = righe.get(i).strip();
            if (riga.isEmpty() || riga.startsWith(INIZIO_COMMENTO)) {
                continue;
            }
            int numeroRiga = i + 1;
            if (scheda.isPiena()) {
                avvisi.add("Riga " + numeroRiga + " e seguenti: la scheda è piena (capacità massima: "
                        + scheda.getCapacita() + ").");
                break;
            }
            try {
                scheda.aggiungiEsercizio(deserializza(riga));
                caricati++;
            } catch (IllegalArgumentException e) {
                avvisi.add("Riga " + numeroRiga + ": " + e.getMessage());
            }
        }
        return new RisultatoCaricamento(caricati, avvisi);
    }

    /**
     * Converte un esercizio nella riga di testo che lo rappresenta nel file.
     *
     * @param esercizio esercizio da convertire
     * @return la riga corrispondente, ad esempio {@code "PESI;Panca piana;Petto;4;8;80.0"}
     * @throws IllegalArgumentException se il tipo di esercizio non è supportato
     */
    static String serializza(Esercizio esercizio) {
        if (esercizio instanceof EsercizioPesi pesi) {
            return String.join(SEPARATORE,
                    TIPO_PESI,
                    pesi.getNome(),
                    pesi.getGruppoMuscolare(),
                    String.valueOf(pesi.getSerie()),
                    String.valueOf(pesi.getRipetizioni()),
                    String.valueOf(pesi.getCarico()));
        }
        if (esercizio instanceof EsercizioCardio cardio) {
            return String.join(SEPARATORE,
                    TIPO_CARDIO,
                    cardio.getNome(),
                    String.valueOf(cardio.getMinuti()),
                    String.valueOf(cardio.getZonaCardio().getNumero()));
        }
        throw new IllegalArgumentException(
                "Tipo di esercizio non supportato: " + esercizio.getClass().getSimpleName());
    }

    /**
     * Ricostruisce un esercizio a partire da una riga del file.
     *
     * @param riga riga da interpretare
     * @return l'esercizio descritto dalla riga
     * @throws IllegalArgumentException se la riga non è valida; il messaggio spiega il motivo
     */
    static Esercizio deserializza(String riga) {
        // split() scarta i campi vuoti finali: così sono valide anche le righe salvate dalla v1,
        // che terminavano con un ';' superfluo (es. "PESI;Panca;Petto;4;8;80.0;").
        String[] campi = riga.split(Pattern.quote(SEPARATORE));
        if (campi.length == 0 || campi[0].isBlank()) {
            throw new IllegalArgumentException("Tipo di esercizio mancante.");
        }
        String tipo = campi[0].strip().toUpperCase(Locale.ROOT);
        return switch (tipo) {
            case TIPO_PESI -> creaEsercizioPesi(campi);
            case TIPO_CARDIO -> creaEsercizioCardio(campi);
            default -> throw new IllegalArgumentException(
                    "Tipo di esercizio sconosciuto \"" + campi[0].strip() + "\" (ammessi: "
                            + TIPO_PESI + ", " + TIPO_CARDIO + ").");
        };
    }

    private static EsercizioPesi creaEsercizioPesi(String[] campi) {
        verificaNumeroCampi(campi, CAMPI_PESI, TIPO_PESI);
        return new EsercizioPesi(
                campi[1],
                campi[2],
                interpretaIntero(campi[3], "le serie"),
                interpretaIntero(campi[4], "le ripetizioni"),
                interpretaDecimale(campi[5], "il carico"));
    }

    private static EsercizioCardio creaEsercizioCardio(String[] campi) {
        verificaNumeroCampi(campi, CAMPI_CARDIO, TIPO_CARDIO);
        return new EsercizioCardio(
                campi[1],
                interpretaIntero(campi[2], "i minuti"),
                ZonaCardio.daNumero(interpretaIntero(campi[3], "la zona cardio")));
    }

    private static void verificaNumeroCampi(String[] campi, int attesi, String tipo) {
        if (campi.length != attesi) {
            throw new IllegalArgumentException("Un esercizio " + tipo + " deve avere " + attesi
                    + " campi separati da '" + SEPARATORE + "', trovati " + campi.length + ".");
        }
    }

    private static int interpretaIntero(String testo, String campo) {
        try {
            return Integer.parseInt(testo.strip());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Valore non valido per " + campo + ": \"" + testo.strip() + "\" non è un numero intero.");
        }
    }

    private static double interpretaDecimale(String testo, String campo) {
        try {
            return FormatoNumeri.interpretaDecimale(testo);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Valore non valido per " + campo + ": \"" + testo.strip() + "\" non è un numero.");
        }
    }

    /**
     * Legge tutte le righe del file prima di elaborarle, così un errore di lettura
     * non lascia la scheda caricata a metà.
     */
    private static List<String> leggiRighe(Path file) throws IOException {
        List<String> righe = new ArrayList<>();
        // A differenza di Files.readAllLines, InputStreamReader sostituisce i byte non validi in UTF-8
        // invece di interrompere la lettura: un file salvato con un'altra codifica resta leggibile.
        try (BufferedReader lettore = new BufferedReader(
                new InputStreamReader(Files.newInputStream(file), StandardCharsets.UTF_8))) {
            String riga;
            while ((riga = lettore.readLine()) != null) {
                righe.add(riga);
            }
        }
        if (!righe.isEmpty() && righe.get(0).startsWith(BOM)) {
            righe.set(0, righe.get(0).substring(BOM.length()));
        }
        return righe;
    }
}
