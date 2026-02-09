package com.winsan.service;

import com.winsan.dao.BeneficiarioDAO;
import com.winsan.dao.SeguroSCTRDAO;
import com.winsan.dao.SeguroVidaLeyDAO;
import com.winsan.model.Beneficiario;
import com.winsan.model.SeguroSCTR;
import com.winsan.model.SeguroVidaLey;
import com.winsan.util.Logger;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Manager principal para la gestión integral de seguros.
 * Proporciona métodos unificados para ambos tipos de seguros.
 */
public class SegurosManager {
    private final SeguroSCTRManager sctrManager;
    private final SeguroVidaLeyManager vidaLeyManager;
private final BeneficiarioDAO beneficiarioDAO;
    public SegurosManager() {
        this.sctrManager = new SeguroSCTRManager();
        this.vidaLeyManager = new SeguroVidaLeyManager();
            this.beneficiarioDAO = new BeneficiarioDAO();   // ← ESTO FALTABA

    }

    
    /**
     * Verifica si un trabajador tiene todos los seguros requeridos activos.
     */
    public boolean tieneSegurosCompletos(int idTrabajador) {
        return sctrManager.tieneSeguroSCTRActivo(idTrabajador) && 
               vidaLeyManager.tieneSeguroVidaLeyActivo(idTrabajador);
    }

    /**
     * Obtiene el estado de seguros de un trabajador.
     */
    public String obtenerEstadoSeguros(int idTrabajador) {
        boolean tieneSCTR = sctrManager.tieneSeguroSCTRActivo(idTrabajador);
        boolean tieneVidaLey = vidaLeyManager.tieneSeguroVidaLeyActivo(idTrabajador);

        if (tieneSCTR && tieneVidaLey) {
            return "COMPLETO";
        } else if (tieneSCTR) {
            return "FALTA_VIDA_LEY";
        } else if (tieneVidaLey) {
            return "FALTA_SCTR";
        } else {
            return "SIN_SEGUROS";
        }
    }

    /**
     * Obtiene los seguros próximos a vencer de un trabajador.
     */
    
    public String obtenerAlertasSegurosSCTR(int idTrabajador){
        
        // Verificar SCTR
        
       StringBuilder alertas = new StringBuilder();

        SeguroSCTR sctr = sctrManager.obtenerSeguroSCTRActivo(idTrabajador);
        if (sctr != null && sctr.getFechaFin() != null) {
            long diasSCTR = sctr.diasHastaVencimiento();
            if (diasSCTR <= 30 && diasSCTR >= 0) {
                alertas.append("SCTR vence en ").append(diasSCTR).append(" días. ");
            }
        }
          return alertas.toString().isEmpty() ? "Sin alertas" : alertas.toString();
    }
    
    
    public String obtenerAlertasSeguros(int idTrabajador) {
        StringBuilder alertas = new StringBuilder();

        /* Verificar SCTR
        SeguroSCTR sctr = sctrManager.obtenerSeguroSCTRActivo(idTrabajador);
        if (sctr != null && sctr.getFechaFin() != null) {
            long diasSCTR = sctr.diasHastaVencimiento();
            if (diasSCTR <= 30 && diasSCTR >= 0) {
                alertas.append("SCTR vence en ").append(diasSCTR).append(" días. ");
            }
        }
        */
        // Verificar Vida Ley
        SeguroVidaLey vidaLey = vidaLeyManager.obtenerSeguroVidaLeyActivo(idTrabajador);
        if (vidaLey != null && vidaLey.getFechaFin() != null) {
            long diasVidaLey = vidaLey.diasHastaVencimiento();
            Logger.info("Días hasta vencimiento de seguro Ley (Manager): " + diasVidaLey);
            if (diasVidaLey <= 30 && diasVidaLey >= 0) {
                
                alertas.append("Vida Ley vence en ").append(diasVidaLey).append(" días.");
            }
        }

        return alertas.toString().isEmpty() ? "Sin alertas" : alertas.toString();
    }

