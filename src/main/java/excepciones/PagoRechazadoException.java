package excepciones;

public class PagoRechazadoException extends PagoException {
    public PagoRechazadoException(String message) {
        super(message);
    }

    public PagoRechazadoException(String message, Throwable cause) {
        super(message, cause);
    }
}
