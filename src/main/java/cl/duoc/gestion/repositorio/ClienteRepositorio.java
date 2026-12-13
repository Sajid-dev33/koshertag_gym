package cl.duoc.gestion.repositorio;

import cl.duoc.gestion.dao.ClienteDAO;
import cl.duoc.gestion.dao.ClienteDAOImpl;
import cl.duoc.gestion.dao.EntrenadorDAO;
import cl.duoc.gestion.dao.EntrenadorDAOImpl;
import cl.duoc.gestion.excepciones.CupoAgotadoException;
import cl.duoc.gestion.excepciones.ValidacionException;
import cl.duoc.gestion.modelo.Cliente;
import cl.duoc.gestion.modelo.Entrenador;

import java.util.List;

public class ClienteRepositorio {
    public static final int CAPACIDAD_ESTANDAR = 40;
    public static final int CAPACIDAD_ESTUDIANTE = 25;

    private final ClienteDAO clienteDAO;
    private final EntrenadorDAO entrenadorDAO;

    public ClienteRepositorio() {
        this(new ClienteDAOImpl(), new EntrenadorDAOImpl());
    }

    public ClienteRepositorio(ClienteDAO clienteDAO, EntrenadorDAO entrenadorDAO) {
        this.clienteDAO = clienteDAO;
        this.entrenadorDAO = entrenadorDAO;
    }

    public void validarNuevoCliente(Cliente cliente) {
        if (clienteDAO.existeRut(cliente.getRut())) {
            throw new ValidacionException("ya existe un cliente registrado con ese RUT");
        }
        verificarCupo(cliente.getTipo());
    }

    public boolean registrarCliente(Cliente cliente) {
        cliente.setEstado(Cliente.ESTADO_REGISTRADO);
        validarNuevoCliente(cliente);
        if (cliente.getEntrenador().getCodigo() == null) {
            throw new ValidacionException("primero debe guardar el entrenador para asignarle un código");
        }
        return clienteDAO.insertar(cliente);
    }

    public boolean actualizarCliente(Cliente cliente, String estadoAnterior) {
        if (Cliente.ESTADO_INACTIVO.equals(estadoAnterior)
                && !Cliente.ESTADO_INACTIVO.equals(cliente.getEstado())) {
            verificarCupo(cliente.getTipo());
        }
        return clienteDAO.actualizar(cliente);
    }

    public boolean eliminarCliente(String rut) {
        return clienteDAO.eliminar(rut);
    }

    public List<Cliente> obtenerClientes() {
        return clienteDAO.listarTodos();
    }

    public Entrenador registrarEntrenador(Entrenador entrenador) {
        if (entrenadorDAO.existeRut(entrenador.getRut())) {
            throw new ValidacionException("ya existe un entrenador registrado con ese RUT");
        }
        entrenador.asignarCodigo(entrenadorDAO.obtenerSiguienteCodigo());
        if (!entrenadorDAO.insertar(entrenador)) {
            throw new ValidacionException("no se pudo registrar el entrenador");
        }
        return entrenador;
    }

    public List<Entrenador> obtenerEntrenadores() {
        return entrenadorDAO.listarTodos();
    }

    public int cuposOcupados(String tipo) {
        return clienteDAO.contarOcupados(tipo);
    }

    public int capacidadPara(String tipo) {
        return switch (tipo) {
            case "Estándar" -> CAPACIDAD_ESTANDAR;
            case "Estudiante" -> CAPACIDAD_ESTUDIANTE;
            default -> throw new ValidacionException("Seleccione un tipo de membresía válido");
        };
    }

    private void verificarCupo(String tipo) {
        int capacidad = capacidadPara(tipo);
        int ocupados = clienteDAO.contarOcupados(tipo);
        if (ocupados >= capacidad) {
            throw new CupoAgotadoException("No quedan cupos para la membresía  " + tipo
                    + " (" + ocupados + " de " + capacidad + ").");
        }
    }
}
