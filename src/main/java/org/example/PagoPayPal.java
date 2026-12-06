package org.example;

import excepciones.DatosPagoInvalidosException;
import excepciones.DevolucionNoPermitidaException;
import excepciones.PagoRechazadoException;
import interfaces.MetodoPago;
import interfaces.Reembolsable;

public class PagoPayPal implements MetodoPago, Reembolsable {
    private String email;
    private String token;
    private double montoPagado;
    private String referencia;

    public PagoPayPal(String email, String token) {
        setEmail(email);
        setToken(token);
    }

    public void setEmail(String email) {
        if(email==null|| !email.trim().matches(".+@.+\\..+")){
            throw new DatosPagoInvalidosException("Email invalido: " + email);
        }
        this.email = email.trim();
    }

    public void setToken(String token) {
        if(token==null||token.isBlank()){
            throw new DatosPagoInvalidosException("Token de pago invalido");
        }
        this.token = token;
    }

    @Override
    public void validar() {
        System.out.println("Validacion exitosa");
    }

    @Override
    public void procesarPagos(double monto, String referencia) {
        montoPagado = monto;
        this.referencia = referencia;
        System.out.println("Pago procesado: $" + monto + " - Ref: " + referencia);
    }

    @Override
    public String generarComprobante() {
        if(referencia==null){
            throw new PagoRechazadoException("No se puede generar un comprobante sin pago previo");
        }
        return "PAYPAL-" + email + "-" + referencia;
    }

    @Override
    public int diasParaDevolucion() {
        return 180;
    }

    @Override
    public void procesarDevolucion(double monto, String motivo) {
        if(monto<=0|| monto>montoPagado) {
            throw new DevolucionNoPermitidaException("Monto de devolucion invalido: $"+monto+" (pagado: $"+ montoPagado+")");
        }
        System.out.println("Devolucion procesada: $" + monto);
        System.out.println("Motivo: " + motivo);
        System.out.println("Dias permitidos: "+diasParaDevolucion()+ " días");
    }
}
