package com.winsan.util;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;

public class LogHelper {

    // Ruta donde se guardará el archivo (puedes cambiarla si deseas)
    private static final String LOG_FILE = "D:\\MisLogs\\debug_winsan.txt";

    public static void log(String mensaje) {
        String linea = LocalDateTime.now() + " - " + mensaje;
        System.out.println(linea); // También muestra en consola
        System.out.println("📂 Directorio actual: " + System.getProperty("user.dir"));

        try {
            File file = new File(LOG_FILE);
            File folder = file.getParentFile();

            // 1. Crear la carpeta si no existe
            if (!folder.exists()) {
                boolean creada = folder.mkdirs();
                if (!creada) {
                    System.err.println("⚠️ No se pudo crear la carpeta: " + folder.getAbsolutePath());
                } else {
                    System.out.println("📁 Carpeta creada: " + folder.getAbsolutePath());
                }
            }

            // 2. Escribir en el archivo
            try (FileWriter writer = new FileWriter(file, true)) {
                writer.write(linea + "\n");
                System.out.println("✅ Log guardado en: " + file.getAbsolutePath());
            }

        } catch (IOException e) {
            System.err.println("❌ Error al escribir en log: " + e.getMessage());
        }
    }
}
