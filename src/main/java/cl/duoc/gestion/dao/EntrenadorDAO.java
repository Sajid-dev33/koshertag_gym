package cl.duoc.gestion.dao;

import cl.duoc.gestion.modelo.Entrenador;

import java.util.List;

public interface EntrenadorDAO {
    boolean insertar(Entrenador entrenador);
    List<Entrenador> listarTodos();
    Entrenador buscarPorCodigo(String codigo);
    boolean existeRut(String rut);
    String obtenerSiguienteCodigo();
}
