package com.mycompany.jogo.util;

import com.mycompany.jogo.App;
import java.util.List;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.VBox;

/** Alertas e janelas com o visual da cafeteria (cores em style.css, seção 8). */
public class Janelas {

    public static void estilizar(Dialog<?> janela) {
        DialogPane painel = janela.getDialogPane();
        painel.getStylesheets().add(App.class.getResource("style.css").toExternalForm());
        painel.getStyleClass().add("janela-cafe");

        ImageView xicara = new ImageView(
                new Image(App.class.getResource("bebidas/expresso.png").toExternalForm()));
        xicara.setFitWidth(80);
        xicara.setPreserveRatio(true);
        xicara.setSmooth(false);
        janela.setGraphic(xicara);
        janela.setTitle("Aroma de Amor e Café");
    }

    public static void avisar(String titulo, String mensagem) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        estilizar(a);
        a.setHeaderText(titulo);
        a.setContentText(mensagem);
        a.showAndWait();
    }

    /** Janela para escolher um jogador salvo ou digitar um nome novo. */
    public static Dialog<String> escolhaDeJogador(List<String> salvos, String atual) {
        Dialog<String> janela = new Dialog<>();
        estilizar(janela);
        janela.setHeaderText("Quem vai cuidar da cafeteria?");

        ListView<String> lista = new ListView<>();
        lista.getItems().setAll(salvos);
        lista.setPrefSize(320, 170);
        lista.setPlaceholder(new Label("Nenhum jogador salvo ainda"));

        TextField campo = new TextField(atual);
        campo.setPromptText("Digite seu nome");
        lista.getSelectionModel().selectedItemProperty().addListener((obs, antes, nome) -> {
            if (nome != null) campo.setText(nome);
        });

        VBox conteudo = new VBox(8, new Label("Jogadores salvos:"), lista,
                new Label("Ou crie um novo:"), campo);
        janela.getDialogPane().setContent(conteudo);

        ButtonType jogar = new ButtonType("Jogar", ButtonBar.ButtonData.OK_DONE);
        ButtonType voltar = new ButtonType("Voltar", ButtonBar.ButtonData.CANCEL_CLOSE);
        janela.getDialogPane().getButtonTypes().addAll(jogar, voltar);

        Button botaoJogar = (Button) janela.getDialogPane().lookupButton(jogar);
        botaoJogar.disableProperty().bind(campo.textProperty().isEmpty());
        lista.setOnMouseClicked(e -> { // dois cliques já entra no jogo
            if (e.getButton() == MouseButton.PRIMARY && e.getClickCount() == 2
                    && !campo.getText().isEmpty()) {
                botaoJogar.fire();
            }
        });

        janela.setResultConverter(b -> b == jogar ? campo.getText() : null);
        return janela;
    }
}
