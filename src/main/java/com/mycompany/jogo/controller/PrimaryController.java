package com.mycompany.jogo.controller;

import com.mycompany.jogo.App;
import java.io.IOException;
import java.io.InputStream;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.text.Font;

/**
 * Controla o menu principal (menuPrincipal.fxml): carrega a fonte GrapeSoda,
 * troca a imagem do título ao passar o mouse e leva para as outras telas.
 */
public class PrimaryController {

    @FXML
    private ImageView titulo;

    private Image normal;
    private Image hover;

    @FXML
    private void initialize() {
        try (InputStream fonte = getClass().getResourceAsStream("/com/mycompany/jogo/GrapeSoda.ttf")) {
            if (fonte != null) {
                Font.loadFont(fonte, 20);
            }
        } catch (IOException e) {
            System.err.println("Aviso: nao foi possivel carregar a fonte GrapeSoda.");
        }

        normal = carregarImagem("/com/mycompany/jogo/titulo.png");
        hover = carregarImagem("/com/mycompany/jogo/titulo2.png");

        if (normal != null) {
            titulo.setImage(normal);
        }

        // tamanho responsivo do titulo
        titulo.sceneProperty().addListener((obs, old, scene) -> {
            if (scene != null) {
                titulo.fitWidthProperty().bind(scene.widthProperty().multiply(0.38));
            }
        });
    }

    private Image carregarImagem(String caminho) {
        try (InputStream in = getClass().getResourceAsStream(caminho)) {
            return in != null ? new Image(in) : null;
        } catch (IOException e) {
            return null;
        }
    }

    @FXML
    private void irParaGameplay() throws IOException {
        App.setRoot("gameplay");
    }

    @FXML
    private void irParaReceitas() throws IOException {
        App.setRoot("receitas");
    }

    @FXML
    private void irParaRanking() throws IOException {
        App.setRoot("ranking");
    }

    @FXML
    private void irParaUpgrades() throws IOException {
        App.setRoot("upgrades");
    }

    @FXML
    private void irParaCreditos() throws IOException {
        App.setRoot("creditos");
    }

    @FXML
    private void encerrar() {
        Platform.exit();
    }
}
