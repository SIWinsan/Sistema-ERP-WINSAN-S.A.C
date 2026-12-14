package com.winsan.service;

import com.sun.jna.platform.win32.Sspi.TimeStamp;
import com.winsan.dao.AsistenciaDAO;
import com.winsan.dao.TrabajadorDAO;
import com.winsan.model.Asistencia;
import com.winsan.model.Trabajador;
import com.winsan.util.Logger;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Date;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Gestor de asistencia que maneja la lógica de negocio relacionada con el
 * registro de asistencia, cálculo de horas trabajadas y horas extras.
 */
public class AsistenciaManager {

    private AsistenciaDAO asistenciaDAO;
    private TrabajadorDAO trabajadorDAO;

    // Constantes para cálculos
    private static final LocalTime HORA_INICIO_JORNADA = LocalTime.of(8, 0);
    private static final LocalTime hora_inicio_almuerzo = LocalTime.of(8, 0);
    private static final LocalTime hora_fin_almuerzo = LocalTime.of(21, 0);
    private static final LocalTime hora_inicio_desayuno = LocalTime.of(00, 0);
    private static final LocalTime hora_fin_desayuno = LocalTime.of(7, 0);
    private static final LocalTime hora_inicio_Cena = LocalTime.of(22, 0);
    private static final LocalTime hora_fin_cena = LocalTime.of(00, 0);
    private static final LocalTime HORA_FIN_JORNADA = LocalTime.of(17, 0);
    private static final LocalTime HORA_INICIO_ALMUERZO = LocalTime.of(12, 0);
    private static final LocalTime HORA_FIN_ALMUERZO = LocalTime.of(13, 0);
    private static final BigDecimal horaDesayuno = new BigDecimal("1.00");
    private static final BigDecimal horaAlmuerzo = new BigDecimal("1.00");
    private static final BigDecimal hora_cena = new BigDecimal("1.00");
    private static final BigDecimal HORAS_JORNADA_NORMAL = new BigDecimal("8.00");
    private static final BigDecimal PORCENTAJE_EXTRA_25 = new BigDecimal("1.25");
    private static final BigDecimal PORCENTAJE_EXTRA_35 = new BigDecimal("1.35");
    private static final BigDecimal PORCENTAJE_EXTRA_DOBLE = new BigDecimal("2.00");
    private static final BigDecimal PORCENTAJE_FERIADO_DOMINGO = new BigDecimal("2.00");
    private static final int MAX_HORAS_EXTRAS_GENERAL = 48;
    private static final int MAX_HORAS_EXTRAS_BACKUS = 48;

    public AsistenciaManager() {
        this.asistenciaDAO = new AsistenciaDAO();
        this.trabajadorDAO = new TrabajadorDAO();
    }

    /**
     * Registra el ingreso de un trabajador.
     *
     * @param idTrabajador ID del trabajador
     * @param fecha Fecha del ingreso
     * @param horaIngreso Hora de ingreso
     * @param lugarTrabajo Lugar de trabajo (Backus o Taller)
     * @return ID de la asistencia creada, -1 si hay error
     */
    public int registrarIngreso(int idTrabajador, LocalDateTime fecha_hora_ingreso, String lugarTrabajo) {
        // Verificar si ya existe registro para este trabajador en esta fecha
        Asistencia existente = asistenciaDAO.buscarPorTrabajadorYFecha(idTrabajador, (fecha_hora_ingreso).toLocalDate());
        if (existente != null) {
            throw new IllegalStateException("Ya existe un registro de asistencia para este trabajador en la fecha especificada");
        }

        // Verificar si es feriado o domingo
        boolean esFeriadoDomingo = esFeriadoODomingo((fecha_hora_ingreso).toLocalDate());

        // Crear nuevo registro de asistencia
        Asistencia asistencia = new Asistencia(idTrabajador, fecha_hora_ingreso, lugarTrabajo, esFeriadoDomingo);

        return asistenciaDAO.insertar(asistencia);
    }

