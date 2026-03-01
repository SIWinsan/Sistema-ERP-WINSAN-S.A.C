package com.winsan.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Clase modelo que representa el registro de asistencia de un trabajador.
 * Incluye información sobre horas trabajadas, horas extras y lugar de trabajo.
 */
public class Asistencia {
    private int idAsistencia;
    private int idTrabajador;
    private LocalDate fecha;
    private LocalTime horaIngreso;
    private LocalTime horaSalida;
    private String lugarTrabajo;
    private String detalleLabor;
    private BigDecimal horasTrabajadas;
    private BigDecimal horasExtras25;
    private BigDecimal horasExtras35;
    private BigDecimal dobleTurno;
    private boolean esFeriadoDomingo;
    private int idPagoHoras;

    // Constructor por defecto
    public Asistencia() {}

    // Constructor con parámetros básicos
    public Asistencia(int idTrabajador, LocalDate fecha, LocalTime horaIngreso, 
                     String lugarTrabajo, boolean esFeriadoDomingo) {
        this.idTrabajador = idTrabajador;
        this.fecha = fecha;
        this.horaIngreso = horaIngreso;
        this.lugarTrabajo = lugarTrabajo;
        this.esFeriadoDomingo = esFeriadoDomingo;
        this.horasTrabajadas = BigDecimal.ZERO;
        this.horasExtras25 = BigDecimal.ZERO;
        this.horasExtras35 = BigDecimal.ZERO;
        this.dobleTurno= BigDecimal.ZERO;
        
    }

    // Getters y Setters
    public int getIdAsistencia() {
        return idAsistencia;
    }

    public BigDecimal getDobleTurno() {
        return dobleTurno;
    }

    public void setDobleTurno(BigDecimal dobleTurno) {
        this.dobleTurno = dobleTurno;
    }

    public int getIdPagoHoras() {
        return idPagoHoras;
    }

    public void setIdPagoHoras(int idPagoHoras) {
        this.idPagoHoras = idPagoHoras;
    }

     
    
    public void setIdAsistencia(int idAsistencia) {
        this.idAsistencia = idAsistencia;
    }

    public int getIdTrabajador() {
        return idTrabajador;
    }

    public void setIdTrabajador(int idTrabajador) {
        this.idTrabajador = idTrabajador;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public LocalTime getHoraIngreso() {
        return horaIngreso;
    }

    public void setHoraIngreso(LocalTime horaIngreso) {
        this.horaIngreso = horaIngreso;
    }

    public LocalTime getHoraSalida() {
        return horaSalida;
    }

    public void setHoraSalida(LocalTime horaSalida) {
        this.horaSalida = horaSalida;
    }

    public String getLugarTrabajo() {
        return lugarTrabajo;
    }

    public void setLugarTrabajo(String lugarTrabajo) {
        this.lugarTrabajo = lugarTrabajo;
    }

    public String getDetalleLabor() {
        return detalleLabor;
    }

    public void setDetalleLabor(String detalleLabor) {
        this.detalleLabor = detalleLabor;
    }

    public BigDecimal getHorasTrabajadas() {
        return horasTrabajadas;
    }

    public void setHorasTrabajadas(BigDecimal horasTrabajadas) {
        this.horasTrabajadas = horasTrabajadas;
    }

    public BigDecimal getHorasExtras25() {
        return horasExtras25;
    }

    public void setHorasExtras25(BigDecimal horasExtras25) {
        this.horasExtras25 = horasExtras25;
    }

    public BigDecimal getHorasExtras35() {
        return horasExtras35;
    }
    

    public void setHorasExtras35(BigDecimal horasExtras35) {
        this.horasExtras35 = horasExtras35;
    }

    public boolean isEsFeriadoDomingo() {
        return esFeriadoDomingo;
    }

    public void setEsFeriadoDomingo(boolean esFeriadoDomingo) {
        this.esFeriadoDomingo = esFeriadoDomingo;
    }

    /**
     * Calcula el total de horas extras.
     * @return Suma de horas extras al 25% y 35%
     */
    public BigDecimal getTotalHorasExtras() {
        return horasExtras25.add(horasExtras35);
    }

    /**
     * Calcula el total de horas del día (trabajadas + extras).
     * @return Total de horas del día
     */
    public BigDecimal getTotalHorasDia() {
        return horasTrabajadas.add(getTotalHorasExtras());
    }

    /**
     * Verifica si el trabajador ha registrado salida.
     * @return true si hay hora de salida registrada
     */
    public boolean tieneSalida() {
        return horaSalida != null;
    }

    @Override
    public String toString() {
        return "Asistencia{" +
                "idAsistencia=" + idAsistencia +
                ", idTrabajador=" + idTrabajador +
                ", fecha=" + fecha +
                ", horaIngreso=" + horaIngreso +
                ", horaSalida=" + horaSalida +
                ", lugarTrabajo='" + lugarTrabajo + '\'' +
                ", detalleLabor='" + detalleLabor + '\'' +
                ", horasTrabajadas=" + horasTrabajadas +
                ", horasExtras25=" + horasExtras25 +
                ", horasExtras35=" + horasExtras35 +
                ", esFeriadoDomingo=" + esFeriadoDomingo +
                '}';
    }
}

