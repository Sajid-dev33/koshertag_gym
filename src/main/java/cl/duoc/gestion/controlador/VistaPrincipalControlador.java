package cl.duoc.gestion.controlador;

import cl.duoc.gestion.modelo.Cliente;
import cl.duoc.gestion.modelo.Entrenador;
import cl.duoc.gestion.repositorio.ClienteRepositorio;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.IOException;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Optional;

public class VistaPrincipalControlador {
    @FXML private javafx.scene.control.TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltroTipo;
    @FXML private TableView<Cliente> tblClientes;
    @FXML private TableColumn<Cliente, String> colRut;
    @FXML private TableColumn<Cliente, String> colNombre;
    @FXML private TableColumn<Cliente, String> colTipo;
    @FXML private TableColumn<Cliente, String> colEntrenador;
    @FXML private TableColumn<Cliente, String> colEstado;
    @FXML private TableColumn<Cliente, String> colTarifa;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;
    @FXML private Label lblMensaje;

    private final ClienteRepositorio repositorio = new ClienteRepositorio();
    private final ObservableList<Cliente> listaClientes = FXCollections.observableArrayList();
    private FilteredList<Cliente> listaFiltrada;

    @FXML
    private void initialize() {
        configurarColumnas();
        listaFiltrada = new FilteredList<>(listaClientes, cliente -> true);
        tblClientes.setItems(listaFiltrada);
        tblClientes.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionado) -> {
            boolean sinSeleccion = seleccionado == null;
            btnEditar.setDisable(sinSeleccion);
            btnEliminar.setDisable(sinSeleccion);
        });
        txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> actualizarFiltro());
        cmbFiltroTipo.valueProperty().addListener((obs, anterior, nuevo) -> actualizarFiltro());
        recargarTabla();
    }

    private void configurarColumnas() {
        colRut.setCellValueFactory(new PropertyValueFactory<>("rut"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colEntrenador.setCellValueFactory(fila -> {
            Entrenador entrenador = fila.getValue().getEntrenador();
            return new ReadOnlyStringWrapper(entrenador == null ? "" : entrenador.toString());
        });
        colTarifa.setCellValueFactory(fila ->
                new ReadOnlyStringWrapper(formatearCLP(fila.getValue().calcularTarifa())));
    }

    private String formatearCLP(double monto) {
        NumberFormat formato = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL"));
        formato.setMaximumFractionDigits(0);
        formato.setMinimumFractionDigits(0);
        return formato.format(Math.round(monto));
    }

    @FXML
    private void onBuscar(javafx.scene.input.KeyEvent evento) {
        actualizarFiltro();
    }

    @FXML
    private void onFiltrarPorTipo(ActionEvent evento) {
        actualizarFiltro();
    }

    private void actualizarFiltro() {
        if (listaFiltrada == null) return;
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase(Locale.ROOT);
        String tipo = cmbFiltroTipo.getValue();
        listaFiltrada.setPredicate(cliente -> {
            boolean coincideTipo = tipo == null || "Todos".equals(tipo) || tipo.equals(cliente.getTipo());
            if (!coincideTipo) return false;
            if (texto.isEmpty()) return true;
            Entrenador entrenador = cliente.getEntrenador();
            String datosEntrenador = entrenador == null ? "" : String.join(" ",
                    entrenador.getCodigo(), entrenador.getRut(), entrenador.getNombre(), entrenador.getIntensidad());
            return cliente.getRut().toLowerCase(Locale.ROOT).contains(texto)
                    || cliente.getNombre().toLowerCase(Locale.ROOT).contains(texto)
                    || datosEntrenador.toLowerCase(Locale.ROOT).contains(texto);
        });
    }

    @FXML
    private void onRegistrar(ActionEvent evento) {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar(ActionEvent evento) {
        Cliente seleccionado = tblClientes.getSelectionModel().getSelectedItem();
        if (seleccionado != null) abrirFormulario(seleccionado);
    }

    @FXML
    private void onEliminar(ActionEvent evento) {
        Cliente seleccionado = tblClientes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Selecciona un cliente antes de eliminar.");
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar la membresía de " + seleccionado.getNombre() + "?", ButtonType.CANCEL, ButtonType.OK);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("Esta acción no se puede deshacer.");
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            try {
                repositorio.eliminarCliente(seleccionado.getRut());
                recargarTabla();
                mostrarMensaje("Cliente eliminado.");
            } catch (RuntimeException error) {
                mostrarMensaje(error.getMessage());
            }
        }
    }

    private void abrirFormulario(Cliente cliente) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/vistas/FormularioCliente.fxml"));
            Scene escena = new Scene(loader.load());
            ClienteControlador controlador = loader.getController();
            controlador.setRepositorio(repositorio);
            if (cliente != null) controlador.setClienteEdicion(cliente);

            Stage ventana = new Stage();
            Window propietario = tblClientes.getScene().getWindow();
            ventana.initOwner(propietario);
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.setTitle(cliente == null ? "Registrar cliente" : "Editar cliente");
            ventana.setMinWidth(660);
            ventana.setMinHeight(650);
            ventana.setScene(escena);
            ventana.showAndWait();
            recargarTabla();
        } catch (IOException | RuntimeException error) {
            mostrarMensaje("No se pudo abrir el formulario: " + error.getMessage());
        }
    }

    private void recargarTabla() {
        try {
            listaClientes.setAll(repositorio.obtenerClientes());
            actualizarFiltro();
        } catch (RuntimeException error) {
            listaClientes.clear();
            mostrarMensaje("No se pudieron cargar los datos. Revisa la conexión a MySQL y el script SQL. "
                    + error.getMessage());
        }
    }

    private void mostrarMensaje(String mensaje) {
        lblMensaje.setText(mensaje == null ? "Ocurrió un error." : mensaje);
    }
}
