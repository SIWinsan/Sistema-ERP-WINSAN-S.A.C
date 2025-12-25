package com.winsan.service;

import com.winsan.dao.AlimentacionDAO;
import com.winsan.model.Alimentacion;

import java.time.LocalDate;
import java.util.List;

/**
 * Clase service que actúa como intermediario entre la UI y el DAO para operaciones de alimentación.
 * Maneja la lógica de negocio relacionada con los registros de alimentación.
 */
public class AlimentacionManager {
    private AlimentacionDAO alimentacionDAO;

    public AlimentacionManager() {
        this.alimentacionDAO = new AlimentacionDAO();
    }

    /**
     * Registra un nuevo consumo de alimentación.
     * @param alimentacion Objeto Alimentacion a registrar
     * @return ID del registro insertado, -1 si hay error
     */
    public int registrarAlimentacion(Alimentacion alimentacion) {
        // Validar que no exista un registro duplicado
        if (alimentacionDAO.existeRegistro(
            alimentacion.getIdTrabajador(), 
            alimentacion.getFecha(), 
            alimentacion.getTipoComida())) {
            
            System.err.println("Ya existe un registro para este trabajador en la fecha y tipo de comida especificados");
            return -1;
        }

        // Validar que el costo sea positivo
        if (alimentacion.getCosto().compareTo(java.math.BigDecimal.ZERO) <= 0) {
            System.err.println("El costo debe ser mayor a cero");
            return -1;
        }

        return alimentacionDAO.insertar(alimentacion);
    }

    /**
     * Obtiene todos los registros de alimentación.
     * @return Lista de todos los registros
     */
    public List<Alimentacion> obtenerTodosRegistros() {
        return alimentacionDAO.obtenerTodos();
    }

    /**
     * Obtiene registros de alimentación por trabajador.
     * @param idTrabajador ID del trabajador
     * @return Lista de registros del trabajador
     */
    public List<Alimentacion> obtenerRegistrosPorTrabajador(int idTrabajador) {
        return alimentacionDAO.obtenerPorTrabajador(idTrabajador);
    }

    /**
     * Obtiene registros de alimentación por rango de fechas.
     * @param fechaInicio Fecha de inicio
     * @param fechaFin Fecha de fin
     * @return Lista de registros en el rango de fechas
     */
    public List<Alimentacion> obtenerRegistrosPorFecha(LocalDate fechaInicio, LocalDate fechaFin) {
        return alimentacionDAO.obtenerPorRangoFechas(fechaInicio, fechaFin);
    }

    /**
     * Calcula el costo total de alimentación por trabajador en un período.
     * @param idTrabajador ID del trabajador
     * @param fechaInicio Fecha de inicio
     * @param fechaFin Fecha de fin
     * @return Costo total
     */
    public double calcularCostoTotalPorTrabajador(int idTrabajador, LocalDate fechaInicio, LocalDate fechaFin) {
        return alimentacionDAO.obtenerCostoTotalPorTrabajador(idTrabajador, fechaInicio, fechaFin);
    }

    /**
     * Verifica si un trabajador ya tiene registrado un tipo de comida en una fecha específica.
     * @param idTrabajador ID del trabajador
     * @param fecha Fecha a verificar
     * @param tipoComida Tipo de comida
     * @return true si ya existe un registro
     */
    public boolean verificarRegistroExistente(int idTrabajador, LocalDate fecha, String tipoComida) {
        return alimentacionDAO.existeRegistro(idTrabajador, fecha, tipoComida);
    }
    
    
}