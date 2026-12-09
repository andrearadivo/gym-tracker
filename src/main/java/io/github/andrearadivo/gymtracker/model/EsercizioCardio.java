package io.github.andrearadivo.gymtracker.model;

import java.util.Objects;

/**
 * Esercizio cardiovascolare: corsa, bici, vogatore, ellittica...
 * <p>
 * Il volume è dato dai minuti di attività moltiplicati per il coefficiente di sforzo
 * della zona cardio in cui si è svolta la maggior parte dell'esercizio.
 */
public class EsercizioCardio extends Esercizio {

    /** Gruppo muscolare assegnato a tutti gli esercizi cardio. */
    public static final String GRUPPO_CARDIO = "Cardio";

    private int minuti;
    private ZonaCardio zonaCardio;

    /**
     * Crea un esercizio cardio.
     *
     * @param nome       nome dell'esercizio
     * @param minuti     durata in minuti, maggiore di zero
     * @param zonaCardio zona cardio in cui si è svolta la maggior parte dell'esercizio
     * @throws IllegalArgumentException se uno dei valori non è valido
     */
    public EsercizioCardio(String nome, int minuti, ZonaCardio zonaCardio) {
        super(nome, GRUPPO_CARDIO);
        this.minuti = validaPositivo(minuti, "La durata in minuti");
        this.zonaCardio = Objects.requireNonNull(zonaCardio, "La zona cardio è obbligatoria.");
    }

    public int getMinuti() {
        return minuti;
    }

    /**
     * @param minuti nuova durata in minuti, maggiore di zero
     * @throws IllegalArgumentException se il valore non è valido
     */
    public void setMinuti(int minuti) {
        this.minuti = validaPositivo(minuti, "La durata in minuti");
    }

    public ZonaCardio getZonaCardio() {
        return zonaCardio;
    }

    public void setZonaCardio(ZonaCardio zonaCardio) {
        this.zonaCardio = Objects.requireNonNull(zonaCardio, "La zona cardio è obbligatoria.");
    }

    /**
     * Calcola il volume come minuti × coefficiente di sforzo della zona cardio.
     *
     * @return il volume dell'esercizio
     */
    @Override
    public double calcolaVolume() {
        return minuti * zonaCardio.getCoefficiente();
    }

    @Override
    public String toString() {
        return super.toString() + " -> " + minuti + " min in " + zonaCardio;
    }
}
