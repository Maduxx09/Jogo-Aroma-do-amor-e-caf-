package com.mycompany.jogo;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public class App extends Application {

    private static Scene scene;

    @Override
    public void start(Stage stage) throws IOException {
        scene = new Scene(loadFXML("menuPrincipal"), 1280, 720);

        URL css = App.class.getResource("style.css");
        if (css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        } else {
            System.err.println("Aviso: style.css nao encontrado.");
        }

        stage.setScene(scene);
        stage.setTitle("Aroma de Amor e Café");
        stage.setMinWidth(800);
        stage.setMinHeight(500);
        stage.show();

        com.mycompany.jogo.util.Musica.tocar(); // <- a música começa aqui
    }

    /** Chamado ao fechar o jogo. */
    @Override
    public void stop() {
        com.mycompany.jogo.util.Banco.salvar();
    }

    public static void setRoot(String fxml) throws IOException {
        scene.setRoot(loadFXML(fxml));
    }

    private static Parent loadFXML(String fxml) throws IOException {
        URL url = App.class.getResource(fxml + ".fxml");
        if (url == null) {
            throw new IOException("FXML nao encontrado: " + fxml + ".fxml");
        }
        FXMLLoader loader = new FXMLLoader(url);
        return loader.load();
    }

    public static void main(String[] args) {
        launch();
    }
}