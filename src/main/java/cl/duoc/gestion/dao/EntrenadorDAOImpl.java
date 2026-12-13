package cl.duoc.gestion.dao;

import cl.duoc.gestion.conexion.ConexionBD;
import cl.duoc.gestion.excepciones.AccesoDatosException;
import cl.duoc.gestion.modelo.Entrenador;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class EntrenadorDAOImpl implements EntrenadorDAO {
    @Override
    public boolean insertar(Entrenador entrenador) {
        String sql = "INSERT INTO entrenador (codigo_entrenador, rut, nombre, intensidad) VALUES (?, ?, ?, ?)";
        try (Connection conexion = ConexionBD.conexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, entrenador.getCodigo());
            sentencia.setString(2, entrenador.getRut());
            sentencia.setString(3, entrenador.getNombre());
            sentencia.setString(4, entrenador.getIntensidad());
            return sentencia.executeUpdate() == 1;
        } catch (SQLException error) {
            throw new AccesoDatosException("No se pudo registrar el entrenador.", error);
        }
    }

    @Override
    public List<Entrenador> listarTodos() {
        String sql = "SELECT codigo_entrenador, rut, nombre, intensidad FROM entrenador ORDER BY codigo_entrenador";
        List<Entrenador> entrenadores = new ArrayList<>();
        try (Connection conexion = ConexionBD.conexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) entrenadores.add(construirEntrenador(resultado));
            return entrenadores;
        } catch (SQLException error) {
            throw new AccesoDatosException("No se pudieron consultar los entrenadores.", error);
        }
    }

    @Override
    public Entrenador buscarPorCodigo(String codigo) {
        String sql = "SELECT codigo_entrenador, rut, nombre, intensidad FROM entrenador WHERE codigo_entrenador = ?";
        try (Connection conexion = ConexionBD.conexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, codigo);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next() ? construirEntrenador(resultado) : null;
            }
        } catch (SQLException error) {
            throw new AccesoDatosException("No se pudo buscar el entrenador.", error);
        }
    }

    @Override
    public boolean existeRut(String rut) {
        String sql = "SELECT 1 FROM entrenador WHERE rut = ?";
        try (Connection conexion = ConexionBD.conexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, rut);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next();
            }
        } catch (SQLException error) {
            throw new AccesoDatosException("No se pudo comprobar el RUT del entrenador.", error);
        }
    }

    @Override
    public String obtenerSiguienteCodigo() {
        String sql = "SELECT COALESCE(MAX(CAST(SUBSTRING(codigo_entrenador, 4) AS UNSIGNED)), 0) + 1 FROM entrenador";
        try (Connection conexion = ConexionBD.conexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {
            resultado.next();
            int siguiente = resultado.getInt(1);
            if (siguiente > 999) throw new AccesoDatosException("Se alcanzó el máximo de códigos ENT999.", null);
            return "ENT%03d".formatted(siguiente);
        } catch (SQLException error) {
            throw new AccesoDatosException("No se pudo generar el código del entrenador.", error);
        }
    }

    private Entrenador construirEntrenador(ResultSet resultado) throws SQLException {
        return new Entrenador(resultado.getString("codigo_entrenador"),
                resultado.getString("rut"), resultado.getString("nombre"), resultado.getString("intensidad"));
    }
}
