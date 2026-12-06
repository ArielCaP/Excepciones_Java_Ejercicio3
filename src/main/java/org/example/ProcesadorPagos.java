package org.example;

import excepciones.DevolucionNoPermitidaException;
import excepciones.PagoRechazadoException;
import interfaces.MetodoPago;
import interfaces.Reembolsable;
import interfaces.Verificable;

public class ProcesadorPagos {
    private double totalProcesado;
    private double totalDevuelto;

    public double getTotalProcesado() {
        return totalProcesado;
    }

    public double getTotalDevuelto() {
        return totalDevuelto;
    }

   public String realizarPago(MetodoPago pago, double monto, String referencia, String documento){
        if(monto<=0){
            throw new PagoRechazadoException("Monto debe ser mayor a cero: "+monto);
        }
        pago.validar();
        if(pago instanceof Verificable){
            Verificable verificable = (Verificable) pago;
            verificable.verificarIdentidad(documento);
            if(verificable.esSeguro()){
                System.out.println("Metodo de pago seguro");
            }
        }
        pago.procesarPagos(monto, referencia);
        totalProcesado += monto;
        return pago.generarComprobante();
    }

    public void realizarDevolucion(MetodoPago pago, double monto, String motivo){
        if (!(pago instanceof Reembolsable)) {
            throw new DevolucionNoPermitidaException("Este metodo de pago no permite devoluciones");
        }
        Reembolsable reembolsable=(Reembolsable) pago;
        reembolsable.procesarDevolucion(monto, motivo);
        totalDevuelto += monto;
    }
}
