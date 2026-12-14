package com.winsan.model;


import java.math.BigDecimal;
import java.time.LocalDate;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author COMPUTER
 */
public class Cotizaciones {
    int id_cotizacion;
   
    String num_cotizacion;
    int id_trabajador;
    LocalDate fecha_cotizacion;
    
    BigDecimal monto_neto;
    String link;
    public Cotizaciones() {
    }

    public Cotizaciones(String num_cotizacion, int id_trabajador, LocalDate fecha_cotizacion, BigDecimal monto_neto, String link) {
        this.num_cotizacion = num_cotizacion;
        this.id_trabajador = id_trabajador;
        this.fecha_cotizacion = fecha_cotizacion;
        this.monto_neto = monto_neto;
        this.link = link;
    }

    public int getId_cotizacion() {
        return id_cotizacion;
    }

    public void setId_cotizacion(int id_cotizacion) {
        this.id_cotizacion = id_cotizacion;
    }

    public String getNum_cotizacion() {
        return num_cotizacion;
    }

    public void setNum_cotizacion(String num_cotizacion) {
        this.num_cotizacion = num_cotizacion;
    }

    public int getId_trabajador() {
        return id_trabajador;
    }

    public void setId_trabajador(int id_trabajador) {
        this.id_trabajador = id_trabajador;
    }

    public LocalDate getFecha_cotizacion() {
        return fecha_cotizacion;
    }

    public void setFecha_cotizacion(LocalDate fecha_cotizacion) {
        this.fecha_cotizacion = fecha_cotizacion;
    }

    public BigDecimal getMonto_neto() {
        return monto_neto;
    }

    public void setMonto_neto(BigDecimal monto_neto) {
        this.monto_neto = monto_neto;
    }

    public String getLink() {
        return link;
    }

    public void setLink(String link) {
        this.link = link;
    }

    @Override
    public String toString() {
        return "Cotizaciones{" + "id_cotizacion=" + id_cotizacion + ", num_cotizacion=" + num_cotizacion + ", id_trabajador=" + id_trabajador + ", fecha_cotizacion=" + fecha_cotizacion + ", monto_neto=" + monto_neto + ", link=" + link + '}';
    }

    
    

    
}
