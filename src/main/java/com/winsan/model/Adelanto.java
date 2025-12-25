package com.winsan.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Clase modelo que representa un adelanto de quincena otorgado a un trabajador.
 */
public class Adelanto {
    private int idAdelanto;
    private int idTrabajador;
    private LocalDate fechaAdelanto;
    private BigDecimal monto;
    private String periodoDescuento;
    private String estado;
    private String deuda;
    
    // Constructor por defecto
    public Adelanto() {}

    // Constructor con parámetros

    public Adelanto(int idTrabajador, LocalDate fechaAdelanto, BigDecimal monto, String periodoDescuento, String estado, String deuda) {
        this.idTrabajador = idTrabajador;
        this.fechaAdelanto = fechaAdelanto;
        this.monto = monto;
        this.periodoDescuento = periodoDescuento;
        this.estado = estado;
        this.deuda = deuda;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
    
    
    
    
    // Getters y Setters
    public int getIdAdelanto() {
        return idAdelanto;
    }

    public void setIdAdelanto(int idAdelanto) {
        this.idAdelanto = idAdelanto;
    }

    public int getIdTrabajador() {
        return idTrabajador;
    }

    public void setIdTrabajador(int idTrabajador) {
        this.idTrabajador = idTrabajador;
    }

    public LocalDate getFechaAdelanto() {
        return fechaAdelanto;
    }

    public void setFechaAdelanto(LocalDate fechaAdelanto) {
        this.fechaAdelanto = fechaAdelanto;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }

    public String getPeriodoDescuento() {
        return periodoDescuento;
    }

    public void setPeriodoDescuento(String periodoDescuento) {
        this.periodoDescuento = periodoDescuento;
    }

    public String getDeuda() {
        return deuda;
    }

    public void setDeuda(String deuda) {
        this.deuda = deuda;
    }
    
    

    @Override
public String toString() {
    return "Adelanto{" +
            "idAdelanto=" + idAdelanto +
            ", idTrabajador=" + idTrabajador +
            ", fechaAdelanto=" + fechaAdelanto +
            ", monto=" + monto +
            ", periodoDescuento='" + periodoDescuento + '\'' +
            ", estado='" + estado + '\'' +
            '}';
}

}

