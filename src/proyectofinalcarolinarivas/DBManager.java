package proyectofinalcarolinarivas;

import java.sql.*;
import java.util.ArrayList;

public class DBManager {
    // Base embebida de Derby. Se crea automáticamente en la carpeta del proyecto.
    private static final String URL = "jdbc:derby:fidnessDB;create=true";
    private static final String DRIVER = "org.apache.derby.jdbc.EmbeddedDriver";

    public static void initDatabase() {
        try (Connection conn = getConnection()) {
            crearTablaUsuarios(conn);
            crearTablaEjercicios(conn);
            crearTablaRutinas(conn);
            crearTablaRutinaEjercicio(conn);

            // Usuario por defecto para compatibilidad con tu flujo original
            crearUsuario("admin", "1234");
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private static void crearTablaUsuarios(Connection conn) throws SQLException {
        if (!tablaExiste(conn, "USUARIOS")) {
            try (Statement st = conn.createStatement()) {
                st.executeUpdate("CREATE TABLE USUARIOS (" +
                        "USERNAME VARCHAR(64) PRIMARY KEY, " +
                        "PASSWORD VARCHAR(64) NOT NULL)");
            }
        }
    }

    private static void crearTablaEjercicios(Connection conn) throws SQLException {
        if (!tablaExiste(conn, "EJERCICIOS")) {
            try (Statement st = conn.createStatement()) {
                st.executeUpdate("CREATE TABLE EJERCICIOS (" +
                        "ID INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY, " +
                        "NOMBRE VARCHAR(128) NOT NULL, " +
                        "TIPO VARCHAR(64) NOT NULL, " +
                        "DESCRIPCION VARCHAR(512), " +
                        "USERNAME VARCHAR(64) NOT NULL, " +
                        "CONSTRAINT FK_EJ_USR FOREIGN KEY (USERNAME) REFERENCES USUARIOS(USERNAME))");
            }
        }
    }

    private static void crearTablaRutinas(Connection conn) throws SQLException {
        if (!tablaExiste(conn, "RUTINAS")) {
            try (Statement st = conn.createStatement()) {
                st.executeUpdate("CREATE TABLE RUTINAS (" +
                        "ID INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY, " +
                        "NOMBRE VARCHAR(128) NOT NULL, " +
                        "USERNAME VARCHAR(64) NOT NULL, " +
                        "CONSTRAINT UQ_RUTINA UNIQUE (NOMBRE, USERNAME), " +
                        "CONSTRAINT FK_RUT_USR FOREIGN KEY (USERNAME) REFERENCES USUARIOS(USERNAME))");
            }
        }
    }

    private static void crearTablaRutinaEjercicio(Connection conn) throws SQLException {
        if (!tablaExiste(conn, "RUTINA_EJERCICIO")) {
            try (Statement st = conn.createStatement()) {
                st.executeUpdate("CREATE TABLE RUTINA_EJERCICIO (" +
                        "RUTINA_ID INTEGER NOT NULL, " +
                        "EJERCICIO_ID INTEGER NOT NULL, " +
                        "CONSTRAINT PK_RUT_EJ PRIMARY KEY (RUTINA_ID, EJERCICIO_ID), " +
                        "CONSTRAINT FK_RE_RUT FOREIGN KEY (RUTINA_ID) REFERENCES RUTINAS(ID) ON DELETE CASCADE, " +
                        "CONSTRAINT FK_RE_EJ FOREIGN KEY (EJERCICIO_ID) REFERENCES EJERCICIOS(ID) ON DELETE CASCADE)");
            }
        }
    }

    private static boolean tablaExiste(Connection conn, String nombreTabla) throws SQLException {
        DatabaseMetaData meta = conn.getMetaData();
        try (ResultSet rs = meta.getTables(null, null, nombreTabla, null)) {
            return rs.next();
        }
    }

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName(DRIVER);
        } catch (ClassNotFoundException e) {
            throw new SQLException("No se encontró el driver de Derby (Embedded). Agrega las librerías de Derby al proyecto.", e);
        }
        return DriverManager.getConnection(URL);
    }

