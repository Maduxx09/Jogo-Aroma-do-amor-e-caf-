package com.mycompany.jogo.controller;

import com.mycompany.jogo.App;
import com.mycompany.jogo.model.GameState;
import com.mycompany.jogo.util.Banco;
import java.io.IOException;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;

/**
 * Controla a loja (upgrades.fxml): lista os ingredientes com preço e estoque
 * e permite comprar 1 ou 5 unidades gastando moedas do GameState.
 */
public class UpgradesController {

    @FXML
    private ListView<String> listaItens;

    @FXML
    private Label lblDinheiro;

    @FXML
    private void initialize() {
        atualizarLista();
        atualizarDinheiro();
    }

    private void atualizarLista() {
        var items = FXCollections.<String>observableArrayList();
        GameState.prices.forEach((nome, preco) -> {
            int estoque = GameState.stock.getOrDefault(nome, 0);
            items.add(nome + "  |  Preço: " + preco + " moedas  |  Estoque: " + estoque);
        });
        listaItens.setItems(items);
    }

    private void atualizarDinheiro() {
        lblDinheiro.setText("Moedas disponíveis: " + GameState.money);
    }

    private String getSelecionadoNome() {
        String sel = listaItens.getSelectionModel().getSelectedItem();
        if (sel == null) return null;
        return sel.split("  \\|")[0].trim();
    }

    @FXML
    private void comprarUm() {
        comprar(1);
    }

    @FXML
    private void comprarCinco() {
        comprar(5);
    }

    private void comprar(int quantidade) {
        String nome = getSelecionadoNome();
        if (nome == null) {
            mostrarAlerta("Selecione um ingrediente para comprar.");
            return;
        }
        int precoUnit = GameState.prices.getOrDefault(nome, 0);
        int custoTotal = precoUnit * quantidade;
        if (GameState.money >= custoTotal) {
            GameState.money -= custoTotal;
            GameState.addStock(nome, quantidade);
            Banco.salvar();
            mostrarAlerta("Comprou " + quantidade + "x " + nome + " por " + custoTotal + " moedas!");
            atualizarLista();
            atualizarDinheiro();
        } else {
            mostrarAlerta("Moedas insuficientes! Precisa de " + custoTotal + " moedas.");
        }
    }

    private void mostrarAlerta(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }

    @FXML
    private void voltarJogo() throws IOException {
        App.setRoot("gameplay");
    }

    @FXML
    private void voltarMenu() throws IOException {
        App.setRoot("menuPrincipal");
    }
}