    /**
     * Registra la salida de un trabajador y calcula las horas trabajadas.
     *
     * @param idTrabajador ID del trabajador
     * @param fecha Fecha de la salida
     * @param horaSalida Hora de salida
     * @param detalleLabor Detalle de la labor realizada
     * @return true si el registro fue exitoso
     */
    public boolean registrarSalida(int idTrabajador, LocalDateTime horaSalida, String detalleLabor) {
        // Buscar el registro de asistencia del día
        Asistencia asistencia = asistenciaDAO.buscarPorTrabajadorYFecha(idTrabajador, horaSalida.toLocalDate());
        if (asistencia == null) {
            throw new IllegalStateException("No se encontró registro de ingreso para este trabajador en la fecha especificada");
        }

        if (asistencia.getHora_Salida() != null) {
            throw new IllegalStateException("Ya se registró la salida para este trabajador en la fecha especificada");
        }

        // Actualizar la asistencia con la hora de salida y detalle de labor
        asistencia.setHora_Salida(horaSalida);
        asistencia.setDetalleLabor(detalleLabor);

        // Calcular horas trabajadas y horas extras
        calcularHorasTrabajadas(asistencia);

        return asistenciaDAO.actualizar(asistencia);
    }

    public boolean registrarSalidaPorId(int idAsistencia,
            int idTrabajador,
            LocalDateTime horaSalida,
            String detalleLabor) throws SQLException {

        Asistencia asistencia = asistenciaDAO
                .buscarPorIdAsistenciaEidTrabajador(idAsistencia, idTrabajador);

        if (asistencia == null) {
            throw new IllegalStateException("No se encontró la asistencia con ese ID para el trabajador.");
        }

        if (asistencia.getHora_Salida() != null) {
            throw new IllegalStateException("La salida ya fue registrada.");
        }

        asistencia.setHora_Salida(horaSalida);
        asistencia.setDetalleLabor(detalleLabor);

        // Aquí mantienes tu misma lógica de cálculo
        calcularHorasTrabajadas(asistencia);

        return asistenciaDAO.actualizar(asistencia);
    }

    /**
     * Calcula las horas trabajadas y horas extras de una asistencia.
     *
     * @param asistencia Objeto Asistencia a calcular
     */
    private void calcularHorasTrabajadas(Asistencia asistencia) {

        LocalDateTime ingreso = asistencia.getHora_ingreso();
        LocalDateTime salida = asistencia.getHora_Salida();

        if (salida == null) {
            return;
        }

        // 🔹 Si salida es antes que ingreso, asumimos que cruzó medianoche
        if (salida.isBefore(ingreso)) {
            salida = salida.plusDays(1);
        }

        // 🔹 Calcular minutos totales reales
        long minutosTotal = ChronoUnit.MINUTES.between(ingreso, salida);

        // 🔹 Restar comidas automáticamente
        long descuentoMinutos = calcularDescuentoComidas(ingreso, salida);
        minutosTotal -= descuentoMinutos;

        if (minutosTotal < 0) {
            minutosTotal = 0;
        }

        BigDecimal horasTotal = new BigDecimal(minutosTotal)
                .divide(new BigDecimal("60"), 2, RoundingMode.HALF_UP);

        // 🔹 Feriado o domingo
        if (asistencia.isEsFeriadoDomingo()) {
            asistencia.setHorasTrabajadas(BigDecimal.ZERO);
            asistencia.setHorasExtras25(BigDecimal.ZERO);
            asistencia.setHorasExtras35(BigDecimal.ZERO);
            asistencia.setDobleTurno(horasTotal);
            return;
        }

        // 🔹 Jornada normal 8h
        BigDecimal jornadaNormal = new BigDecimal("8.00");

        if (horasTotal.compareTo(jornadaNormal) <= 0) {

            asistencia.setHorasTrabajadas(horasTotal);
            asistencia.setHorasExtras25(BigDecimal.ZERO);
            asistencia.setHorasExtras35(BigDecimal.ZERO);
            asistencia.setDobleTurno(BigDecimal.ZERO);

        } else {

            asistencia.setHorasTrabajadas(jornadaNormal);

            BigDecimal extras = horasTotal.subtract(jornadaNormal);

            // HE 25% → máximo 2 horas
            BigDecimal he25 = extras.min(new BigDecimal("2"));
            asistencia.setHorasExtras25(he25);

            BigDecimal restante = extras.subtract(he25);

            // HE 35% → máximo 6 horas
            BigDecimal he35 = restante.min(new BigDecimal("6"));
            asistencia.setHorasExtras35(he35);

            restante = restante.subtract(he35);

            // Doble turno → lo que quede
            asistencia.setDobleTurno(restante.max(BigDecimal.ZERO));
        }
    }

