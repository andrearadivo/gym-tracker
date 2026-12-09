package io.github.andrearadivo.gymtracker.ui;

import io.github.andrearadivo.gymtracker.util.FormatoNumeri;

import java.io.PrintStream;
import java.util.Locale;
import java.util.Objects;
import java.util.Scanner;
import java.util.function.Function;

/**
 * Legge e valida l'input dell'utente da console.
 * <p>
 * Ogni metodo ripete la richiesta finché l'utente non inserisce un valore valido,
 * mostrando ogni volta il motivo dell'errore. Il ciclo di lettura e validazione
 * è scritto una sola volta, in {@link #leggiValore(String, Function)}: gli altri
 * metodi si limitano a fornire la regola di conversione del proprio tipo di dato.
 */
public class LettoreInput {

    private final Scanner scanner;
    private final PrintStream out;

    /**
     * @param scanner sorgente da cui leggere l'input
     * @param out     stream su cui mostrare le richieste e i messaggi di errore
     */
    public LettoreInput(Scanner scanner, PrintStream out) {
        this.scanner = Objects.requireNonNull(scanner);
        this.out = Objects.requireNonNull(out);
    }

    /**
     * Mostra il messaggio, legge una riga e la converte con la funzione indicata.
     * Se la conversione lancia una {@link IllegalArgumentException}, ne mostra il messaggio
     * come errore e ripete la richiesta.
     *
     * @param messaggio    richiesta mostrata all'utente
     * @param convertitore funzione che valida la riga letta (già privata degli spazi iniziali
     *                     e finali) e la converte nel tipo desiderato
     * @param <T>          tipo del valore restituito
     * @return il primo valore valido inserito dall'utente
     * @throws InputTerminatoException se l'input termina prima che venga inserito un valore valido
     */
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

    /**
     * Legge un testo non vuoto.
     *
     * @param messaggio richiesta mostrata all'utente
     * @return il testo inserito, senza spazi iniziali e finali
     */
    public String leggiTesto(String messaggio) {
        return leggiValore(messaggio, testo -> {
            if (testo.isEmpty()) {
                throw new IllegalArgumentException("Il testo non può essere vuoto.");
            }
            return testo;
        });
    }

    /**
     * Legge un numero intero compreso tra {@code minimo} e {@code massimo}, estremi inclusi.
     *
     * @param messaggio richiesta mostrata all'utente
     * @param minimo    valore minimo ammesso
     * @param massimo   valore massimo ammesso ({@link Integer#MAX_VALUE} per non porre limiti)
     * @return il numero inserito
     */
    public int leggiIntero(String messaggio, int minimo, int massimo) {
        String intervallo = massimo == Integer.MAX_VALUE
                ? "maggiore o uguale a " + minimo
                : "compreso tra " + minimo + " e " + massimo;
        String errore = "Inserire un numero intero " + intervallo + ".";
        return leggiValore(messaggio, testo -> {
            try {
                int valore = Integer.parseInt(testo);
                if (valore >= minimo && valore <= massimo) {
                    return valore;
                }
            } catch (NumberFormatException e) {
                // Stesso messaggio per testo non numerico e per numero fuori intervallo.
            }
            throw new IllegalArgumentException(errore);
        });
    }

    /**
     * Legge un numero decimale maggiore o uguale a {@code minimo}.
     * Come separatore decimale si possono usare sia la virgola sia il punto.
     *
     * @param messaggio richiesta mostrata all'utente
     * @param minimo    valore minimo ammesso
     * @return il numero inserito
     */
    public double leggiDecimale(String messaggio, double minimo) {
        String errore = "Inserire un numero maggiore o uguale a " + FormatoNumeri.formatta(minimo) + ".";
        return leggiValore(messaggio, testo -> {
            try {
                double valore = FormatoNumeri.interpretaDecimale(testo);
                if (valore >= minimo) {
                    return valore;
                }
            } catch (NumberFormatException e) {
                // Stesso messaggio per testo non numerico e per numero troppo piccolo.
            }
            throw new IllegalArgumentException(errore);
        });
    }

    /**
     * Pone una domanda a cui rispondere sì o no.
     *
     * @param domanda domanda mostrata all'utente (viene aggiunto {@code " (s/n): "})
     * @return {@code true} se l'utente risponde sì, {@code false} se risponde no
     */
    public boolean leggiConferma(String domanda) {
        return leggiValore(domanda + " (s/n): ", testo -> switch (testo.toLowerCase(Locale.ROOT)) {
            case "s", "si", "sì", "y", "yes" -> true;
            case "n", "no" -> false;
            default -> throw new IllegalArgumentException("Rispondere 's' per sì oppure 'n' per no.");
        });
    }

    private String leggiRiga(String messaggio) {
        out.print(messaggio);
        out.flush();
        if (!scanner.hasNextLine()) {
            throw new InputTerminatoException();
        }
        return scanner.nextLine().strip();
    }
}
