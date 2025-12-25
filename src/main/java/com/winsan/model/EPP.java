package com.winsan.model;

/**
 * Clase modelo que representa un Equipo de Protección Personal (EPP).
 * Contiene información sobre el inventario y características del EPP.
 */
public class EPP {
    private int idEpp;
    private String nombre;
    private String descripcion;
    private int stockTotal;
    private int stockDisponible;
    private String unidadMedida;

    // Constructor por defecto
    public EPP() {}

    // Constructor con parámetros
    public EPP(String nombre, String descripcion, int stockTotal, 
               int stockDisponible, String unidadMedida) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.stockTotal = stockTotal;
        this.stockDisponible = stockDisponible;
        this.unidadMedida = unidadMedida;
    }

    // Getters y Setters
    public int getIdEpp() {
        return idEpp;
    }

    public void setIdEpp(int idEpp) {
        this.idEpp = idEpp;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public int getStockTotal() {
        return stockTotal;
    }

    public void setStockTotal(int stockTotal) {
        this.stockTotal = stockTotal;
    }

    public int getStockDisponible() {
        return stockDisponible;
    }

    public void setStockDisponible(int stockDisponible) {
        this.stockDisponible = stockDisponible;
    }

    public String getUnidadMedida() {
        return unidadMedida;
    }

    public void setUnidadMedida(String unidadMedida) {
        this.unidadMedida = unidadMedida;
    }

    /**
     * Calcula el stock entregado (total - disponible).
     * @return Cantidad de EPP entregado
     */
    public int getStockEntregado() {
        return stockTotal - stockDisponible;
    }

    /**
     * Verifica si hay stock disponible.
     * @return true si hay stock disponible, false en caso contrario
     */
    public boolean tieneStockDisponible() {
        return stockDisponible > 0;
    }

    /**
     * Reduce el stock disponible en la cantidad especificada.
     * @param cantidad Cantidad a reducir
     * @return true si la operación fue exitosa, false si no hay suficiente stock
     */
    public boolean reducirStock(int cantidad) {
        if (stockDisponible >= cantidad) {
            stockDisponible -= cantidad;
            return true;
        }
        return false;
    }

    /**
     * Aumenta el stock disponible en la cantidad especificada.
     * @param cantidad Cantidad a aumentar
     */
    public void aumentarStock(int cantidad) {
        stockDisponible += cantidad;
        stockTotal += cantidad;
    }

    @Override
    public String toString() {
        return "EPP{" +
                "idEpp=" + idEpp +
                ", nombre='" + nombre + '\'' +
                ", descripcion='" + descripcion + '\'' +
                ", stockTotal=" + stockTotal +
                ", stockDisponible=" + stockDisponible +
                ", unidadMedida='" + unidadMedida + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        EPP epp = (EPP) obj;
        return idEpp == epp.idEpp;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(idEpp);
    }
}

