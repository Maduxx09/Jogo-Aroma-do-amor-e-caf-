package com.mycompany.jogo.controller;

import com.mycompany.jogo.App;
import java.io.IOException;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;

public class UpgradesController {

    @FXML
    private ListView<String> listaUpgrades;

    @FXML
    private Label lblPontos;

    private int pontos = 0; // depois vem da run / banco

    @FXML
    private void initialize() {
        // esqueleto: lista fixa por enquanto
        listaUpgrades.setItems(FXCollections.observableArrayList(
                "Café mais rápido — 20 pts",
                "Extra shot de carisma — 30 pts",
                "Mesa extra — 50 pts",
                "Receita secreta — 80 pts"
        ));
        lblPontos.setText("Pontos disponíveis: " + pontos);
    }

    @FXML
    private void comprar() {
        String selecionado = listaUpgrades.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            Alert a = new Alert(Alert.AlertType.WARNING);
            a.setHeaderText(null);
            a.setContentText("Selecione um upgrade na lista.");
            a.showAndWait();
            return;
        }
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setHeaderText(null);
        a.setContentText("Compra ainda em desenvolvimento.\nItem: " + selecionado);
        a.showAndWait();
    }

    @FXML
    private void voltar() throws IOException {
        App.setRoot("menuPrincipal");
    }
}
