package com.winsan.integration;

import com.winsan.dao.TrabajadorDAO;
import com.winsan.model.Trabajador;
import com.winsan.service.AsistenciaManager;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Clase que maneja los eventos de los sensores (huella o Face ID)
 * y registra automáticamente la asistencia.
 */
public class SensorEventHandler {

    private TrabajadorDAO trabajadorDAO;
    private AsistenciaManager asistenciaManager;

    public SensorEventHandler() {
        this.trabajadorDAO = new TrabajadorDAO();
        this.asistenciaManager = new AsistenciaManager();
    }

    /**
     * Método principal que se llama cuando un sensor detecta a un trabajador.
     * @param devicePersonId ID del trabajador en el sensor
     * @param timestamp Fecha y hora del evento detectado
     */
    public void procesarEvento(int devicePersonId, LocalDate fecha, LocalTime hora) {
        Trabajador trabajador = trabajadorDAO.buscarPorDevicePersonId(devicePersonId);

        if (trabajador == null) {
            System.out.println("⚠ Trabajador no reconocido. devicePersonId: " + devicePersonId);
            return;
        }

        try {
            // Verificar si ya tiene registro hoy
            boolean tieneIngreso = false;
            var asistenciaHoy = asistenciaManager.obtenerAsistenciasPorTrabajadorYRango(
                    trabajador.getIdTrabajador(), fecha, fecha);

            if (asistenciaHoy != null && !asistenciaHoy.isEmpty()) {
                var ultima = asistenciaHoy.get(asistenciaHoy.size() - 1);
                if (ultima.getHoraSalida() == null) {
                    // Ya tiene ingreso, registrar salida
                    asistenciaManager.registrarSalida(
                            trabajador.getIdTrabajador(), fecha, hora, "Registro automático por sensor");
                    System.out.println("✅ Salida registrada para: " + trabajador.getNombres() + " " + trabajador.getApellidos() +
                                       " | Hora: " + hora);
                    return;
                } else {
                    tieneIngreso = true;
                }
            }

            // Si no tiene registro hoy, registrar ingreso
            if (!tieneIngreso) {
                asistenciaManager.registrarIngreso(
                        trabajador.getIdTrabajador(), fecha, hora, "Backus"); // o lugar que corresponda
                System.out.println("✅ Ingreso registrado para: " + trabajador.getNombres() + " " + trabajador.getApellidos() +
                                   " | Hora: " + hora);
            }

        } catch (Exception e) {
            System.err.println("Error registrando asistencia automática: " + e.getMessage());
        }
    }
}
