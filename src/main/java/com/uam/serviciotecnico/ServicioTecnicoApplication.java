package com.uam.serviciotecnico;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/** Punto de entrada: carga la pantalla reportes-servicio.fxml. */
public class ServicioTecnicoApplication extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                ServicioTecnicoApplication.class.getResource("reportes-servicio.fxml"));
        Scene scene = new Scene(loader.load());
        stage.setTitle("Reportes de servicio técnico");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
