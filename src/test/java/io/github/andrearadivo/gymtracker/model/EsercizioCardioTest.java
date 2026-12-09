package io.github.andrearadivo.gymtracker.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EsercizioCardioTest {

    private final EsercizioCardio corsa = new EsercizioCardio("Corsa", 30, ZonaCardio.ZONA_2);

    @ParameterizedTest
    @CsvSource({"1, 24", "2, 30", "3, 36", "4, 45", "5, 60"})
    void ilVolumeSonoIMinutiPerIlCoefficienteDellaZona(int zona, double volumeAtteso) {
        EsercizioCardio esercizio = new EsercizioCardio("Corsa", 30, ZonaCardio.daNumero(zona));

        assertEquals(volumeAtteso, esercizio.calcolaVolume(), 1e-9);
    }

    @Test
    void ilGruppoMuscolareDiUnEsercizioCardioECardio() {
        assertEquals(EsercizioCardio.GRUPPO_CARDIO, corsa.getGruppoMuscolare());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -10})
    void ilCostruttoreRifiutaDurateNonPositive(int minuti) {
        assertThrows(IllegalArgumentException.class, () -> new EsercizioCardio("Corsa", minuti, ZonaCardio.ZONA_2));
    }

    @Test
    void ilCostruttoreRichiedeUnaZonaCardio() {
        assertThrows(NullPointerException.class, () -> new EsercizioCardio("Corsa", 30, null));
    }

    @Test
    void iSetterAggiornanoIlVolumeERifiutanoValoriNonValidi() {
        corsa.setMinuti(40);
        corsa.setZonaCardio(ZonaCardio.ZONA_5);
        assertEquals(80, corsa.calcolaVolume(), 1e-9);

        assertThrows(IllegalArgumentException.class, () -> corsa.setMinuti(0));
        assertThrows(NullPointerException.class, () -> corsa.setZonaCardio(null));
        assertEquals(80, corsa.calcolaVolume(), 1e-9);
    }

    @Test
    void toStringDescriveLEsercizio() {
        assertEquals("Corsa [Cardio] -> 30 min in zona 2 (Fondo aerobico)", corsa.toString());
    }
}
