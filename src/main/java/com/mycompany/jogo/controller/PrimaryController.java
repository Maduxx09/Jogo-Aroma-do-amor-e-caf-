package com.mycompany.jogo.controller;

import com.mycompany.jogo.App;
import com.mycompany.jogo.util.Banco;
import java.sql.SQLException;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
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

    /** Pergunta o nome e carrega o jogo salvo. Retorna false se cancelar. */
    private boolean escolherJogador() {
        // lista com os jogadores salvos; também dá para digitar um nome novo
        ComboBox<String> campo = new ComboBox<>();
        campo.setEditable(true);
        campo.setPrefWidth(250);
        try {
            campo.getItems().setAll(Banco.jogadores());
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
        campo.getEditor().setText(Banco.getNomeJogador());

        Dialog<ButtonType> caixa = new Dialog<>();
        caixa.setTitle("Jogador");
        caixa.setHeaderText("Escolha seu nome na lista ou digite um novo");
        caixa.getDialogPane().setContent(campo);
        caixa.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        if (caixa.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return false;
        String nome = campo.getEditor().getText().trim();
        if (nome.isEmpty()) return false;
        if (nome.length() > 100) nome = nome.substring(0, 100);

        try {
            Banco.entrar(nome);
        } catch (SQLException e) {
            System.err.println(e.getMessage());
            Alert a = new Alert(Alert.AlertType.WARNING);
            a.setHeaderText(null);
            a.setContentText("Sem conexão com o banco. O jogo vai abrir, mas não será salvo.\n\n"
                    + e.getMessage());
            a.showAndWait();
        }
        return true;
    }

    @FXML
    private void irParaGameplay() throws IOException {
        if (escolherJogador()) App.setRoot("gameplay");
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
        if (escolherJogador()) App.setRoot("upgrades");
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