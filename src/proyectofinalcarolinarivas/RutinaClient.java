package proyectofinalcarolinarivas;

import java.io.*;
import java.net.*;

public class RutinaClient {
    public static String exportarPorRed(String usuario, String nombreRutina) {
        try (Socket s = new Socket("127.0.0.1", 5555);
             BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
             BufferedWriter out = new BufferedWriter(new OutputStreamWriter(s.getOutputStream()))) {

            out.write("EXPORTAR:" + usuario + ":" + nombreRutina + "\n");
            out.flush();

            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = in.readLine()) != null) {
                sb.append(line).append("\n");
                if (!in.ready()) break; // lectura simple de una respuesta
            }
            return sb.toString();
        } catch (IOException ex) {
            return "No se pudo conectar al servidor de rutina (" + ex.getMessage() + ")";
        }
    }
}

