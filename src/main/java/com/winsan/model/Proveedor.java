package com.winsan.model;

import java.time.LocalDateTime;

public class Proveedor {
    private int id;
    private String nombre;
    private String tipo; // MATERIAL, SERVICIO, SUBCONTRATO, CLIENTE
    private String documento;
    private String contacto;
    private String telefono;
    private String email;
    private String direccion;
    private String estado; // ACTIVO, OBSERVADO, INACTIVO
    private boolean esCliente;
    private LocalDateTime fechaRegistro;
    private LocalDateTime fechaActualizacion;

    // Constructores
    public Proveedor() {}

    public Proveedor(int id, String nombre, String tipo, String documento, String contacto, 
                    String telefono, String email, String direccion, String estado, 
                    boolean esCliente, LocalDateTime fechaRegistro, LocalDateTime fechaActualizacion) {
        this.id = id;
        this.nombre = nombre;
        this.tipo = tipo;
        this.documento = documento;
        this.contacto = contacto;
        this.telefono = telefono;
        this.email = email;
        this.direccion = direccion;
        this.estado = estado;
        this.esCliente = esCliente;
        this.fechaRegistro = fechaRegistro;
        this.fechaActualizacion = fechaActualizacion;
    }

    // Getters y Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public String getDocumento() { return documento; }
    public void setDocumento(String documento) { this.documento = documento; }

    public String getContacto() { return contacto; }
    public void setContacto(String contacto) { this.contacto = contacto; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public boolean isEsCliente() { return esCliente; }
    public void setEsCliente(boolean esCliente) { this.esCliente = esCliente; }

    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDateTime fechaRegistro) { this.fechaRegistro = fechaRegistro; }

    public LocalDateTime getFechaActualizacion() { return fechaActualizacion; }
    public void setFechaActualizacion(LocalDateTime fechaActualizacion) { this.fechaActualizacion = fechaActualizacion; }

    @Override
    public String toString() {
        return nombre + " (" + documento + ") - " + estado;
    }
}