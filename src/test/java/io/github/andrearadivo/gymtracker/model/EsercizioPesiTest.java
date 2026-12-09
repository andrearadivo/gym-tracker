package io.github.andrearadivo.gymtracker.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EsercizioPesiTest {

    private final EsercizioPesi panca = new EsercizioPesi("Panca piana", "Petto", 4, 8, 80);

    @Test
    void ilCostruttoreMemorizzaIValori() {
        assertEquals("Panca piana", panca.getNome());
        assertEquals("Petto", panca.getGruppoMuscolare());
        assertEquals(4, panca.getSerie());
        assertEquals(8, panca.getRipetizioni());
        assertEquals(80, panca.getCarico());
    }

    @Test
    void ilVolumeEIlNumeroTotaleDiRipetizioni() {
        assertEquals(32, panca.calcolaVolume());
    }

    @Test
    void ilTonnellaggioTieneContoDelCarico() {
        assertEquals(2560, panca.calcolaTonnellaggio());
    }

    @Test
    void ilVolumeNonVaInOverflowConNumeriGrandi() {
        EsercizioPesi esercizio = new EsercizioPesi("Test", "Test", 100_000, 100_000, 1);

        assertEquals(1e10, esercizio.calcolaVolume());
    }

    @Test
    void aggiungiCaricoSenzaArgomentiAggiungeIlMicroCaricoStandard() {
        panca.aggiungiCarico();

        assertEquals(80 + EsercizioPesi.MICRO_CARICO_KG, panca.getCarico());
    }

    @Test
    void aggiungiCaricoAccettaVariazioniPositiveENegative() {
        panca.aggiungiCarico(10);
        assertEquals(90, panca.getCarico());

        panca.aggiungiCarico(-90);
        assertEquals(0, panca.getCarico());
    }

    @Test
    void aggiungiCaricoRifiutaUnCaricoFinaleNegativoELasciaIlCaricoInvariato() {
        assertThrows(IllegalArgumentException.class, () -> panca.aggiungiCarico(-80.5));

        assertEquals(80, panca.getCarico());
    }

    @Test
    void ilCaricoPuoEssereZeroPerGliEserciziACorpoLibero() {
        EsercizioPesi trazioni = new EsercizioPesi("Trazioni", "Dorso", 4, 6, 0);

        assertEquals(0, trazioni.calcolaTonnellaggio());
    }

    @ParameterizedTest
    @CsvSource({"0, 8", "-1, 8", "4, 0", "4, -5"})
    void ilCostruttoreRifiutaSerieERipetizioniNonPositive(int serie, int ripetizioni) {
        assertThrows(IllegalArgumentException.class,
                () -> new EsercizioPesi("Panca piana", "Petto", serie, ripetizioni, 80));
    }

    @ParameterizedTest
    @ValueSource(doubles = {-0.5, Double.NaN, Double.POSITIVE_INFINITY})
    void ilCostruttoreRifiutaCarichiNonValidi(double carico) {
        assertThrows(IllegalArgumentException.class,
                () -> new EsercizioPesi("Panca piana", "Petto", 4, 8, carico));
    }

    @Test
    void ilCostruttoreRifiutaNomiEGruppiMuscolariNonValidi() {
        assertThrows(IllegalArgumentException.class, () -> new EsercizioPesi(" ", "Petto", 4, 8, 80));
        assertThrows(IllegalArgumentException.class, () -> new EsercizioPesi("Panca", "Pet;to", 4, 8, 80));
    }

    @Test
    void iSetterAccettanoValoriValidiERifiutanoQuelliNonValidi() {
        panca.setSerie(5);
        panca.setRipetizioni(5);
        panca.setCarico(100);
        assertEquals(25, panca.calcolaVolume());
        assertEquals(2500, panca.calcolaTonnellaggio());

        assertThrows(IllegalArgumentException.class, () -> panca.setSerie(0));
        assertThrows(IllegalArgumentException.class, () -> panca.setRipetizioni(-3));
        assertThrows(IllegalArgumentException.class, () -> panca.setCarico(-1));
        assertEquals(2500, panca.calcolaTonnellaggio());
    }

    @Test
    void toStringDescriveLEsercizio() {
        assertEquals("Panca piana [Petto] -> 4x8 @ 80 kg", panca.toString());
    }

    @Test
    void toStringUsaLaVirgolaPerICarichiDecimali() {
        panca.aggiungiCarico();

        assertEquals("Panca piana [Petto] -> 4x8 @ 82,5 kg", panca.toString());
    }
}
