package cl.duoc.gestion.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {
    // private static final String URL = "jdbc:mariadb://localhost:3306/Koshertag_gym";
    private static final String URL = "jdbc:mysql://localhost:127.0.0.1/koshertag_gym";
    private static final String USUARIO = "root";
    private static final String CLAVE = "";

    private ConexionBD() {

    }

    public static Connection conexion() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    public static void cerrar(Connection conexion) throws SQLException {
        if (conexion != null && !conexion.isClosed()) conexion.close();
    }
}
