package com.mycompany.jogo.controller;

import com.mycompany.jogo.model.GameState;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ListView;
import javafx.stage.Stage;

/**
 * Controla a janela de estoque (inventario.fxml): lista os ingredientes e
 * adiciona o item escolhido ao pedido atual (GameState.currentSelection).
 */
public class InventarioController {

    @FXML
    private ListView<String> listaItens;

    @FXML
    private void initialize() {
        atualizarLista();
    }

    private void atualizarLista() {
        var items = FXCollections.<String>observableArrayList();
        GameState.stock.forEach((nome, qtd) -> 
            items.add(nome + "  —  estoque: " + qtd)
        );
        listaItens.setItems(items);
    }

    @FXML
    private void adicionarAoPedido() {
        String selecionado = listaItens.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            mostrarAlerta("Selecione um ingrediente na lista.");
            return;
        }
        String nome = selecionado.split("  —")[0].trim();
        int jaSelecionado = GameState.currentSelection.getOrDefault(nome, 0);
        if (GameState.hasStock(nome, jaSelecionado + 1)) {
            GameState.currentSelection.merge(nome, 1, Integer::sum);
            mostrarAlerta(nome + " adicionado ao pedido atual!");
        } else {
            mostrarAlerta("Estoque insuficiente de " + nome + ".");
        }
    }

    private void mostrarAlerta(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }

    @FXML
    private void fechar() {
        Stage stage = (Stage) listaItens.getScene().getWindow();
        stage.close();
    }
}
