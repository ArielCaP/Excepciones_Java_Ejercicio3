package org.example;

import excepciones.DatosPagoInvalidosException;
import excepciones.DevolucionNoPermitidaException;
import excepciones.PagoRechazadoException;
import interfaces.MetodoPago;
import interfaces.Reembolsable;
import interfaces.Verificable;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class PagoTarjeta implements MetodoPago, Reembolsable,Verificable {
    private String numeroTarjeta;
    private String cvv;
    private YearMonth fechaExpiracion;
    private String titular;
    private double montoPagado;
    private String referencia;
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("MM/yyyy");

    public PagoTarjeta(String numeroTarjeta, String cvv, String fechaExpiracion, String titular) {
        setNumeroTarjeta(numeroTarjeta);
        setCvv(cvv);
        setFechaExpiracion(fechaExpiracion);
        setTitular(titular);
        this.referencia=referencia;
    }

    public String getNumeroTarjeta() {
        return numeroTarjeta;
    }

    public void setNumeroTarjeta(String numeroTarjeta) {
        if(numeroTarjeta == null || !numeroTarjeta.trim().matches("\\d{16}")) {
            throw new DatosPagoInvalidosException("Numero de tarjeta no valido");
        }
        this.numeroTarjeta = numeroTarjeta;
    }

    public String getCvv() {
        return cvv;
    }

    public void setCvv(String cvv) {
        if(cvv==null || !cvv.trim().matches("\\d{3}")){
            throw new DatosPagoInvalidosException("El CVV debe tener exactamente 3 digitos: "+cvv);
        }
        this.cvv = cvv;
    }

    public YearMonth getFechaExpiracion() {
        return fechaExpiracion;
    }

    public void setFechaExpiracion(String fechaExpiracion) {
        try {
            this.fechaExpiracion = YearMonth.parse(fechaExpiracion, FORMATO);
        }catch (DateTimeParseException e){
            throw new DatosPagoInvalidosException("Formato de fecha invalido (MM/yyyy): "+fechaExpiracion,e);
        }
    }

    public String getTitular() {
        return titular;
    }

    public void setTitular(String titular) {
        if(titular==null || titular.isBlank()){
            throw new DatosPagoInvalidosException("El titular no puede estar vacio");
        }
        this.titular = titular;
    }

    @Override
    public void validar() {
        if(fechaExpiracion.isBefore(YearMonth.now())){
            throw new DatosPagoInvalidosException("Tarjeta expirada: "+fechaExpiracion.format(FORMATO));
        }
        System.out.println("Validacion exitosa");
    }

    @Override
    public void procesarPagos(double monto, String referencia) {
        montoPagado=monto;
        this.referencia=referencia;
        System.out.println("Pago procesado: $"+monto+" - Ref: "+referencia);
    }

    @Override
    public String generarComprobante() {
        if(referencia==null){
            throw new PagoRechazadoException("No se puede generar un comprobante sin pago previo");
        }
        return "TARJETA-xxxx-"+numeroTarjeta.substring(12)+"-"+referencia;
    }

    @Override
    public int diasParaDevolucion() {
        return 30;
    }

    @Override
    public void procesarDevolucion(double monto, String motivo) {
        if(monto<=0||monto>montoPagado){
            throw new DevolucionNoPermitidaException("No se puede devolver mas de lo pagado");
        }
        System.out.println("Devolucion procesada: $"+monto);
        System.out.println("Motivo: "+motivo);
        System.out.println("Dias permitidos: "+diasParaDevolucion()+" dias");
    }

    @Override
    public void verificarIdentidad(String documento) {
        if(documento==null || !documento.trim().matches("\\d{10}")){
            throw new PagoRechazadoException("Documento de identidad invalido: "+documento);
        }
        System.out.println("Identidad verificada: CI "+documento);
    }

    @Override
    public boolean esSeguro() {
        return true;
    }
}
