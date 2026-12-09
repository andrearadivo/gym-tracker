package io.github.andrearadivo.gymtracker.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FormatoNumeriTest {

    @ParameterizedTest
    @CsvSource({
            "80.0,               80",
            "82.5,               '82,5'",
            "37.199999999999996, '37,2'",
            "0.125,              '0,13'",
            "-2.5,               '-2,5'",
            "0.0,                0",
            "-0.0,               0",
            "-0.001,             0",
            "2560.0,             2560"
    })
    void formattaUsaLaVirgolaEAlPiuDueDecimali(double valore, String atteso) {
        assertEquals(atteso, FormatoNumeri.formatta(valore));
    }

    @Test
    void formattaNonFallisceConValoriNonFiniti() {
        assertEquals("NaN", FormatoNumeri.formatta(Double.NaN));
        assertEquals("Infinity", FormatoNumeri.formatta(Double.POSITIVE_INFINITY));
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "82,5     | 82.5",
            "82.5     | 82.5",
            "'  10  ' | 10",
            "-2,5     | -2.5",
            "0        | 0"
    })
    void interpretaDecimaleAccettaSiaLaVirgolaSiaIlPunto(String testo, double atteso) {
        assertEquals(atteso, FormatoNumeri.interpretaDecimale(testo));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "abc", "1,2,3", "NaN", "Infinity", "-Infinity"})
    void interpretaDecimaleRifiutaITestiCheNonSonoNumeriFiniti(String testo) {
        assertThrows(NumberFormatException.class, () -> FormatoNumeri.interpretaDecimale(testo));
    }
}
