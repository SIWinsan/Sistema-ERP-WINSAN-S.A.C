package com.winsan.service;

import com.winsan.dao.EMODAO;
import com.winsan.model.EMO;
import java.time.LocalDate;
import java.util.List;

/**
 * Clase service para gestionar la lógica de negocio de los EMOs.
 * Intermediario entre la UI y el DAO.
 */
public class EMOManager {
    private EMODAO emoDao;

    public EMOManager() {
        this.emoDao = new EMODAO();
    }

    /**
     * Registra un nuevo EMO con cálculo automático de fecha de vencimiento.
     * @param idTrabajador ID del trabajador
     * @param fechaExamen Fecha del examen
     * @param estado Estado del examen
     * @param restricciones Restricciones (si las hay)
     * @return ID del EMO registrado, -1 si hay error
     */
    public int registrarEMO(int idTrabajador, LocalDate fechaExamen, String estado, String restricciones) {
        LocalDate fechaVencimiento = calcularFechaVencimiento(fechaExamen);
        
        EMO emo = new EMO(idTrabajador, fechaExamen, fechaVencimiento, estado, restricciones);
        return emoDao.insertarEMO(emo);
    }

    /**
     * Calcula la fecha de vencimiento (fecha_examen + 1 año).
     * @param fechaExamen Fecha del examen
     * @return Fecha de vencimiento
     */
    public LocalDate calcularFechaVencimiento(LocalDate fechaExamen) {
        return fechaExamen.plusYears(1);
    }

    /**
     * Obtiene todos los EMOs.
     * @return Lista de todos los EMOs
     */
    public List<EMO> obtenerTodosEMOs() {
        return emoDao.obtenerTodos();
    }

    /**
     * Obtiene EMOs por ID de trabajador.
     * @param idTrabajador ID del trabajador
     * @return Lista de EMOs del trabajador
     */
    public List<EMO> obtenerEMOsPorTrabajador(int idTrabajador) {
        return emoDao.buscarPorIdTrabajador(idTrabajador);
    }

    /**
     * Obtiene EMOs próximos a vencer (≤ 30 días).
     * @return Lista de EMOs próximos a vencer
     */
    public List<EMO> obtenerEMOsProximosAVencer() {
        return emoDao.obtenerProximosAVencer();
    }

    /**
     * Obtiene EMOs vencidos.
     * @return Lista de EMOs vencidos
     */
    public List<EMO> obtenerEMOsVencidos() {
        return emoDao.obtenerVencidos();
    }

    /**
     * Actualiza el estado de un EMO.
     * @param idEmo ID del EMO
     * @param estado Nuevo estado
     * @return true si la actualización fue exitosa
     */
    public boolean actualizarEstadoEMO(int idEmo, String estado) {
        return emoDao.actualizarEstado(idEmo, estado);
    }

    /**
     * Elimina un EMO.
     * @param idEmo ID del EMO a eliminar
     * @return true si la eliminación fue exitosa
     */
    public boolean eliminarEMO(int idEmo) {
        return emoDao.eliminarEMO(idEmo);
    }

    /**
     * Verifica si un trabajador tiene EMO vigente.
     * @param idTrabajador ID del trabajador
     * @return true si tiene EMO vigente
     */
    public boolean tieneEMOVigente(int idTrabajador) {
        List<EMO> emos = emoDao.buscarPorIdTrabajador(idTrabajador);
        LocalDate hoy = LocalDate.now();
        
        for (EMO emo : emos) {
            if (!emo.estaVencido() && emo.esApto()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Obtiene el último EMO de un trabajador.
     * @param idTrabajador ID del trabajador
     * @return Último EMO del trabajador o null si no tiene
     */
    public EMO obtenerUltimoEMO(int idTrabajador) {
        List<EMO> emos = emoDao.buscarPorIdTrabajador(idTrabajador);
        return emos.isEmpty() ? null : emos.get(0);
    }
}