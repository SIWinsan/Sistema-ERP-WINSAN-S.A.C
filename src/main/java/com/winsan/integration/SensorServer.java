package com.winsan.integration;

import com.winsan.dao.AsistenciaDAO;
import com.winsan.dao.TrabajadorDAO;
import com.winsan.model.Asistencia;
import com.winsan.model.Trabajador;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import com.sun.net.httpserver.HttpServer;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.List;
import java.math.BigDecimal;
import org.json.JSONObject;
import com.winsan.service.AsistenciaManager;

public class SensorServer {

    private static final int PUERTO = 8081;
    private final TrabajadorDAO trabajadorDAO;
    private final AsistenciaDAO asistenciaDAO;
    private final long startTime; // Para ignorar eventos iniciales
    private final AsistenciaManager manager;

    public SensorServer() {
        this.trabajadorDAO = new TrabajadorDAO();
        this.asistenciaDAO = new AsistenciaDAO();
        this.startTime = System.currentTimeMillis();
        this.manager = new AsistenciaManager();
    }

    private void log(String mensaje) {
        String fechaHora = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("[" + fechaHora + "] " + mensaje);
    }

    public void start() throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(PUERTO), 0);

        server.createContext("/evento", exchange -> {
            String response = "";
            try {
                if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                    response = "Método no permitido";
                    exchange.sendResponseHeaders(405, response.getBytes().length);
                    try (OutputStream os = exchange.getResponseBody()) {
                        os.write(response.getBytes());
                    }
                    return;
                }

                // Leer payload
                byte[] data = exchange.getRequestBody().readAllBytes();
                String payload = new String(data, StandardCharsets.UTF_8);

                // Extraer JSON del multipart
                int jsonStart = payload.indexOf("{");
                int jsonEnd = payload.lastIndexOf("}");
                if (jsonStart == -1 || jsonEnd == -1) {
                    exchange.sendResponseHeaders(200, 0);
                    exchange.getResponseBody().close();
                    return;
                }
                String jsonOnly = payload.substring(jsonStart, jsonEnd + 1);
                JSONObject json = new JSONObject(jsonOnly);

                JSONObject event = json.optJSONObject("AccessControllerEvent");
                if (event == null) {
                    exchange.sendResponseHeaders(200, 0);
                    exchange.getResponseBody().close();
                    return;
                }

                // Ignorar eventos iniciales de sincronización
                if (System.currentTimeMillis() - startTime < 10000) {
                    exchange.sendResponseHeaders(200, 0);
                    exchange.getResponseBody().close();
                    return;
                }

                String employeeNo = event.optString("employeeNoString", "").trim();
                String dateTimeStr = json.optString("dateTime", "").trim();
                if (dateTimeStr.isEmpty()) {
                    dateTimeStr = event.optString("dateTime", "").trim();
                }

                if (employeeNo.isEmpty() || dateTimeStr.isEmpty()) {
                    exchange.sendResponseHeaders(200, 0);
                    exchange.getResponseBody().close();
                    return;
                }

                int devicePersonId = Integer.parseInt(employeeNo);
                OffsetDateTime eventTime = OffsetDateTime.parse(dateTimeStr);

                procesarAsistencia(devicePersonId, eventTime);

                response = "✅ Evento procesado para devicePersonId: " + devicePersonId;
                exchange.sendResponseHeaders(200, response.getBytes().length);

            } catch (Exception e) {
                e.printStackTrace();
                response = "Error interno: " + e.getMessage();
                exchange.sendResponseHeaders(500, response.getBytes().length);
            }

            try (OutputStream os = exchange.getResponseBody()) {
                os.write(response.getBytes());
            }
        });

        server.start();
        log("Servidor escuchando en http://0.0.0.0:" + PUERTO + "/evento");
    }

    private void procesarAsistencia(int devicePersonId, OffsetDateTime eventTime) {
        // 1️⃣ Buscar trabajador por device_person_id
        Trabajador trabajador = trabajadorDAO.buscarPorDevicePersonId(devicePersonId);
        if (trabajador == null) {
            log("⚠ Trabajador no encontrado en BD para devicePersonId=" + devicePersonId);
            return;
        }

        int idTrabajador = trabajador.getIdTrabajador();
        LocalDate fecha = eventTime.toLocalDate();
        LocalTime hora = eventTime.toLocalTime();

        // 2️⃣ Buscar asistencia del día
        Asistencia asistencia = asistenciaDAO.buscarPorTrabajadorYFecha(idTrabajador, fecha);

        if (asistencia == null) {
            // Crear ENTRADA
            Asistencia nueva = new Asistencia();
            nueva.setIdTrabajador(idTrabajador);
            nueva.setFecha(fecha);
            nueva.setHoraIngreso(hora);
            nueva.setLugarTrabajo("OFICINA");
            nueva.setDetalleLabor("Registro automático");
            nueva.setHorasTrabajadas(BigDecimal.ZERO);
            nueva.setHorasExtras25(BigDecimal.ZERO);
            nueva.setHorasExtras35(BigDecimal.ZERO);
            nueva.setEsFeriadoDomingo(false);
            asistenciaDAO.insertar(nueva);
            log("✅ ENTRADA registrada para " + trabajador.getNombres());
        } else if (asistencia.getHoraSalida() == null) {
            // Registrar SALIDA
            asistencia.setHoraSalida(hora);
       /*     LocalTime ingreso = asistencia.getHoraIngreso();
            long minutos = java.time.Duration.between(asistencia.getHoraSalida(), ingreso).toMinutes();
            
            
            BigDecimal horas = new BigDecimal(minutos).divide(new BigDecimal(60), 2, java.math.RoundingMode.HALF_UP);
            
            if (horas.compareTo(BigDecimal.valueOf(8)) > 0) {
                asistencia.setHorasTrabajadas(BigDecimal.valueOf(8));
                BigDecimal horas_extra = horas.subtract(BigDecimal.valueOf(8));
                if (horas_extra.compareTo(BigDecimal.TWO) <= 0) {
                    asistencia.setHorasExtras25(horas_extra);
                } else {
                    asistencia.setHorasExtras25(BigDecimal.TWO);
                    asistencia.setHorasExtras35(horas_extra.subtract(BigDecimal.TWO));
                }

            }else {
                asistencia.setHorasTrabajadas(horas);
            } 
                
            }
*/
            asistenciaDAO.actualizar(asistencia);
            log("✅ SALIDA registrada para " + trabajador.getNombres());

        }
         } 
        /*else {
            // Nuevo turno
            Asistencia nueva = new Asistencia();
            nueva.setIdTrabajador(idTrabajador);
            nueva.setFecha(fecha);
            nueva.setHoraIngreso(hora);
            nueva.setLugarTrabajo("OFICINA");
            nueva.setDetalleLabor("Segundo turno automático");
            nueva.setHorasTrabajadas(BigDecimal.ZERO);
            nueva.setHorasExtras25(BigDecimal.ZERO);
            nueva.setHorasExtras35(BigDecimal.ZERO);
            nueva.setEsFeriadoDomingo(false);
            asistenciaDAO.insertar(nueva);
            log("✅ NUEVA ENTRADA registrada para " + trabajador.getNombres());
        }*/

    

  public static void main(String[] args) throws Exception {
        new SensorServer().start();
    }
}
  