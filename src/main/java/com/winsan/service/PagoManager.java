package com.winsan.service;

import com.mysql.cj.result.BigDecimalValueFactory;
import com.winsan.dao.*;
import com.winsan.model.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.Month;
import java.time.YearMonth;
import java.util.List;
import javax.swing.JOptionPane;
import com.winsan.util.LogHelper;
import java.time.Duration;

public class PagoManager {

    private PagoDAO pagoDAO;
    private AsistenciaDAO asistenciaDAO;
    private TrabajadorDAO trabajadorDAO;
    private AdelantoDAO adelantoDAO;
    private PrestamoDAO prestamoDAO;
    private AsistenciaManager asistenciaManager;

    public PagoManager() {
        this.pagoDAO = new PagoDAO();
        this.asistenciaDAO = new AsistenciaDAO();
        this.trabajadorDAO = new TrabajadorDAO();
        this.adelantoDAO = new AdelantoDAO();
        this.prestamoDAO = new PrestamoDAO();
        this.asistenciaManager = new AsistenciaManager();
    }

    // Clase interna para centralizar totales
    private class TotalesPago {

        BigDecimal sueldoTotal = BigDecimal.ZERO;
        BigDecimal adelantosPendientes = BigDecimal.ZERO;
        BigDecimal adelantosOtorgados = BigDecimal.ZERO;
        BigDecimal prestamosTotales = BigDecimal.ZERO;
        BigDecimal sueldoNeto = BigDecimal.ZERO;
        List<Asistencia> asistencias;
        BigDecimal deudaAdelanto = BigDecimal.ZERO;
        BigDecimal cts = BigDecimal.ZERO;
    }

    // -------------------------
    // Calcula totales de un trabajador en un periodo
    private TotalesPago calcularTotales(int idTrabajador, LocalDate fechaInicio, LocalDate fechaFin) throws SQLException {
        TotalesPago t = new TotalesPago();
        Trabajador trabajador = trabajadorDAO.buscarPorId(idTrabajador);
        if (trabajador == null) {
            throw new IllegalArgumentException("Trabajador no encontrado");
        }

        List<Asistencia> asistencias = asistenciaDAO.obtenerNoPagadas(idTrabajador, fechaInicio, fechaFin);
        t.asistencias = asistencias;

        for (Asistencia a : asistencias) {
            if (a.getHoraSalida() != null) {
                BigDecimal pagoDiario = asistenciaManager.calcularPagoDiario(a, trabajador.getSueldoBase());
                if (pagoDiario != null) {
                    t.sueldoNeto = t.sueldoNeto.add(pagoDiario);
                }
            }
        }

        t.adelantosPendientes = calcularAdelantosPeriodo(idTrabajador, fechaInicio, fechaFin);
        t.adelantosOtorgados = obtenerAdelantosOtorgados(idTrabajador, fechaInicio, fechaFin);
        t.prestamosTotales = calcularCuotasPrestamosPeriodo(idTrabajador, fechaInicio, fechaFin);
        t.deudaAdelanto = CalcularDeudaAdelanto(idTrabajador, fechaInicio, fechaFin);

        return t;
    }

