package io.github.andrearadivo.gymtracker.service;

import io.github.andrearadivo.gymtracker.model.Esercizio;
import io.github.andrearadivo.gymtracker.model.EsercizioPesi;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Scheda di allenamento: contiene gli esercizi della sessione e ne gestisce la logica.
 * <p>
 * Gli esercizi sono memorizzati in un array a capacità fissa gestito "a mano"
 * (inserimento in coda, rimozione con scalamento degli elementi, ricerca lineare),
 * incapsulato in modo che nessun'altra classe possa accedervi direttamente.
 * <p>
 * Il nome di un esercizio lo identifica: nella scheda non possono esserci due esercizi
 * con lo stesso nome (il confronto non distingue maiuscole e minuscole).
 * <p>
 * La classe non stampa nulla: comunica gli esiti con i valori restituiti e con le eccezioni,
 * lasciando all'interfaccia utente la scelta di cosa mostrare.
 */
public class GestoreScheda {

    /** Numero massimo di esercizi di una scheda creata con il costruttore predefinito. */
    public static final int CAPACITA_PREDEFINITA = 100;

    private static final int NON_TROVATO = -1;

    private final Esercizio[] esercizi;
    private int contatore;

    /**
     * Crea una scheda vuota che può contenere fino a {@value #CAPACITA_PREDEFINITA} esercizi.
     */
    public GestoreScheda() {
        this(CAPACITA_PREDEFINITA);
    }

    /**
     * Crea una scheda vuota con la capacità indicata.
     *
     * @param capacita numero massimo di esercizi, maggiore di zero
     * @throws IllegalArgumentException se la capacità non è positiva
     */
    public GestoreScheda(int capacita) {
        if (capacita <= 0) {
            throw new IllegalArgumentException("La capacità della scheda deve essere maggiore di zero.");
        }
        esercizi = new Esercizio[capacita];
    }

    /**
     * Aggiunge un esercizio in coda alla scheda.
     *
     * @param esercizio esercizio da aggiungere
     * @throws IllegalStateException    se la scheda è piena
     * @throws IllegalArgumentException se esiste già un esercizio con lo stesso nome
     */
    public void aggiungiEsercizio(Esercizio esercizio) {
        Objects.requireNonNull(esercizio, "L'esercizio da aggiungere non può essere null.");
        if (isPiena()) {
            throw new IllegalStateException("La scheda è piena (capacità massima: " + esercizi.length + ").");
        }
        Optional<Esercizio> esistente = cercaEsercizio(esercizio.getNome());
        if (esistente.isPresent()) {
            throw new IllegalArgumentException(
                    "Nella scheda c'è già un esercizio chiamato \"" + esistente.get().getNome() + "\".");
        }
        esercizi[contatore] = esercizio;
        contatore++;
    }

    /**
     * Elimina l'esercizio con il nome indicato.
     *
     * @param nome nome dell'esercizio (maiuscole e minuscole sono equivalenti)
     * @return {@code true} se l'esercizio è stato eliminato, {@code false} se non era presente
     */
    public boolean eliminaEsercizio(String nome) {
        int indice = indiceDi(nome);
        if (indice == NON_TROVATO) {
            return false;
        }
        // Scala di una posizione a sinistra gli esercizi successivi, per non lasciare buchi nell'array.
        for (int i = indice; i < contatore - 1; i++) {
            esercizi[i] = esercizi[i + 1];
        }
        contatore--;
        esercizi[contatore] = null; // l'ultima cella è ora libera: rimuove il riferimento duplicato
        return true;
    }

    /**
     * Rimuove tutti gli esercizi dalla scheda.
     */
    public void svuota() {
        for (int i = 0; i < contatore; i++) {
            esercizi[i] = null;
        }
        contatore = 0;
    }

    /**
     * Cerca un esercizio per nome.
     *
     * @param nome nome dell'esercizio (maiuscole e minuscole sono equivalenti)
     * @return l'esercizio trovato, oppure un {@link Optional} vuoto se non è presente
     */
    public Optional<Esercizio> cercaEsercizio(String nome) {
        int indice = indiceDi(nome);
        return indice == NON_TROVATO ? Optional.empty() : Optional.of(esercizi[indice]);
    }

    /**
     * @param nome nome dell'esercizio (maiuscole e minuscole sono equivalenti)
     * @return {@code true} se nella scheda c'è un esercizio con quel nome
     */
    public boolean contiene(String nome) {
        return indiceDi(nome) != NON_TROVATO;
    }

    /**
     * Calcola il volume totale della sessione, sommando il volume di ogni esercizio.
     * Ogni esercizio calcola il proprio volume in base al suo tipo (polimorfismo).
     *
     * @return il volume totale, 0 se la scheda è vuota
     */
    public double calcolaVolumeTotale() {
        double volumeTotale = 0;
        for (int i = 0; i < contatore; i++) {
            volumeTotale += esercizi[i].calcolaVolume();
        }
        return volumeTotale;
    }

    /**
     * Calcola il tonnellaggio totale della sessione, cioè i kg sollevati negli esercizi con i pesi.
     *
     * @return il tonnellaggio totale in kg, 0 se non ci sono esercizi con i pesi
     */
    public double calcolaTonnellaggioTotale() {
        double tonnellaggioTotale = 0;
        for (int i = 0; i < contatore; i++) {
            if (esercizi[i] instanceof EsercizioPesi esercizioPesi) {
                tonnellaggioTotale += esercizioPesi.calcolaTonnellaggio();
            }
        }
        return tonnellaggioTotale;
    }

    /**
     * @param indice posizione dell'esercizio, da 0 a {@code getNumeroEsercizi() - 1}
     * @return l'esercizio in quella posizione
     * @throws IndexOutOfBoundsException se l'indice non corrisponde a un esercizio
     */
    public Esercizio getEsercizio(int indice) {
        Objects.checkIndex(indice, contatore);
        return esercizi[indice];
    }

    /**
     * @return gli esercizi della scheda, nell'ordine di inserimento, in una lista non modificabile
     */
    public List<Esercizio> getEsercizi() {
        return List.of(Arrays.copyOf(esercizi, contatore));
    }

    public int getNumeroEsercizi() {
        return contatore;
    }

    public int getCapacita() {
        return esercizi.length;
    }

    public boolean isVuota() {
        return contatore == 0;
    }

    public boolean isPiena() {
        return contatore == esercizi.length;
    }

    /**
     * Restituisce la posizione dell'esercizio con il nome indicato (ricerca lineare).
     *
     * @return l'indice dell'esercizio, oppure {@link #NON_TROVATO}
     */
    private int indiceDi(String nome) {
        if (nome == null) {
            return NON_TROVATO;
        }
        String nomeCercato = nome.strip();
        for (int i = 0; i < contatore; i++) {
            if (esercizi[i].getNome().equalsIgnoreCase(nomeCercato)) {
                return i;
            }
        }
        return NON_TROVATO;
    }
}
