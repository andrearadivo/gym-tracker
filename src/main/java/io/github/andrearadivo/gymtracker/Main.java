package io.github.andrearadivo.gymtracker;

import io.github.andrearadivo.gymtracker.ui.InterfacciaConsole;

import java.util.Scanner;

/**
 * Punto di ingresso di Gym Tracker: crea l'interfaccia a riga di comando e la avvia.
 */
public final class Main {

    private Main() {
        // Contiene solo il metodo main: non va istanziata.
    }

    public static void main(String[] args) {
        try (Scanner tastiera = new Scanner(System.in)) {
            new InterfacciaConsole(tastiera, System.out).avvia();
        }
    }
}
