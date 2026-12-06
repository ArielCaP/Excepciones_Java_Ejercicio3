package interfaces;

public interface MetodoPago {
    void validar();
    void procesarPagos(double monto, String referencia);
    String generarComprobante();
}
