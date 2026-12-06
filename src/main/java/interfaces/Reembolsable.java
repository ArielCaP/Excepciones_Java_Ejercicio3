package interfaces;

public interface Reembolsable {
    void procesarDevolucion(double monto, String motivo);
    int diasParaDevolucion();
}
