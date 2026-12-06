package org.example;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.example.controller.PrincipalController;
import org.example.dao.OrdenRecuperacionDAOMySQL;
import org.example.dao.SolicitanteDAOMySQL;
import org.example.repository.Repository;

import java.io.IOException;

public class TecnoRescate extends Application {
    @Override
    public void start(Stage ventana) throws IOException {
        Repository repository = new Repository(new SolicitanteDAOMySQL(), new OrdenRecuperacionDAOMySQL());
        FXMLLoader cargador = new FXMLLoader(getClass().getResource("/org/example/vista/principal.fxml"));

        ventana.setScene(new Scene(cargador.load()));
        ventana.setTitle("TecnoRescate");
        ventana.setMinWidth(720);
        ventana.setMinHeight(440);

        PrincipalController controlador = cargador.getController();
        ventana.show();
        controlador.cargarOrdenes(repository);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
