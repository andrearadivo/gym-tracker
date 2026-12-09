package io.github.andrearadivo.gymtracker.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EsercizioTest {

    @Test
    void validaTestoRimuoveGliSpaziInizialiEFinali() {
        assertEquals("Panca piana", Esercizio.validaTesto("  Panca piana \t", "Il nome"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t"})
    void validaTestoRifiutaITestiVuoti(String testo) {
        IllegalArgumentException errore = assertThrows(IllegalArgumentException.class,
                () -> Esercizio.validaTesto(testo, "Il nome"));

        assertEquals("Il nome non può essere vuoto.", errore.getMessage());
    }

    @Test
    void validaTestoRifiutaIlCarattereRiservatoDelFormatoDiSalvataggio() {
        IllegalArgumentException errore = assertThrows(IllegalArgumentException.class,
                () -> Esercizio.validaTesto("Panca;piana", "Il nome"));

        assertEquals("Il nome non può contenere il carattere ';'.", errore.getMessage());
    }

    @Test
    void ilGruppoMuscolareSiPuoModificareSoloConUnValoreValido() {
        EsercizioPesi esercizio = new EsercizioPesi("Hip thrust", "Gambe", 4, 10, 60);

        esercizio.setGruppoMuscolare(" Glutei ");

        assertEquals("Glutei", esercizio.getGruppoMuscolare());
        assertThrows(IllegalArgumentException.class, () -> esercizio.setGruppoMuscolare(" "));
        assertEquals("Glutei", esercizio.getGruppoMuscolare());
    }
}
