package com.winsan.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Clase modelo que representa a un trabajador de la empresa.
 */
public class Trabajador {

    private int idTrabajador;
    private String dni;
    private String nombres;
    private String apellidos;
    private String cargo;
    private LocalDate fechaContratacion;
    private String estado;
    private BigDecimal sueldoBase;
    private LocalDate fechaFin;

    // 🔥 NUEVO CAMPO (ID DEL SENSOR)
    private Integer devicePersonId;

    // ==========================
    // CONSTRUCTORES
    // ==========================

    public Trabajador() {}

    public Trabajador(String dni, String nombres, String apellidos,
                      String cargo, LocalDate fechaContratacion,
                      String estado, BigDecimal sueldoBase,
                      LocalDate fechaFin, Integer devicePersonId) {

        this.dni = dni;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.cargo = cargo;
        this.fechaContratacion = fechaContratacion;
        this.estado = estado;
        this.sueldoBase = sueldoBase;
        this.fechaFin = fechaFin;
        this.devicePersonId = devicePersonId;
    }

    // ==========================
    // GETTERS Y SETTERS
    // ==========================

    public int getIdTrabajador() {
        return idTrabajador;
    }

    public void setIdTrabajador(int idTrabajador) {
        this.idTrabajador = idTrabajador;
    }

    public String getDni() {
        return dni;
    }

    public void setDni(String dni) {
        this.dni = dni;
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public String getCargo() {
        return cargo;
    }

    public void setCargo(String cargo) {
        this.cargo = cargo;
    }

    public LocalDate getFechaContratacion() {
        return fechaContratacion;
    }

    public void setFechaContratacion(LocalDate fechaContratacion) {
        this.fechaContratacion = fechaContratacion;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public BigDecimal getSueldoBase() {
        return sueldoBase;
    }

    public void setSueldoBase(BigDecimal sueldoBase) {
        this.sueldoBase = sueldoBase;
    }

    public LocalDate getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(LocalDate fechaFin) {
        this.fechaFin = fechaFin;
    }

    // 🔥 GETTER Y SETTER DEL SENSOR

    public Integer getDevicePersonId() {
        return devicePersonId;
    }

    public void setDevicePersonId(Integer devicePersonId) {
        this.devicePersonId = devicePersonId;
    }

    // ==========================
    // MÉTODOS AUXILIARES
    // ==========================

    public String getNombreCompleto() {
        return nombres + " " + apellidos;
    }

    public long getAntiguedadEnDias() {
        if (fechaContratacion == null) {
            return 0;
        }
        return ChronoUnit.DAYS.between(fechaContratacion, LocalDate.now());
    }

    public long diasHastaVencimiento() {
        if (fechaFin == null) return Long.MAX_VALUE;
        return ChronoUnit.DAYS.between(LocalDate.now(), fechaFin);
    }

    public boolean estaProximoAVencer() {
        long dias = diasHastaVencimiento();
        return dias >= 0 && dias <= 30;
    }

    @Override
    public String toString() {
        return "Trabajador{" +
                "idTrabajador=" + idTrabajador +
                ", dni='" + dni + '\'' +
                ", nombres='" + nombres + '\'' +
                ", apellidos='" + apellidos + '\'' +
                ", cargo='" + cargo + '\'' +
                ", fechaContratacion=" + fechaContratacion +
                ", estado='" + estado + '\'' +
                ", sueldoBase=" + sueldoBase +
                ", devicePersonId=" + devicePersonId +
                '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Trabajador)) return false;
        Trabajador that = (Trabajador) obj;
        return dni != null ? dni.equals(that.dni) : that.dni == null;
    }

    @Override
    public int hashCode() {
        return dni != null ? dni.hashCode() : 0;
    }
}
