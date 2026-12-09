package io.github.andrearadivo.gymtracker.model;

import io.github.andrearadivo.gymtracker.util.FormatoNumeri;

/**
 * Esercizio con sovraccarico: bilanciere, manubri, macchine o corpo libero.
 * <p>
 * Il volume è il numero totale di ripetizioni (serie × ripetizioni),
 * mentre il tonnellaggio tiene conto anche del carico sollevato.
 */
public class EsercizioPesi extends Esercizio {

    /** Incremento standard del carico, in kg, usato da {@link #aggiungiCarico()}. */
    public static final double MICRO_CARICO_KG = 2.5;

    private int serie;
    private int ripetizioni;
    private double carico;

    /**
     * Crea un esercizio con i pesi.
     *
     * @param nome            nome dell'esercizio
     * @param gruppoMuscolare gruppo muscolare coinvolto principalmente
     * @param serie           numero di serie, maggiore di zero
     * @param ripetizioni     ripetizioni per serie, maggiore di zero
     * @param carico          carico in kg: può essere 0 per gli esercizi a corpo libero
     * @throws IllegalArgumentException se uno dei valori non è valido
     */
    public EsercizioPesi(String nome, String gruppoMuscolare, int serie, int ripetizioni, double carico) {
        super(nome, gruppoMuscolare);
        this.serie = validaPositivo(serie, "Il numero di serie");
        this.ripetizioni = validaPositivo(ripetizioni, "Il numero di ripetizioni");
        this.carico = validaCarico(carico);
    }

    public int getSerie() {
        return serie;
    }

    /**
     * @param serie nuovo numero di serie, maggiore di zero
     * @throws IllegalArgumentException se il valore non è valido
     */
    public void setSerie(int serie) {
        this.serie = validaPositivo(serie, "Il numero di serie");
    }

    public int getRipetizioni() {
        return ripetizioni;
    }

    /**
     * @param ripetizioni nuovo numero di ripetizioni per serie, maggiore di zero
     * @throws IllegalArgumentException se il valore non è valido
     */
    public void setRipetizioni(int ripetizioni) {
        this.ripetizioni = validaPositivo(ripetizioni, "Il numero di ripetizioni");
    }

    public double getCarico() {
        return carico;
    }

    /**
     * @param carico nuovo carico in kg, maggiore o uguale a zero
     * @throws IllegalArgumentException se il valore non è valido
     */
    public void setCarico(double carico) {
        this.carico = validaCarico(carico);
    }

    /**
     * Aumenta il carico del micro-carico standard ({@value #MICRO_CARICO_KG} kg).
     */
    public void aggiungiCarico() {
        aggiungiCarico(MICRO_CARICO_KG);
    }

    /**
     * Varia il carico della quantità indicata (overloading di {@link #aggiungiCarico()}).
     *
     * @param kgExtra kg da aggiungere: un valore negativo riduce il carico
     * @throws IllegalArgumentException se il carico risultante sarebbe negativo
     */
    public void aggiungiCarico(double kgExtra) {
        double nuovoCarico = carico + kgExtra;
        if (nuovoCarico < 0) {
            throw new IllegalArgumentException("La variazione porterebbe il carico sotto zero (carico attuale: "
                    + FormatoNumeri.formatta(carico) + " kg).");
        }
        setCarico(nuovoCarico);
    }

    /**
     * Calcola il volume come numero totale di ripetizioni: serie × ripetizioni.
     *
     * @return il volume dell'esercizio
     */
    @Override
    public double calcolaVolume() {
        // Il cast a double evita l'overflow della moltiplicazione tra interi.
        return (double) serie * ripetizioni;
    }

    /**
     * Calcola il tonnellaggio, cioè i kg complessivamente sollevati: serie × ripetizioni × carico.
     *
     * @return il tonnellaggio in kg
     */
    public double calcolaTonnellaggio() {
        return calcolaVolume() * carico;
    }

    @Override
    public String toString() {
        return super.toString() + " -> " + serie + "x" + ripetizioni
                + " @ " + FormatoNumeri.formatta(carico) + " kg";
    }

    private static double validaCarico(double carico) {
        if (!Double.isFinite(carico) || carico < 0) {
            throw new IllegalArgumentException("Il carico deve essere maggiore o uguale a zero (valore: "
                    + FormatoNumeri.formatta(carico) + ").");
        }
        return carico;
    }
}
