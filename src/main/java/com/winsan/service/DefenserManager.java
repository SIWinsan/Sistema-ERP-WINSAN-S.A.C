package com.winsan.service;

import com.winsan.dao.DefenseDAO;
import com.winsan.model.Defense;
import com.winsan.util.Logger;

import java.time.LocalDate;
import java.util.List;

public class DefenserManager {

    private DefenseDAO defenseDAO;

    public DefenserManager() {
        this.defenseDAO = new DefenseDAO();
    }

    /* =========================================
       REGISTRAR DEFENSE
       ========================================= */
    public int registrarDefense(Defense defense) {

        try {

            // 🔹 Regla de negocio: si no hay delito definido
            if (defense.getDelitoProceso() == null || defense.getDelitoProceso().trim().isEmpty()) {
                defense.setDelitoProceso("SIN OBSERVACIONES");
            }

            if (defense.getObservaciones() == null || defense.getObservaciones().trim().isEmpty()) {
                defense.setObservaciones("SIN OBSERVACIONES");
            }

            // 🔹 Si no se coloca fecha solicitud → hoy
            if (defense.getFechaSolicitud() == null) {
                defense.setFechaSolicitud(LocalDate.now());
            }

            return defenseDAO.insertar(defense);

        } catch (Exception e) {
            Logger.error("Error en Manager al registrar defense: " + e.getMessage());
            return -1;
        }
    }

    /* =========================================
       ACTUALIZAR
       ========================================= */
    public boolean actualizarDefense(Defense defense) {

        try {

            if (defense.getDelitoProceso() == null || defense.getDelitoProceso().trim().isEmpty()) {
                defense.setDelitoProceso("SIN OBSERVACIONES");
            }

            if (defense.getObservaciones() == null || defense.getObservaciones().trim().isEmpty()) {
                defense.setObservaciones("SIN OBSERVACIONES");
            }

            return defenseDAO.actualizar(defense);

        } catch (Exception e) {
            Logger.error("Error en Manager al actualizar defense: " + e.getMessage());
            return false;
        }
    }

    /* =========================================
       ELIMINAR
       ========================================= */
    public boolean eliminarDefense(int id) {
        return defenseDAO.eliminar(id);
    }

    /* =========================================
       BUSCAR POR ID
       ========================================= */
    public Defense buscarPorId(int id) {
        return defenseDAO.buscarPorId(id);
    }

    /* =========================================
       OBTENER TODOS
       ========================================= */
    public List<Defense> obtenerTodos() {
        return defenseDAO.obtenerTodos();
    }

    /* =========================================
       OBTENER POR TRABAJADOR
       ========================================= */
    public List<Defense> obtenerPorTrabajador(int idTrabajador) {
        return defenseDAO.obtenerPorTrabajador(idTrabajador);
    }

    /* =========================================
       OBTENER PROCESOS PENDIENTES
       (fecha_respuesta null)
       ========================================= */
    public List<Defense> obtenerPendientes(int idTrabajador) {

        List<Defense> lista = defenseDAO.obtenerPorTrabajador(idTrabajador);

        lista.removeIf(defense -> defense.getFechaRespuesta() != null);

        return lista;
    }

    /* =========================================
       VERIFICAR SI TIENE PROCESO ACTIVO
       ========================================= */
    public boolean tieneProcesoActivo(int idTrabajador) {

        List<Defense> pendientes = obtenerPendientes(idTrabajador);

        return !pendientes.isEmpty();
    }
} 