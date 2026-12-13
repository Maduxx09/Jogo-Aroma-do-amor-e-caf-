package com.mycompany.jogo.controller;

import com.mycompany.jogo.App;
import java.io.IOException;
import com.mycompany.jogo.model.Receitas;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;

/**
 * Controla a tela de receitas (receitas.fxml): lista as bebidas e mostra os
 * ingredientes da bebida escolhida. Usa a classe Receitas (mesma lista do jogo).
 */
public class ReceitasController {

    @FXML
    private ListView<String> listaReceitas;

    @FXML
    private Label lblDetalhe;

    @FXML
    private void initialize() {
        listaReceitas.setItems(FXCollections.observableArrayList(Receitas.todas().keySet()));

        listaReceitas.getSelectionModel().selectedItemProperty().addListener((obs, old, novo) -> {
            if (novo != null) {
                lblDetalhe.setText(novo + ":\n" + Receitas.descricao(novo));
                lblDetalhe.setGraphic(Receitas.imagem(novo, 100));
            }
        });
    }

    @FXML
    private void voltar() throws IOException {
        App.setRoot("menuPrincipal");
    }
}