    public static boolean crearUsuario(String u, String p) {
        try (Connection conn = getConnection()) {
            // Intentamos insertar si no existe
            try (PreparedStatement check = conn.prepareStatement("SELECT 1 FROM USUARIOS WHERE USERNAME=?")) {
                check.setString(1, u);
                try (ResultSet rs = check.executeQuery()) {
                    if (rs.next()) return false; // ya existe
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO USUARIOS(USERNAME,PASSWORD) VALUES(?,?)")) {
                ps.setString(1, u);
                ps.setString(2, p);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }

    public static boolean validarUsuario(String u, String p) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT 1 FROM USUARIOS WHERE USERNAME=? AND PASSWORD=?")) {
            ps.setString(1, u);
            ps.setString(2, p);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }

    public static boolean insertarEjercicio(Ejercicio e, String username) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "INSERT INTO EJERCICIOS(NOMBRE,TIPO,DESCRIPCION,USERNAME) VALUES(?,?,?,?)")) {
            ps.setString(1, e.getNombre());
            ps.setString(2, e.getTipo());
            ps.setString(3, e.getDescripcion());
            ps.setString(4, username);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }

    public static ArrayList<Ejercicio> listarEjercicios(String username) {
        ArrayList<Ejercicio> lista = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT NOMBRE,TIPO,DESCRIPCION FROM EJERCICIOS WHERE USERNAME=? ORDER BY ID")) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Ejercicio(rs.getString(1), rs.getString(2), rs.getString(3)));
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return lista;
    }

    public static int crearRutinaSiNoExiste(String nombre, String username) {
        try (Connection conn = getConnection()) {
            Integer id = null;
            try (PreparedStatement sel = conn.prepareStatement(
                    "SELECT ID FROM RUTINAS WHERE NOMBRE=? AND USERNAME=?")) {
                sel.setString(1, nombre);
                sel.setString(2, username);
                try (ResultSet rs = sel.executeQuery()) {
                    if (rs.next()) id = rs.getInt(1);
                }
            }
            if (id != null) return id;

            try (PreparedStatement ins = conn.prepareStatement(
                    "INSERT INTO RUTINAS(NOMBRE,USERNAME) VALUES(?,?)",
                    Statement.RETURN_GENERATED_KEYS)) {
                ins.setString(1, nombre);
                ins.setString(2, username);
                ins.executeUpdate();
                try (ResultSet keys = ins.getGeneratedKeys()) {
                    if (keys.next()) return keys.getInt(1);
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return -1;
    }

    public static boolean agregarEjercicioARutina(String nombreRutina, String username, String nombreEjercicio) {
        try (Connection conn = getConnection()) {
            Integer rutinaId = null, ejercicioId = null;

            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT ID FROM RUTINAS WHERE NOMBRE=? AND USERNAME=?")) {
                ps.setString(1, nombreRutina);
                ps.setString(2, username);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) rutinaId = rs.getInt(1);
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT ID FROM EJERCICIOS WHERE NOMBRE=? AND USERNAME=?")) {
                ps.setString(1, nombreEjercicio);
                ps.setString(2, username);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) ejercicioId = rs.getInt(1);
                }
            }

            if (rutinaId == null || ejercicioId == null) return false;

            try (PreparedStatement ins = conn.prepareStatement(
                    "INSERT INTO RUTINA_EJERCICIO(RUTINA_ID,EJERCICIO_ID) VALUES(?,?)")) {
                ins.setInt(1, rutinaId);
                ins.setInt(2, ejercicioId);
                return ins.executeUpdate() > 0;
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }

    public static String exportarRutina(String nombreRutina, String username) {
        StringBuilder sb = new StringBuilder();
        sb.append("Rutina: ").append(nombreRutina).append("\n");
        try (Connection conn = getConnection()) {
            Integer rutinaId = null;

            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT ID FROM RUTINAS WHERE NOMBRE=? AND USERNAME=?")) {
                ps.setString(1, nombreRutina);
                ps.setString(2, username);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) rutinaId = rs.getInt(1);
                }
            }

            if (rutinaId == null) return "No existe la rutina";

            String sql = "SELECT E.NOMBRE, E.TIPO, E.DESCRIPCION " +
                         "FROM RUTINA_EJERCICIO RE " +
                         "JOIN EJERCICIOS E ON RE.EJERCICIO_ID=E.ID " +
                         "WHERE RE.RUTINA_ID=? ORDER BY E.ID";

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, rutinaId);
                try (ResultSet rs = ps.executeQuery()) {
                    int i = 1;
                    while (rs.next()) {
                        sb.append(i++).append(") ")
                          .append(rs.getString(1)).append(" (")
                          .append(rs.getString(2)).append(")")
                          .append(": ").append(rs.getString(3)).append("\n");
                    }
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            return "Error exportando la rutina";
               }
        return sb.toString();
    }
}
