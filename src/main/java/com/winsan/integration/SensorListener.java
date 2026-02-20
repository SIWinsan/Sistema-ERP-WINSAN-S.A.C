package com.winsan.integration;
import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import com.winsan.dao.TrabajadorDAO;
import com.winsan.model.Trabajador;
import com.winsan.service.AsistenciaManager;
import com.winsan.model.Asistencia;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import org.json.JSONObject;

public class SensorListener {

    private static TrabajadorDAO trabajadorDAO = new TrabajadorDAO();
    private static AsistenciaManager asistenciaManager = new AsistenciaManager();
    private static DateTimeFormatter dtf = DateTimeFormatter.ISO_DATE_TIME;

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(8081), 0);

        server.createContext("/evento", new HttpHandler() {
            @Override
            public void handle(HttpExchange exchange) throws IOException {
                String response;
                try {
                    if (!"POST".equals(exchange.getRequestMethod())) {
                        response = "Método no permitido";
                        exchange.sendResponseHeaders(405, response.getBytes().length);
                        OutputStream os = exchange.getResponseBody();
                        os.write(response.getBytes());
                        os.close();
                        return;
                    }

                    byte[] data = exchange.getRequestBody().readAllBytes();
                    String payload = new String(data, StandardCharsets.UTF_8);
                    JSONObject json = new JSONObject(payload);

                    int employeeId = json.getInt("employeeId");
                    String tipoCaptura = json.optString("type", "desconocido");
                    LocalDateTime timestamp = LocalDateTime.parse(json.getString("timestamp"), dtf);

                    // Buscar trabajador por device_person_id
                    Trabajador trabajador = trabajadorDAO.buscarPorDevicePersonId(employeeId);

                    if (trabajador == null) {
                        response = "Trabajador no registrado para ID de sensor: " + employeeId;
                        exchange.sendResponseHeaders(404, response.getBytes().length);
                    } else {
                        LocalDate fecha = timestamp.toLocalDate();
                        LocalTime hora = timestamp.toLocalTime();
                        Asistencia asistenciaHoy = asistenciaManager.obtenerAsistenciasPorTrabajadorYRango(
                                trabajador.getIdTrabajador(), fecha, fecha)
                                .stream().findFirst().orElse(null);

                        if (asistenciaHoy == null) {
                            // Registrar entrada
                            int idAsistencia = asistenciaManager.registrarIngreso(
                                    trabajador.getIdTrabajador(), fecha, hora, "Taller"
                            );
                            response = "Entrada registrada para " + trabajador.getNombres() + " " + trabajador.getApellidos();
                        } else if (asistenciaHoy.getHoraSalida() == null) {
                            // Registrar salida
                            asistenciaManager.registrarSalida(
                                    trabajador.getIdTrabajador(), fecha, hora, "Labor diaria"
                            );
                            response = "Salida registrada para " + trabajador.getNombres() + " " + trabajador.getApellidos();
                        } else {
                            response = "Ya se registraron entrada y salida para hoy";
                        }

                        System.out.println("[" + tipoCaptura + "] " + trabajador.getNombres() + " | " + timestamp + " | " + response);
                        exchange.sendResponseHeaders(200, response.getBytes().length);
                    }

                } catch (Exception e) {
                    response = "Error interno: " + e.getMessage();
                    exchange.sendResponseHeaders(500, response.getBytes().length);
                    e.printStackTrace();
                }

                OutputStream os = exchange.getResponseBody();
                os.write(response.getBytes());
                os.close();
            }
        });

        server.start();
        System.out.println("Servidor escuchando en http://localhost:8081/evento");
    }
}
