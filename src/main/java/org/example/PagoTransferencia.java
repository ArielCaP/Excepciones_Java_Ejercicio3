package org.example;

import excepciones.DatosPagoInvalidosException;
import excepciones.PagoRechazadoException;
import interfaces.MetodoPago;
import interfaces.Verificable;

public class PagoTransferencia implements MetodoPago, Verificable {
    private String numeroCuenta;
    private String banco;
    private String titular;
    private String referencia;

    public PagoTransferencia(String numeroCuenta, String banco, String titular) {
        setNumeroCuenta(numeroCuenta);
        setBanco(banco);
        setTitular(titular);
    }

    public void setNumeroCuenta(String numeroCuenta) {
        if (numeroCuenta == null||!numeroCuenta.matches("\\d{10}")) {
            throw new DatosPagoInvalidosException("Pago invalido: "+numeroCuenta);
        }
        this.numeroCuenta = numeroCuenta;
    }

    public void setBanco(String banco) {
        if(banco==null||banco.isBlank()) {
            throw new DatosPagoInvalidosException("Banco no puede estar vacio");
        }
        this.banco = banco;
    }

    public void setTitular(String titular) {
        if(titular==null||titular.isBlank()) {
            throw new DatosPagoInvalidosException("Titular no puede estar vacio");
        }
        this.titular = titular;
    }

    @Override
    public void validar() {
        System.out.println("Validacion exitosa");
    }

    @Override
    public void procesarPagos(double monto, String referencia) {
        double montoPagado=monto;
        this.referencia=referencia;
        System.out.println("Pago procesado: $"+montoPagado+" - Ref: "+referencia);
    }

    @Override
    public String generarComprobante() {
        if(referencia== null){
            throw new PagoRechazadoException("No se puede generar un comprobante sin pago previo");
        }
        return "TRANSFER-"+numeroCuenta+"-"+referencia;
    }

    @Override
    public void verificarIdentidad(String documento) {
        if(documento==null||!documento.trim().matches("\\d{10}")){
            throw new PagoRechazadoException("Documento invalido: "+documento);
        }
        System.out.println("Identidad verificada: CI "+documento);
    }

    @Override
    public boolean esSeguro() {
        return true;
    }
}

