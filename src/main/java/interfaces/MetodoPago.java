package interfaces;

public interface MetodoPago {
    // Puede lanzar DatosPagoInvalidosException si los datos ya no son validos, por ejemplo una tarjeta expirada

    void validar();
    // No lanza excepciones, el monto lo revisa el ProcesadorPagos

    void procesarPagos(double monto, String referencia);
    // Puede lanzar PagoRechazadoException si todavia no hay un pago realizado

    String generarComprobante();
}
