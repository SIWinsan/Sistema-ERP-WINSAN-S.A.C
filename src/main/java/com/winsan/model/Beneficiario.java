package com.winsan.model;

/**
 * Clase modelo que representa un Beneficiario de Seguro de Vida Ley.
 */
public class Beneficiario {
    private int idBeneficiario;
    private int idSeguroVidaLey;
    private String dni;
    private String nombres;
    private String apellidos;
    private String parentesco;
    private double porcentaje;

    public Beneficiario() {}

    public Beneficiario(int idSeguroVidaLey, String dni, String nombres, String apellidos, String parentesco, double porcentaje) {
        this.idSeguroVidaLey = idSeguroVidaLey;
        this.dni = dni;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.parentesco = parentesco;
        this.porcentaje = porcentaje;
    }

    public String getDni() {
        return dni;
    }

    public void setDni(String dni) {
        this.dni = dni;
    }

    
  


    // Getters y Setters
    public int getIdBeneficiario() { return idBeneficiario; }
    public void setIdBeneficiario(int idBeneficiario) { this.idBeneficiario = idBeneficiario; }

    public int getIdSeguroVidaLey() { return idSeguroVidaLey; }
    public void setIdSeguroVidaLey(int idSeguroVidaLey) { this.idSeguroVidaLey = idSeguroVidaLey; }

    public String getNombres() { return nombres; }
    public void setNombres(String nombres) { this.nombres = nombres; }

    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }

    public String getParentesco() { return parentesco; }
    public void setParentesco(String parentesco) { this.parentesco = parentesco; }

    public double getPorcentaje() { return porcentaje; }
    public void setPorcentaje(double porcentaje) { this.porcentaje = porcentaje; }

    public String getNombreCompleto() {
        return nombres + " " + apellidos;
    }

    @Override
    public String toString() {
        return "Beneficiario{" +
                "idBeneficiario=" + idBeneficiario +
                ", dni='" + dni +
                ", nombres='" + nombres + '\'' +
                ", apellidos='" + apellidos + '\'' +
                ", parentesco='" + parentesco + '\'' +
                ", porcentaje=" + porcentaje +
                '}';
    }
}