    /**
     * Obtiene seguros próximos a vencer en el sistema.
     */
    public List<SeguroSCTR> obtenerSCTRProximosAVencer() {
        return sctrManager.obtenerSegurosSCTRProximosAVencer();
    }

    // Métodos de delegación para SCTR
    public int registrarSCTR(int idTrabajador, String tipoSctr, 
                            LocalDate fechaInicio, LocalDate fechaFin, String estado) throws SQLException {
        return sctrManager.registrarSeguroSCTR(idTrabajador, tipoSctr, fechaInicio, fechaFin, estado);
    }

    public List<SeguroSCTR> obtenerSCTRPorTrabajador(int idTrabajador) {
        return sctrManager.obtenerSegurosSCTRPorTrabajador(idTrabajador);
    }

    // Métodos de delegación para Vida Ley
    public int registrarVidaLey(int idTrabajador, LocalDate fechaInicio, 
                               LocalDate fechaFin, String estado, 
                               List<com.winsan.model.Beneficiario> beneficiarios) throws SQLException {
        return vidaLeyManager.registrarSeguroVidaLey(idTrabajador, fechaInicio, fechaFin, estado, beneficiarios);
    }

    public List<SeguroVidaLey> obtenerVidaLeyPorTrabajador(int idTrabajador) {
        return vidaLeyManager.obtenerSegurosVidaLeyPorTrabajador(idTrabajador);
    }
    
    /**
 * Obtiene todos los seguros SCTR.
 */
public List<SeguroSCTR> obtenerTodosSCTR() throws SQLException {
    // Necesitamos implementar este método en SeguroSCTRDAO
    
    return sctrManager.obtenerTodosLosSegurosSCTR();
}

/**
 * Obtiene seguros SCTR activos.
 */
public List<SeguroSCTR> obtenerSCTRActivos() {
    SeguroSCTRDAO sctrDAO = new SeguroSCTRDAO();
    return sctrDAO.obtenerActivos();
}

/**
 * Obtiene seguros Vida Ley activos.
 */
public List<SeguroVidaLey> obtenerVidaLeyActivos() {
    // Necesitamos implementar este método en SeguroVidaLeyDAO
    SeguroVidaLeyDAO vidaLeyDAO = new SeguroVidaLeyDAO();
    return vidaLeyDAO.obtenerActivos();
}

/**
 * Obtiene todos los seguros Vida Ley.
 */
public List<SeguroVidaLey> obtenerTodosVidaLey() throws SQLException {
    // Necesitamos implementar este método en SeguroVidaLeyDAO
   SeguroVidaLeyManager seguro = new SeguroVidaLeyManager();
    return seguro.obtenerTodosLosSegurosVidaLey();
}

public List<Beneficiario> listarBeneficiario(int idSeguro) throws SQLException {
    return beneficiarioDAO.cargarporid(idSeguro);
}
    public List<Beneficiario> obtenerBeneficiariosPorSeguro(int idSeguro) {
    return vidaLeyManager.obtenerBeneficiariosPorSeguro(idSeguro);
}

    
    public boolean actualizarEstadoSCTR(int idSeguro,int id_trabajador ,String nuevoEstado, String estadoActual ) throws SQLException{
        System.out.println("Probando actualizacion SCTR ");
        Logger.ok("Entra al metodo");
        return sctrManager.actualizarEstadoScrt(idSeguro, id_trabajador, nuevoEstado,estadoActual);
    }
    
    public boolean actualizarEstadoVidaLey(int idSeguro,int id_trabajador,  String nuevoEstado, String estadoActual) throws SQLException{
        System.out.println("Probando actualizacion Seguro Vida Ley (Manager General de seguros) ");
        return vidaLeyManager.actualizarEstado(idSeguro,id_trabajador, nuevoEstado,estadoActual);
    }
}