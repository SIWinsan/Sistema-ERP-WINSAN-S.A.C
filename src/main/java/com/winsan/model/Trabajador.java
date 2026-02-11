package com.winsan.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Clase modelo que representa a un trabajador de la empresa.
 * Contiene toda la información personal y laboral del empleado.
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
    private LocalDate FechaFin;

    // Constructor por defecto
    public Trabajador() {}

    // Constructor con parámetros

    public Trabajador(String dni, String nombres, String apellidos, String cargo, LocalDate fechaContratacion, String estado, BigDecimal sueldoBase, LocalDate FechaFin) {
        this.dni = dni;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.cargo = cargo;
        this.fechaContratacion = fechaContratacion;
        this.estado = estado;
        this.sueldoBase = sueldoBase;
        this.FechaFin = FechaFin;
    }
  

    // Getters y Setters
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

    public LocalDate getFechaFin() {
        return FechaFin;
    }

    public void setFechaFin(LocalDate FechaFin) {
        this.FechaFin = FechaFin;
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

    /**
     * Obtiene el nombre completo del trabajador.
     * @return Nombres y apellidos concatenados
     */
    public String getNombreCompleto() {
        return nombres + " " + apellidos;
    }

    /**
     * Calcula la antigüedad del trabajador en días desde la fecha de contratación.
     * @return número de días de antigüedad, o 0 si la fecha no está definida
     */
    public long getAntiguedadEnDias() {
        if (fechaContratacion == null) {
            return 0;
        }
        return ChronoUnit.DAYS.between(fechaContratacion, LocalDate.now());
    }

 
      public long diasHastaVencimiento() {
        if(FechaFin==null)return Long.MAX_VALUE;
        
        long dias = ChronoUnit.DAYS.between(LocalDate.now(), FechaFin);
        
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
        return "Trabajador{" +
                "idTrabajador=" + idTrabajador +
                ", dni='" + dni + '\'' +
                ", nombres='" + nombres + '\'' +
                ", apellidos='" + apellidos + '\'' +
                ", cargo='" + cargo + '\'' +
                ", fechaContratacion=" + fechaContratacion +
                ", estado='" + estado + '\'' +
                ", sueldoBase=" + sueldoBase +
                '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Trabajador that = (Trabajador) obj;
        return dni != null ? dni.equals(that.dni) : that.dni == null;
    }

    @Override
    public int hashCode() {
        return dni != null ? dni.hashCode() : 0;
    }
}
