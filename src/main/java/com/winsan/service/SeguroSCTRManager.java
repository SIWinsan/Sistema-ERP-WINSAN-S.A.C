package com.winsan.service;

import com.winsan.dao.SeguroSCTRDAO;
import com.winsan.model.SeguroSCTR;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import com.winsan.util.Logger;

/**
 * Manager para la gestión de la lógica de negocio de Seguros SCTR.
 */
public class SeguroSCTRManager {

    private final SeguroSCTRDAO seguroSCTRDAO;

    public SeguroSCTRManager() {
        this.seguroSCTRDAO = new SeguroSCTRDAO();
    }

    /**
     * Registra un nuevo Seguro SCTR.
     */
    public int registrarSeguroSCTR(int idTrabajador, String tipoSctr,
            LocalDate fechaInicio, LocalDate fechaFin, String estado) throws SQLException {
        if (!validarDatos(idTrabajador, tipoSctr, fechaInicio, fechaFin, estado)) {
            return -1;
        }

        if (seguroSCTRDAO.yaExistePorTrabajadorSCTR(idTrabajador)) {
            SeguroSCTR seguro = new SeguroSCTR(idTrabajador, tipoSctr, fechaInicio, fechaFin, estado);
            return seguroSCTRDAO.insertar(seguro);
        } else {
            return -1;
        }

    }

    /**
     * Actualiza un Seguro SCTR existente.
     */
    public boolean actualizarSeguroSCTR(int idSeguro, int idTrabajador, String tipoSctr,
            LocalDate fechaInicio, LocalDate fechaFin, String estado) throws SQLException {

        Logger.info("Entrando al metodo de actualizar Seguro");

        if (!validarDatos(idTrabajador, tipoSctr, fechaInicio, fechaFin, estado)) {
            return false;
        }

        SeguroSCTR seguroExistente = seguroSCTRDAO.buscarPorId(idSeguro);
        if (seguroExistente == null) {
            return false;
        }

        SeguroSCTR seguro = new SeguroSCTR(idTrabajador, tipoSctr, fechaInicio, fechaFin, estado);
        seguro.setIdSeguroSctr(idSeguro);
        return seguroSCTRDAO.actualizar(seguro);

    }

    /**
     * Obtiene un Seguro SCTR por ID.
     */
    public SeguroSCTR obtenerSeguroSCTRPorId(int id) {
        return seguroSCTRDAO.buscarPorId(id);
    }

    /**
     * Obtiene Seguros SCTR por trabajador.
     */
    public List<SeguroSCTR> obtenerSegurosSCTRPorTrabajador(int idTrabajador) {
        return seguroSCTRDAO.obtenerPorTrabajador(idTrabajador);
    }

    /**
     * Obtiene Seguros SCTR activos.
     */
    public List<SeguroSCTR> obtenerSegurosSCTRActivos() {
        return seguroSCTRDAO.obtenerActivos();
    }

    /**
     * Obtiene Seguros SCTR próximos a vencer.
     */
    public List<SeguroSCTR> obtenerSegurosSCTRProximosAVencer() {
        return seguroSCTRDAO.obtenerProximosAVencer();
    }

    /**
     * Obtiene todos los Seguros SCTR.
     */
    /**
     * Elimina un Seguro SCTR.
     */
    public boolean eliminarSeguroSCTR(int id) {
        return seguroSCTRDAO.eliminar(id);
    }

    /**
     * Verifica si un trabajador tiene Seguro SCTR activo.
     */
    public boolean tieneSeguroSCTRActivo(int idTrabajador) {
        List<SeguroSCTR> seguros = seguroSCTRDAO.obtenerPorTrabajador(idTrabajador);
        for (SeguroSCTR seguro : seguros) {
            if (seguro.estaActivo()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Obtiene el Seguro SCTR activo de un trabajador.
     */
    public SeguroSCTR obtenerSeguroSCTRActivo(int idTrabajador) {
        List<SeguroSCTR> seguros = seguroSCTRDAO.obtenerPorTrabajador(idTrabajador);
        for (SeguroSCTR seguro : seguros) {
            if (seguro.estaActivo()) {
                return seguro;
            }
        }
        return null;
    }

    /**
     * Valida los datos del Seguro SCTR.
     */
    private boolean validarDatos(int idTrabajador, String tipoSctr,
            LocalDate fechaInicio, LocalDate fechaFin, String estado) {
        if (idTrabajador <= 0) {
            System.err.println("ID de trabajador inválido");
            return false;
        }

        if (tipoSctr == null || !tipoSctr.equals(SeguroSCTR.TIPO_SALUD)
                && !tipoSctr.equals(SeguroSCTR.TIPO_PENSIONES)
                && !tipoSctr.equals(SeguroSCTR.TIPO_DOBLE)) {
            System.err.println("Tipo de SCTR inválido");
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

        if (estado == null || !estado.equals(SeguroSCTR.ESTADO_ACTIVO)
                && !estado.equals(SeguroSCTR.ESTADO_VENCIDO)
                && !estado.equals(SeguroSCTR.ESTADO_CANCELADO)) {
            System.err.println("Estado inválido");
            return false;
        }

        return true;
    }

    public List<SeguroSCTR> obtenerTodosLosSegurosSCTR() throws SQLException {
        Logger.numeral();
        Logger.titulo("(Entrando a) Obteniendo todos los Seguros SCTR...");

        Logger.titulo("Validando estado de los seguros...");
        List<SeguroSCTR> seguros = seguroSCTRDAO.listarTodos();
        for (SeguroSCTR seguro : seguros) {
            Logger.info("Seguro ID: " + seguro.getIdTrabajador());
            Logger.info("Fecha inicio; " + seguro.getFechaInicio());
            Logger.info("Fecha fin: " + seguro.getFechaFin());

            if (seguro.estaVencido()) {
                Logger.error("Estado: VENCIDO");
                seguroSCTRDAO.estaVencidoAc(seguro.getIdSeguroSctr());
            } else {
                Logger.ok("Estado: ACTIVO");
            }
            System.out.println();
        }

        Logger.separador();
        Logger.titulo("Finalizado");
        return seguros;
    }

    public boolean actualizarEstadoScrt(int id_seguro, int id_trabajador, String estado, String estadoActual) throws SQLException {

        Logger.titulo("Entrando a actualizacion en seguro Estado SCTR ");

        Logger.info("Estado actual: " + estadoActual);

        if (estado.equalsIgnoreCase("Activo")) {

            if (seguroSCTRDAO.yaExistePorTrabajadorSCTR(id_trabajador)) {
                Logger.ok("Actualizando estado a Activo");
                Logger.info("Id del seguro: " + id_seguro);
                Logger.info("Id del trabajador: " + id_seguro);
                Logger.ok("Nuevo estado actualizado: " + estado);
                return seguroSCTRDAO.ActualizarEstado(id_seguro, estado);
            } else {
                Logger.error("Error al actualizar "
                        + "el estado del seguro a " + estado);
                Logger.info("Id del seguro: " + id_seguro);
                Logger.info("Id del trabajador: " + id_seguro);
                Logger.error("Estado intentado: " + estado);

                return false;
            }

        }

            
        
                Logger.ok("Actualizando estado a " + estado);
                Logger.info("Id del seguro: " + id_seguro);
                Logger.info("Id del trabajador: " + id_seguro);
                Logger.info("Nuevo estado actualizado: " + estado);

                return seguroSCTRDAO.ActualizarEstado(id_seguro, estado);

    

        

    
}
}

