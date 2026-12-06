package org.example;

import excepciones.DatosPagoInvalidosException;
import excepciones.DevolucionNoPermitidaException;
import excepciones.PagoException;
import excepciones.PagoRechazadoException;

public class Main {
    public static void main(String[] args) {
        ProcesadorPagos procesador = new ProcesadorPagos();
        PagoTarjeta tarjeta = null;
        PagoPayPal paypal = null;
        PagoTransferencia transferencia = null;

        System.out.println("=== PROCESAMIENTO DE PAGOS ===");
        System.out.println();
        try {
            System.out.println("--- Pago con Tarjeta de Credito ---");
            tarjeta = new PagoTarjeta("1234567812345678", "123", "12/2028", "Juan Pérez");
            String comprobante1 = procesador.realizarPago(tarjeta, 250, "TXN-001", "1234567890");
            System.out.println("Comprobante: " + comprobante1);

            System.out.println();
            System.out.println("--- Pago con PayPal ---");
            paypal = new PagoPayPal("usuario@email.com", "tok_abc123");
            String comprobante2 = procesador.realizarPago(paypal, 180, "TXN-002", null);
            System.out.println("Comprobante: " + comprobante2);

            System.out.println();
            System.out.println("--- Pago con Transferencia ---");
            transferencia = new PagoTransferencia("1234567890", "Guayaquil", "Pedro Sánchez");
            String comprobante3 = procesador.realizarPago(transferencia, 500, "TXN-003", "0987654321");
            System.out.println("Comprobante: " + comprobante3);
        } catch (PagoException e) {
            System.out.println("[" + e.getClass().getSimpleName() + "] " + e.getMessage());
        }

        System.out.println();
        System.out.println("=== PROCESAMIENTO DE DEVOLUCIONES ===");
        System.out.println();

        System.out.println("--- Devolucion Tarjeta ---");
        try {
            procesador.realizarDevolucion(tarjeta, 50, "Producto defectuoso");
        } catch (DevolucionNoPermitidaException e) {
            System.out.println("✗ " + e.getMessage());
        }

        System.out.println();
        System.out.println("--- Devolucion Transferencia ---");
        try {
            procesador.realizarDevolucion(transferencia, 100, "Error en el pedido");
        } catch (DevolucionNoPermitidaException e) {
            System.out.println("✗ " + e.getMessage());
        }

        System.out.println();
        System.out.println("--- Devolucion PayPal ---");
        try {
            procesador.realizarDevolucion(paypal, 300, "Producto no deseado");
        } catch (DevolucionNoPermitidaException e) {
            System.out.println("✗ [DevolucionNoPermitidaException] " + e.getMessage());
        } catch (PagoException e) {
            System.out.println("✗ [" + e.getClass().getSimpleName() + "] " + e.getMessage());
        }

        System.out.println();
        System.out.println("TOTAL PROCESADO: $" + procesador.getTotalProcesado());
        System.out.println("TOTAL DEVUELTO: $" + procesador.getTotalDevuelto());
        System.out.println("NETO: $" + (procesador.getTotalProcesado() - procesador.getTotalDevuelto()));

        System.out.println();
        System.out.println("=== PRUEBAS DE EXCEPCIONES ===");
        System.out.println();


        try {
            new PagoTarjeta("1234567812345678", "12", "12/2028", "Juan Pérez");
        } catch (DatosPagoInvalidosException e) {
            System.out.println("[DatosPagoInvalidosException] " + e.getMessage());
        }

        try {
            new PagoTarjeta("1234567812345678", "123", "13/2028", "Juan Pérez");
        } catch (DatosPagoInvalidosException e) {
            System.out.println("[DatosPagoInvalidosException] " + e.getMessage());
            System.out.println("Causa original: " + e.getCause().getClass().getSimpleName());
        }

        try {
            PagoTarjeta vencida = new PagoTarjeta("1234567812345678", "123", "01/2020", "Ana García");
            procesador.realizarPago(vencida, 100, "TXN-004", "1234567890");
        } catch (DatosPagoInvalidosException e) {
            System.out.println("[DatosPagoInvalidosException] " + e.getMessage());
        }

        try {
            new PagoPayPal("usuario.email.com", "tok_abc123");
        } catch (PagoException e) {
            System.out.println("[" + e.getClass().getSimpleName() + "] " + e.getMessage());
        }

        try {
            procesador.realizarPago(transferencia, -20, "TXN-005", "0987654321");
        } catch (PagoRechazadoException e) {
            System.out.println("[PagoRechazadoException] " + e.getMessage());
        }

        try {
            procesador.realizarPago(tarjeta, 75, "TXN-006", "12345");
        } catch (PagoRechazadoException e) {
            System.out.println("[PagoRechazadoException] " + e.getMessage());
        }

        System.out.println("TOTAL PROCESADO: $" + procesador.getTotalProcesado());

        System.out.println();
        System.out.println("Fin del programa");
    }
}