    public long calcularDescuentoComidas(LocalDateTime ingreso, LocalDateTime salida) {

        long descuento = 0;

        LocalTime horaSalida = salida.toLocalTime();
        LocalDate fecha = ingreso.toLocalDate();

        // 🍳 DESAYUNO
        LocalTime limiteDesayuno = LocalTime.of(7, 0);

        if ((horaSalida.isBefore(limiteDesayuno) || horaSalida.equals(limiteDesayuno))
                && !ingreso.toLocalDate().equals(salida.toLocalDate())) {

            descuento += 60;
        }
        // 🍛 ALMUERZO
        LocalDateTime almuerzoInicio = fecha.atTime(8, 0);
        LocalDateTime almuerzoFin = fecha.atTime(21, 0);

        if (intersecta(ingreso, salida, almuerzoInicio, almuerzoFin)) {
            descuento += 60;
        }

        // 🌙 CENA
        LocalDateTime cenaInicio = fecha.atTime(22, 0);
        LocalDateTime cenaFin = fecha.plusDays(1).atTime(0, 0);

        if (intersecta(ingreso, salida, cenaInicio, cenaFin)) {
            descuento += 60;
        }

        return descuento;
    }

    private boolean intersecta(LocalDateTime inicioTurno,
            LocalDateTime finTurno,
            LocalDateTime inicioRango,
            LocalDateTime finRango) {

        return !finTurno.isBefore(inicioRango)
                && !inicioTurno.isAfter(finRango);
    }

