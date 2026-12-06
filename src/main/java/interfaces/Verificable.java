package interfaces;

public interface Verificable {
    // Puede lanzar PagoRechazadoException si el documento no tiene 10 digitos

    void verificarIdentidad(String documento);
    // No lanza excepciones este
    boolean esSeguro();
}
