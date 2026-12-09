package io.github.andrearadivo.gymtracker.model;

/**
 * Esercizio generico di una scheda di allenamento.
 * <p>
 * Definisce le caratteristiche comuni a tutti gli esercizi (nome e gruppo muscolare)
 * e obbliga ogni sottoclasse a stabilire come si calcola il proprio volume di lavoro,
 * tramite il metodo astratto {@link #calcolaVolume()}.
 * <p>
 * Il nome identifica l'esercizio all'interno della scheda, per questo è immutabile.
 */
public abstract class Esercizio {

    /**
     * Carattere riservato: separa i campi nel file di salvataggio,
     * quindi non può comparire nei campi di testo.
     */
    public static final String CARATTERE_RISERVATO = ";";

    private final String nome;
    private String gruppoMuscolare;

    /**
     * Crea un esercizio.
     *
     * @param nome            nome dell'esercizio
     * @param gruppoMuscolare gruppo muscolare coinvolto principalmente
     * @throws IllegalArgumentException se un campo è vuoto o contiene il carattere riservato
     */
    protected Esercizio(String nome, String gruppoMuscolare) {
        this.nome = validaTesto(nome, "Il nome");
        this.gruppoMuscolare = validaTesto(gruppoMuscolare, "Il gruppo muscolare");
    }

    public String getNome() {
        return nome;
    }

    public String getGruppoMuscolare() {
        return gruppoMuscolare;
    }

    /**
     * Modifica il gruppo muscolare.
     *
     * @param gruppoMuscolare nuovo gruppo muscolare
     * @throws IllegalArgumentException se il testo è vuoto o contiene il carattere riservato
     */
    public void setGruppoMuscolare(String gruppoMuscolare) {
        this.gruppoMuscolare = validaTesto(gruppoMuscolare, "Il gruppo muscolare");
    }

    /**
     * Calcola il volume di lavoro dell'esercizio.
     * Ogni tipo di esercizio lo calcola a modo suo: è il punto in cui entra in gioco
     * il polimorfismo.
     *
     * @return il volume di lavoro
     */
    public abstract double calcolaVolume();

    /**
     * Verifica che un campo di testo sia valido e lo restituisce senza spazi iniziali e finali.
     * È pubblico perché anche l'interfaccia lo usa per validare l'input appena viene inserito.
     *
     * @param valore      testo da validare
     * @param descrizione descrizione del campo, usata come soggetto del messaggio di errore
     *                    (ad esempio {@code "Il nome"})
     * @return il testo senza spazi iniziali e finali
     * @throws IllegalArgumentException se il testo è vuoto o contiene il carattere riservato
     */
    public static String validaTesto(String valore, String descrizione) {
        if (valore == null || valore.isBlank()) {
            throw new IllegalArgumentException(descrizione + " non può essere vuoto.");
        }
        if (valore.contains(CARATTERE_RISERVATO)) {
            throw new IllegalArgumentException(
                    descrizione + " non può contenere il carattere '" + CARATTERE_RISERVATO + "'.");
        }
        return valore.strip();
    }

    /**
     * Verifica che un numero intero sia maggiore di zero.
     *
     * @param valore      numero da validare
     * @param descrizione descrizione del valore, usata come soggetto del messaggio di errore
     * @return il valore stesso, se valido
     * @throws IllegalArgumentException se il valore è minore o uguale a zero
     */
    protected static int validaPositivo(int valore, String descrizione) {
        if (valore <= 0) {
            throw new IllegalArgumentException(
                    descrizione + " deve essere maggiore di zero (valore: " + valore + ").");
        }
        return valore;
    }

    @Override
    public String toString() {
        return nome + " [" + gruppoMuscolare + "]";
    }
}
