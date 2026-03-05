package com.winsan.service;

import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;           // iText Font (PDF)
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import com.winsan.dao.*;
import com.winsan.model.*;

import java.io.FileOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
// import org.apache.poi.ss.usermodel.Font;   <-- NO importar (conflicto con iText)
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

/**
 * Gestor de reportes que maneja la generación y exportación de informes en
 * formatos PDF y Excel para todos los módulos del sistema.
 */
public class ReporteManager {

    private TrabajadorDAO trabajadorDAO;
    private EPPDAO eppDAO;
    private AsignacionEPPDAO asignacionDAO;
    private AsistenciaDAO asistenciaDAO;
    private PagoDAO pagoDAO;
    private AsistenciaManager asistenciaManager;

    public ReporteManager() {
        this.trabajadorDAO = new TrabajadorDAO();
        this.eppDAO = new EPPDAO();
        this.asignacionDAO = new AsignacionEPPDAO();
        this.asistenciaDAO = new AsistenciaDAO();
        this.pagoDAO = new PagoDAO();
        this.asistenciaManager = new AsistenciaManager();
    }

    /**
     * Genera reporte de inventario general de EPP en Excel.
     */
    public boolean generarReporteInventarioExcel(String rutaArchivo) {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Inventario EPP");

            // Crear estilo para encabezados
            CellStyle headerStyle = workbook.createCellStyle();
            org.apache.poi.ss.usermodel.Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            // Crear encabezados
            Row headerRow = sheet.createRow(0);
            String[] headers = {
                "Fecha",
                "DNI",
                "Trabajador",
                "Cargo",
                "Hora Ingreso",
                "Hora Salida",
                "Lugar",
                "Detalle Labor",
                "Horas Trabajadas",
                "Horas Descuento Comida (Desayuno - Almuerzo - Cena)",
                "Total de Horas Trabajadas",
                "Horas Trabajadas (Primeras 8h)",
                "Horas Extras 25%",
                "Horas Extras 35%",
                "Doble Turno",
                "Total Horas Extras",
                "Feriado/Domingo"
            };

            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // Obtener datos y llenar filas
            List<EPP> epps = eppDAO.obtenerTodos();
            int rowNum = 1;

            if (epps != null) {
                for (EPP epp : epps) {
                    Row row = sheet.createRow(rowNum++);
                    row.createCell(0).setCellValue(epp.getIdEpp());
                    row.createCell(1).setCellValue(epp.getNombre());
                    row.createCell(2).setCellValue(epp.getDescripcion() != null ? epp.getDescripcion() : "");
                    row.createCell(3).setCellValue(epp.getStockTotal());
                    row.createCell(4).setCellValue(epp.getStockDisponible());
                    row.createCell(5).setCellValue(epp.getStockEntregado());
                    row.createCell(6).setCellValue(epp.getUnidadMedida());
                }
            }

            // Ajustar ancho de columnasax
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            // Guardar archivo
            try (FileOutputStream fileOut = new FileOutputStream(rutaArchivo)) {
                workbook.write(fileOut);
            }

            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Genera reporte de asistencia por período en Excel.
     */
    public boolean generarReporteAsistenciaExcel(String rutaArchivo,
            LocalDate fechaInicio,
            LocalDate fechaFin) {

        try (Workbook workbook = new XSSFWorkbook()) {

            Sheet sheet = workbook.createSheet("Asistencia");

            CellStyle headerStyle = workbook.createCellStyle();
            org.apache.poi.ss.usermodel.Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.LIGHT_GREEN.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            String[] headers = {
                "Fecha",
                "DNI",
                "Trabajador",
                "Cargo",
                "Hora Ingreso",
                "Hora Salida",
                "Lugar",
                "Detalle Labor",
                "Horas Trabajadas",
                "Horas Descuento Comida (Desayuno - Almuerzo - Cena)",
                "Total de Horas Trabajadas",
                "Horas Trabajadas (Primeras 8h)",
                "Horas Extras 25%",
                "Horas Extras 35%",
                "Doble Turno",
                "Total Horas Extras",
                "Feriado/Domingo"
            };

            Row headerRow = sheet.createRow(0);

            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            List<Asistencia> asistencias
                    = asistenciaDAO.obtenerPorRangoFechas(fechaInicio, fechaFin);

            int rowNum = 1;

            DateTimeFormatter dateFormatter
                    = DateTimeFormatter.ofPattern("dd/MM/yyyy");

            DateTimeFormatter timeFormatter
                    = DateTimeFormatter.ofPattern("HH:mm");

            CellStyle timeStyle = workbook.createCellStyle();
            short timeFormat = workbook.createDataFormat().getFormat("[h]:mm");
            timeStyle.setDataFormat(timeFormat);

            for (Asistencia asistencia : asistencias) {

                Trabajador trabajador
                        = trabajadorDAO.buscarPorId(asistencia.getIdTrabajador());

                if (trabajador == null) {
                    continue;
                }

                Row row = sheet.createRow(rowNum++);

                row.createCell(0).setCellValue(
                        asistencia.getHora_ingreso().format(dateFormatter));

                row.createCell(1).setCellValue(trabajador.getDni());
                row.createCell(2).setCellValue(trabajador.getNombreCompleto());
                row.createCell(3).setCellValue(trabajador.getCargo());

                row.createCell(4).setCellValue(
                        asistencia.getHora_ingreso().format(timeFormatter));

                row.createCell(5).setCellValue(
                        asistencia.getHora_Salida() != null
                        ? asistencia.getHora_Salida().format(timeFormatter)
                        : "No registrada");

                row.createCell(6).setCellValue(asistencia.getLugarTrabajo());

                row.createCell(7).setCellValue(
                        asistencia.getDetalleLabor() != null
                        ? asistencia.getDetalleLabor() : "");

                double horasTrabajadas = asistencia.getTotalHorasDia() != null
                        ? asistencia.getTotalHorasDia().doubleValue() : 0;

                double extras25 = asistencia.getHorasExtras25() != null
                        ? asistencia.getHorasExtras25().doubleValue() : 0;

                double extras35 = asistencia.getHorasExtras35() != null
                        ? asistencia.getHorasExtras35().doubleValue() : 0;

                double dobleTurno = asistencia.getDobleTurno() != null
                        ? asistencia.getDobleTurno().doubleValue() : 0;

                /* calcular descuento comida usando tu manager */
                double descuentoComida = 0;

                if (asistencia.getHora_Salida() != null) {
                    long descuentoMin = asistenciaManager.calcularDescuentoComidas(asistencia.getHora_ingreso(),
                            asistencia.getHora_Salida());

                    descuentoComida = descuentoMin / 60.0;
                }

                double totalHoras = horasTrabajadas - descuentoComida;

                if (totalHoras < 0) {
                    totalHoras = 0;
                }

                double primeras8 = Math.min(8, totalHoras);

                double totalExtras = extras25 + extras35 + dobleTurno;

                /* escribir en excel */
                Cell c8 = row.createCell(8);
                c8.setCellValue(horasTrabajadas / 24);
                c8.setCellStyle(timeStyle);

                Cell c9 = row.createCell(9);
                c9.setCellValue(descuentoComida / 24);
                c9.setCellStyle(timeStyle);

                Cell c10 = row.createCell(10);
                c10.setCellValue(totalHoras / 24);
                c10.setCellStyle(timeStyle);

                Cell c11 = row.createCell(11);
                c11.setCellValue(primeras8 / 24);
                c11.setCellStyle(timeStyle);

                Cell c12 = row.createCell(12);
                c12.setCellValue(extras25 / 24);
                c12.setCellStyle(timeStyle);

                Cell c13 = row.createCell(13);
                c13.setCellValue(extras35 / 24);
                c13.setCellStyle(timeStyle);

                Cell c14 = row.createCell(14);
                c14.setCellValue(dobleTurno / 24);
                c14.setCellStyle(timeStyle);

                Cell c15 = row.createCell(15);
                c15.setCellValue(totalExtras / 24);
                c15.setCellStyle(timeStyle);
                row.createCell(16).setCellValue(
                        asistencia.isEsFeriadoDomingo() ? "Sí" : "No");
            }

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            try (FileOutputStream fileOut
                    = new FileOutputStream(rutaArchivo)) {

                workbook.write(fileOut);
            }

            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Genera reporte de pagos por período en PDF.
     */
    public boolean generarReportePagosPDF(String rutaArchivo, String periodo) {
        try {
            Document document = new Document(PageSize.A4.rotate()); // Horizontal para más columnas
            PdfWriter.getInstance(document, new FileOutputStream(rutaArchivo));
            document.open();

            // Título
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
            Paragraph title = new Paragraph("Reporte de Pagos - " + periodo, titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(20);
            document.add(title);

            // Crear tabla
            PdfPTable table = new PdfPTable(9); // 9 columnas
            table.setWidthPercentage(100);
            table.setSpacingBefore(10f);
            table.setSpacingAfter(10f);

            // Encabezados
            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);
            String[] headers = {"DNI", "Trabajador", "Sueldo Neto", "Adelantos",
                "Préstamos", "Bonos", "CTS", "Gratificaciones", "Monto Neto"};

            for (String header : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(header, headerFont));
                cell.setBackgroundColor(BaseColor.LIGHT_GRAY);
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                table.addCell(cell);
            }

            // Obtener datos
            List<Pago> pagos = pagoDAO.obtenerPorPeriodo(periodo);
            BigDecimal totalSueldos = BigDecimal.ZERO;
            BigDecimal totalNeto = BigDecimal.ZERO;

            Font dataFont = FontFactory.getFont(FontFactory.HELVETICA, 9);

            if (pagos != null) {
                for (Pago pago : pagos) {
                    Trabajador trabajador = trabajadorDAO.buscarPorId(pago.getIdTrabajador());
                    if (trabajador == null) {
                        continue;
                    }

                    BigDecimal sueldo = pago.getSueldoNeto() != null ? pago.getSueldoNeto() : BigDecimal.ZERO;
                    BigDecimal adelantos = pago.getAdelantos() != null ? pago.getAdelantos() : BigDecimal.ZERO;
                    BigDecimal prestamos = pago.getPrestamos() != null ? pago.getPrestamos() : BigDecimal.ZERO;
                    BigDecimal bonos = pago.getBonos() != null ? pago.getBonos() : BigDecimal.ZERO;
                    BigDecimal cts = pago.getCts() != null ? pago.getCts() : BigDecimal.ZERO;
                    BigDecimal gratificaciones = pago.getGratificaciones() != null ? pago.getGratificaciones() : BigDecimal.ZERO;
                    BigDecimal montoNeto = pago.getMontoNetoPagar() != null ? pago.getMontoNetoPagar() : BigDecimal.ZERO;

                    table.addCell(new PdfPCell(new Phrase(trabajador.getDni(), dataFont)));
                    table.addCell(new PdfPCell(new Phrase(trabajador.getNombreCompleto(), dataFont)));
                    table.addCell(new PdfPCell(new Phrase("S/ " + sueldo.toString(), dataFont)));
                    table.addCell(new PdfPCell(new Phrase("S/ " + adelantos.toString(), dataFont)));
                    table.addCell(new PdfPCell(new Phrase("S/ " + prestamos.toString(), dataFont)));
                    table.addCell(new PdfPCell(new Phrase("S/ " + bonos.toString(), dataFont)));
                    table.addCell(new PdfPCell(new Phrase("S/ " + cts.toString(), dataFont)));
                    table.addCell(new PdfPCell(new Phrase("S/ " + gratificaciones.toString(), dataFont)));
                    table.addCell(new PdfPCell(new Phrase("S/ " + montoNeto.toString(), dataFont)));

                    totalSueldos = totalSueldos.add(sueldo);
                    totalNeto = totalNeto.add(montoNeto);
                }
            }

            document.add(table);

            // Resumen
            Paragraph resumen = new Paragraph("\nResumen:", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12));
            document.add(resumen);

            int cantidadTrabajadores = (pagos != null) ? pagos.size() : 0;
            document.add(new Paragraph("Total de trabajadores: " + cantidadTrabajadores));
            document.add(new Paragraph("Total sueldos brutos: S/ " + totalSueldos.toString()));
            document.add(new Paragraph("Total neto a pagar: S/ " + totalNeto.toString()));

            document.close();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Genera reporte de EPP entregado por trabajador en PDF.
     */
    public boolean generarReporteEPPTrabajadorPDF(String rutaArchivo, int idTrabajador) {
        try {
            Document document = new Document();
            PdfWriter.getInstance(document, new FileOutputStream(rutaArchivo));
            document.open();

            // Título
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
            String titulo = idTrabajador > 0
                    ? "Reporte de EPP por Trabajador" : "Reporte General de EPP Entregado";
            Paragraph title = new Paragraph(titulo, titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(20);
            document.add(title);

            if (idTrabajador > 0) {
                // Reporte individual
                Trabajador trabajador = trabajadorDAO.buscarPorId(idTrabajador);
                if (trabajador != null) {
                    document.add(new Paragraph("Trabajador: " + trabajador.getNombreCompleto()));
                    document.add(new Paragraph("DNI: " + trabajador.getDni()));
                    document.add(new Paragraph("Cargo: " + trabajador.getCargo()));
                    document.add(new Paragraph(" "));

                    generarTablaEPPTrabajador(document, idTrabajador);
                }
            } else {
                // Reporte general
                List<Trabajador> trabajadores = trabajadorDAO.obtenerActivos();
                if (trabajadores != null) {
                    for (Trabajador trabajador : trabajadores) {
                        document.add(new Paragraph("Trabajador: " + trabajador.getNombreCompleto()
                                + " (" + trabajador.getDni() + ")", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12)));
                        generarTablaEPPTrabajador(document, trabajador.getIdTrabajador());
                        document.add(new Paragraph(" "));
                    }
                }
            }

            document.close();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private void generarTablaEPPTrabajador(Document document, int idTrabajador) throws DocumentException {
        PdfPTable table = new PdfPTable(4);
        table.setWidthPercentage(100);
        table.setSpacingBefore(10f);
        table.setSpacingAfter(10f);

        // Encabezados
        Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);
        String[] headers = {"EPP", "Cantidad Asignada", "Última Entrega", "Estado"};

        for (String header : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(header, headerFont));
            cell.setBackgroundColor(BaseColor.LIGHT_GRAY);
            table.addCell(cell);
        }

        // Obtener asignaciones del trabajador
        List<AsignacionEPP> asignaciones = asignacionDAO.obtenerPorTrabajador(idTrabajador);
        Map<Integer, Integer> eppAsignado = new HashMap<>();
        Map<Integer, String> ultimaFecha = new HashMap<>();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        if (asignaciones != null) {
            for (AsignacionEPP asignacion : asignaciones) {
                int idEpp = asignacion.getIdEpp();
                int cantidadActual = eppAsignado.getOrDefault(idEpp, 0);

                if (asignacion.esEntrega() || asignacion.esCambio()) {
                    cantidadActual += asignacion.getCantidad();
                } else if (asignacion.esDevolucion()) {
                    cantidadActual -= asignacion.getCantidad();
                }

                eppAsignado.put(idEpp, Math.max(0, cantidadActual));
                ultimaFecha.put(idEpp, asignacion.getFechaEntrega() != null ? asignacion.getFechaEntrega().format(formatter) : "");
            }
        }

        Font dataFont = FontFactory.getFont(FontFactory.HELVETICA, 9);

        for (Map.Entry<Integer, Integer> entry : eppAsignado.entrySet()) {
            if (entry.getValue() > 0) { // Solo mostrar EPP con cantidad > 0
                EPP epp = eppDAO.buscarPorId(entry.getKey());
                if (epp != null) {
                    table.addCell(new PdfPCell(new Phrase(epp.getNombre(), dataFont)));
                    table.addCell(new PdfPCell(new Phrase(entry.getValue().toString(), dataFont)));
                    String fecha = ultimaFecha.get(entry.getKey()) != null ? ultimaFecha.get(entry.getKey()) : "";
                    table.addCell(new PdfPCell(new Phrase(fecha, dataFont)));
                    table.addCell(new PdfPCell(new Phrase("Asignado", dataFont)));
                }
            }
        }

        if (table.getRows().size() > 1) { // Si hay datos además del encabezado
            document.add(table);
        } else {
            document.add(new Paragraph("No tiene EPP asignado actualmente."));
        }
    }

    /**
     * Genera reporte de stock bajo de EPP en Excel.
     */
    public boolean generarReporteStockBajoExcel(String rutaArchivo) {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Stock Bajo");

            // Crear estilo para alertas
            CellStyle alertStyle = workbook.createCellStyle();
            alertStyle.setFillForegroundColor(IndexedColors.RED.getIndex());
            alertStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            CellStyle headerStyle = workbook.createCellStyle();
            org.apache.poi.ss.usermodel.Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.ORANGE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            // Título
            Row titleRow = sheet.createRow(0);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("Reporte de EPP con Stock Bajo");

            // Encabezados
            Row headerRow = sheet.createRow(2);
            String[] headers = {"Nombre EPP", "Stock Total", "Stock Disponible",
                "Stock Entregado", "% Disponible", "Estado"};

            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // Obtener EPPs con stock bajo
            List<EPP> eppsStockBajo = eppDAO.obtenerConStockBajo();
            int rowNum = 3;

            if (eppsStockBajo != null) {
                for (EPP epp : eppsStockBajo) {
                    Row row = sheet.createRow(rowNum++);
                    row.createCell(0).setCellValue(epp.getNombre());
                    row.createCell(1).setCellValue(epp.getStockTotal());
                    row.createCell(2).setCellValue(epp.getStockDisponible());
                    row.createCell(3).setCellValue(epp.getStockEntregado());

                    double porcentaje = epp.getStockTotal() > 0
                            ? (double) epp.getStockDisponible() / epp.getStockTotal() * 100 : 0;
                    row.createCell(4).setCellValue(String.format("%.1f%%", porcentaje));

                    Cell estadoCell = row.createCell(5);
                    if (porcentaje < 5) {
                        estadoCell.setCellValue("CRÍTICO");
                        estadoCell.setCellStyle(alertStyle);
                    } else {
                        estadoCell.setCellValue("BAJO");
                    }
                }
            }

            // Ajustar ancho de columnas
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            // Guardar archivo
            try (FileOutputStream fileOut = new FileOutputStream(rutaArchivo)) {
                workbook.write(fileOut);
            }

            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }
}
