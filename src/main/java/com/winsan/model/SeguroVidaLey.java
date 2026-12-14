package com.winsan.model;

import com.winsan.util.Logger;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * Clase modelo que representa un Seguro de Vida Ley.
 */
public class SeguroVidaLey {
    private int idSeguroVidaLey;
    private int idTrabajador;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private String estado;
    private List<Beneficiario> beneficiarios;

    // Estados
    public static final String ESTADO_ACTIVO = "Activo";
    public static final String ESTADO_VENCIDO = "Vencido";
    public static final String ESTADO_CANCELADO = "Cancelado";

    public SeguroVidaLey() {
        this.beneficiarios = new ArrayList<>();
    }

    public SeguroVidaLey(int idTrabajador, LocalDate fechaInicio, LocalDate fechaFin, String estado) {
        this();
        this.idTrabajador = idTrabajador;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.estado = estado;
    }

    // Getters y Setters
    public int getIdSeguroVidaLey() { return idSeguroVidaLey; }
    public void setIdSeguroVidaLey(int idSeguroVidaLey) { this.idSeguroVidaLey = idSeguroVidaLey; }

    public int getIdTrabajador() { return idTrabajador; }
    public void setIdTrabajador(int idTrabajador) { this.idTrabajador = idTrabajador; }

    public LocalDate getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDate fechaInicio) { this.fechaInicio = fechaInicio; }

    public LocalDate getFechaFin() { return fechaFin; }
    public void setFechaFin(LocalDate fechaFin) { this.fechaFin = fechaFin; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public List<Beneficiario> getBeneficiarios() { return beneficiarios; }
    public void setBeneficiarios(List<Beneficiario> beneficiarios) { this.beneficiarios = beneficiarios; }

    public void agregarBeneficiario(Beneficiario beneficiario) {
        this.beneficiarios.add(beneficiario);
    }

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
         Logger.info("Días hasta vencimiento de seguro SCTR (Model): " + dias);
        return dias;
           
    }
    
        public boolean estaProximoAVencer() {
        long dias = diasHastaVencimiento();
        return dias >= 0 && dias <= 30;
    }
    /**
     * Verifica si la suma de porcentajes de beneficiarios es 100%.
     */
    public boolean porcentajesValidos() {
        double total = 0;
        for (Beneficiario b : beneficiarios) {
            total += b.getPorcentaje();
        }
        return Math.abs(total - 100.0) < 0.01;
    }

    @Override
    public String toString() {
        return "SeguroVidaLey{" +
                "idSeguroVidaLey=" + idSeguroVidaLey +
                ", idTrabajador=" + idTrabajador +
                ", fechaInicio=" + fechaInicio +
                ", fechaFin=" + fechaFin +
                ", estado='" + estado + '\'' +
                ", beneficiarios=" + beneficiarios.size() +
                '}';
    }
}