/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sensor;



import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class HikvisionApiClient {

    private final String ip;
    private final String user;
    private final String password;
    private final HttpClient client;

    public HikvisionApiClient(String ip, String user, String password) {
        this.ip = ip;
        this.user = user;
        this.password = password;
        this.client = HttpClient.newHttpClient();
    }

    private String authHeader() {
        String auth = user + ":" + password;
        return "Basic " + Base64.getEncoder()
                .encodeToString(auth.getBytes(StandardCharsets.UTF_8));
    }

    private String get(String endpoint) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(new URI("http://" + ip + endpoint))
                .header("Authorization", authHeader())
                .GET()
                .build();

        HttpResponse<String> response =
                client.send(request, HttpResponse.BodyHandlers.ofString());

        return response.body();
    }

    // 🔍 Probar conexión
    public String obtenerInfoDispositivo() throws Exception {
        return get("/ISAPI/System/deviceInfo");
    }

    // 📋 Obtener eventos de acceso (huella / rostro / tarjeta)
    public String obtenerEventosAcceso() throws Exception {
        return get("/ISAPI/AccessControl/AcsEvent");
    }
}
