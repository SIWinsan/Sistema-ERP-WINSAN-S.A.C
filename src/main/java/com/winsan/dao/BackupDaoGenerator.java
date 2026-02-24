package com.winsan.dao;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.logging.Level;
import java.util.logging.Logger;

public class BackupDaoGenerator {

    public void generarBackup() {

        try {
            String documentos = System.getProperty("user.home") + "\\Desktop\\WinsanBackups";

            File carpeta = new File(documentos);
            if (!carpeta.exists()) {
                carpeta.mkdirs();
                System.out.println("Carpeta creada: " + documentos);
            }

            LocalDateTime ahora = LocalDateTime.now();
            DateTimeFormatter formato = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");
            String nombreBackup = "backup_winsan_" + ahora.format(formato) + ".sql";

            // Ruta absoluta de mysqldump
            String mysqldump = "\"C:\\Program Files\\MySQL\\MySQL Server 8.0\\bin\\mysqldump.exe\"";

            String comando = mysqldump + " -u root -pNesch0811? winsan_2026_prod";

            Process p = Runtime.getRuntime().exec(comando);

            InputStream is = p.getInputStream();
            FileOutputStream fos = new FileOutputStream(documentos + "\\" + nombreBackup);

            byte[] buffer = new byte[1000];
            int leido = is.read(buffer);

            while (leido > 0) {
                fos.write(buffer, 0, leido);
                leido = is.read(buffer);
            }

            fos.close();
            is.close();

            System.out.println("Backup generado correctamente en: " + documentos);

        } catch (IOException ex) {
            Logger.getLogger(BackupDaoGenerator.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
}
