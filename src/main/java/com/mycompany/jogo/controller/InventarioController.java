package com.mycompany.jogo.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import javafx.stage.Stage;

public class InventarioController {

    @FXML
    private ListView<String> listaItens;

    @FXML
    private void initialize() {
        // esqueleto: itens de exemplo
        listaItens.setItems(FXCollections.observableArrayList(
                "Grãos de café x3",
                "Leite x1",
                "Xícara especial"
        ));
    }

    @FXML
    private void fechar() {
        Stage stage = (Stage) listaItens.getScene().getWindow();
        stage.close();
    }
}
