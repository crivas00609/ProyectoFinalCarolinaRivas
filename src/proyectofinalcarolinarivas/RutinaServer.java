package proyectofinalcarolinarivas;

import java.io.*;
import java.net.*;

public class RutinaServer extends Thread {
    private final int port = 5555;
    private volatile boolean running = true;

    @Override
    public void run() {
        System.out.println("Servidor de Rutinas escuchando en puerto " + port);
        try (ServerSocket server = new ServerSocket(port)) {
            while (running) {
                try (Socket client = server.accept();
                     BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream()));
                     BufferedWriter out = new BufferedWriter(new OutputStreamWriter(client.getOutputStream()))) {

                    String line = in.readLine();
                    if (line != null && line.startsWith("EXPORTAR:")) {
                        // Formato: EXPORTAR:<usuario>:<rutina>
                        String[] parts = line.split(":", 3);
                        String usuario = parts.length > 1 ? parts[1] : "admin";
                        String rutina = parts.length > 2 ? parts[2] : "Mi Rutina";

                        String contenido = DBManager.exportarRutina(rutina, usuario);

                        // Guardar también en archivo local para evidencia
                        try (PrintWriter pw = new PrintWriter(new FileWriter("rutina_exportada_" + usuario + ".txt", false))) {
                            pw.println(contenido);
                        }

                        out.write(contenido);
                        out.write("\n");
                        out.flush();
                    } else {
                        out.write("Comando no reconocido\n");
                        out.flush();
                    }
                } catch (IOException ex) {
                    ex.printStackTrace();
                }
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    public void detener() { running = false; }
}
