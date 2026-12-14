package com.winsan.model;

import java.time.LocalDateTime;

/**
 * Clase modelo que representa la asignación de EPP a un trabajador.
 * Registra entregas, cambios y devoluciones de equipos de protección personal.
 */
public class AsignacionEPP {
    private int idAsignacion;
    private int idTrabajador;
    private int idEpp;
    private LocalDateTime fechaEntrega;
    private String tipoMovimiento;
    private int cantidad;
    private String observaciones;

    // Constantes para tipos de movimiento
    public static final String TIPO_ENTREGA = "Entrega";
    public static final String TIPO_CAMBIO = "Cambio";
    public static final String TIPO_DEVOLUCION = "Devolución";

    // Constructor por defecto
    public AsignacionEPP() {}

    // Constructor con parámetros
    public AsignacionEPP(int idTrabajador, int idEpp, LocalDateTime fechaEntrega, 
                        String tipoMovimiento, int cantidad, String observaciones) {
        this.idTrabajador = idTrabajador;
        this.idEpp = idEpp;
        this.fechaEntrega = fechaEntrega;
        this.tipoMovimiento = tipoMovimiento;
        this.cantidad = cantidad;
        this.observaciones = observaciones;
    }

    // Getters y Setters
    public int getIdAsignacion() {
        return idAsignacion;
    }

    public void setIdAsignacion(int idAsignacion) {
        this.idAsignacion = idAsignacion;
    }

    public int getIdTrabajador() {
        return idTrabajador;
    }

    public void setIdTrabajador(int idTrabajador) {
        this.idTrabajador = idTrabajador;
    }

    public int getIdEpp() {
        return idEpp;
    }

    public void setIdEpp(int idEpp) {
        this.idEpp = idEpp;
    }

    public LocalDateTime getFechaEntrega() {
        return fechaEntrega;
    }

    public void setFechaEntrega(LocalDateTime fechaEntrega) {
        this.fechaEntrega = fechaEntrega;
    }

    public String getTipoMovimiento() {
        return tipoMovimiento;
    }

    public void setTipoMovimiento(String tipoMovimiento) {
        this.tipoMovimiento = tipoMovimiento;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    /**
     * Verifica si el movimiento es una entrega.
     * @return true si es una entrega
     */
    public boolean esEntrega() {
        return TIPO_ENTREGA.equals(tipoMovimiento);
    }

    /**
     * Verifica si el movimiento es un cambio.
     * @return true si es un cambio
     */
    public boolean esCambio() {
        return TIPO_CAMBIO.equals(tipoMovimiento);
    }

    /**
     * Verifica si el movimiento es una devolución.
     * @return true si es una devolución
     */
    public boolean esDevolucion() {
        return TIPO_DEVOLUCION.equals(tipoMovimiento);
    }

    @Override
    public String toString() {
        return "AsignacionEPP{" +
                "idAsignacion=" + idAsignacion +
                ", idTrabajador=" + idTrabajador +
                ", idEpp=" + idEpp +
                ", fechaEntrega=" + fechaEntrega +
                ", tipoMovimiento='" + tipoMovimiento + '\'' +
                ", cantidad=" + cantidad +
                ", observaciones='" + observaciones + '\'' +
                '}';
    }
}