    public Pago calcularPagoMensualSinRegistrar(int idTrabajador, int mes, int año) throws SQLException {

        LogHelper.log("PagoManager => Entró al método calcularPagoMensual() validando el SIN REGISTRAR");
        System.out.println("PagoManager => Entró al método calcularPagoMensual()validando el SIN REGISTRAR");

        LocalDate fechaInicio = LocalDate.of(año, mes, 1);
        LocalDate fechaFin = fechaInicio.withDayOfMonth(fechaInicio.lengthOfMonth());

        TotalesPago t = calcularTotales(idTrabajador, fechaInicio, fechaFin);

        Pago pago = new Pago(idTrabajador, String.format("%d/%d", mes, año), LocalDate.now(), t.sueldoTotal);
        pago.setSueldoNeto(t.sueldoNeto);
        pago.setAdelantos(t.adelantosOtorgados);   // Descuento por adelantos pendientes
        pago.setDescuentos(t.deudaAdelanto);// Bonos o adelantos informativos
        pago.setPrestamos(t.prestamosTotales);     // Descuento por préstamos

        boolean CTFpagado = pagoDAO.verificarPagoCtf(idTrabajador, String.format("%d/%d", mes, año));

        // Calculamos CTS y gratificaciones según mes
        Trabajador trabajador = trabajadorDAO.buscarPorId(idTrabajador);

        int mesValue = fechaInicio.getMonthValue();
        if (!CTFpagado && (mesValue == Month.MAY.getValue() || mesValue == Month.NOVEMBER.getValue())) {
            BigDecimal sueldoPromedio = calcularSueldoMensual(idTrabajador, LocalDate.now());
            BigDecimal ctsCalculada = calcularCTS(trabajador, sueldoPromedio);

            pago.setCts(ctsCalculada);

        } else {
            pago.setCts(BigDecimal.ZERO);
        }
        boolean validarGrati = pagoDAO.verificarGratificacion(idTrabajador, String.format("%d/%d", mes, año));
        if( !validarGrati && (mes == Month.JULY.getValue() || mes == Month.DECEMBER.getValue())) {
            BigDecimal sueldoPromedio = calcularSueldoMensual(idTrabajador, LocalDate.now());
            pago.setGratificaciones(calcularGratificacion(trabajador, sueldoPromedio));

           
        }

        BigDecimal sueldoNeto = t.sueldoNeto.add(pago.getSueldoNeto());

        System.out.println("Sueldo: " + sueldoNeto);
        System.out.println("Cts: " + pago.getCts());

        pago.setSueldoNeto(sueldoNeto);

        return pago;
    }

    // -------------------------
    // Registra el pago real en BD
    public Pago pagarVacaciones(int idTrabajador, int mes, int año) throws SQLException {

        System.out.println("Entrando al metodo de pagar por Vacaciones ");

        BigDecimal pagoV = pagoDAO.pagoTrabajador(idTrabajador);
        Pago pago = null;
        System.out.println("PagoV: " + pagoV);
       
        if (pagoDAO.verificarVacacionesPorTrabajador(idTrabajador, String.format("%d/%d", mes, año))) {
            
            System.out.println("No tiene paga de vacaiones");
            
            BigDecimal vacacionesCompletas = pagoV.multiply(BigDecimal.valueOf(20));
            pago = new Pago(idTrabajador, String.format("%d/%d", mes, año), LocalDate.now(),BigDecimal.ZERO, vacacionesCompletas, "Vacaciones");
            System.out.println("Pago de vacaciones completas: " + vacacionesCompletas);
        } else {
            System.out.println("Error al hacer el pago de vacaciones o ya hay vacaciones pagadas este mes");
        }
        return pago;
    }

