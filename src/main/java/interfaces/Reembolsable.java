package interfaces;

public interface Reembolsable {
    // Puede lanzar DevolucionNoPermitidaException si el monto es cero, negativo o mayor a lo pagado

    void procesarDevolucion(double monto, String motivo);
    // Aqui no se lanza excepcioness

    int diasParaDevolucion();
}
