package com.winsan.integration;

import com.winsan.dao.TrabajadorDAO;
import com.winsan.service.AsistenciaManager;
import com.winsan.model.Trabajador;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class HikvisionService {

    public void procesarEvento(int devicePersonId, LocalDateTime fechaHora) {

        TrabajadorDAO trabajadorDAO = new TrabajadorDAO();
        AsistenciaManager asistenciaManager = new AsistenciaManager();

        // 1️⃣ Buscar trabajador por ID del sensor
        Trabajador trabajador = trabajadorDAO.buscarPorDevicePersonId(devicePersonId);

        if (trabajador == null) {
            System.out.println("No existe trabajador con device_person_id: " + devicePersonId);
            return;
        }

        LocalDate fecha = fechaHora.toLocalDate();
        LocalTime hora = fechaHora.toLocalTime();

        // 2️⃣ Verificar si ya tiene asistencia hoy
        boolean yaTieneIngreso = asistenciaManager
                .obtenerAsistenciasPorFecha(fecha)
                .stream()
                .anyMatch(a -> a.getIdTrabajador() == trabajador.getIdTrabajador());

        if (!yaTieneIngreso) {

            asistenciaManager.registrarIngreso(
                    trabajador.getIdTrabajador(),
                    fecha,
                    hora,
                    "Oficina"
            );

            System.out.println("Ingreso registrado");

        } else {

            asistenciaManager.registrarSalida(
                    trabajador.getIdTrabajador(),
                    fecha,
                    hora,
                    "Salida automática"
            );

            System.out.println("Salida registrada");
        }
    }
}