    public Pago registrarPagoReal(int idTrabajador, int mes, int año) throws SQLException {

        LogHelper.log("⚙️ PagoManager → Entró al método registrarPago() VALIDANDO CTS REAL");
        System.out.println("⚙️ PagoManager → Entró al método registrarPago() VALIDANDO CTS REAL");

        LocalDate fechaInicio = LocalDate.of(año, mes, 1);
        LocalDate fechaFin = fechaInicio.withDayOfMonth(fechaInicio.lengthOfMonth());

        TotalesPago t = calcularTotales(idTrabajador, fechaInicio, fechaFin);

        Pago pago = new Pago(idTrabajador, String.format("%d/%d", mes, año), LocalDate.now(), t.sueldoNeto);
        pago.setSueldoNeto(t.sueldoNeto);
        pago.setAdelantos(t.adelantosOtorgados);
        pago.setBonos(t.adelantosOtorgados);
        pago.setPrestamos(t.prestamosTotales);
        pago.setDescuentos(t.deudaAdelanto);

        boolean CTFpagado = pagoDAO.verificarPagoCtf(idTrabajador, String.format("%d/%d", mes, año));

        Trabajador trabajador = trabajadorDAO.buscarPorId(idTrabajador);

        int mesValue = fechaInicio.getMonthValue();
        if (!CTFpagado && (mesValue == Month.MAY.getValue() || mesValue == Month.NOVEMBER.getValue())) {

            BigDecimal sueldoMensual = calcularSueldoMensual(idTrabajador, LocalDate.now());

            System.out.println("💰 Sueldo mensual calculado: " + sueldoMensual);

            BigDecimal ctsCalculada = calcularCTS(trabajador, sueldoMensual);
            pago.setCts(ctsCalculada);
        }

        boolean validarGrati = pagoDAO.verificarGratificacion(idTrabajador, String.format("%d/%d", mes, año));
        if( !validarGrati && (mes == Month.JULY.getValue() || mes == Month.DECEMBER.getValue())) {
            BigDecimal sueldoPromedio = calcularSueldoMensual(idTrabajador, LocalDate.now());
            pago.setGratificaciones(calcularGratificacion(trabajador, sueldoPromedio));

    }

        // Dentro de tu método registrarPagoReal()
        int idPago = pagoDAO.insertar(pago);

        if (idPago != -1) {
            asistenciaDAO.marcarComoPagado(t.asistencias, idPago);

            YearMonth periodoPago = YearMonth.from(fechaInicio);
            String periodoString = String.format("%02d/%d", periodoPago.getMonthValue(), periodoPago.getYear());
            //  LogHelper.log("Periodo de pago generado: " + periodoString);

            List<Adelanto> adelantosAPagar = adelantoDAO.obtenerDeudasPorPeriodoDescuento(idTrabajador, periodoString);
            //  LogHelper.log("Cantidad de adelantos obtenidos para ese periodo (" + periodoString + "): " + adelantosAPagar.size());

            // LogHelper.log("PeriodoString usado para búsqueda: " + periodoString);
            // LogHelper.log("Lista de adelantos a pagar obtenida: " + adelantosAPagar);
            // LogHelper.log("Cantidad de adelantos: " + adelantosAPagar.size());
            for (Adelanto a : adelantosAPagar) {
                // LogHelper.log("Intentando actualizar deuda del adelanto ID=" + a.getIdAdelanto() + " a 'PAGADO'");
                adelantoDAO.actualizarDeuda(a.getIdAdelanto(), "PAGADO");
            }

            LogHelper.log("Actualización de deudas completada para el trabajador ID=" + idTrabajador);
        } else {
            LogHelper.log("Error: no se pudo insertar el pago, no se actualizarán deudas.");
        }

        return pago;
    }

    // -------------------------
    // Adelantos pendientes a descontar
    private BigDecimal CalcularDeudaAdelanto(int idTrabajador, LocalDate fechaInicio, LocalDate fechaFin) throws SQLException {
        YearMonth periodoPago = YearMonth.from(fechaInicio);
        String periodoString = String.format("%02d/%d", periodoPago.getMonthValue(), periodoPago.getYear());

        BigDecimal deuda = adelantoDAO.obtenerTotalDeudaPorPeriodo(idTrabajador, periodoString);
        return deuda != null ? deuda : BigDecimal.ZERO;
    }

    private BigDecimal calcularAdelantosPeriodo(int idTrabajador, LocalDate fechaInicio, LocalDate fechaFin) {
        List<Adelanto> adelantos = adelantoDAO.obtenerPorTrabajadorYPeriodo(idTrabajador, fechaInicio, fechaFin);
        BigDecimal total = BigDecimal.ZERO;
        for (Adelanto a : adelantos) {
            if ("PENDIENTE".equalsIgnoreCase(a.getEstado())) {
                total = total.add(a.getMonto());
            }
        }
        return total;
    }

    // Adelantos otorgados (informativos)
    private BigDecimal obtenerAdelantosOtorgados(int idTrabajador, LocalDate fechaInicio, LocalDate fechaFin) {
        List<Adelanto> adelantos = adelantoDAO.obtenerPorTrabajadorYPeriodo(idTrabajador, fechaInicio, fechaFin);
        BigDecimal total = BigDecimal.ZERO;
        for (Adelanto a : adelantos) {
            if (!"CANCELADO".equalsIgnoreCase(a.getEstado())) {
                total = total.add(a.getMonto());
            }
        }
        return total;
    }

