package com.winsan.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Clase modelo que representa un Examen Médico Ocupacional (EMO).
 * Controla el estado de aptitud médica del trabajador.
 */
public class EMO {
    private int idEmo;
    private int idTrabajador;
    private LocalDate fechaExamen;
    private LocalDate fechaVencimiento;
    private String estado;
    private String restricciones;

    // Constantes para estados
    public static final String ESTADO_APTO = "Apto";
    public static final String ESTADO_NO_APTO = "No Apto";
    public static final String ESTADO_CON_RESTRICCION = "Con Restricción";

    // Constructor por defecto
    public EMO() {}

    // Constructor con parámetros
    public EMO(int idTrabajador, LocalDate fechaExamen, LocalDate fechaVencimiento, 
               String estado, String restricciones) {
        this.idTrabajador = idTrabajador;
        this.fechaExamen = fechaExamen;
        this.fechaVencimiento = fechaVencimiento;
        this.estado = estado;
        this.restricciones = restricciones;
    }

    // Getters y Setters
    public int getIdEmo() {
        return idEmo;
    }

    public void setIdEmo(int idEmo) {
        this.idEmo = idEmo;
    }

    public int getIdTrabajador() {
        return idTrabajador;
    }

    public void setIdTrabajador(int idTrabajador) {
        this.idTrabajador = idTrabajador;
    }

    public LocalDate getFechaExamen() {
        return fechaExamen;
    }

    public void setFechaExamen(LocalDate fechaExamen) {
        this.fechaExamen = fechaExamen;
    }

    public LocalDate getFechaVencimiento() {
        return fechaVencimiento;
    }

    public void setFechaVencimiento(LocalDate fechaVencimiento) {
        this.fechaVencimiento = fechaVencimiento;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getRestricciones() {
        return restricciones;
    }

    public void setRestricciones(String restricciones) {
        this.restricciones = restricciones;
    }

    /**
     * Verifica si el trabajador está apto.
     * @return true si está apto
     */
    public boolean esApto() {
        return ESTADO_APTO.equals(estado);
    }

    /**
     * Verifica si el trabajador no está apto.
     * @return true si no está apto
     */
    public boolean esNoApto() {
        return ESTADO_NO_APTO.equals(estado);
    }

    /**
     * Verifica si el trabajador tiene restricciones.
     * @return true si tiene restricciones
     */
    public boolean tieneRestricciones() {
        return ESTADO_CON_RESTRICCION.equals(estado);
    }

    /**
     * Verifica si el EMO está vencido.
     * @return true si está vencido
     */
    public boolean estaVencido() {
        return LocalDate.now().isAfter(fechaVencimiento);
    }

    /**
     * Calcula los días restantes hasta el vencimiento.
     * @return Días restantes (negativo si ya venció)
     */
    public long diasHastaVencimiento() {
        if(fechaVencimiento==null)return Long.MAX_VALUE;
        
        long dias = ChronoUnit.DAYS.between(LocalDate.now(), fechaVencimiento);
        
        return dias;
    }

    /**
     * Verifica si el EMO está próximo a vencer (30 días).
     * @return true si está próximo a vencer
     */
    public boolean estaProximoAVencer() {
        long dias = diasHastaVencimiento();
        return dias >= 0 && dias <= 30;
    }

    @Override
    public String toString() {
        return "EMO{" +
                "idEmo=" + idEmo +
                ", idTrabajador=" + idTrabajador +
                ", fechaExamen=" + fechaExamen +
                ", fechaVencimiento=" + fechaVencimiento +
                ", estado='" + estado + '\'' +
                ", restricciones='" + restricciones + '\'' +
                '}';
    }
}

