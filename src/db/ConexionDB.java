package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionDB {

    // ── Configuración ────────────────────────────────────────────────────────
    private static final String HOST     = "localhost";
    private static final String PORT     = "3306";
    private static final String DATABASE = "ultimatum_vla";
    private static final String USER     = "root";   // usuario XAMPP por defecto
    private static final String PASSWORD = "";        // sin contraseña por defecto en XAMPP

    private static final String URL =
            "jdbc:mysql://" + HOST + ":" + PORT + "/" + DATABASE
            + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Mexico_City&characterEncoding=utf8";

    // ── Singleton ────────────────────────────────────────────────────────────
    private static ConexionDB instancia;
    private Connection conexion;

    private ConexionDB() {}

    /** Devuelve la única instancia del gestor de conexión. */
    public static ConexionDB getInstance() {
        if (instancia == null) {
            instancia = new ConexionDB();
        }
        return instancia;
    }

    /**
     * Abre (o reutiliza) la conexión a la base de datos.
     *
     * @return Connection activo
     * @throws SQLException si no se puede conectar
     */
    public Connection getConexion() throws SQLException {
        try {
            if (conexion == null || conexion.isClosed()) {
                Class.forName("com.mysql.cj.jdbc.Driver");
                conexion = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("[DB] Conexión establecida con " + DATABASE);
            }
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver MySQL no encontrado. ¿Agregaste el conector al proyecto?", e);
        }
        return conexion;
    }

    /** Cierra la conexión si está abierta. Llámalo al cerrar la app. */
    public void cerrar() {
        if (conexion != null) {
            try {
                if (!conexion.isClosed()) {
                    conexion.close();
                    System.out.println("[DB] Conexión cerrada.");
                }
            } catch (SQLException e) {
                System.err.println("[DB] Error al cerrar conexión: " + e.getMessage());
            }
        }
    }
}