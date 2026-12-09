package io.github.andrearadivo.gymtracker.ui;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/**
 * Buffer per catturare l'output nei test, con un limite di dimensione.
 * <p>
 * Se il codice sotto test entra in un ciclo infinito che continua a stampare, il limite
 * fa lanciare un'eccezione che interrompe il ciclo: il test fallisce subito invece di
 * bloccare la build esaurendo la memoria. {@link PrintStream} intercetta solo le
 * {@link java.io.IOException}, quindi l'eccezione non controllata arriva fino al codice sotto test.
 */
final class OutputLimitato extends ByteArrayOutputStream {

    private static final int LIMITE_BYTE = 1_000_000;

    /** @return uno stream UTF-8 che scrive in questo buffer */
    PrintStream comePrintStream() {
        return new PrintStream(this, true, StandardCharsets.UTF_8);
    }

    /** @return il testo scritto finora */
    String testo() {
        return toString(StandardCharsets.UTF_8);
    }

    @Override
    public synchronized void write(int b) {
        verificaLimite(1);
        super.write(b);
    }

    @Override
    public synchronized void write(byte[] b, int off, int len) {
        verificaLimite(len);
        super.write(b, off, len);
    }

    private void verificaLimite(int byteDaScrivere) {
        if (size() + byteDaScrivere > LIMITE_BYTE) {
            throw new IllegalStateException(
                    "Output oltre " + LIMITE_BYTE + " byte: probabile ciclo infinito nel codice sotto test.");
        }
    }
}
