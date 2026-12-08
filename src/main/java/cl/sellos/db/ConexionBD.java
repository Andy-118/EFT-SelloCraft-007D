package cl.sellos.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Parámetros de conexión centralizados. Cambie USUARIO y CLAVE según su MySQL
 * (o defina las variables de entorno DB_USER y DB_PASSWORD).
 */
public final class ConexionBD {
    private static final String HOST = "localhost";
    private static final String PUERTO = "3306";
    private static final String BASE_DATOS = "sellos_db";
    private static final String USUARIO = "root";
    private static final String CLAVE = "";

    private static final String URL = "jdbc:mysql://" + HOST + ":" + PUERTO + "/" + BASE_DATOS
            + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Santiago&characterEncoding=UTF-8";

    private ConexionBD() {
    }

    /** Apertura. Quien la llama debe cerrarla (try-with-resources). */
    public static Connection abrir() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    /** Cierre silencioso de Connection, PreparedStatement o ResultSet. */
    public static void cerrar(AutoCloseable... recursos) {
        for (AutoCloseable r : recursos) {
            if (r != null) {
                try {
                    r.close();
                } catch (Exception ignorada) {
                    // nada que hacer al cerrar
                }
            }
        }
    }
}
