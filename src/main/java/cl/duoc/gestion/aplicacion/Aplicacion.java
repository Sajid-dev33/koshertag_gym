package cl.duoc.gestion.aplicacion;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Aplicacion extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/vista/vista-clientes.fxml"));
        Scene scene = new Scene(loader.load(), 1050, 740);
        stage.setTitle("Sistema de gestion de clientes");
        stage.setScene(scene);
        stage.show();
    }
}
