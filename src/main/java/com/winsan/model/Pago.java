package com.winsan.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Clase modelo que representa un pago o remuneración de un trabajador.
 * Incluye todos los conceptos de pago, descuentos y bonificaciones.
 */
public class Pago {
    private int idPago;
    private int idTrabajador;
    private String periodo;
    private LocalDate fechaPago;
    private BigDecimal sueldoNeto;
    private BigDecimal adelantos;
    private BigDecimal prestamos;
    private BigDecimal descuentos;
    private BigDecimal bonos;
    private BigDecimal cts;
    private BigDecimal gratificaciones;
    private BigDecimal vacaciones;
    private BigDecimal liquidacion;
    private String observaciones;

    // Constructor por defecto
    public Pago() {
        this.adelantos = BigDecimal.ZERO;
        this.prestamos = BigDecimal.ZERO;
        this.descuentos = BigDecimal.ZERO;
        this.bonos = BigDecimal.ZERO;
        this.cts = BigDecimal.ZERO;
        this.gratificaciones = BigDecimal.ZERO;
        this.vacaciones = BigDecimal.ZERO;
        this.liquidacion = BigDecimal.ZERO;
    }

    // Constructor con parámetros básicos
    public Pago(int idTrabajador, String periodo, LocalDate fechaPago, BigDecimal sueldoNeto) {
        this();
        this.idTrabajador = idTrabajador;
        this.periodo = periodo;
        this.fechaPago = fechaPago;
        this.sueldoNeto = sueldoNeto;
    }

    public Pago(int idTrabajador, String periodo, LocalDate fechaPago, BigDecimal vacaciones, String observaciones) {
        this();
        this.idTrabajador = idTrabajador;
        this.periodo = periodo;
        this.fechaPago = fechaPago;
        this.vacaciones = vacaciones;
        this.observaciones = observaciones;
    }

    public Pago(int idTrabajador, String periodo, LocalDate fechaPago, BigDecimal sueldoNeto, BigDecimal vacaciones, String observaciones) {
        this();
        this.idTrabajador = idTrabajador;
        this.periodo = periodo;
        this.fechaPago = fechaPago;
        this.sueldoNeto = sueldoNeto;
        this.vacaciones = vacaciones;
        this.observaciones = observaciones;
    }

    
 
   
    
    // Getters y Setters
    public int getIdPago() {
        return idPago;
    }

    public void setIdPago(int idPago) {
        this.idPago = idPago;
    }

    public int getIdTrabajador() {
        return idTrabajador;
    }

    public void setIdTrabajador(int idTrabajador) {
        this.idTrabajador = idTrabajador;
    }

    public String getPeriodo() {
        return periodo;
    }

    public void setPeriodo(String periodo) {
        this.periodo = periodo;
    }

    public LocalDate getFechaPago() {
        return fechaPago;
    }

    public void setFechaPago(LocalDate fechaPago) {
        this.fechaPago = fechaPago;
    }

    public BigDecimal getSueldoNeto() {
        return sueldoNeto;
    }

    public void setSueldoNeto(BigDecimal sueldoNeto) {
        this.sueldoNeto = sueldoNeto;
    }

    public BigDecimal getAdelantos() {
        return adelantos;
    }

    public void setAdelantos(BigDecimal adelantos) {
        this.adelantos = adelantos;
    }

    public BigDecimal getPrestamos() {
        return prestamos;
    }

    public void setPrestamos(BigDecimal prestamos) {
        this.prestamos = prestamos;
    }

    public BigDecimal getDescuentos() {
        return descuentos;
    }

    public void setDescuentos(BigDecimal descuentos) {
        this.descuentos = descuentos;
    }

    public BigDecimal getBonos() {
        return bonos;
    }

    public void setBonos(BigDecimal bonos) {
        this.bonos = bonos;
    }

    public BigDecimal getCts() {
        return cts;
    }

    public void setCts(BigDecimal cts) {
        this.cts = cts;
    }

    public BigDecimal getGratificaciones() {
        return gratificaciones;
    }

    public void setGratificaciones(BigDecimal gratificaciones) {
        this.gratificaciones = gratificaciones;
    }

    public BigDecimal getVacaciones() {
        return vacaciones;
    }

    public void setVacaciones(BigDecimal vacaciones) {
        this.vacaciones = vacaciones;
    }

    public BigDecimal getLiquidacion() {
        return liquidacion;
    }

    public void setLiquidacion(BigDecimal liquidacion) {
        this.liquidacion = liquidacion;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    /**
     * Calcula el total de ingresos (sueldo + bonos + cts + gratificaciones + vacaciones + liquidación).
     * @return Total de ingresos
     */
    public BigDecimal getTotalIngresos() {
        return sueldoNeto.add(cts).add(gratificaciones).add(vacaciones).add(liquidacion).add(adelantos);
    }

    /**
     * Calcula el total de descuentos (adelantos + préstamos + descuentos).
     * @return Total de descuentos
     */
    public BigDecimal getTotalDescuentos() {
        return prestamos.add(descuentos);
    }

    /**
     * Calcula el monto neto a pagar (ingresos - descuentos).
     * @return Monto neto a pagar
     */
    public BigDecimal getMontoNetoPagar() {
        return getTotalIngresos().subtract(BigDecimal.ZERO);//getTotalDescuentos());
    }

    @Override
    public String toString() {
        return "Pago{" +
                "idPago=" + idPago +
                ", idTrabajador=" + idTrabajador +
                ", periodo='" + periodo + '\'' +
                ", fechaPago=" + fechaPago +
                ", sueldoNeto=" + sueldoNeto +
                ", adelantos=" + adelantos +
                ", prestamos=" + prestamos +
                ", descuentos=" + descuentos +
                ", bonos=" + bonos +
                ", cts=" + cts +
                ", gratificaciones=" + gratificaciones +
                ", vacaciones=" + vacaciones +
                ", liquidacion=" + liquidacion +
                ", observaciones='" + observaciones + '\'' +
                '}';
    }
}