    // Cuotas de préstamos
    private BigDecimal calcularCuotasPrestamosPeriodo(int idTrabajador, LocalDate fechaInicio, LocalDate fechaFin) {
        List<Prestamo> prestamos = prestamoDAO.obtenerActivosPorTrabajador(idTrabajador);
        BigDecimal total = BigDecimal.ZERO;
        for (Prestamo p : prestamos) {
            if (p.getCuotasPagadas() < p.getCuotas()) {
                BigDecimal cuota = p.getMontoTotal().divide(new BigDecimal(p.getCuotas()), 2, RoundingMode.HALF_UP);
                total = total.add(cuota);
            }
        }
        return total;
    }

    //como es semestral tmb es entre la mitad del año
    /**
     * Nancy esto es documentacion humana pero como sabes q me entrevero luego
     * me dices q poner p
     *
     * @param t Trabajador en objeto t, para la busqueda de fechas del mismo, de
     * contratacion y hasta la actual que es para saber los meses q trabaja
     * @param sueldoMensual sueldo mensual pero en promedio para saber cuanto
     * gana un trabajador si es que se cuentan 8 horas, pq creo q era lo mismo
     * con todos, en base a este promedio se sacan los meses de trabajo, se
     * multiplican por los meses chambeados y de ahí entre 12 y 2 para 6 de
     * semestre
     *
     * @return cts
     */
    private BigDecimal calcularCTS(Trabajador t, BigDecimal sueldoMensual) {
        long mesesTrabajados = t.getFechaContratacion().until(LocalDate.now()).toTotalMonths();
        BigDecimal mesesT = BigDecimal.valueOf(mesesTrabajados);
        BigDecimal cts = (sueldoMensual.multiply(mesesT))
                .divide(BigDecimal.valueOf(12), 2, RoundingMode.HALF_UP)
                .divide(BigDecimal.valueOf(2), 2, RoundingMode.HALF_UP);
        System.out.println("Trabajador: " + t.getDni());
        System.out.println("Sueldo: " + sueldoMensual);
        System.out.println("📆 Meses trabajados: " + mesesTrabajados);
        System.out.println("💰 Sueldo mensual promedio: " + sueldoMensual);
        System.out.println("➡️ CTS calculada: " + cts);

        return cts;
    }

    private BigDecimal calcularGratificacion(Trabajador t, BigDecimal sueldoMensual) {

        System.out.println("Se esta validando Gratifiaciones");
        LocalDate inicioSemestre = LocalDate.now().getMonthValue() <= 6
                ? LocalDate.of(LocalDate.now().getYear(), 1, 1)
                : LocalDate.of(LocalDate.now().getYear(), 7, 1);
        System.out.println("Validando meses: Inicio de semestre: " + inicioSemestre);
        if (t.getFechaContratacion().isAfter(inicioSemestre)) {
            inicioSemestre = t.getFechaContratacion();
            System.out.println("Fecha de contratacion luego de inicio de semestre");
        }
        long mesesSemestre = inicioSemestre.until(LocalDate.now()).toTotalMonths();

        System.out.println("Sueldo Mensual del trabajador " + (sueldoMensual.multiply(new BigDecimal(mesesSemestre).divide(new BigDecimal("6"), 2, RoundingMode.HALF_UP))));
        return sueldoMensual.multiply(new BigDecimal(mesesSemestre))
                .divide(new BigDecimal("6"), 2, RoundingMode.HALF_UP);
    }

