/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.winsan.model;

import java.time.LocalDate;

/**
 *
 * @author COMPUTER
 */
public class Defense {
        private int idDefense;
    private int idTrabajador;

    private String nombreTrabajador;
    private String apellidosTrabajador;
    private String dni;
    private String cargo;

    private String observaciones; 
    private String delitoProceso;

    private LocalDate fechaSolicitud;
    private LocalDate fechaRespuesta;

    public Defense() {
    }
    
    

    public Defense(int idTrabajador, String nombreTrabajador, String apellidosTrabajador, String dni, String cargo, String observaciones, String delitoProceso, LocalDate fechaSolicitud, LocalDate fechaRespuesta) {
        this.idTrabajador = idTrabajador;
        this.nombreTrabajador = nombreTrabajador;
        this.apellidosTrabajador = apellidosTrabajador;
        this.dni = dni;
        this.cargo = cargo;
        this.observaciones = observaciones;
        this.delitoProceso = delitoProceso;
        this.fechaSolicitud = fechaSolicitud;
        this.fechaRespuesta = fechaRespuesta;
    }

    public int getIdTrabajador() {
        return idTrabajador;
    }

    public void setIdTrabajador(int idTrabajador) {
        this.idTrabajador = idTrabajador;
    }

    public String getNombreTrabajador() {
        return nombreTrabajador;
    }

    public void setNombreTrabajador(String nombreTrabajador) {
        this.nombreTrabajador = nombreTrabajador;
    }

    public String getApellidosTrabajador() {
        return apellidosTrabajador;
    }

    public void setApellidosTrabajador(String apellidosTrabajador) {
        this.apellidosTrabajador = apellidosTrabajador;
    }

    public String getDni() {
        return dni;
    }

    public void setDni(String dni) {
        this.dni = dni;
    }

    public String getCargo() {
        return cargo;
    }

    public void setCargo(String cargo) {
        this.cargo = cargo;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public String getDelitoProceso() {
        return delitoProceso;
    }

    public void setDelitoProceso(String delitoProceso) {
        this.delitoProceso = delitoProceso;
    }

    public LocalDate getFechaSolicitud() {
        return fechaSolicitud;
    }

    public void setFechaSolicitud(LocalDate fechaSolicitud) {
        this.fechaSolicitud = fechaSolicitud;
    }

    public LocalDate getFechaRespuesta() {
        return fechaRespuesta;
    }

    public void setFechaRespuesta(LocalDate fechaRespuesta) {
        this.fechaRespuesta = fechaRespuesta;
    }

    public int getIdDefense() {
        return idDefense;
    }

    public void setIdDefense(int idDefense) {
        this.idDefense = idDefense;
    }

    public String getNombresCompleto(){
        return nombreTrabajador + apellidosTrabajador;
    }
    
       @Override
    public String toString() {
        return "Defense{" +
                "idDefense=" + idDefense +
                ", trabajador=" + getNombresCompleto() +
                ", observaciones='" + observaciones + '\'' +
                ", fechaSolicitud=" + fechaSolicitud +
                ", fechaRespuesta=" + fechaRespuesta +
                '}';
    }
    
    
    
    public boolean tieneObservacion(){
        return "VER".equalsIgnoreCase(observaciones);
    }
    
}
    
    




