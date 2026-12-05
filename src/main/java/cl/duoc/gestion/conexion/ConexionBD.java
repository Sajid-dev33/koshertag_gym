package cl.duoc.gestion.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    private static final String DIR = "";
    private static final String USR = "";
    private static final String CLV = "";

    private ConexionBD() { }

    public static Connection conexion() throws SQLException {
        return DriverManager.getConnection(DIR, USR, CLV);
    }

}
