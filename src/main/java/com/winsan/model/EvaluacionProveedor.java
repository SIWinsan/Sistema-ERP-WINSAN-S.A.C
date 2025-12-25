package com.winsan.model;

import java.time.LocalDate;

public class EvaluacionProveedor {
    private int id;
    private int proveedorId;
    private LocalDate fechaEvaluacion;
    private int calidad; // 1-5
    private int cumplimiento; // 1-5
    private int precio; // 1-5
    private String observaciones;
    private double puntajeTotal;
    private String evaluador;
    private LocalDate siguienteEvaluacion;

    // Constructores
    public EvaluacionProveedor() {}

    public EvaluacionProveedor(int id, int proveedorId, LocalDate fechaEvaluacion, 
                              int calidad, int cumplimiento, int precio, 
                              String observaciones, String evaluador, LocalDate siguienteEvaluacion) {
        this.id = id;
        this.proveedorId = proveedorId;
        this.fechaEvaluacion = fechaEvaluacion;
        this.calidad = calidad;
        this.cumplimiento = cumplimiento;
        this.precio = precio;
        this.observaciones = observaciones;
        this.puntajeTotal = calcularPuntajeTotal();
        this.evaluador = evaluador;
        this.siguienteEvaluacion = siguienteEvaluacion;
    }

    // Método para calcular el puntaje total (promedio de los 3 criterios)
    public double calcularPuntajeTotal() {
        return (calidad + cumplimiento + precio) / 3.0;
    }

    // Getters y Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getProveedorId() { return proveedorId; }
    public void setProveedorId(int proveedorId) { this.proveedorId = proveedorId; }

    public LocalDate getFechaEvaluacion() { return fechaEvaluacion; }
    public void setFechaEvaluacion(LocalDate fechaEvaluacion) { 
        this.fechaEvaluacion = fechaEvaluacion; 
    }

    public int getCalidad() { return calidad; }
    public void setCalidad(int calidad) { 
        this.calidad = calidad;
        this.puntajeTotal = calcularPuntajeTotal(); // Recalcular al cambiar
    }

    public int getCumplimiento() { return cumplimiento; }
    public void setCumplimiento(int cumplimiento) { 
        this.cumplimiento = cumplimiento;
        this.puntajeTotal = calcularPuntajeTotal(); // Recalcular al cambiar
    }

    public int getPrecio() { return precio; }
    public void setPrecio(int precio) { 
        this.precio = precio;
        this.puntajeTotal = calcularPuntajeTotal(); // Recalcular al cambiar
    }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }

    public double getPuntajeTotal() { 
        // Aseguramos que siempre esté calculado
        if (puntajeTotal == 0 && (calidad != 0 || cumplimiento != 0 || precio != 0)) {
            puntajeTotal = calcularPuntajeTotal();
        }
        return puntajeTotal; 
    }

    public String getEvaluador() { return evaluador; }
    public void setEvaluador(String evaluador) { this.evaluador = evaluador; }

    public LocalDate getSiguienteEvaluacion() { return siguienteEvaluacion; }
    public void setSiguienteEvaluacion(LocalDate siguienteEvaluacion) { 
        this.siguienteEvaluacion = siguienteEvaluacion; 
    }

    @Override
    public String toString() {
        return "Evaluación: " + String.format("%.2f", puntajeTotal) + " - " + fechaEvaluacion;
    }

    public void setPuntajeTotal(double aDouble) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}