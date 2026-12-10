package cl.duoc.gestion.dao;

import cl.duoc.gestion.modelo.Cliente;

import java.util.List;

public interface ClienteDAO {
    boolean insertar(Cliente cliente);
    boolean actualizar(Cliente cliente);
    boolean eliminar(String rut);
    Cliente buscarPorRut(String rut);
    List<Cliente> listarTodos();
    boolean existeRut(String rut);
    int contarOcupados(String tipo);
}
