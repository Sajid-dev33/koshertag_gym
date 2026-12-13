package cl.duoc.gestion.controlador;

import cl.duoc.gestion.excepciones.CupoAgotadoException;
import cl.duoc.gestion.excepciones.ValidacionException;
import cl.duoc.gestion.modelo.Cliente;
import cl.duoc.gestion.modelo.Entrenador;
import cl.duoc.gestion.modelo.Estandar;
import cl.duoc.gestion.modelo.Estudiante;
import cl.duoc.gestion.repositorio.ClienteRepositorio;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.util.List;

public class ClienteControlador {
    @FXML private Label lblTitulo;
    @FXML private Label lblMensaje;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtEdad;
    @FXML private TextField txtPeso;
    @FXML private TextField txtFechaCaducidad;
    @FXML private DatePicker dpFechaInicio;
    @FXML private ComboBox<String> cmbEstado;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private ComboBox<String> cmbIntensidad;
    @FXML private ComboBox<String> cmbSuplementacion;
    @FXML private ComboBox<String> cmbInvitadosMes;
    @FXML private ComboBox<String> cmbCertificado;
    @FXML private ComboBox<String> cmbBloqueHorario;
    @FXML private ComboBox<String> cmbNivelEducacion;
    @FXML private ComboBox<Entrenador> cmbEntrenador;
    @FXML private VBox boxEstandar;
    @FXML private VBox boxEstudiante;
    @FXML private GridPane gridEntrenadorNuevo;
    @FXML private RadioButton rbExistente;
    @FXML private RadioButton rbNuevo;
    @FXML private ToggleGroup grupoEntrenador;
    @FXML private TextField txtRutEntrenador;
    @FXML private TextField txtNombreEntrenador;
    @FXML private ComboBox<String> cmbIntensidadEntrenador;
    @FXML private Button btnGuardar;
    @FXML private Button btnCancelar;

    private ClienteRepositorio repositorio;
    private Cliente clienteEdicion;
    private String estadoAnterior;

    @FXML
    private void initialize() {
        dpFechaInicio.setValue(LocalDate.now());
        onFechaInicioCambiada();
        cmbEstado.setValue(Cliente.ESTADO_REGISTRADO);
        cmbEstado.setDisable(true);
        boxEstandar.setVisible(false);
        boxEstandar.setManaged(false);
        boxEstudiante.setVisible(false);
        boxEstudiante.setManaged(false);
        gridEntrenadorNuevo.setVisible(false);
        gridEntrenadorNuevo.setManaged(false);
        cmbEntrenador.setVisible(true);
        cmbEntrenador.setManaged(true);
        if (grupoEntrenador != null && rbExistente.getToggleGroup() == null) {
            rbExistente.setToggleGroup(grupoEntrenador);
            rbNuevo.setToggleGroup(grupoEntrenador);
        }
    }

    public void setRepositorio(ClienteRepositorio repositorio) {
        this.repositorio = repositorio;
        cargarEntrenadores();
    }

    private void cargarEntrenadores() {
        if (repositorio == null) return;
        try {
            List<Entrenador> entrenadores = repositorio.obtenerEntrenadores();
            cmbEntrenador.getItems().setAll(entrenadores);
            if (entrenadores.isEmpty()) {
                rbNuevo.setSelected(true);
                onModoEntrenadorCambiado();
            }
        } catch (RuntimeException error) {
            mostrarError("No se pudieron cargar los entrenadores. " + error.getMessage());
        }
    }

    public void setClienteEdicion(Cliente cliente) {
        this.clienteEdicion = cliente;
        this.estadoAnterior = cliente.getEstado();
        lblTitulo.setText("Editar cliente");
        txtRut.setText(cliente.getRut());
        txtRut.setDisable(true);
        txtNombre.setText(cliente.getNombre());
        txtEdad.setText(Integer.toString(cliente.getEdad()));
        txtPeso.setText(Double.toString(cliente.getPeso()));
        dpFechaInicio.setValue(cliente.getFechaInicio());
        onFechaInicioCambiada();
        cmbEstado.setValue(cliente.getEstado());
        cmbEstado.setDisable(false);
        cmbTipo.setValue(cliente.getTipo());
        cmbTipo.setDisable(true);
        onTipoSeleccionado();

        if (cliente instanceof Estandar estandar) {
            cmbIntensidad.setValue(estandar.getNivelIntensidad());
            cmbSuplementacion.setValue(estandar.isPlanSuplementacion() ? "Sí" : "No");
            cmbInvitadosMes.setValue(Integer.toString(estandar.getInvitadosMes()));
        } else if (cliente instanceof Estudiante estudiante) {
            cmbCertificado.setValue(estudiante.isCertificadoAlumno() ? "Sí" : "No");
            cmbBloqueHorario.setValue(estudiante.getBloqueHorario());
            cmbNivelEducacion.setValue(estudiante.getNivelEducacion());
        }
        if (cliente.getEntrenador() != null) {
            cmbEntrenador.getItems().stream()
                    .filter(entrenador -> entrenador.getCodigo().equals(cliente.getEntrenador().getCodigo()))
                    .findFirst().ifPresent(cmbEntrenador::setValue);
        }
        rbExistente.setSelected(true);
        rbNuevo.setDisable(true);
        onModoEntrenadorCambiado();
    }

