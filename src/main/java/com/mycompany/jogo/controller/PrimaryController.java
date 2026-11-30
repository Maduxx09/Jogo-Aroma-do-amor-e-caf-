package com.mycompany.jogo.controller;

import java.io.IOException;
import java.io.InputStream;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import com.mycompany.jogo.App;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.text.Font;

public class PrimaryController {

    @FXML
    private ImageView titulo;

    private Image normal;
    private Image hover;

    @FXML
    private void initialize() {
        
        Font.loadFont(
        getClass().getResourceAsStream("/com/mycompany/jogo/GrapeSoda.ttf"),
        20
        );
        InputStream streamNormal = getClass().getResourceAsStream("/com/mycompany/jogo/titulo.png");
        InputStream streamHover = getClass().getResourceAsStream("/com/mycompany/jogo/titulo2.png");

        if (streamNormal != null) {
            normal = new Image(streamNormal);
            titulo.setImage(normal);
        }
        if (streamHover != null) {
            hover = new Image(streamHover);
        }

        // efeito hover só se as duas imagens existirem
        if (normal != null && hover != null) {
            titulo.setOnMouseEntered(e -> titulo.setImage(hover));
            titulo.setOnMouseExited(e -> titulo.setImage(normal));
        }

        // tamanho responsivo (não deixa a imagem gigante nem colada)
        titulo.sceneProperty().addListener((obs, old, scene) -> {
            if (scene != null) {
                titulo.fitWidthProperty().bind(scene.widthProperty().multiply(0.38));
            }
        });
    }

    @FXML
    private void irParaGameplay() throws IOException {
        App.setRoot("gameplay");
    }

    @FXML
    private void irParaRanking() {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle("Ranking");
        a.setHeaderText(null);
        a.setContentText("Em desenvolvimento.");
        a.showAndWait();
    }

    @FXML
    private void irParaUpgrades() {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle("Upgrades");
        a.setHeaderText(null);
        a.setContentText("Em desenvolvimento.");
        a.showAndWait();
    }

    @FXML
    private void irParaCreditos() throws IOException {
        App.setRoot("creditos");
    }

    @FXML
    private void encerrar() {
        javafx.application.Platform.exit();
    }
}
