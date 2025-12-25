package com.winsan.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Clase modelo que representa un préstamo otorgado a un trabajador.
 */
public class Prestamo {
    private int idPrestamo;
    private int idTrabajador;
    private LocalDate fechaPrestamo;
    private BigDecimal montoTotal;
    private BigDecimal montoPagado;
    private int cuotas;
    private int cuotasPagadas;
    private String estado;

    
    private Trabajador trabajador;

    // Constantes para estados
    public static final String ESTADO_PENDIENTE = "Pendiente";
    public static final String ESTADO_PAGADO = "Pagado";

    // Constructor por defecto
    public Prestamo() {
        this.montoPagado = BigDecimal.ZERO;
        this.cuotasPagadas = 0;
        this.estado = ESTADO_PENDIENTE;
    }

    // Constructor con parámetros
    public Prestamo(int idTrabajador, LocalDate fechaPrestamo, BigDecimal montoTotal, int cuotas) {
        this();
        this.idTrabajador = idTrabajador;
        this.fechaPrestamo = fechaPrestamo;
        this.montoTotal = montoTotal;
        this.cuotas = cuotas;
    }

    // Getters y Setters
    public int getIdPrestamo() {
        return idPrestamo;
    }

    public void setIdPrestamo(int idPrestamo) {
        this.idPrestamo = idPrestamo;
    }

    public int getIdTrabajador() {
        return idTrabajador;
    }

    public void setIdTrabajador(int idTrabajador) {
        this.idTrabajador = idTrabajador;
    }

    public LocalDate getFechaPrestamo() {
        return fechaPrestamo;
    }

    public void setFechaPrestamo(LocalDate fechaPrestamo) {
        this.fechaPrestamo = fechaPrestamo;
    }

    public BigDecimal getMontoTotal() {
        return montoTotal;
    }

    public void setMontoTotal(BigDecimal montoTotal) {
        this.montoTotal = montoTotal;
    }

    public BigDecimal getMontoPagado() {
        return montoPagado;
    }

    public void setMontoPagado(BigDecimal montoPagado) {
        this.montoPagado = montoPagado;
    }

    public int getCuotas() {
        return cuotas;
    }

    public void setCuotas(int cuotas) {
        this.cuotas = cuotas;
    }

    public int getCuotasPagadas() {
        return cuotasPagadas;
    }

    public void setCuotasPagadas(int cuotasPagadas) {
        this.cuotasPagadas = cuotasPagadas;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    /**
     * Calcula el saldo pendiente del préstamo.
     * @return Saldo pendiente
     */
    public BigDecimal getSaldoPendiente() {
        return montoTotal.subtract(montoPagado);
    }
    
    public Trabajador getTrabajador() {
    return trabajador;
}

public void setTrabajador(Trabajador trabajador) {
    this.trabajador = trabajador;
}


    /**
     * Calcula el monto de cada cuota.
     * @return Monto por cuota
     */
    public BigDecimal getMontoPorCuota() {
        if (cuotas == 0) return BigDecimal.ZERO;
        return montoTotal.divide(new BigDecimal(cuotas), 2, java.math.RoundingMode.HALF_UP);
    }

    /**
     * Verifica si el préstamo está completamente pagado.
     * @return true si está pagado
     */
    public boolean estaPagado() {
        return ESTADO_PAGADO.equals(estado) || cuotasPagadas >= cuotas;
    }

    /**
     * Verifica si el préstamo está pendiente.
     * @return true si está pendiente
     */
    public boolean estaPendiente() {
        return ESTADO_PENDIENTE.equals(estado) && cuotasPagadas < cuotas;
    }

    @Override
    public String toString() {
        return "Prestamo{" +
                "idPrestamo=" + idPrestamo +
                ", idTrabajador=" + idTrabajador +
                ", fechaPrestamo=" + fechaPrestamo +
                ", montoTotal=" + montoTotal +
                ", montoPagado=" + montoPagado +
                ", cuotas=" + cuotas +
                ", cuotasPagadas=" + cuotasPagadas +
                ", estado='" + estado + '\'' +
                '}';
    }
}