    @FXML
    private void onTipoSeleccionado() {
        boolean esEstandar = "Estándar".equals(cmbTipo.getValue());
        boolean esEstudiante = "Estudiante".equals(cmbTipo.getValue());
        boxEstandar.setVisible(esEstandar);
        boxEstandar.setManaged(esEstandar);
        boxEstudiante.setVisible(esEstudiante);
        boxEstudiante.setManaged(esEstudiante);
    }

    @FXML
    private void onFechaInicioCambiada() {
        LocalDate inicio = dpFechaInicio.getValue();
        txtFechaCaducidad.setText(inicio == null ? "" : inicio.plusMonths(Cliente.DURACION_MESES).toString());
    }

    @FXML
    private void onModoEntrenadorCambiado() {
        boolean nuevo = rbNuevo.isSelected();
        gridEntrenadorNuevo.setVisible(nuevo);
        gridEntrenadorNuevo.setManaged(nuevo);
        cmbEntrenador.setVisible(!nuevo);
        cmbEntrenador.setManaged(!nuevo);
    }

    @FXML
    private void onGuardar() {
        try {
            if (repositorio == null) throw new ValidacionException("El Repository no está configurado.");
            Entrenador entrenador = obtenerEntrenador();
            Cliente cliente = construirCliente(entrenador);

            if (clienteEdicion != null) {
                if (rbNuevo.isSelected()) {
                    throw new ValidacionException("Al editar, selecciona un entrenador ya registrado.");
                }
                if (!repositorio.actualizarCliente(cliente, estadoAnterior)) {
                    throw new ValidacionException("No se encontró el cliente que se quería actualizar.");
                }
            } else {
                boolean entrenadorNuevo = rbNuevo.isSelected();
                if (entrenadorNuevo) {
                    // Verifica RUT y capacidad antes de guardar el entrenador nuevo.
                    repositorio.validarNuevoCliente(cliente);
                    entrenador = repositorio.registrarEntrenador(entrenador);
                    cliente.setEntrenador(entrenador);
                }
                if (!repositorio.registrarCliente(cliente)) {
                    throw new ValidacionException("No se pudo registrar el cliente.");
                }
            }
            cerrarVentana();
        } catch (CupoAgotadoException | ValidacionException error) {
            mostrarError(error.getMessage());
        } catch (RuntimeException error) {
            mostrarError("No se pudo guardar. Revisa la conexión y los datos. " + error.getMessage());
        }
    }

    private Cliente construirCliente(Entrenador entrenador) {
        String tipo = cmbTipo.getValue();
        if (tipo == null) throw new ValidacionException("Selecciona el tipo de membresía.");
        if (dpFechaInicio.getValue() == null) throw new ValidacionException("Selecciona la fecha de inicio.");

        String rut = txtRut.getText();
        String nombre = txtNombre.getText();
        int edad;
        double peso;
        try {
            edad = Integer.parseInt(txtEdad.getText().trim());
            peso = Double.parseDouble(txtPeso.getText().trim().replace(',', '.'));
        } catch (NumberFormatException error) {
            throw new ValidacionException("Edad y peso deben ser números válidos.");
        }

        Cliente cliente;
        if ("Estándar".equals(tipo)) {
            if (cmbSuplementacion.getValue() == null) throw new ValidacionException("Indica si tiene plan de suplementación.");
            if (cmbInvitadosMes.getValue() == null) throw new ValidacionException("Selecciona la cantidad de invitados al mes.");
            cliente = new Estandar(rut, nombre, edad, peso, dpFechaInicio.getValue(), entrenador,
                    cmbIntensidad.getValue(), "Sí".equals(cmbSuplementacion.getValue()),
                    Integer.parseInt(cmbInvitadosMes.getValue()));
        } else {
            cliente = new Estudiante(rut, nombre, edad, peso, dpFechaInicio.getValue(), entrenador,
                    "Sí".equals(cmbCertificado.getValue()), cmbBloqueHorario.getValue(), cmbNivelEducacion.getValue());
        }
        cliente.setEstado(cmbEstado.getValue());
        return cliente;
    }

    private Entrenador obtenerEntrenador() {
        if (rbNuevo.isSelected()) {
            return new Entrenador(txtRutEntrenador.getText(), txtNombreEntrenador.getText(),
                    cmbIntensidadEntrenador.getValue());
        }
        Entrenador entrenador = cmbEntrenador.getValue();
        if (entrenador == null) throw new ValidacionException("Selecciona un entrenador o registra uno nuevo.");
        return entrenador;
    }

    @FXML
    private void onCancelar() {
        cerrarVentana();
    }

    private void mostrarError(String mensaje) {
        lblMensaje.setText(mensaje == null ? "Ocurrió un error." : mensaje);
    }

    private void cerrarVentana() {
        Stage ventana = (Stage) btnCancelar.getScene().getWindow();
        ventana.close();
    }
}
