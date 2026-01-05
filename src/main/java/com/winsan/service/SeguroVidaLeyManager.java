package com.winsan.service;

import com.winsan.dao.SeguroVidaLeyDAO;
import com.winsan.model.SeguroVidaLey;
import com.winsan.model.Beneficiario;
import com.winsan.util.Logger;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Manager para la gestión de la lógica de negocio de Seguros de Vida Ley.
 */
public class SeguroVidaLeyManager {

    private final SeguroVidaLeyDAO seguroVidaLeyDAO;

    public SeguroVidaLeyManager() {
        this.seguroVidaLeyDAO = new SeguroVidaLeyDAO();
    }

    /**
     * Registra un nuevo Seguro de Vida Ley con beneficiarios.
     */
    public int registrarSeguroVidaLey(int idTrabajador, LocalDate fechaInicio,
            LocalDate fechaFin, String estado,
            List<Beneficiario> beneficiarios) throws SQLException {
        if (!validarDatos(idTrabajador, fechaInicio, fechaFin, estado, beneficiarios)) {
            return -1;
        }

        if (seguroVidaLeyDAO.yaExistePorTrabajadorVidaLey(idTrabajador)) {
            SeguroVidaLey seguro = new SeguroVidaLey(idTrabajador, fechaInicio, fechaFin, estado);
            seguro.setBeneficiarios(beneficiarios);
            return seguroVidaLeyDAO.insertar(seguro);
        } else {
            return -1;
        }

    }

    /**
     * Actualiza un Seguro de Vida Ley existente.
     */
    public boolean actualizarSeguroVidaLey(int idSeguro, int idTrabajador,
            LocalDate fechaInicio, LocalDate fechaFin,
            String estado, List<Beneficiario> beneficiarios) {
        if (!validarDatos(idTrabajador, fechaInicio, fechaFin, estado, beneficiarios)) {
            return false;
        }

        SeguroVidaLey seguroExistente = seguroVidaLeyDAO.buscarPorId(idSeguro);
        if (seguroExistente == null) {
            return false;
        }

        SeguroVidaLey seguro = new SeguroVidaLey(idTrabajador, fechaInicio, fechaFin, estado);
        seguro.setIdSeguroVidaLey(idSeguro);
        seguro.setBeneficiarios(beneficiarios);
        return seguroVidaLeyDAO.actualizar(seguro);
    }

    /**
     * Obtiene un Seguro de Vida Ley por ID.
     */
    public SeguroVidaLey obtenerSeguroVidaLeyPorId(int id) {
        return seguroVidaLeyDAO.buscarPorId(id);
    }

    /**
     * Obtiene Seguros de Vida Ley por trabajador.
     */
    public List<SeguroVidaLey> obtenerSegurosVidaLeyPorTrabajador(int idTrabajador) {
        return seguroVidaLeyDAO.obtenerPorTrabajador(idTrabajador);
    }

    /**
     * Obtiene todos los Seguros de Vida Ley.
     */
    public List<SeguroVidaLey> obtenerTodosLosSegurosVidaLey() throws SQLException {

        System.out.println("El usuario entró a Obtener todos los seguros vida ley");
        List<SeguroVidaLey> seguro = seguroVidaLeyDAO.listarTodos();

        for (SeguroVidaLey seguros : seguro) {
            if (seguros.estaVencido()) {
                seguroVidaLeyDAO.estadoVencido(seguros.getIdSeguroVidaLey());
                System.out.println("Seguro actualizado a vencido");
            }
        }

        return seguro;
    }

    /*
    public List<SeguroVidaLey> obtenerTodosLosSegurosVidaLey() throws SQLException {
        
        System.out.println("El usuario entró a Obtener todos los seguros vida ley");
        List <SeguroVidaLey> seguro = seguroVidaLeyDAO.listarTodos();
        for(SeguroVidaLey seguros: seguro){
            if(seguros.estaVencido()){
                seguroVidaLeyDAO.estadoVencido(seguros.getIdSeguroVidaLey());
                System.out.println("Seguro actualizado a vencido");
            }
          seguro.add(seguros); 
        }
        return seguro;
    }
     */
    /**
     * Obtiene Seguros de Vida Ley activos.
     */
    public List<SeguroVidaLey> obtenerSegurosVidaLeyActivos() {
        return seguroVidaLeyDAO.obtenerActivos();
    }

    /**
     * Elimina un Seguro de Vida Ley.
     */
    public boolean eliminarSeguroVidaLey(int id) {
        return seguroVidaLeyDAO.eliminar(id);
    }

