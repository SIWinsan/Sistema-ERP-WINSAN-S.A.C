package com.winsan.model;


import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Clase modelo que representa el registro de asistencia de un trabajador.
 * Incluye información sobre horas trabajadas, horas extras y lugar de trabajo.
 */
public class Asistencia {
    private int idAsistencia;
    private int idTrabajador;
    private LocalDateTime hora_ingreso;
    private LocalDateTime hora_Salida;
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
    public Asistencia(int idTrabajador,  LocalDateTime hora_ingreso, 
                     String lugarTrabajo, boolean esFeriadoDomingo) {
        this.idTrabajador = idTrabajador;
        this.hora_ingreso = hora_ingreso;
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



    public LocalDateTime getHora_ingreso() {
        return hora_ingreso;
    }

    public void setHora_ingreso(LocalDateTime hora_ingreso) {
        this.hora_ingreso = hora_ingreso;
    }

    public LocalDateTime getHora_Salida() {
        return hora_Salida;
    }

    public void setHora_Salida(LocalDateTime hora_Salida) {
        this.hora_Salida = hora_Salida;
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

    BigDecimal he25 = horasExtras25 != null ? horasExtras25 : BigDecimal.ZERO;
    BigDecimal he35 = horasExtras35 != null ? horasExtras35 : BigDecimal.ZERO;
    BigDecimal dt   = dobleTurno != null ? dobleTurno : BigDecimal.ZERO;

    return he25.add(he35).add(dt);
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
        return hora_Salida != null;
    }

    @Override
    public String toString() {
        return "Asistencia{" +
                "idAsistencia=" + idAsistencia +
                ", idTrabajador=" + idTrabajador +  
                ", horaIngreso=" + hora_ingreso +
                ", horaSalida=" + hora_Salida +
                ", lugarTrabajo='" + lugarTrabajo + '\'' +
                ", detalleLabor='" + detalleLabor + '\'' +
                ", horasTrabajadas=" + horasTrabajadas +
                ", horasExtras25=" + horasExtras25 +
                ", horasExtras35=" + horasExtras35 +
                ", horasExtras35=" + dobleTurno +
                ", esFeriadoDomingo=" + esFeriadoDomingo +
                '}';
    }
}
