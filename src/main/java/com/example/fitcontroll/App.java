package com.example.fitcontroll;

import com.example.fitcontroll.controller.MainController;
import com.example.fitcontroll.dao.MembresiaDAO;
import com.example.fitcontroll.dao.MembresiaDAOMysql;
import com.example.fitcontroll.dao.SocioDAO;
import com.example.fitcontroll.dao.SocioDAOMysql;
import com.example.fitcontroll.repository.GimnasioRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class App extends Application {

    public static final String HOJA_ESTILOS = "/com/example/fitcontroll/css/estilos.css";

    @Override
    public void start(Stage stage) throws IOException {
        SocioDAO socioDAO = new SocioDAOMysql();
        MembresiaDAO membresiaDAO = new MembresiaDAOMysql();
        GimnasioRepository repositorio = new GimnasioRepository(socioDAO, membresiaDAO);

        FXMLLoader loader = new FXMLLoader(App.class.getResource("main.fxml"));
        Scene escena = new Scene(loader.load(), 1000, 640);
        var css = App.class.getResource(HOJA_ESTILOS);
        if (css != null) {
            escena.getStylesheets().add(css.toExternalForm());
        } else {
            System.err.println("No se encontró el CSS en: " + HOJA_ESTILOS);
        }

        MainController controlador = loader.getController();
        controlador.setRepositorio(repositorio);

        stage.setTitle("FitControl · Gestión de membresías");
        stage.setMinWidth(860);
        stage.setMinHeight(520);
        stage.setScene(escena);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}