    public Pago calcularLiquidacion(int idTrabajador, LocalDate fechaCese, String motivoCese) {
        Trabajador trabajador = trabajadorDAO.buscarPorId(idTrabajador);
        if (trabajador == null) {
            throw new IllegalArgumentException("Trabajador no encontrado");
        }

        LocalDate inicioMes = fechaCese.withDayOfMonth(1);
        List<Asistencia> asistenciasMes = asistenciaDAO.obtenerPorTrabajadorYRangoFechas(idTrabajador, inicioMes, fechaCese);

        BigDecimal sueldoProporcional = BigDecimal.ZERO;
        for (Asistencia a : asistenciasMes) {
            if (a.getHoraSalida() != null) {
                BigDecimal pagoDiario = asistenciaManager.calcularPagoDiario(a, trabajador.getSueldoBase());
                sueldoProporcional = sueldoProporcional.add(pagoDiario);
            }
        }

        Pago liquidacion = new Pago(idTrabajador, "Liquidación " + fechaCese, fechaCese, sueldoProporcional);

        BigDecimal ctsPendiente = calcularCTS(trabajador, sueldoProporcional);
        liquidacion.setCts(ctsPendiente);

        BigDecimal vacacionesPendientes = calcularVacacionesPendientes(trabajador, fechaCese);
        liquidacion.setVacaciones(vacacionesPendientes);

        BigDecimal adelantosPendientes = calcularAdelantosPendientes(idTrabajador);
        BigDecimal prestamosPendientes = calcularPrestamosPendientes(idTrabajador);

        liquidacion.setAdelantos(adelantosPendientes);
        liquidacion.setPrestamos(prestamosPendientes);

        BigDecimal montoLiquidacion = sueldoProporcional.add(ctsPendiente).add(vacacionesPendientes);
        liquidacion.setLiquidacion(montoLiquidacion);

        liquidacion.setObservaciones("Liquidación por " + motivoCese + " - Fecha de cese: " + fechaCese);
        return liquidacion;
    }

    // Vacaciones pendientes
    private BigDecimal calcularVacacionesPendientes(Trabajador t, LocalDate fechaCese) {
        long mesesTrabajados = t.getFechaContratacion().until(fechaCese).toTotalMonths();
        int mesesRestantes = (int) (mesesTrabajados % 12);
        BigDecimal diasVacacionesPendientes = new BigDecimal(mesesRestantes).multiply(new BigDecimal("2.5"));
        return t.getSueldoBase().multiply(diasVacacionesPendientes).setScale(2, RoundingMode.HALF_UP);
    }

    // Adelantos pendientes totales
    private BigDecimal calcularAdelantosPendientes(int idTrabajador) {
        List<Adelanto> adelantos = adelantoDAO.obtenerPendientesPorTrabajador(idTrabajador);
        BigDecimal total = BigDecimal.ZERO;
        for (Adelanto a : adelantos) {
            total = total.add(a.getMonto());
        }
        return total;
    }

    // Préstamos pendientes totales
    private BigDecimal calcularPrestamosPendientes(int idTrabajador) {
        List<Prestamo> prestamos = prestamoDAO.obtenerActivosPorTrabajador(idTrabajador);
        BigDecimal total = BigDecimal.ZERO;
        for (Prestamo p : prestamos) {
            total = total.add(p.getMontoTotal().subtract(p.getMontoPagado()));
        }
        return total;
    }

    // -------------------------
    // Registro de adelanto
    public int registrarAdelanto(int idTrabajador, BigDecimal monto, String periodoDescuento) {
        Trabajador t = trabajadorDAO.buscarPorId(idTrabajador);
        if (t == null) {
            throw new IllegalArgumentException("Trabajador no encontrado");
        }

        BigDecimal maxAdelanto = t.getSueldoBase().multiply(new BigDecimal("30")).multiply(new BigDecimal("0.5"));
        if (monto.compareTo(maxAdelanto) > 0) {
            throw new IllegalArgumentException("El adelanto no puede exceder el 50% del sueldo mensual estimado");
        }

        Adelanto adelanto = new Adelanto(idTrabajador, LocalDate.now(), monto, periodoDescuento, "PENDIENTE", "PENDIENTE");
        return adelantoDAO.insertar(adelanto);
    }

