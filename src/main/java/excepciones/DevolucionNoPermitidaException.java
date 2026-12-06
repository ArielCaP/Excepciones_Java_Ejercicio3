package excepciones;

public class DevolucionNoPermitidaException extends PagoException{
    public DevolucionNoPermitidaException(String message) {
        super(message);
    }

  public DevolucionNoPermitidaException(String message, Throwable cause) {
    super(message, cause);
  }
}
