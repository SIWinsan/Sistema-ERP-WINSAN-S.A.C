/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package sensor;

/**
 *
 * @author COMPUTER
 */
public class PruebaSensor {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) throws Exception {

    HikvisionApiClient api = new HikvisionApiClient(
        "192.168.1.100",
        "admin",
        "WINSAN2025"
    );

    System.out.println("INFO DISPOSITIVO:");
    System.out.println(api.obtenerInfoDispositivo());

    System.out.println("EVENTOS:");
    System.out.println(api.obtenerEventosAcceso());
}

}