    // Registro de préstamo
    public int registrarPrestamo(int idTrabajador, BigDecimal montoTotal, int cuotas) {
        Trabajador t = trabajadorDAO.buscarPorId(idTrabajador);
        if (t == null) {
            throw new IllegalArgumentException("Trabajador no encontrado");
        }

        List<Prestamo> prestamosActivos = prestamoDAO.obtenerActivosPorTrabajador(idTrabajador);
        if (!prestamosActivos.isEmpty()) {
            throw new IllegalStateException("El trabajador ya tiene préstamos activos pendientes");
        }

        Prestamo prestamo = new Prestamo(idTrabajador, LocalDate.now(), montoTotal, cuotas);
        return prestamoDAO.insertar(prestamo);
    }

    // Calcular cuota mensual de préstamo
    //PARA EL SIN REGISTRO
    public BigDecimal calcularCuotaMensual(BigDecimal montoTotal, int cuotas) {
        if (cuotas <= 0) {
            throw new IllegalArgumentException("El número de cuotas debe ser mayor a cero");
        }
        return montoTotal.divide(new BigDecimal(cuotas), 2, RoundingMode.HALF_UP);
    }

    // Validar si puede solicitar préstamo
    public boolean puedeSolicitarPrestamo(int idTrabajador) {
        return prestamoDAO.obtenerActivosPorTrabajador(idTrabajador).isEmpty();
    }

    // Obtener monto máximo de préstamo permitido
    public BigDecimal obtenerMontoMaximoPrestamo(int idTrabajador) {
        Trabajador t = trabajadorDAO.buscarPorId(idTrabajador);
        if (t == null) {
            throw new IllegalArgumentException("Trabajador no encontrado");
        }
        return t.getSueldoBase().multiply(new BigDecimal("6"));
    }

    // Obtener todos los préstamos activos
    public List<Prestamo> obtenerPrestamosActivos(int idTrabajador) {
        return prestamoDAO.obtenerActivosPorTrabajador(idTrabajador);
    }

    // Historial de pagos
    public List<Pago> obtenerHistorialPagos(int idTrabajador) {
        return pagoDAO.obtenerPorTrabajador(idTrabajador);
    }
    //este es promedio

    public BigDecimal calcularSueldoMensual(int idTrabajador, LocalDate fechaReferencia) {
        System.out.println("///////////////////////////////////////////////////////////");
        System.out.println("ACCEDIENDO A CalcularSueldoMensual");
        Trabajador t = trabajadorDAO.buscarPorId(idTrabajador);
        BigDecimal totalSemestre = BigDecimal.ZERO;
        int mesesValidados = 0;
        System.out.println("Trabajador con id: " + idTrabajador);
        for (int i = 0; i < 6; i++) {
            LocalDate fechaInicio = fechaReferencia.minusMonths(i).withDayOfMonth(1);
            LocalDate fechaFin = fechaInicio.withDayOfMonth(fechaInicio.lengthOfMonth());
            //claro, habria que sacar los dias, aqui 
            System.out.println("Inicio/fin" + fechaInicio + " " + fechaFin);
            List<Asistencia> asistencias = asistenciaDAO.obtenerPorTrabajadorYRangoFechas(idTrabajador, fechaInicio, fechaFin);
            System.out.println(asistencias);
            BigDecimal totalMes = BigDecimal.ZERO;
            //Aqui agarra en base a todo lo que se ha traido arriba con ese metodo, aqui esta mas filtrado ya q arriba esta con fechas de fin o inicio

            for (Asistencia a : asistencias) {
                if (a.getHoraIngreso() != null && a.getHoraSalida() != null) {
                    long horasTrabajadas = Duration.between(a.getHoraIngreso(), a.getHoraSalida()).toHours();
                    System.out.println("Horas trabajadas: " + horasTrabajadas);
                    BigDecimal pagoDiario = t.getSueldoBase().multiply(new BigDecimal(horasTrabajadas)).divide(new BigDecimal(8), 2, RoundingMode.HALF_UP);
                    System.out.println("PagoDiario: " + pagoDiario);
                    //en base de calculo de entrada a salida se calcula diariamente
                    totalMes = totalMes.add(pagoDiario);

                    System.out.println("Total mes: " + totalMes);
                }
            }

            //esta es una validaciopn para ver si es q el trabajador siquiera trabajó ese mes, ya que se compara si ese sueldo es mayor a 0
            if (totalMes.compareTo(BigDecimal.ZERO) > 0) {
                totalSemestre = totalSemestre.add(totalMes);
                mesesValidados++;
            }

            if (mesesValidados == 0) {
                return BigDecimal.ZERO;
            }

            System.out.println("Meses validados: " + mesesValidados);
        }
        System.out.println(totalSemestre.divide(new BigDecimal(mesesValidados), 2, RoundingMode.HALF_UP));
        System.out.println("///////////////////////////////////////////////////////////");
        return totalSemestre.divide(new BigDecimal(mesesValidados), 2, RoundingMode.HALF_UP);
    }

