package io.github.andrearadivo.gymtracker.service;

import io.github.andrearadivo.gymtracker.model.Esercizio;
import io.github.andrearadivo.gymtracker.model.EsercizioCardio;
import io.github.andrearadivo.gymtracker.model.EsercizioPesi;
import io.github.andrearadivo.gymtracker.model.ZonaCardio;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GestoreSchedaTest {

    private final GestoreScheda scheda = new GestoreScheda();
    private final EsercizioPesi panca = new EsercizioPesi("Panca piana", "Petto", 4, 8, 80);
    private final EsercizioPesi squat = new EsercizioPesi("Squat", "Gambe", 5, 5, 100);
    private final EsercizioCardio corsa = new EsercizioCardio("Corsa", 30, ZonaCardio.ZONA_2);

    private void aggiungiTutti(Esercizio... esercizi) {
        for (Esercizio esercizio : esercizi) {
            scheda.aggiungiEsercizio(esercizio);
        }
    }

    @Test
    void unaNuovaSchedaEVuota() {
        assertTrue(scheda.isVuota());
        assertFalse(scheda.isPiena());
        assertEquals(0, scheda.getNumeroEsercizi());
        assertEquals(GestoreScheda.CAPACITA_PREDEFINITA, scheda.getCapacita());
        assertEquals(0, scheda.calcolaVolumeTotale());
        assertEquals(0, scheda.calcolaTonnellaggioTotale());
    }

    @Test
    void gliEserciziVengonoAggiuntiInCodaNellOrdineDiInserimento() {
        aggiungiTutti(panca, squat, corsa);

        assertEquals(3, scheda.getNumeroEsercizi());
        assertEquals(List.of(panca, squat, corsa), scheda.getEsercizi());
        assertSame(squat, scheda.getEsercizio(1));
    }

    @Test
    void nonSiPossonoAggiungereDueEserciziConLoStessoNome() {
        scheda.aggiungiEsercizio(panca);
        EsercizioPesi doppione = new EsercizioPesi("PANCA PIANA", "Petto", 3, 10, 60);

        IllegalArgumentException errore = assertThrows(IllegalArgumentException.class,
                () -> scheda.aggiungiEsercizio(doppione));

        assertEquals("Nella scheda c'è già un esercizio chiamato \"Panca piana\".", errore.getMessage());
        assertEquals(1, scheda.getNumeroEsercizi());
    }

    @Test
    void nonSiPuoAggiungereUnEsercizioNull() {
        assertThrows(NullPointerException.class, () -> scheda.aggiungiEsercizio(null));
    }

    @Test
    void unaSchedaPienaRifiutaNuoviEsercizi() {
        GestoreScheda piccola = new GestoreScheda(2);
        piccola.aggiungiEsercizio(panca);
        piccola.aggiungiEsercizio(squat);

        assertTrue(piccola.isPiena());
        assertThrows(IllegalStateException.class, () -> piccola.aggiungiEsercizio(corsa));
        assertEquals(2, piccola.getNumeroEsercizi());
    }

    @Test
    void laCapacitaDeveEsserePositiva() {
        assertThrows(IllegalArgumentException.class, () -> new GestoreScheda(0));
    }

    @Test
    void eliminareUnEsercizioScalaASinistraQuelliSuccessivi() {
        aggiungiTutti(panca, squat, corsa);

        assertTrue(scheda.eliminaEsercizio("squat"));

        assertEquals(List.of(panca, corsa), scheda.getEsercizi());
        assertSame(corsa, scheda.getEsercizio(1));
        assertThrows(IndexOutOfBoundsException.class, () -> scheda.getEsercizio(2));
    }

    @Test
    void siPossonoEliminareIlPrimoEDLUltimoEsercizio() {
        aggiungiTutti(panca, squat, corsa);

        assertTrue(scheda.eliminaEsercizio("Corsa"));
        assertTrue(scheda.eliminaEsercizio("Panca piana"));

        assertEquals(List.of(squat), scheda.getEsercizi());
    }

    @Test
    void eliminareUnNomeInesistenteNonModificaLaScheda() {
        aggiungiTutti(panca, squat);

        assertFalse(scheda.eliminaEsercizio("Stacco"));
        assertFalse(scheda.eliminaEsercizio(null));

        assertEquals(List.of(panca, squat), scheda.getEsercizi());
    }

    @Test
    void dopoLEliminazioneUnNomeSiPuoRiutilizzare() {
        aggiungiTutti(panca, squat);
        scheda.eliminaEsercizio("Panca piana");
        EsercizioPesi nuovaPanca = new EsercizioPesi("Panca piana", "Petto", 5, 5, 90);

        scheda.aggiungiEsercizio(nuovaPanca);

        assertEquals(List.of(squat, nuovaPanca), scheda.getEsercizi());
    }

    @Test
    void unaSchedaPienaTornaUtilizzabileDopoUnEliminazione() {
        GestoreScheda piccola = new GestoreScheda(1);
        piccola.aggiungiEsercizio(panca);

        piccola.eliminaEsercizio("Panca piana");
        piccola.aggiungiEsercizio(corsa);

        assertEquals(List.of(corsa), piccola.getEsercizi());
    }

    @Test
    void laRicercaNonDistingueMaiuscoleEIgnoraGliSpazi() {
        aggiungiTutti(panca, squat);

        assertSame(squat, scheda.cercaEsercizio("  SQUAT ").orElseThrow());
        assertTrue(scheda.contiene("panca piana"));
    }

    @Test
    void laRicercaDiUnNomeInesistenteRestituisceUnOptionalVuoto() {
        scheda.aggiungiEsercizio(panca);

        assertTrue(scheda.cercaEsercizio("Stacco").isEmpty());
        assertTrue(scheda.cercaEsercizio(null).isEmpty());
        assertFalse(scheda.contiene("Stacco"));
    }

    @Test
    void ilVolumeTotaleSommaIVolumiCalcolatiDaOgniTipoDiEsercizio() {
        aggiungiTutti(panca, squat, corsa);

        // 4x8 + 5x5 + 30 minuti in zona 2 (coefficiente 1.0)
        assertEquals(32 + 25 + 30, scheda.calcolaVolumeTotale(), 1e-9);
    }

    @Test
    void ilTonnellaggioTotaleConsideraSoloGliEserciziConIPesi() {
        aggiungiTutti(panca, corsa, squat);

        assertEquals(2560 + 2500, scheda.calcolaTonnellaggioTotale(), 1e-9);
    }

    @Test
    void getEsercizioRifiutaGliIndiciNonValidi() {
        scheda.aggiungiEsercizio(panca);

        assertThrows(IndexOutOfBoundsException.class, () -> scheda.getEsercizio(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> scheda.getEsercizio(1));
    }

    @Test
    void getEserciziRestituisceUnaCopiaNonModificabile() {
        scheda.aggiungiEsercizio(panca);
        List<Esercizio> esercizi = scheda.getEsercizi();

        assertThrows(UnsupportedOperationException.class, () -> esercizi.add(squat));
        scheda.aggiungiEsercizio(squat);
        assertEquals(List.of(panca), esercizi);
    }

    @Test
    void svuotaRimuoveTuttiGliEsercizi() {
        aggiungiTutti(panca, squat, corsa);

        scheda.svuota();

        assertTrue(scheda.isVuota());
        assertEquals(List.of(), scheda.getEsercizi());
        scheda.aggiungiEsercizio(panca);
        assertEquals(List.of(panca), scheda.getEsercizi());
    }
}
