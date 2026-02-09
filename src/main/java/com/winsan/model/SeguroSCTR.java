package com.winsan.model;

import com.winsan.util.Logger;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Clase modelo que representa un Seguro SCTR (Salud y Pensiones).
 */
public class SeguroSCTR {
    private int idSeguroSctr;
    private int idTrabajador;
    private String tipoSctr;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private String estado;
    
    // Tipos de SCTR
    public static final String TIPO_SALUD = "Salud";
    public static final String TIPO_PENSIONES = "Pensiones";
    public static final String TIPO_DOBLE = "Doble";

    // Estados
    public static final String ESTADO_ACTIVO = "Activo";
    public static final String ESTADO_VENCIDO = "Vencido";
    public static final String ESTADO_CANCELADO = "Cancelado";

    public SeguroSCTR() {}

    public SeguroSCTR(int idTrabajador, String tipoSctr, LocalDate fechaInicio, LocalDate fechaFin, String estado) {
        this.idTrabajador = idTrabajador;
        this.tipoSctr = tipoSctr;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.estado = estado;
    }

    // Getters y Setters
    public int getIdSeguroSctr() { return idSeguroSctr; }
    public void setIdSeguroSctr(int idSeguroSctr) { this.idSeguroSctr = idSeguroSctr; }

    public int getIdTrabajador() { return idTrabajador; }
    public void setIdTrabajador(int idTrabajador) { this.idTrabajador = idTrabajador; }

    public String getTipoSctr() { return tipoSctr; }
    public void setTipoSctr(String tipoSctr) { this.tipoSctr = tipoSctr; }

    public LocalDate getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDate fechaInicio) { this.fechaInicio = fechaInicio; }

    public LocalDate getFechaFin() { return fechaFin; }
    public void setFechaFin(LocalDate fechaFin) { this.fechaFin = fechaFin; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    /**
     * Verifica si el seguro está vencido.
     */
    public boolean estaVencido() {
        return fechaFin != null && LocalDate.now().isAfter(fechaFin);
    }

    /**
     * Verifica si el seguro está activo.
     */
    public boolean estaActivo() {
        return ESTADO_ACTIVO.equals(estado) && !estaVencido();
    }

    /**
     * Calcula días hasta el vencimiento.
     */
    public long diasHastaVencimiento() {
        if (fechaFin == null) return Long.MAX_VALUE;
        
        long dias = ChronoUnit.DAYS.between(LocalDate.now(), fechaFin);
         Logger.info("Días hasta vencimiento de seguro Ley: " + dias);
        return dias;
    }

    
        public boolean estaProximoAVencer() {
        long dias = diasHastaVencimiento();
        return dias >= 0 && dias <= 30;
    }
    
    @Override
    public String toString() {
        return "SeguroSCTR{" +
                "idSeguroSctr=" + idSeguroSctr +
                ", idTrabajador=" + idTrabajador +
                ", tipoSctr='" + tipoSctr + '\'' +
                ", fechaInicio=" + fechaInicio +
                ", fechaFin=" + fechaFin +
                ", estado='" + estado + '\'' +
                '}';
    }
}