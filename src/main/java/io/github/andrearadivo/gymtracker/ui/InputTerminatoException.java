package io.github.andrearadivo.gymtracker.ui;

/**
 * Segnala che l'input è terminato prima che l'utente inserisse un valore:
 * ad esempio dopo Ctrl+D (Linux/macOS) o Ctrl+Z (Windows), oppure quando
 * l'input arriva da un file che è stato letto fino in fondo.
 */
public class InputTerminatoException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public InputTerminatoException() {
        super("L'input è terminato.");
    }
}
