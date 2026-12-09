package io.github.andrearadivo.gymtracker.ui;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Duration;
import java.util.Scanner;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LettoreInputTest {

    private final OutputLimitato output = new OutputLimitato();

    /** Crea un lettore che riceve le righe indicate, come se fossero digitate dall'utente. */
    private LettoreInput lettoreCon(String... righe) {
        String testo = righe.length == 0 ? "" : String.join("\n", righe) + "\n";
        return new LettoreInput(new Scanner(testo), output.comePrintStream());
    }

    private String output() {
        return output.testo();
    }

    private static int occorrenze(String testo, String cercato) {
        return testo.split(Pattern.quote(cercato), -1).length - 1;
    }

    @Test
    void leggiInteroRipeteLaRichiestaFinoAUnValoreValido() {
        LettoreInput input = lettoreCon("abc", "12", "", "5");

        assertEquals(5, input.leggiIntero("Numero: ", 1, 10));
        assertEquals(3, occorrenze(output(), "ERRORE: Inserire un numero intero compreso tra 1 e 10."));
        assertEquals(4, occorrenze(output(), "Numero: "));
    }

    @Test
    void leggiInteroSenzaLimiteSuperioreLoIndicaNelMessaggio() {
        LettoreInput input = lettoreCon("0", " 7 ");

        assertEquals(7, input.leggiIntero("Serie: ", 1, Integer.MAX_VALUE));
        assertTrue(output().contains("ERRORE: Inserire un numero intero maggiore o uguale a 1."));
    }

    @Test
    void leggiDecimaleAccettaLaVirgolaEIlPunto() {
        LettoreInput input = lettoreCon("82,5", "82.5");

        assertEquals(82.5, input.leggiDecimale("Carico: ", 0));
        assertEquals(82.5, input.leggiDecimale("Carico: ", 0));
        assertFalse(output().contains("ERRORE"));
    }

    @Test
    void leggiDecimaleRifiutaTestiNonNumericiEValoriSottoIlMinimo() {
        LettoreInput input = lettoreCon("-1", "dieci", "NaN", "0");

        assertEquals(0, input.leggiDecimale("Carico: ", 0));
        assertEquals(3, occorrenze(output(), "ERRORE: Inserire un numero maggiore o uguale a 0."));
    }

    @Test
    void leggiTestoRifiutaIlTestoVuotoERimuoveGliSpazi() {
        LettoreInput input = lettoreCon("", "   ", "  Panca piana  ");

        assertEquals("Panca piana", input.leggiTesto("Nome: "));
        assertEquals(2, occorrenze(output(), "ERRORE: Il testo non può essere vuoto."));
    }

    @ParameterizedTest
    @ValueSource(strings = {"s", "S", "si", "sì", "SI", "y", "yes"})
    void leggiConfermaRiconosceLeRispostePositive(String risposta) {
        assertTrue(lettoreCon(risposta).leggiConferma("Confermi?"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"n", "N", "no", "NO"})
    void leggiConfermaRiconosceLeRisposteNegative(String risposta) {
        assertFalse(lettoreCon(risposta).leggiConferma("Confermi?"));
    }

    @Test
    void leggiConfermaRipeteLaDomandaConRisposteNonValide() {
        LettoreInput input = lettoreCon("forse", "", "n");

        assertFalse(input.leggiConferma("Eliminare?"));
        assertEquals(3, occorrenze(output(), "Eliminare? (s/n): "));
        assertEquals(2, occorrenze(output(), "ERRORE: Rispondere 's' per sì oppure 'n' per no."));
    }

    @Test
    void leggiValoreMostraIlMessaggioDellEccezioneLanciataDalConvertitore() {
        LettoreInput input = lettoreCon("rosso", "verde");

        String colore = input.leggiValore("Colore: ", testo -> {
            if (!testo.equals("verde")) {
                throw new IllegalArgumentException("Sono ammessi solo colori verdi.");
            }
            return testo;
        });

        assertEquals("verde", colore);
        assertTrue(output().contains("ERRORE: Sono ammessi solo colori verdi."));
    }

    @Test
    void quandoLInputTerminaVieneLanciataInputTerminatoException() {
        LettoreInput input = lettoreCon();

        assertThrows(InputTerminatoException.class, () -> input.leggiIntero("Numero: ", 0, 8));
    }

    @Test
    void lInputTerminatoDopoUnValoreNonValidoNonCausaUnCicloInfinito() {
        // Regressione: nella v1 un input terminato faceva ripetere all'infinito il messaggio di errore.
        LettoreInput input = lettoreCon("abc");

        assertTimeoutPreemptively(Duration.ofSeconds(2),
                () -> assertThrows(InputTerminatoException.class, () -> input.leggiIntero("Numero: ", 0, 8)));
        assertEquals(1, occorrenze(output(), "ERRORE"));
    }
}