    // Métodos adicionales para PagoManager
    // 🔹 Calcula pago mensual y devuelve objeto Pago (sin registrar)
    public Pago calcularPagoMensual(int idTrabajador, int mes, int año) throws SQLException {
        return calcularPagoMensualSinRegistrar(idTrabajador, mes, año);
    }

    // 🔹 Registra el pago en BD (recibe Pago ya calculado)
    public int registrarPago(Pago pago) {
        int idPago = pagoDAO.insertar(pago);
        if (idPago != -1) {
            // Marcar asistencias pagadas
            List<Asistencia> asistencias = asistenciaDAO.obtenerNoPagadas(
                    pago.getIdTrabajador(),
                    LocalDate.of(Integer.parseInt(pago.getPeriodo().split("/")[1]),
                            Integer.parseInt(pago.getPeriodo().split("/")[0]), 1),
                    LocalDate.of(Integer.parseInt(pago.getPeriodo().split("/")[1]),
                            Integer.parseInt(pago.getPeriodo().split("/")[0]),
                            LocalDate.of(Integer.parseInt(pago.getPeriodo().split("/")[1]),
                                    Integer.parseInt(pago.getPeriodo().split("/")[0]), 1)
                                    .lengthOfMonth()
                    )
            );
            asistenciaDAO.marcarComoPagado(asistencias, idPago);

            // Cancelar adelantos aplicados
            List<Adelanto> adelantosPendientes = adelantoDAO
                    .obtenerPendientesPorTrabajador(pago.getIdTrabajador());
            for (Adelanto a : adelantosPendientes) {
                adelantoDAO.marcarComoCancelado(a.getIdAdelanto());
            }
        }
        return idPago;
    }

    // 🔹 Lista préstamos activos (0 = todos)
    public List<Prestamo> listarPrestamos(int idTrabajador) {
        if (idTrabajador <= 0) {
            return prestamoDAO.obtenerTodos();
        } else {
            return prestamoDAO.obtenerActivosPorTrabajador(idTrabajador);
        }
    }

    public void registrarPagoCuota(int idPrestamo) {
        Prestamo prestamo = prestamoDAO.buscarPorId(idPrestamo);
        if (prestamo == null) {
            throw new IllegalArgumentException("Préstamo no encontrado");
        }
        if (prestamo.getCuotasPagadas() >= prestamo.getCuotas()) {
            throw new IllegalStateException("El préstamo ya está pagado");
        }

        // Registrar el pago de la cuota
        BigDecimal cuota = prestamo.getMontoTotal().divide(
                new BigDecimal(prestamo.getCuotas()), 2, RoundingMode.HALF_UP
        );
        prestamo.setMontoPagado(prestamo.getMontoPagado().add(cuota));
        prestamo.setCuotasPagadas(prestamo.getCuotasPagadas() + 1);

        if (prestamo.getCuotasPagadas() >= prestamo.getCuotas()) {
            prestamo.setEstado("Pagado");
        }

        prestamoDAO.actualizar(prestamo);
    }

    public Prestamo obtenerDetallePrestamo(int idPrestamo) throws SQLException {
    return prestamoDAO.obtenerDetalle(idPrestamo);
}

}
