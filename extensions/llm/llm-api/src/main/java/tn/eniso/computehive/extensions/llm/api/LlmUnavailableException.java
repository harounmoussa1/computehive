package tn.eniso.computehive.extensions.llm.api;

public class LlmUnavailableException extends RuntimeException {

    private final boolean attempted;

    /** @param attempted false si le modèle n'a pas été appelé (disjoncteur ouvert) */
    public LlmUnavailableException(String message, boolean attempted, Throwable cause) {
        super(message, cause);
        this.attempted = attempted;
    }

    public boolean attempted() {
        return attempted;
    }
}
