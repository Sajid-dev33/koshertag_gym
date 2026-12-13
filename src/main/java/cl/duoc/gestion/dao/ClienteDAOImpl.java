package cl.duoc.gestion.dao;

import cl.duoc.gestion.conexion.ConexionBD;
import cl.duoc.gestion.excepciones.AccesoDatosException;
import cl.duoc.gestion.modelo.Cliente;
import cl.duoc.gestion.modelo.Estandar;
import cl.duoc.gestion.modelo.Estudiante;
import cl.duoc.gestion.modelo.Entrenador;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAOImpl implements ClienteDAO {
    private static final String CONSULTA_CLIENTES = """
            SELECT c.rut, c.nombre, c.edad, c.peso, c.fecha_inicio, c.estado, c.tipo,
                   e.codigo_entrenador, e.rut AS rut_entrenador,
                   e.nombre AS nombre_entrenador, e.intensidad AS intensidad_entrenador,
                   ce.nivel_intensidad, ce.plan_suplementacion, ce.invitados_mes,
                   cs.certificado_alumno, cs.bloque_horario, cs.nivel_educacion
            FROM cliente c
            JOIN entrenador e ON e.codigo_entrenador = c.codigo_entrenador
            LEFT JOIN cliente_estandar ce ON ce.rut = c.rut
            LEFT JOIN cliente_estudiante cs ON cs.rut = c.rut
            """;

    @Override
    public boolean insertar(Cliente cliente) {
        String sqlCliente = """
                INSERT INTO cliente (rut, nombre, edad, peso, fecha_inicio, estado, tipo, codigo_entrenador)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection conexion = ConexionBD.conexion()) {
            conexion.setAutoCommit(false);
            try {
                try (PreparedStatement sentencia = conexion.prepareStatement(sqlCliente)) {
                    sentencia.setString(1, cliente.getRut());
                    sentencia.setString(2, cliente.getNombre());
                    sentencia.setInt(3, cliente.getEdad());
                    sentencia.setDouble(4, cliente.getPeso());
                    sentencia.setDate(5, Date.valueOf(cliente.getFechaInicio()));
                    sentencia.setString(6, cliente.getEstado());
                    sentencia.setString(7, cliente.getTipo());
                    sentencia.setString(8, cliente.getEntrenador().getCodigo());
                    if (sentencia.executeUpdate() != 1) {
                        throw new SQLException("no se insertó el registro principal del cliente");
                    }
                }
                insertarDatosTipo(conexion, cliente);
                conexion.commit();
                return true;
            } catch (SQLException error) {
                try { conexion.rollback(); } catch (SQLException rollback) { error.addSuppressed(rollback); }
                throw error;
            }
        } catch (SQLException error) {
            throw new AccesoDatosException("no se pudo registrar el cliente", error);
        }
    }

    private void insertarDatosTipo(Connection conexion, Cliente cliente) throws SQLException {
        if (cliente instanceof Estandar estandar) {
            String sql = "INSERT INTO cliente_estandar (rut, nivel_intensidad, plan_suplementacion, invitados_mes) VALUES (?, ?, ?, ?)";
            try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
                sentencia.setString(1, estandar.getRut());
                sentencia.setString(2, estandar.getNivelIntensidad());
                sentencia.setBoolean(3, estandar.isPlanSuplementacion());
                sentencia.setInt(4, estandar.getInvitadosMes());
                if (sentencia.executeUpdate() != 1) {
                    throw new SQLException("no se guardaron los datos de la membresía estandar");
                }
            }
        } else if (cliente instanceof Estudiante estudiante) {
            String sql = "INSERT INTO cliente_estudiante (rut, certificado_alumno, bloque_horario, nivel_educacion) VALUES (?, ?, ?, ?)";
            try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
                sentencia.setString(1, estudiante.getRut());
                sentencia.setBoolean(2, estudiante.isCertificadoAlumno());
                sentencia.setString(3, estudiante.getBloqueHorario());
                sentencia.setString(4, estudiante.getNivelEducacion());
                if (sentencia.executeUpdate() != 1) {
                    throw new SQLException("no se guardaron los datos de la membresia de estudiante");
                }
            }
        } else {
            throw new SQLException("el tipo concreto de cliente no está soportado");
        }
    }

    @Override
    public boolean actualizar(Cliente cliente) {
        String sql = "UPDATE cliente SET nombre = ?, edad = ?, peso = ?, fecha_inicio = ?, estado = ?, codigo_entrenador = ? WHERE rut = ?";
        try (Connection conexion = ConexionBD.conexion()) {
            conexion.setAutoCommit(false);
            try {
                try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
                    sentencia.setString(1, cliente.getNombre());
                    sentencia.setInt(2, cliente.getEdad());
                    sentencia.setDouble(3, cliente.getPeso());
                    sentencia.setDate(4, Date.valueOf(cliente.getFechaInicio()));
                    sentencia.setString(5, cliente.getEstado());
                    sentencia.setString(6, cliente.getEntrenador().getCodigo());
                    sentencia.setString(7, cliente.getRut());
                    int filas = sentencia.executeUpdate();
                    if (filas == 0 && !existeEnTabla(conexion, "cliente", cliente.getRut())) {
                        conexion.rollback();
                        return false;
                    }
                }
                actualizarDatosTipo(conexion, cliente);
                conexion.commit();
                return true;
            } catch (SQLException error) {
                try { conexion.rollback(); } catch (SQLException rollback) { error.addSuppressed(rollback); }
                throw error;
            }
        } catch (SQLException error) {
            throw new AccesoDatosException("no se pudo actualizar el cliente", error);
        }
    }

    private void actualizarDatosTipo(Connection conexion, Cliente cliente) throws SQLException {
        String sql;
        if (cliente instanceof Estandar estandar) {
            sql = "UPDATE cliente_estandar SET nivel_intensidad = ?, plan_suplementacion = ?, invitados_mes = ? WHERE rut = ?";
            try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
                sentencia.setString(1, estandar.getNivelIntensidad());
                sentencia.setBoolean(2, estandar.isPlanSuplementacion());
                sentencia.setInt(3, estandar.getInvitadosMes());
                sentencia.setString(4, estandar.getRut());
                if (sentencia.executeUpdate() == 0
                        && !existeEnTabla(conexion, "cliente_estandar", estandar.getRut())) {
                    throw new SQLException("faltan los datos de membresia estandar");
                }
            }
        } else if (cliente instanceof Estudiante estudiante) {
            sql = "UPDATE cliente_estudiante SET certificado_alumno = ?, bloque_horario = ?, nivel_educacion = ? WHERE rut = ?";
            try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
                sentencia.setBoolean(1, estudiante.isCertificadoAlumno());
                sentencia.setString(2, estudiante.getBloqueHorario());
                sentencia.setString(3, estudiante.getNivelEducacion());
                sentencia.setString(4, estudiante.getRut());
                if (sentencia.executeUpdate() == 0
                        && !existeEnTabla(conexion, "cliente_estudiante", estudiante.getRut())) {
                    throw new SQLException("faltan los datos de membresia estudiante");
                }
            }
        } else {
            throw new SQLException("el tipo concreto de cliente no está soportado");
        }
    }

    private boolean existeEnTabla(Connection conexion, String tabla, String rut) throws SQLException {
        // tabla solo recibe nombres constantes definidos aquí; rut siempre va parametrizado.
        if (!"cliente".equals(tabla) && !"cliente_estandar".equals(tabla)
                && !"cliente_estudiante".equals(tabla)) {
            throw new SQLException("tabla no permitida para comprobar existencia");
        }
        String sql = "SELECT 1 FROM " + tabla + " WHERE rut = ?";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, rut);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next();
            }
        }
    }

    @Override
    public boolean eliminar(String rut) {
        String sql = "DELETE FROM cliente WHERE rut = ?";
        try (Connection conexion = ConexionBD.conexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, rut);
            return sentencia.executeUpdate() == 1;
        } catch (SQLException error) {
            throw new AccesoDatosException("no se pudo eliminar el cliente", error);
        }
    }

    @Override
    public Cliente buscarPorRut(String rut) {
        List<Cliente> resultado = consultar(CONSULTA_CLIENTES + " WHERE c.rut = ?", rut);
        return resultado.isEmpty() ? null : resultado.getFirst();
    }

    @Override
    public List<Cliente> listarTodos() {
        return consultar(CONSULTA_CLIENTES + " ORDER BY c.nombre", null);
    }

    private List<Cliente> consultar(String sql, String rut) {
        List<Cliente> clientes = new ArrayList<>();
        try (Connection conexion = ConexionBD.conexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            if (rut != null) sentencia.setString(1, rut);
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) clientes.add(construirCliente(resultado));
            }
            return clientes;
        } catch (SQLException error) {
            throw new AccesoDatosException("no se pudieron consultar los clientes", error);
        }
    }

    private Cliente construirCliente(ResultSet resultado) throws SQLException {
        Entrenador entrenador = new Entrenador(
                resultado.getString("codigo_entrenador"),
                resultado.getString("rut_entrenador"),
                resultado.getString("nombre_entrenador"),
                resultado.getString("intensidad_entrenador"));
        String rut = resultado.getString("rut");
        String tipo = resultado.getString("tipo");
        String nombre = resultado.getString("nombre");
        int edad = resultado.getInt("edad");
        double peso = resultado.getDouble("peso");
        LocalDate fechaInicio = resultado.getDate("fecha_inicio").toLocalDate();

        Cliente cliente;
        if ("Estándar".equals(tipo)) {
            cliente = new Estandar(rut, nombre, edad, peso, fechaInicio, entrenador,
                    resultado.getString("nivel_intensidad"),
                    resultado.getBoolean("plan_suplementacion"),
                    resultado.getInt("invitados_mes"));
        } else if ("Estudiante".equals(tipo)) {
            cliente = new Estudiante(rut, nombre, edad, peso, fechaInicio, entrenador,
                    resultado.getBoolean("certificado_alumno"),
                    resultado.getString("bloque_horario"),
                    resultado.getString("nivel_educacion"));
        } else {
            throw new SQLException("Tipo de cliente no reconocido: " + tipo);
        }
        cliente.setEstado(resultado.getString("estado"));
        return cliente;
    }

    @Override
    public boolean existeRut(String rut) {
        String sql = "SELECT 1 FROM cliente WHERE rut = ?";
        try (Connection conexion = ConexionBD.conexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, rut);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next();
            }
        } catch (SQLException error) {
            throw new AccesoDatosException("no se pudo comprobar el RUT del cliente", error);
        }
    }

    @Override
    public int contarOcupados(String tipo) {
        String sql = "SELECT COUNT(*) FROM cliente WHERE tipo = ? AND estado <> ?";
        try (Connection conexion = ConexionBD.conexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, tipo);
            sentencia.setString(2, Cliente.ESTADO_INACTIVO);
            try (ResultSet resultado = sentencia.executeQuery()) {
                resultado.next();
                return resultado.getInt(1);
            }
        } catch (SQLException error) {
            throw new AccesoDatosException("no se pudo consultar la capacidad disponible", error);
        }
    }
}
