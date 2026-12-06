package excepciones;

public class DatosPagoInvalidosException extends PagoException {
    public DatosPagoInvalidosException(String message) {
        super(message);
    }

  public DatosPagoInvalidosException(String message, Throwable cause) {
    super(message, cause);
  }
}
