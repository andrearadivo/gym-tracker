package io.github.andrearadivo.gymtracker.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ZonaCardioTest {

    @ParameterizedTest
    @EnumSource(ZonaCardio.class)
    void daNumeroRestituisceLaZonaConQuelNumero(ZonaCardio zona) {
        assertSame(zona, ZonaCardio.daNumero(zona.getNumero()));
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 6})
    void daNumeroRifiutaINumeriFuoriIntervallo(int numero) {
        IllegalArgumentException errore = assertThrows(IllegalArgumentException.class,
                () -> ZonaCardio.daNumero(numero));

        assertEquals("La zona cardio deve essere compresa tra 1 e 5 (valore: " + numero + ").", errore.getMessage());
    }

    @Test
    void leZoneSonoNumerateDaUnoACinqueInOrdine() {
        ZonaCardio[] zone = ZonaCardio.values();

        assertEquals(5, zone.length);
        for (int i = 0; i < zone.length; i++) {
            assertEquals(i + 1, zone[i].getNumero());
        }
    }

    @Test
    void ilCoefficienteCresceConLIntensitaDellaZona() {
        ZonaCardio[] zone = ZonaCardio.values();

        for (int i = 1; i < zone.length; i++) {
            assertTrue(zone[i].getCoefficiente() > zone[i - 1].getCoefficiente(),
                    zone[i] + " dovrebbe avere un coefficiente maggiore di " + zone[i - 1]);
        }
    }

    @Test
    void ogniZonaSiDescriveConNumeroENome() {
        assertEquals("zona 2 (Fondo aerobico)", ZonaCardio.ZONA_2.toString());
        assertEquals("60-70% FC max", ZonaCardio.ZONA_2.getIntervalloFc());
        assertEquals("Fondo aerobico", ZonaCardio.ZONA_2.getDescrizione());
    }
}
