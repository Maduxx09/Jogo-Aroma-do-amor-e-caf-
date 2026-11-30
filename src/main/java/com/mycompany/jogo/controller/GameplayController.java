package com.mycompany.jogo.controller;

import com.mycompany.jogo.App;
import java.io.IOException;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class GameplayController {

    @FXML
    private Label dias;

    @FXML
    private Label moedin;

    @FXML
    private Label lblCliente;

    @FXML
    private Label lblPedido;

    @FXML
    private Label lblStatus;

    private int moedas = 0;
    private int dia = 1;
    private int clientes = 0;

    private final String[] pedidos = {
        "Um cliente pediu um café expresso.",
        "Alguém quer um cappuccino com carinho.",
        "Pedido: latte e um sorriso.",
        "Cliente pediu mocha e conversa.",
        "Dois cafés pretos, para viagem."
    };

    @FXML
    private void initialize() {
        atualizarUI();
        novoPedido();
    }

    private void atualizarUI() {
        if (dias != null) dias.setText("Dia: " + dia);
        if (moedin != null) moedin.setText("Moedas: " + moedas);
        if (lblCliente != null) lblCliente.setText("Clientes atendidos: " + clientes);
    }

    private void novoPedido() {
        if (lblPedido != null) {
            int i = (int) (Math.random() * pedidos.length);
            lblPedido.setText(pedidos[i]);
        }
        if (lblStatus != null) {
            lblStatus.setText("Aguardando preparo");
        }
    }

    @FXML
    private void prepararPedido() {
        moedas += 10;
        clientes++;
        if (lblStatus != null) {
            lblStatus.setText("Pedido entregue! +10 moedas");
        }
        atualizarUI();

        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setHeaderText(null);
        alerta.setContentText("Pedido entregue! +10 moedas.");
        alerta.showAndWait();

        novoPedido();
    }

    @FXML
    private void finalizarTurno() throws IOException {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setHeaderText(null);
        alerta.setContentText("Turno finalizado!\nVocê ganhou " + moedas + " moedas.\nClientes: " + clientes);
        alerta.showAndWait();
        // vai para Upgrades (esqueleto)
        App.setRoot("upgrades");
    }

    @FXML
    private void abrirInventario() throws IOException {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("inventario.fxml"));
        Parent root = loader.load();
        Stage stage = new Stage();
        stage.setTitle("Inventário");
        stage.setScene(new Scene(root));
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setResizable(false);
        stage.showAndWait();
    }

    @FXML
    private void voltar() throws IOException {
        App.setRoot("menuPrincipal");
    }
}
