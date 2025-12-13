package proyectofinalcarolinarivas;

public class Main {
    public static void main(String[] args) {
        // Inicializa BD Derby (embebido) y arranca el servidor de sockets
        DBManager.initDatabase();

        RutinaServer server = new RutinaServer();
        server.setDaemon(true);
        server.start();

        // Muestra el login
        VentanaLogin login = new VentanaLogin();
        login.setVisible(true);
    }
}