package com.winsan.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class NumeroPedido {

    private int idPedido;
    private int idCotizacion;
    private int numeroParte;        // 1, 2 o 3
    private BigDecimal porcentaje;  // porcentaje asignado
    private BigDecimal monto;       // monto calculado
    private LocalDate fechaCreacion;
    private String estado;          // PENDIENTE, PAGADO, ANULADO
    private LocalDate fechaPago;   
    private String observacion;     

    // 🔹 Constructor vacío
    public NumeroPedido() {
    }

    // 🔹 Constructor completo
    public NumeroPedido(int idPedido, int idCotizacion, int numeroParte,
                        BigDecimal porcentaje, BigDecimal monto,
                        LocalDate fechaCreacion, String estado,
                        LocalDate fechaPago, String observacion) {
        this.idPedido = idPedido;
        this.idCotizacion = idCotizacion;
        this.numeroParte = numeroParte;
        this.porcentaje = porcentaje;
        this.monto = monto;
        this.fechaCreacion = fechaCreacion;
        this.estado = estado;
        this.fechaPago = fechaPago;
        this.observacion = observacion;
    }

    // 🔹 Getters y Setters

    public int getIdPedido() {
        return idPedido;
    }

    public void setIdPedido(int idPedido) {
        this.idPedido = idPedido;
    }

    public int getIdCotizacion() {
        return idCotizacion;
    }

    public void setIdCotizacion(int idCotizacion) {
        this.idCotizacion = idCotizacion;
    }

    public int getNumeroParte() {
        return numeroParte;
    }

    public void setNumeroParte(int numeroParte) {
        this.numeroParte = numeroParte;
    }

    public BigDecimal getPorcentaje() {
        return porcentaje;
    }

    public void setPorcentaje(BigDecimal porcentaje) {
        this.porcentaje = porcentaje;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }

    public LocalDate getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDate fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public LocalDate getFechaPago() {
        return fechaPago;
    }

    public void setFechaPago(LocalDate fechaPago) {
        this.fechaPago = fechaPago;
    }

    public String getObservacion() {
        return observacion;
    }

    public void setObservacion(String observacion) {
        this.observacion = observacion;
    }

    // 🔹 Método útil para debug o logs
    @Override
    public String toString() {
        return "NumeroPedido{" +
                "idPedido=" + idPedido +
                ", idCotizacion=" + idCotizacion +
                ", numeroParte=" + numeroParte +
                ", porcentaje=" + porcentaje +
                ", monto=" + monto +
                ", fechaCreacion=" + fechaCreacion +
                ", estado='" + estado + '\'' +
                '}';
    }
}
