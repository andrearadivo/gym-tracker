package io.github.andrearadivo.gymtracker.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Funzioni di utilità per mostrare e interpretare i numeri decimali
 * secondo le convenzioni italiane (virgola come separatore decimale).
 */
public final class FormatoNumeri {

    private static final int CIFRE_DECIMALI = 2;

    private FormatoNumeri() {
        // Classe di utilità: non va istanziata.
    }

    /**
     * Formatta un numero con al massimo due cifre decimali, senza zeri superflui
     * e con la virgola come separatore decimale.
     * <p>
     * Esempi: {@code 80.0 -> "80"}, {@code 82.5 -> "82,5"},
     * {@code 37.199999999999996 -> "37,2"}.
     *
     * @param valore numero da formattare
     * @return il numero formattato
     */
    public static String formatta(double valore) {
        if (!Double.isFinite(valore)) {
            return String.valueOf(valore);
        }
        return BigDecimal.valueOf(valore)
                .setScale(CIFRE_DECIMALI, RoundingMode.HALF_UP)
                .stripTrailingZeros()
                .toPlainString()
                .replace('.', ',');
    }

    /**
     * Interpreta un numero decimale scritto con la virgola o con il punto
     * (ad esempio {@code "82,5"} oppure {@code "82.5"}).
     *
     * @param testo testo da interpretare
     * @return il numero rappresentato dal testo
     * @throws NumberFormatException se il testo non rappresenta un numero finito
     */
    public static double interpretaDecimale(String testo) {
        double valore = Double.parseDouble(testo.strip().replace(',', '.'));
        if (!Double.isFinite(valore)) {
            throw new NumberFormatException("Valore non finito: " + testo);
        }
        return valore;
    }
}
