package io.github.andrearadivo.gymtracker.persistence;

import java.util.List;

/**
 * Esito del caricamento di una scheda da file.
 *
 * @param eserciziCaricati numero di esercizi aggiunti alla scheda
 * @param avvisi           una descrizione per ogni riga scartata, con il relativo numero di riga;
 *                         vuota se tutte le righe del file erano valide
 */
public record RisultatoCaricamento(int eserciziCaricati, List<String> avvisi) {

    public RisultatoCaricamento {
        avvisi = List.copyOf(avvisi);
    }
}