    /**
     * Calcula el pago por día trabajado.
     *
     * @param asistencia Registro de asistencia
     * @param sueldoBaseDiario Sueldo base diario del trabajador
     * @return Monto a pagar por el día
     */
    public BigDecimal calcularPagoDiario(Asistencia asistencia, BigDecimal sueldoBaseDiario) {
        if (asistencia.getHora_Salida() == null) {
            return BigDecimal.ZERO; // No se puede calcular sin salida registrada
        }

        BigDecimal pagoTotal = BigDecimal.ZERO;

        if (asistencia.isEsFeriadoDomingo()) {
            // Feriados y domingos se pagan al doble
            pagoTotal = sueldoBaseDiario.multiply(PORCENTAJE_FERIADO_DOMINGO);
        } else {
            // Pago por horas normales
            BigDecimal pagoHorasNormales = asistencia.getHorasTrabajadas()
                    .divide(HORAS_JORNADA_NORMAL, 4, RoundingMode.HALF_UP)
                    .multiply(sueldoBaseDiario);

            // Pago por horas extras al 25%
            BigDecimal pagoExtras25 = asistencia.getHorasExtras25()
                    .divide(HORAS_JORNADA_NORMAL, 4, RoundingMode.HALF_UP)
                    .multiply(sueldoBaseDiario)
                    .multiply(PORCENTAJE_EXTRA_25);

            // Pago por horas extras al 35%
            BigDecimal pagoExtras35 = asistencia.getHorasExtras35()
                    .divide(HORAS_JORNADA_NORMAL, 4, RoundingMode.HALF_UP)
                    .multiply(sueldoBaseDiario)
                    .multiply(PORCENTAJE_EXTRA_35);

            BigDecimal dobleTurno = asistencia.getDobleTurno().divide(HORAS_JORNADA_NORMAL, 4, RoundingMode.HALF_UP).
                    multiply(sueldoBaseDiario).multiply(PORCENTAJE_FERIADO_DOMINGO);
            pagoTotal = pagoHorasNormales.add(pagoExtras25).add(pagoExtras35).add(dobleTurno);
        }

        return pagoTotal.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Obtiene las asistencias de un trabajador en un período.
     *
     * @param idTrabajador ID del trabajador
     * @param fechaInicio Fecha de inicio del período
     * @param fechaFin Fecha de fin del período
     * @return Lista de asistencias
     */
//    
    public List<Asistencia> obtenerAsistenciasPorPeriodo(int idTrabajador, LocalDate fechaInicio, LocalDate fechaFin) {
        return asistenciaDAO.obtenerPorTrabajadorYRangoFechas(idTrabajador, fechaInicio, fechaFin);
    }

    /*nuevo*/
    public List<Asistencia> obtenerAsistenciasPorFecha(LocalDate fecha) {
        return asistenciaDAO.obtenerPorRangoFechas(fecha, fecha);
    }

// AGREGA ESTOS MÉTODOS EN AsistenciaManager.java:
    /**
     * Obtiene asistencias por rango de fechas para todos los trabajadores
     */
    public List<Asistencia> obtenerAsistenciasPorRangoFechas(LocalDate fechaInicio, LocalDate fechaFin) {
        return asistenciaDAO.obtenerPorRangoFechas(fechaInicio, fechaFin);
    }

    /**
     * Obtiene asistencias por trabajador y rango de fechas
     */
    public List<Asistencia> obtenerAsistenciasPorTrabajadorYRango(int idTrabajador, LocalDate fechaInicio, LocalDate fechaFin) {
        return asistenciaDAO.obtenerPorTrabajadorYRangoFechas(idTrabajador, fechaInicio, fechaFin);
    }

    /**
     * Obtiene todas las asistencias sin salida registrada.
     *
     * @return Lista de asistencias sin salida
     */
    public List<Asistencia> obtenerAsistenciasSinSalida() {
        return asistenciaDAO.obtenerSinSalida();
    }

    /**
     * Verifica si una fecha es feriado o domingo.
     *
     * @param fecha Fecha a verificar
     * @return true si es feriado o domingo
     */
    private boolean esFeriadoODomingo(LocalDate fecha) {
        // Verificar si es domingo
        if (fecha.getDayOfWeek() == DayOfWeek.SUNDAY) {
            return true;
        }

        // Aquí se pueden agregar los feriados específicos del Perú
        // Por ahora, solo verificamos algunos feriados fijos
        int dia = fecha.getDayOfMonth();
        int mes = fecha.getMonthValue();

        // Año Nuevo
        if (mes == 1 && dia == 1) {
            return true;
        }
        // Día del Trabajo
        if (mes == 5 && dia == 1) {
            return true;
        }
        // Fiestas Patrias
        if (mes == 7 && (dia == 28 || dia == 29)) {
            return true;
        }
        // Navidad
        if (mes == 12 && dia == 25) {
            return true;
        }

        return false;
    }

    /**
     * Actualiza una asistencia existente.
     *
     * @param asistencia Asistencia a actualizar
     * @return true si la actualización fue exitosa
     */
    public boolean actualizarAsistencia(Asistencia asistencia) {
        if (asistencia.getHora_Salida() != null) {
            calcularHorasTrabajadas(asistencia);
        }
        return asistenciaDAO.actualizar(asistencia);
    }

    public boolean actualizarDetalle(Asistencia asistencia, String detalle) throws SQLException {
        if (asistencia == null || asistencia.getIdAsistencia() == 0 || detalle == null || detalle.isBlank()) {
            Logger.error("[MANAGER] Error al ingresar al editar el detalle de asistencia: " + asistencia + "\n" + detalle);
            throw new IllegalArgumentException("Asistencia Invalida o detalle inválido");

        }
        return asistenciaDAO.actualizarDetalleLabor(asistencia, detalle);
    }

    /**
     * Elimina una asistencia.
     *
     * @param idAsistencia ID de la asistencia a eliminar
     * @return true si la eliminación fue exitosa
     */
    public boolean eliminarAsistencia(int idAsistencia) {
        return asistenciaDAO.eliminar(idAsistencia);
    }

    public long calcularMinutosExtra(LocalTime ingreso, LocalTime salida) {
        long minutosTotal = ChronoUnit.MINUTES.between(ingreso, salida);
        minutosTotal -= 60; // almuerzo

        long jornada = 8 * 60;
        long minutosExtra = minutosTotal - jornada;

        return Math.max(minutosExtra, 0);
    }

    public List<Asistencia> buscarAsistencia(Integer idTrabajador,
            LocalDate fechaInicio,
            LocalDate fechaFin,
            String lugarTrabajo, String estado, int limit, int offset) throws SQLException {
        return asistenciaDAO.buscarAsistencia(idTrabajador, fechaInicio, fechaFin, lugarTrabajo, estado, limit, offset);

    }

    public int contar() throws SQLException {
        return asistenciaDAO.contar();
    }

    public boolean actualizacionFlexible(Asistencia asistencia) throws SQLException {
        return asistenciaDAO.actualizacionFlexible(asistencia);
    }

}
