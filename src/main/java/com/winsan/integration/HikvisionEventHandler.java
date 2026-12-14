/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.winsan.integration;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import org.json.JSONObject;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;

public class HikvisionEventHandler implements HttpHandler {

    // Momento en que inicia la aplicación
    private static final OffsetDateTime APP_START_TIME = OffsetDateTime.now();

    @Override
    public void handle(HttpExchange exchange) throws IOException {

        try {

            // Leer todo el body (incluye JSON + imagen)
            byte[] bodyBytes = exchange.getRequestBody().readAllBytes();
            String payload = new String(bodyBytes, StandardCharsets.UTF_8);

            // Buscar inicio y fin del JSON (ignorar imagen)
            int jsonStart = payload.indexOf("{");
            int jsonEnd = payload.indexOf("}\r\n--");

            if (jsonStart == -1 || jsonEnd == -1) {
                responderOK(exchange);
                return;
            }

            String jsonOnly = payload.substring(jsonStart, jsonEnd + 1);
            JSONObject json = new JSONObject(jsonOnly);

            JSONObject event = json.optJSONObject("AccessControllerEvent");
            if (event == null) {
                responderOK(exchange);
                return;
            }

            // Extraer datos importantes
            String employeeNo = event.optString("employeeNoString", "");
            String verifyMode = event.optString("currentVerifyMode", "");
            int statusValue = event.optInt("statusValue", -1);
            String dateTimeStr = event.optString("dateTime", "");

            if (dateTimeStr.isEmpty()) {
                responderOK(exchange);
                return;
            }

            // Convertir fecha del evento
            OffsetDateTime eventTime = OffsetDateTime.parse(dateTimeStr);

            // 🔥 FILTRO PRINCIPAL
            if (
                    eventTime.isAfter(APP_START_TIME) &&     // Ignorar backlog viejo
                    verifyMode.equals("faceAndFp") &&        // Solo cara + huella
                    statusValue == 0 &&                      // Validación exitosa
                    !employeeNo.isEmpty()                    // Usuario válido
            ) {

                System.out.println("==================================");
                System.out.println("VALIDACIÓN REAL DETECTADA");
                System.out.println("Usuario: " + employeeNo);
                System.out.println("Hora: " + eventTime);
                System.out.println("==================================");

                // Aquí puedes llamar tu método para registrar en BD
                // registrarAsistencia(employeeNo, eventTime);
            }

            responderOK(exchange);

        } catch (Exception e) {
            e.printStackTrace();
            responderOK(exchange);
        }
    }

    private void responderOK(HttpExchange exchange) throws IOException {
        exchange.sendResponseHeaders(200, 0);
        OutputStream os = exchange.getResponseBody();
        os.close();
    }
}
