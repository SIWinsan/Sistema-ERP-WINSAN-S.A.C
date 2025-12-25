package com.winsan.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Clase modelo que representa el registro de alimentación de un trabajador.
 * Incluye información sobre el tipo de comida, proveedor y costo.
 */
public class Alimentacion {
    private int idAlimentacion;
    private int idTrabajador;
    private LocalDate fecha;
    private String tipoComida;
    private String proveedor;
    private BigDecimal costo;

    // Constantes para tipos de comida
    public static final String TIPO_DESAYUNO = "Desayuno";
    public static final String TIPO_ALMUERZO = "Almuerzo";
    public static final String TIPO_CENA = "Cena";

    // Constantes para proveedores
    public static final String PROVEEDOR_HABITUAL = "Habitual";
    public static final String PROVEEDOR_EXTERNO = "Externo";

    // Constructor por defecto
    public Alimentacion() {}

    // Constructor con parámetros
    public Alimentacion(int idTrabajador, LocalDate fecha, String tipoComida, 
                       String proveedor, BigDecimal costo) {
        this.idTrabajador = idTrabajador;
        this.fecha = fecha;
        this.tipoComida = tipoComida;
        this.proveedor = proveedor;
        this.costo = costo;
    }

    // Getters y Setters
    public int getIdAlimentacion() {
        return idAlimentacion;
    }

    public void setIdAlimentacion(int idAlimentacion) {
        this.idAlimentacion = idAlimentacion;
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

    public String getTipoComida() {
        return tipoComida;
    }

    public void setTipoComida(String tipoComida) {
        this.tipoComida = tipoComida;
    }

    public String getProveedor() {
        return proveedor;
    }

    public void setProveedor(String proveedor) {
        this.proveedor = proveedor;
    }

    public BigDecimal getCosto() {
        return costo;
    }

    public void setCosto(BigDecimal costo) {
        this.costo = costo;
    }

    /**
     * Verifica si es desayuno.
     * @return true si es desayuno
     */
    public boolean esDesayuno() {
        return TIPO_DESAYUNO.equals(tipoComida);
    }

    /**
     * Verifica si es almuerzo.
     * @return true si es almuerzo
     */
    public boolean esAlmuerzo() {
        return TIPO_ALMUERZO.equals(tipoComida);
    }

    /**
     * Verifica si es cena.
     * @return true si es cena
     */
    public boolean esCena() {
        return TIPO_CENA.equals(tipoComida);
    }

    /**
     * Verifica si es del proveedor habitual.
     * @return true si es del proveedor habitual
     */
    public boolean esProveedorHabitual() {
        return PROVEEDOR_HABITUAL.equals(proveedor);
    }

    /**
     * Verifica si es de proveedor externo.
     * @return true si es de proveedor externo
     */
    public boolean esProveedorExterno() {
        return PROVEEDOR_EXTERNO.equals(proveedor);
    }

    @Override
public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("ID Alimentación: ").append(idAlimentacion)
      .append(" | ID Trabajador: ").append(idTrabajador)
      .append(" | Fecha: ").append(fecha)
      .append(" | Tipo de Comida: ").append(tipoComida)
      .append(" | Proveedor: ").append(proveedor)
      .append(" | Costo: S/ ").append(costo);
    return sb.toString();
}

}

