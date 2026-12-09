package io.github.andrearadivo.gymtracker.model;

/**
 * Zone di intensità cardio, definite come percentuale della frequenza cardiaca massima (FC max).
 * <p>
 * A ogni zona è associato un coefficiente di sforzo: più la zona è intensa,
 * più un minuto di attività pesa sul volume dell'allenamento.
 */
public enum ZonaCardio {

    ZONA_1(1, "Recupero attivo", 50, 60, 0.8),
    ZONA_2(2, "Fondo aerobico", 60, 70, 1.0),
    ZONA_3(3, "Ritmo medio", 70, 80, 1.2),
    ZONA_4(4, "Soglia anaerobica", 80, 90, 1.5),
    ZONA_5(5, "Massimale", 90, 100, 2.0);

    private final int numero;
    private final String descrizione;
    private final int percentualeFcMinima;
    private final int percentualeFcMassima;
    private final double coefficiente;

    ZonaCardio(int numero, String descrizione, int percentualeFcMinima, int percentualeFcMassima,
               double coefficiente) {
        this.numero = numero;
        this.descrizione = descrizione;
        this.percentualeFcMinima = percentualeFcMinima;
        this.percentualeFcMassima = percentualeFcMassima;
        this.coefficiente = coefficiente;
    }

    /**
     * Restituisce la zona con il numero indicato.
     *
     * @param numero numero della zona, da 1 a 5
     * @return la zona corrispondente
     * @throws IllegalArgumentException se il numero non corrisponde a nessuna zona
     */
    public static ZonaCardio daNumero(int numero) {
        for (ZonaCardio zona : values()) {
            if (zona.numero == numero) {
                return zona;
            }
        }
        throw new IllegalArgumentException(
                "La zona cardio deve essere compresa tra 1 e " + values().length + " (valore: " + numero + ").");
    }

    public int getNumero() {
        return numero;
    }

    public String getDescrizione() {
        return descrizione;
    }

    public double getCoefficiente() {
        return coefficiente;
    }

    /**
     * @return l'intervallo di frequenza cardiaca della zona, ad esempio {@code "60-70% FC max"}
     */
    public String getIntervalloFc() {
        return percentualeFcMinima + "-" + percentualeFcMassima + "% FC max";
    }

    @Override
    public String toString() {
        return "zona " + numero + " (" + descrizione + ")";
    }
}