    /**
     * Verifica si un trabajador tiene Seguro de Vida Ley activo.
     */
    public boolean tieneSeguroVidaLeyActivo(int idTrabajador) {
        List<SeguroVidaLey> seguros = seguroVidaLeyDAO.obtenerPorTrabajador(idTrabajador);
        for (SeguroVidaLey seguro : seguros) {
            if (seguro.estaActivo()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Obtiene el Seguro de Vida Ley activo de un trabajador.
     */
    public SeguroVidaLey obtenerSeguroVidaLeyActivo(int idTrabajador) {
        List<SeguroVidaLey> seguros = seguroVidaLeyDAO.obtenerPorTrabajador(idTrabajador);
        for (SeguroVidaLey seguro : seguros) {
            if (seguro.estaActivo()) {
                return seguro;
            }
        }
        return null;
    }

    public SeguroVidaLey EstadoVencido(int idTrabajador) throws SQLException {
        List<SeguroVidaLey> seguros = seguroVidaLeyDAO.obtenerPorTrabajador(idTrabajador);
        for (SeguroVidaLey seguro : seguros) {
            if (seguro.estaVencido()) {
                seguroVidaLeyDAO.estadoVencido(idTrabajador);
                return seguro;
            }
        }
        return null;
    }

    /**
     * Valida los datos del Seguro de Vida Ley.
     */
    private boolean validarDatos(int idTrabajador, LocalDate fechaInicio,
            LocalDate fechaFin, String estado,
            List<Beneficiario> beneficiarios) {
        if (idTrabajador <= 0) {
            System.err.println("ID de trabajador inválido");
            return false;
        }

        if (fechaInicio == null) {
            System.err.println("Fecha de inicio requerida");
            return false;
        }

        if (fechaFin != null && fechaInicio.isAfter(fechaFin)) {
            System.err.println("Fecha de inicio no puede ser posterior a fecha fin");
            return false;
        }

        if (estado == null || !estado.equals(SeguroVidaLey.ESTADO_ACTIVO)
                && !estado.equals(SeguroVidaLey.ESTADO_VENCIDO)
                && !estado.equals(SeguroVidaLey.ESTADO_CANCELADO)) {
            System.err.println("Estado inválido");
            return false;
        }

        if (beneficiarios == null || beneficiarios.isEmpty()) {
            System.err.println("Debe haber al menos un beneficiario");
            return false;
        }

        // Validar que la suma de porcentajes sea 100%
        double totalPorcentaje = 0;
        for (Beneficiario beneficiario : beneficiarios) {
            totalPorcentaje += beneficiario.getPorcentaje();
        }

        if (Math.abs(totalPorcentaje - 100.0) > 0.01) {
            System.err.println("La suma de porcentajes de beneficiarios debe ser 100%");
            return false;
        }

        return true;
    }

    public boolean actualizarEstado(int id_seguro, int id_trabajador, String estado, String estadoActual) throws SQLException {
        Logger.titulo("Entrando al manager dedicado (Vida Ley Manager)");

        Logger.info("Estado actual: " + estadoActual);

        if (estado.equalsIgnoreCase("Activo")) {

            if (seguroVidaLeyDAO.yaExistePorTrabajadorVidaLey(id_trabajador)) {
                Logger.ok("Actualizando estado a Activo");
                Logger.info("Id del seguro: " + id_seguro);
                Logger.info("Id del trabajador: " + id_seguro);
                Logger.ok("Nuevo estado actualizado: " + estado);
                return seguroVidaLeyDAO.actualizarEstado(id_seguro, estado);

            } else {
                Logger.error("Error al actualizar el estado del seguro a " + estado);
                Logger.info("Id del seguro: " + id_seguro);
                Logger.info("Id del trabajador: " + id_seguro);
                Logger.error("Estado intentado: " + estado);

                return false;
            }
        }
        Logger.ok("Actualizando estado a Activo");
        Logger.info("Id del seguro: " + id_seguro);
        Logger.info("Id del trabajador: " + id_seguro);
        Logger.ok("Nuevo estado actualizado: " + estado);
        return seguroVidaLeyDAO.actualizarEstado(id_seguro, estado);
    }

    public List<Beneficiario> obtenerBeneficiariosPorSeguro(int idSeguro) {
        SeguroVidaLey seguro = seguroVidaLeyDAO.buscarPorId(idSeguro);
        return seguro != null ? seguro.getBeneficiarios() : List.of();
    }

}
